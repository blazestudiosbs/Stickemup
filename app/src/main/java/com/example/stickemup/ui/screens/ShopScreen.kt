package com.example.stickemup.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stickemup.data.SkinPreferences
import com.example.stickemup.data.StatsPreferences
import com.example.stickemup.game.model.Skin
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val skinPrefs = remember { SkinPreferences(context) }
    val statsPrefs = remember { StatsPreferences(context) }
    val totalScoreFlow = remember { statsPrefs.stats.map { it.cumulativeScore } }
    val totalScore by totalScoreFlow.collectAsState(initial = 0L)
    val scope = rememberCoroutineScope()
    
    val selectedSkinColor by skinPrefs.selectedSkinColor.collectAsState(initial = "FF000000")
    val purchasedSkins by skinPrefs.purchasedSkins.collectAsState(initial = listOf("FF000000"))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ARMORY", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            contentPadding = padding,
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Upgrade your combat suit with unique tactical abilities. Earn suits by scoring points in missions. Total score: $totalScore",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            items(Skin.values()) { skin ->
                SkinCard(
                    skin = skin,
                    isSelected = selectedSkinColor == skin.colorHex,
                    isPurchased = purchasedSkins.contains(skin.colorHex),
                    requiredScore = skin.requiredScore,
                    canUnlock = totalScore >= skin.requiredScore,
                    onSelect = {
                        scope.launch {
                            skinPrefs.saveSelectedSkin(skin.colorHex)
                        }
                    },
                    onPurchase = {
                        if (totalScore >= skin.requiredScore) scope.launch {
                            skinPrefs.purchaseSkin(skin.colorHex)
                        }
                    }
                )
            }
            
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun SkinCard(
    skin: Skin,
    isSelected: Boolean,
    isPurchased: Boolean,
    requiredScore: Long,
    canUnlock: Boolean,
    onSelect: () -> Unit,
    onPurchase: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isPurchased || canUnlock) { if (isPurchased) onSelect() else onPurchase() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color(skin.colorHex.toLong(16)))
                    .border(2.dp, MaterialTheme.colorScheme.outline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = if (skin == Skin.DEFAULT) Color.White else Color.Black)
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = skin.skinName.uppercase(),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = skin.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                
                if (!isPurchased) {
                    Text(
                        text = if (canUnlock) "Ready to unlock" else "Unlocks at $requiredScore total score",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
            
            if (isPurchased) {
                if (isSelected) {
                    Badge(containerColor = MaterialTheme.colorScheme.primary) {
                        Text("ACTIVE", modifier = Modifier.padding(4.dp), color = Color.White)
                    }
                } else {
                    OutlinedButton(onClick = onSelect) {
                        Text("EQUIP")
                    }
                }
            } else {
                Button(onClick = onPurchase, enabled = canUnlock) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("UNLOCK")
                }
            }
        }
    }
}
