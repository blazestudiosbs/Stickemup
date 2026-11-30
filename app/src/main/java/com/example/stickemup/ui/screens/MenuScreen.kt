package com.example.stickemup.ui.screens

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stickemup.BuildConfig
import com.example.stickemup.game.engine.GameViewModel
import com.example.stickemup.game.engine.LevelManager
import com.example.stickemup.game.model.GameState
import com.example.stickemup.game.ui.GameCanvas
import com.example.stickemup.data.Difficulty
import androidx.compose.ui.text.rememberTextMeasurer
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalConfiguration
import android.content.res.Configuration

@Composable
fun MenuScreen(
    onStartGame: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenOptions: () -> Unit,
    onOpenCredits: () -> Unit,
    onOpenSecretLevel: () -> Unit,
    viewModel: GameViewModel
) {
    val gameState by viewModel.gameState.collectAsState()
    val highScores by viewModel.highScores.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val difficulty = gameState.difficulty
    
    // Manage Menu BGM
    DisposableEffect(Unit) {
        viewModel.audioManager.startBGM()
        onDispose {
            // Stop BGM when navigating away to ensure Game BGM starts fresh
            viewModel.audioManager.stopBGM()
        }
    }

    var showStats by rememberSaveable { mutableStateOf(false) }
    var showSpeedrun by rememberSaveable { mutableStateOf(false) }
    var showGlobalLeaderboard by rememberSaveable { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "background")
    val color1 by infiniteTransition.animateColor(
        initialValue = MaterialTheme.colorScheme.surface,
        targetValue = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Reverse),
        label = "color1"
    )
    val color2 by infiniteTransition.animateColor(
        initialValue = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f),
        targetValue = MaterialTheme.colorScheme.surface,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Reverse),
        label = "color2"
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        val isLandscape = maxWidth > maxHeight
        val textMeasurer = rememberTextMeasurer()
        
        // Background: Animated Game Canvas (Simulating a background level)
        Box(modifier = Modifier.fillMaxSize()) {
            GameCanvas(
                gameState = gameState,
                playerColor = MaterialTheme.colorScheme.primary,
                textMeasurer = textMeasurer
            )
            // Overlay to dim the background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                color1.copy(alpha = 0.85f),
                                color2.copy(alpha = 0.95f)
                            )
                        )
                    )
            )
        }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    LogoSection(highScores.values.sum(), isLandscape = true)
                    
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.widthIn(max = 400.dp)
                    ) {
                        ModeToggle(difficulty, gameState.isTestMode, viewModel)
                        Spacer(modifier = Modifier.height(16.dp))
                        ActionButtons(onStartGame, onOpenShop, onOpenOptions, onOpenCredits, { showStats = true })
                    }
                }
            } else {
                LogoSection(highScores.values.sum(), isLandscape = false)
                Spacer(modifier = Modifier.height(48.dp))
                ModeToggle(difficulty, gameState.isTestMode, viewModel)
                Spacer(modifier = Modifier.height(32.dp))
                ActionButtons(onStartGame, onOpenShop, onOpenOptions, onOpenCredits, { showStats = true })
            }
        }
    }

    if (showStats) {
        StatsDialog(
            stats = stats, 
            onDismiss = { showStats = false },
            onOpenSpeedrun = { 
                showStats = false
                showSpeedrun = true 
            },
            onOpenSecretLevel = {
                showStats = false
                onOpenSecretLevel()
            },
            onClearAll = { viewModel.clearAllStats() },
            onClearScore = { viewModel.clearCumulativeScore() }
        )
    }

    if (showSpeedrun) {
        SpeedrunRecordsDialog(
            stats = stats, 
            onDismiss = { showSpeedrun = false },
            onOpenGlobal = { 
                showSpeedrun = false
                showGlobalLeaderboard = true 
            }
        )
    }

    if (showGlobalLeaderboard) {
        GlobalLeaderboardDialog(onDismiss = { showGlobalLeaderboard = false })
    }
}

