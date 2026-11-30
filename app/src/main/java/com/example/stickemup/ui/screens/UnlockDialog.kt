package com.example.stickemup.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.stickemup.billing.BillingRepository

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun UnlockDialog(billing: BillingRepository, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val price by billing.price.collectAsState()
    val status by billing.status.collectAsState()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("UNLOCK THE FULL GAME", fontWeight = FontWeight.Black) },
        text = {
            Column {
                Text("You've finished the free missions. One purchase unlocks:")
                Spacer(Modifier.height(8.dp))
                Text("• Levels 3, 4 and 5\n• The secret Rainbow level\n• Expert mode")
                Spacer(Modifier.height(8.dp))
                Text(
                    "Pay once, keep it forever. No ads.",
                    style = MaterialTheme.typography.bodySmall
                )
                when {
                    status == BillingRepository.PurchaseStatus.PENDING -> {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Your payment is pending. The game unlocks as soon as Google Play confirms it.",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    status == BillingRepository.PurchaseStatus.ERROR -> {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "The purchase didn't go through. You weren't charged. Please try again.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    price == null -> {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Can't reach Google Play right now. Check your connection and try again.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = price != null && status != BillingRepository.PurchaseStatus.PENDING,
                onClick = {
                    billing.clearStatus()
                    context.findActivity()?.let { billing.launchPurchase(it) }
                }
            ) {
                Text(if (price != null) "UNLOCK FOR $price" else "UNLOCK", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("NOT NOW") }
        }
    )
}
