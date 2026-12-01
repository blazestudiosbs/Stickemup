package com.example.stickemup.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.stickemup.BuildConfig
import com.example.stickemup.data.dataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * One-time "full game" unlock through Google Play Billing.
 *
 * The Play Console must have an in-app product with id [PRODUCT_ID] (one-time, $2.99).
 * The unlock is cached in DataStore so the game works offline; Play's answer
 * overwrites the cache whenever the store can be reached (this also removes refunded unlocks).
 */
class BillingRepository(context: Context, private val scope: CoroutineScope) {

    companion object {
        const val PRODUCT_ID = "full_game_unlock"
        private const val TAG = "STICKEMUP_BILLING"
        private val FULL_GAME_UNLOCKED = booleanPreferencesKey("full_game_unlocked")
    }

    enum class PurchaseStatus { IDLE, PENDING, ERROR }

    private val appContext = context.applicationContext

    private val _isUnlocked = MutableStateFlow(false)
    val isUnlocked: StateFlow<Boolean> = _isUnlocked.asStateFlow()

    /** Localized price from Play, e.g. "$2.99". Null until the store answers. */
    private val _price = MutableStateFlow<String?>(null)
    val price: StateFlow<String?> = _price.asStateFlow()

    private val _status = MutableStateFlow(PurchaseStatus.IDLE)
    val status: StateFlow<PurchaseStatus> = _status.asStateFlow()

    private var productDetails: ProductDetails? = null

    /** Set once Play has answered, so the cached value never overwrites a fresher one. */
    @Volatile private var playAnswered = false

    private val _confirmedByPlay = MutableStateFlow(false)
    /** True once Play itself has reported ownership (not just the offline cache). */
    val confirmedByPlay: StateFlow<Boolean> = _confirmedByPlay.asStateFlow()

    private val client: BillingClient = BillingClient.newBuilder(appContext)
        .setListener { result, purchases -> onPurchasesUpdated(result, purchases) }
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .enableAutoServiceReconnection()
        .build()

    init {
        if (BuildConfig.FULL_GAME_INCLUDED) {
            // itch.io build: the full game was paid for with the download. No Play Billing.
            playAnswered = true
            _isUnlocked.value = true
        } else {
            loadCacheAndConnect()
        }
    }

    private fun loadCacheAndConnect() {
        scope.launch {
            val cached = appContext.dataStore.data.map { it[FULL_GAME_UNLOCKED] ?: false }.first()
            if (!playAnswered) _isUnlocked.value = cached
        }
        connect()
    }

    private fun connect() {
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    loadProduct()
                    refreshPurchases()
                } else {
                    Log.w(TAG, "Billing setup failed: ${result.responseCode} ${result.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                Log.w(TAG, "Billing service disconnected")
            }
        })
    }

    private fun loadProduct() {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(
                listOf(
                    QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(PRODUCT_ID)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
                )
            )
            .build()
        client.queryProductDetailsAsync(params) { result, detailsResult ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val details = detailsResult.productDetailsList.firstOrNull { it.productId == PRODUCT_ID }
                productDetails = details
                _price.value = details?.oneTimePurchaseOfferDetails?.formattedPrice
            } else {
                Log.w(TAG, "Product query failed: ${result.responseCode} ${result.debugMessage}")
            }
        }
    }

    /** Re-reads owned purchases from Play. Safe to call often. */
    fun refreshPurchases() {
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        client.queryPurchasesAsync(params) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                val owned = purchases.any { isOwnedUnlock(it) }
                purchases.filter { isOwnedUnlock(it) }.forEach { acknowledgeIfNeeded(it) }
                setUnlocked(owned)
            }
        }
    }

    /** Opens the Play purchase sheet. Returns false if the store isn't ready. */
    fun launchPurchase(activity: Activity): Boolean {
        val details = productDetails ?: run {
            loadProduct()
            return false
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .build()
                )
            )
            .build()
        val result = client.launchBillingFlow(activity, flowParams)
        return result.responseCode == BillingClient.BillingResponseCode.OK
    }

    private fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                purchases.orEmpty().forEach { purchase ->
                    if (!purchase.products.contains(PRODUCT_ID)) return@forEach
                    when (purchase.purchaseState) {
                        Purchase.PurchaseState.PURCHASED -> {
                            acknowledgeIfNeeded(purchase)
                            setUnlocked(true)
                            _status.value = PurchaseStatus.IDLE
                        }
                        Purchase.PurchaseState.PENDING -> _status.value = PurchaseStatus.PENDING
                        else -> Unit
                    }
                }
            }
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> refreshPurchases()
            BillingClient.BillingResponseCode.USER_CANCELED -> _status.value = PurchaseStatus.IDLE
            else -> {
                Log.w(TAG, "Purchase failed: ${result.responseCode} ${result.debugMessage}")
                _status.value = PurchaseStatus.ERROR
            }
        }
    }

    private fun isOwnedUnlock(purchase: Purchase) =
        purchase.products.contains(PRODUCT_ID) &&
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED

    /** Play refunds purchases that are not acknowledged within 3 days. */
    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        client.acknowledgePurchase(params) { result ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.w(TAG, "Acknowledge failed: ${result.responseCode} ${result.debugMessage}")
            }
        }
    }

    private fun setUnlocked(unlocked: Boolean) {
        playAnswered = true
        _confirmedByPlay.value = true
        _isUnlocked.value = unlocked
        scope.launch {
            appContext.dataStore.edit { it[FULL_GAME_UNLOCKED] = unlocked }
        }
    }

    fun clearStatus() {
        _status.value = PurchaseStatus.IDLE
    }

    fun release() {
        client.endConnection()
    }
}