@Composable
fun LogoSection(totalScore: Int, isLandscape: Boolean = false) {
    val logoSize = if (isLandscape) 48.sp else 64.sp
    val subLogoSize = if (isLandscape) 32.sp else 48.sp
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "STICK",
            fontSize = logoSize,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary,
            lineHeight = (logoSize.value * 0.9).sp
        )
        Text(
            text = "'EM UP",
            fontSize = subLogoSize,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.offset(y = if (isLandscape) (-4).dp else (-8).dp)
        )
        
        if (totalScore > 0) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(top = if (isLandscape) 8.dp else 16.dp)
            ) {
                Text(
                    text = "TOTAL SCORE: $totalScore",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = if (isLandscape) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

@Composable
fun ModeToggle(difficulty: Difficulty, isTestMode: Boolean, viewModel: GameViewModel) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        FilledTonalButton(
            onClick = { 
                val newDiff = if (difficulty == Difficulty.NORMAL) Difficulty.EXPERT else Difficulty.NORMAL
                viewModel.setDifficulty(newDiff)
            },
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = if (difficulty == Difficulty.EXPERT) 
                    MaterialTheme.colorScheme.errorContainer 
                else MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "MODE: ${difficulty.name}",
                fontWeight = FontWeight.Black
            )
        }

        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(8.dp))
            FilterChip(
                selected = isTestMode,
                onClick = { viewModel.toggleTestMode(!isTestMode) },
                label = { Text("DEV: TEST MODE", fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color.Magenta.copy(alpha = 0.2f),
                    selectedLabelColor = Color.Magenta
                )
            )
        }
    }
}

@Composable
fun ActionButtons(
    onStartGame: () -> Unit,
    onOpenShop: () -> Unit,
    onOpenOptions: () -> Unit,
    onOpenCredits: () -> Unit,
    onOpenStats: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MenuButton(
            text = "START MISSION",
            icon = Icons.Default.PlayArrow,
            primary = true,
            onClick = onStartGame
        )
        
        Row(
            modifier = Modifier.width(280.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedButton(
                onClick = onOpenShop,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("ARMORY", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            
            ElevatedButton(
                onClick = onOpenStats,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Outlined.Assessment, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("STATS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(
            modifier = Modifier.width(280.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ElevatedButton(
                onClick = onOpenOptions,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("GEAR", fontSize = 12.sp)
            }
            
            OutlinedButton(
                onClick = onOpenCredits,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("CREDITS", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun StatsDialog(
    stats: com.example.stickemup.data.PlayerStats, 
    onDismiss: () -> Unit,
    onOpenSpeedrun: () -> Unit,
    onOpenSecretLevel: () -> Unit,
    onClearAll: () -> Unit,
    onClearScore: () -> Unit
) {
    var showConfirmAll by remember { mutableStateOf(false) }
    var showConfirmScore by remember { mutableStateOf(false) }

    if (showConfirmAll) {
        AlertDialog(
            onDismissRequest = { showConfirmAll = false },
            confirmButton = {
                TextButton(onClick = { 
                    onClearAll()
                    showConfirmAll = false 
                }) { Text("YES, RESET EVERYTHING", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmAll = false }) { Text("CANCEL") }
            },
            title = { Text("HARD RESET") },
            text = { Text("Are you sure you want to clear ALL stats, including best times and level progress? This cannot be undone.") }
        )
    }

    if (showConfirmScore) {
        AlertDialog(
            onDismissRequest = { showConfirmScore = false },
            confirmButton = {
                TextButton(onClick = { 
                    onClearScore()
                    showConfirmScore = false 
                }) { Text("YES, RESET SCORE") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmScore = false }) { Text("CANCEL") }
            },
            title = { Text("RESET SCORE") },
            text = { Text("This will reset your Total Cumulative Score to 0. Other stats will remain.") }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("CLOSE") }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onOpenSpeedrun,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("SPEEDRUNS")
            }
        },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Assessment, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(12.dp))
                Text("COMBAT RECORD", fontWeight = FontWeight.Black)
            }
        },
        text = {
            var secretTapCount by remember { mutableStateOf(0) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatItem(
                    label = "Total Score", 
                    value = stats.cumulativeScore.toString(), 
                    icon = Icons.Default.Stars, 
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.clickable {
                        secretTapCount++
                        if (secretTapCount >= 5) {
                            onOpenSecretLevel()
                        }
                    }
                )
                StatItem("Missions Completed", stats.totalLevelsCompleted.toString(), Icons.Default.Flag, MaterialTheme.colorScheme.primary)
                StatItem("Enemies Defeated", stats.totalEnemiesDefeated.toString(), Icons.Default.GpsFixed, MaterialTheme.colorScheme.error)
                StatItem("Shots Fired", stats.totalShotsFired.toString(), Icons.Default.Bolt, MaterialTheme.colorScheme.secondary)
                StatItem("Jumps Executed", stats.totalJumps.toString(), Icons.Default.KeyboardArrowUp, MaterialTheme.colorScheme.outline)
                StatItem("Casualties (Deaths)", stats.totalDeaths.toString(), Icons.Default.Person, MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text("DANGER ZONE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Black)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { showConfirmScore = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("RESET SCORE", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { showConfirmAll = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("CLEAR ALL", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun SpeedrunRecordsDialog(
    stats: com.example.stickemup.data.PlayerStats, 
    onDismiss: () -> Unit,
    onOpenGlobal: () -> Unit
) {
    var viewExpertMode by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("BACK") }
        },
        dismissButton = {
            Button(
                onClick = onOpenGlobal,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("RIVALS")
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Timer, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("SPEEDRUNS", fontWeight = FontWeight.Black)
                }
                
                // Difficulty Toggle
                FilterChip(
                    selected = viewExpertMode,
                    onClick = { viewExpertMode = !viewExpertMode },
                    label = { Text(if (viewExpertMode) "EXPERT" else "NORMAL", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                for (i in 0 until 6) {
                    val best = if (viewExpertMode) (stats.bestTimesExpert[i] ?: Long.MAX_VALUE) 
                              else (stats.bestTimes[i] ?: Long.MAX_VALUE)
                    val last = stats.lastTimes[i] ?: 0L
                    
                    val isSecret = i == 5
                    val officialName = com.example.stickemup.game.engine.LevelManager.getLevel(i).name.uppercase()
                    val stageName = if (isSecret) "SECRET: $officialName" else "STAGE ${i + 1}: $officialName"
                    
                    Column {
                        if (isSecret) {
                            Text(
                                text = stageName,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    brush = Brush.linearGradient(listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta))
                                ),
                                fontWeight = FontWeight.Black
                            )
                        } else {
                            Text(
                                text = stageName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            TimeBox(label = "BEST", timeMs = best, color = if (viewExpertMode) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            TimeBox(label = "LAST", timeMs = last, color = MaterialTheme.colorScheme.outline, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun GlobalLeaderboardDialog(onDismiss: () -> Unit) {
    var selectedLevel by remember { mutableStateOf(0) }
    var viewExpertMode by remember { mutableStateOf(false) }
    val repo = remember { com.example.stickemup.data.LeaderboardRepository() }
    val entries by repo.getGlobalLeaderboard(selectedLevel).collectAsState(initial = emptyList())
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = !isLandscape),
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("CLOSE") }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("RIVALS", fontWeight = FontWeight.Black)
                }

                FilterChip(
                    selected = viewExpertMode,
                    onClick = { viewExpertMode = !viewExpertMode },
                    label = { Text(if (viewExpertMode) "EXPERT" else "NORMAL", style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                    )
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth(if (isLandscape) 0.9f else 1f)
                    .then(if (isLandscape) Modifier.heightIn(max = 280.dp) else Modifier)
            ) {
                val scope = rememberCoroutineScope()
                // Sync Notice
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Sync, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Computer rival times to beat. Not real players.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontSize = 10.sp
                        )
                    }
                }

                // Tab Selector
                ScrollableTabRow(
                    selectedTabIndex = selectedLevel,
                    edgePadding = 0.dp,
                    containerColor = Color.Transparent,
                    divider = {},
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedLevel]),
                            color = if (selectedLevel == 5) Color.Cyan else MaterialTheme.colorScheme.primary
                        )
                    }
                ) {
                    for (i in 0 until 6) {
                        val isSecret = i == 5
                        Tab(
                            selected = selectedLevel == i,
                            onClick = { selectedLevel = i },
                            text = { 
                                Text(
                                    text = if (isSecret) "RAINBOW" else "LVL ${i + 1}", 
                                    fontSize = 10.sp, 
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSecret && selectedLevel == i) Color.Magenta else Color.Unspecified
                                ) 
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                
                // Active Level Name Label
                val currentLevelName = com.example.stickemup.game.engine.LevelManager.getLevel(selectedLevel).name.uppercase()
                Text(
                    text = if (selectedLevel == 5) "SECRET: $currentLevelName" else "STAGE ${selectedLevel + 1}: $currentLevelName",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Black,
                    color = if (selectedLevel == 5) Color.Cyan else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Leaderboard List
                if (entries.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                } else {
                    androidx.compose.foundation.lazy.LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = if (isLandscape) 180.dp else 400.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(entries.size) { index ->
                            val entry = entries[index]
                            LeaderboardRow(
                                entry = entry, 
                                isRainbow = selectedLevel == 5,
                                onLike = { 
                                    scope.launch {
                                        repo.toggleLike(entry.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun LeaderboardRow(
    entry: com.example.stickemup.data.LeaderboardEntry, 
    isRainbow: Boolean = false,
    onLike: () -> Unit = {}
) {
    val rankColor = when (entry.rank) {
        1 -> if (isRainbow) Color.Magenta else Color(0xFFFFD700) // Gold / Rainbow
        2 -> if (isRainbow) Color.Cyan else Color(0xFFC0C0C0) // Silver / Cyan
        3 -> if (isRainbow) Color.Green else Color(0xFFCD7F32) // Bronze / Green
        else -> MaterialTheme.colorScheme.outline
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(rankColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.rank.toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Black,
                    color = rankColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.playerName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isRainbow && entry.rank == 1) Color.Magenta else Color.Unspecified
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.ThumbUp, 
                        contentDescription = "Likes", 
                        tint = if (entry.likes > 50) Color.Yellow else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(12.dp).clickable { onLike() }
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = entry.likes.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
            Text(
                text = formatTime(entry.timeMs),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Black,
                color = if (isRainbow) rankColor else MaterialTheme.colorScheme.primary
            )
        }
    }
}


@Composable
fun TimeBox(label: String, timeMs: Long, color: Color, modifier: Modifier = Modifier) {
    val formattedTime = if (timeMs == Long.MAX_VALUE || timeMs == 0L && label == "BEST") "--:--.--" 
                       else formatTime(timeMs)
    
    Surface(
        color = color.copy(alpha = 0.1f),
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            Text(formattedTime, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Black, color = color)
        }
    }
}

fun formatTime(timeMs: Long): String {
    val totalSeconds = timeMs / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    val centiseconds = (timeMs % 1000) / 10
    return "%02d:%02d.%02d".format(minutes, seconds, centiseconds)
}

@Composable
fun StatItem(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = color)
        }
    }
}

@Composable
fun MenuButton(
    text: String,
    icon: ImageVector,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    if (primary) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .width(280.dp)
                .height(64.dp)
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
    } else {
        ElevatedButton(
            onClick = onClick,
            modifier = Modifier
                .width(280.dp)
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(icon, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text, fontWeight = FontWeight.Bold)
        }
    }
}
