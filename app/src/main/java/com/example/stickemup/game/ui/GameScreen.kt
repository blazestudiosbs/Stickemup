package com.example.stickemup.game.ui

import android.util.Log
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stickemup.data.SkinPreferences
import com.example.stickemup.game.engine.GameViewModel
import com.example.stickemup.game.engine.LevelManager
import com.example.stickemup.game.model.*

@Composable
fun GameScreen(onBackToMenu: () -> Unit, viewModel: GameViewModel = viewModel()) {
    Log.d("STICKEMUP_DEBUG", "GameScreen: Composing")
    val gameState by viewModel.gameState.collectAsState()
    val unlockedWeapons by viewModel.unlockedWeapons.collectAsState()
    val purchasedSkins by viewModel.purchasedSkins.collectAsState()
    val context = LocalContext.current
    val skinPrefs = remember { SkinPreferences(context) }
    val selectedSkinHex by skinPrefs.selectedSkinColor.collectAsState(initial = "FF000000")
    
    val playerColor = remember(selectedSkinHex) { 
        Log.d("STICKEMUP_DEBUG", "GameScreen: playerColor remember() for: $selectedSkinHex")
        try {
            val hex = selectedSkinHex.replace("#", "").removePrefix("0x")
            val colorLong = if (hex.length == 6) {
                ("FF$hex").toLong(16)
            } else {
                hex.toLong(16)
            }
            Color(colorLong)
        } catch (e: Exception) {
            Log.e("STICKEMUP_DEBUG", "GameScreen: FAILED to parse color: $selectedSkinHex", e)
            Color.Black // Fallback
        }
    }
    val textMeasurer = rememberTextMeasurer()

    var showLevelMenu by rememberSaveable { mutableStateOf(false) }

    val screenAlpha = remember { Animatable(0f) }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    
    // Manage Game BGM and Lifecycle
    DisposableEffect(lifecycleOwner) {
        viewModel.audioManager.startBGM()
        
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.setPaused(true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        
        onDispose {
            viewModel.audioManager.stopBGM()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        Log.d("STICKEMUP_DEBUG", "GameScreen: LaunchedEffect(Unit)")
        viewModel.moveLeft(false)
        viewModel.moveRight(false)
        screenAlpha.animateTo(1f, animationSpec = tween(1000, easing = LinearEasing))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(screenAlpha.value)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF87CEEB), Color(0xFFE0F7FA))
                )
            )
            .onSizeChanged { 
                if (it.width > 0 && it.height > 0) {
                    Log.d("STICKEMUP_DEBUG", "GameScreen: onSizeChanged: ${it.width}x${it.height}")
                    viewModel.setScreenSize(it.width.toFloat(), it.height.toFloat()) 
                }
            }
    ) {
        GameCanvas(gameState, playerColor, textMeasurer)

        HUD(
            gameState = gameState, 
            onPause = { viewModel.setPaused(true) }, 
            onOpenLevelMenu = { if (gameState.isTestMode) showLevelMenu = true }
        )

        if (gameState.isPaused && !gameState.isGameOver && !gameState.isVictory) {
            PauseMenu(
                gameState = gameState,
                unlockedWeapons = unlockedWeapons,
                purchasedSkins = purchasedSkins,
                onResume = { viewModel.setPaused(false) },
                onSelectWeapon = { viewModel.selectWeapon(it) },
                onSelectSkin = { viewModel.selectSkin(it) },
                onBackToMenu = onBackToMenu,
                onToggleBgm = { viewModel.toggleBgm(it) },
                onToggleSfx = { viewModel.toggleSfx(it) },
                onToggleGodMode = { viewModel.toggleGodMode(it) },
                onToggleDifficulty = { viewModel.setDifficulty(it) },
                onToggleEnemies = { viewModel.toggleEnemies(it) },
                onToggleHitboxes = { viewModel.toggleHitboxes(it) },
                onUnlockAll = { viewModel.unlockAllWeapons() },
                onHealPlayer = { viewModel.healPlayer() },
                onClearEnemies = { viewModel.clearEnemies() }
            )
        }

        if (gameState.isGameOver) {
            GameOverOverlay(onRestart = { viewModel.resetGame(toInitialLevel = false) }, onBackToMenu = onBackToMenu)
        } else if (gameState.isVictory) {
            val isFinalLevel = gameState.currentLevelIndex == LevelManager.levels.size - 1
            
            // Trigger victory effects
            LaunchedEffect(isFinalLevel) {
                if (isFinalLevel) {
                    viewModel.startVictoryBGM()
                } else {
                    viewModel.playVictorySfx()
                }
            }

            VictoryOverlay(
                onPlayAgain = { viewModel.resetGame(toInitialLevel = false) },
                onNextLevel = if (!isFinalLevel) {
                    { viewModel.nextLevel() }
                } else null,
                isFinalLevel = isFinalLevel,
                onBackToMenu = onBackToMenu
            )
        } else if (!gameState.isPaused) {
            GameControls(
                onMoveLeft = { viewModel.moveLeft(it) },
                onMoveRight = { viewModel.moveRight(it) },
                onJump = { viewModel.jump() },
                onShoot = { viewModel.shoot() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .safeDrawingPadding()
                    .padding(bottom = 16.dp, start = 32.dp, end = 32.dp)
            )
        }

        if (showLevelMenu) {
            LevelSelectionMenu(
                levels = LevelManager.levels,
                currentLevelIndex = gameState.currentLevelIndex,
                onLevelSelected = {
                    viewModel.jumpToLevel(it)
                    showLevelMenu = false
                },
                onDismiss = { showLevelMenu = false }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LevelSelectionMenu(
    levels: List<Level>,
    currentLevelIndex: Int,
    onLevelSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.padding(16.dp)
    ) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp,
            modifier = Modifier.width(IntrinsicSize.Max)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "DEV: LEVEL SELECT",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(bottom = 20.dp)
                )
                
                Column(
                    modifier = Modifier
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    levels.forEachIndexed { index, level ->
                        val isSelected = index == currentLevelIndex
                        Surface(
                            onClick = { onLevelSelected(index) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            ListItem(
                                headlineContent = { 
                                    Text(
                                        "STAGE ${index + 1}: ${level.name.uppercase()}", 
                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface
                                    ) 
                                },
                                trailingContent = {
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.ArrowForward, 
                                            contentDescription = null, 
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                        }
                    }
                }
                
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End).padding(top = 16.dp)
                ) {
                    Text("CLOSE", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HUD(
    gameState: GameState, 
    onPause: () -> Unit,
    onOpenLevelMenu: () -> Unit
) {
    val isExpert = gameState.difficulty == com.example.stickemup.data.Difficulty.EXPERT
    
    // Max health can be base 100 + skin bonus (e.g. 50 for Green skin)
    val maxHealth = 100f + (gameState.currentSkin.healthBonus.toFloat())
    val healthRatio = (gameState.player.health.toFloat() / maxHealth).coerceIn(0f, 1f)
    
    val animatedHealthWidth by animateFloatAsState(
        targetValue = healthRatio,
        animationSpec = tween(500),
        label = "HealthBarWidth"
    )

    val healthColor by animateColorAsState(
        targetValue = when {
            healthRatio > 0.6f -> Color(0xFF4CAF50) // Green
            healthRatio > 0.3f -> Color(0xFFFFC107) // Amber/Yellow
            else -> Color(0xFFF44336) // Red
        },
        animationSpec = tween(500),
        label = "HealthBarColor"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .displayCutoutPadding()
            .padding(16.dp)
    ) {
        // Left Side: Mode & Stats
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "STAGE ${gameState.currentLevelIndex + 1}",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
                
                if (isExpert) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EXPERT",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier
                            .background(Color.Red.copy(alpha = 0.8f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Health Bar Container - Always Visible
            Surface(
                color = Color.Black.copy(alpha = 0.5f),
                shape = RoundedCornerShape(5.5.dp),
                modifier = Modifier.padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Favorite, 
                        contentDescription = null, 
                        tint = healthColor, 
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // The actual health bar
                    Box(
                        modifier = Modifier
                            .width(135.dp)
                            .height(11.dp)
                            .clip(RoundedCornerShape(5.5.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(animatedHealthWidth)
                                .background(healthColor)
                        )
                    }
                }
            }

            if (gameState.isTestMode) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .background(Color.Magenta.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clickable { onOpenLevelMenu() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("DEV: LEVELS", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("X: ${gameState.player.position.x.toInt()}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Y: ${gameState.player.position.y.toInt()}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Right Side: Pause Button
        IconButton(
            onClick = onPause,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 48.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
        ) {
            Icon(Icons.Default.Pause, contentDescription = "Pause", tint = Color.White)
        }
    }
}

@Composable
fun PauseMenu(
    gameState: GameState,
    unlockedWeapons: List<Weapon>,
    purchasedSkins: List<Skin>,
    onResume: () -> Unit,
    onSelectWeapon: (Weapon) -> Unit,
    onSelectSkin: (Skin) -> Unit,
    onBackToMenu: () -> Unit,
    onToggleBgm: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleGodMode: (Boolean) -> Unit,
    onToggleDifficulty: (com.example.stickemup.data.Difficulty) -> Unit,
    onToggleEnemies: (Boolean) -> Unit,
    onToggleHitboxes: (Boolean) -> Unit,
    onUnlockAll: () -> Unit,
    onHealPlayer: () -> Unit,
    onClearEnemies: () -> Unit
) {
    var showDevMenu by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .clickable(enabled = false) {}, // Prevent interaction with game
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TACTICAL MENU",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Weapon Selection Row
            Text(
                "SELECT WEAPON",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                unlockedWeapons.forEach { weapon ->
                    val isSelected = gameState.currentWeapon == weapon
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectWeapon(weapon) },
                        label = { Text(weapon.weaponName) },
                        leadingIcon = if (isSelected) {
                            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Skin Selection Row
            Text(
                "SELECT SUIT",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                purchasedSkins.forEach { skin ->
                    val isSelected = gameState.currentSkin == skin
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(skin.colorHex.toLong(16)))
                            .border(
                                width = if (isSelected) 4.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            )
                            .clickable { onSelectSkin(skin) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                Icons.Default.Check,
                                contentDescription = null,
                                tint = if (skin == Skin.DEFAULT) Color.White else Color.Black
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Actions
            Button(
                onClick = onResume,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESUME", fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (gameState.isTestMode) {
                Button(
                    onClick = { showDevMenu = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("DEV SETTINGS", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedButton(
                onClick = onBackToMenu,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("EXIT MISSION")
            }
        }
    }
    if (showDevMenu) {
        DevSettingsDialog(
            gameState = gameState,
            onDismiss = { showDevMenu = false },
            onToggleBgm = onToggleBgm,
            onToggleSfx = onToggleSfx,
            onToggleGodMode = onToggleGodMode,
            onToggleDifficulty = onToggleDifficulty,
            onToggleEnemies = onToggleEnemies,
            onToggleHitboxes = onToggleHitboxes,
            onUnlockAll = onUnlockAll,
            onHealPlayer = onHealPlayer,
            onClearEnemies = onClearEnemies
        )
    }
}

@Composable
fun DevSettingsDialog(
    gameState: GameState,
    onDismiss: () -> Unit,
    onToggleBgm: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onToggleGodMode: (Boolean) -> Unit,
    onToggleDifficulty: (com.example.stickemup.data.Difficulty) -> Unit,
    onToggleEnemies: (Boolean) -> Unit,
    onToggleHitboxes: (Boolean) -> Unit,
    onUnlockAll: () -> Unit,
    onHealPlayer: () -> Unit,
    onClearEnemies: () -> Unit
) {
    val scrollState = rememberScrollState()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("DEVELOPER SETTINGS", fontWeight = FontWeight.Black) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Settings Group
                Text("ENGINE SETTINGS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                
                // Using a simplified layout for toggles that works better in both orientations
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DevToggle("Background Music", gameState.isBgmEnabled, onToggleBgm)
                    DevToggle("Sound Effects", gameState.isSfxEnabled, onToggleSfx)
                    DevToggle("God Mode", gameState.isGodMode, onToggleGodMode)
                    DevToggle(
                        label = "Expert Mode", 
                        checked = gameState.difficulty == com.example.stickemup.data.Difficulty.EXPERT, 
                        onCheckedChange = { isExpert ->
                            onToggleDifficulty(if (isExpert) com.example.stickemup.data.Difficulty.EXPERT else com.example.stickemup.data.Difficulty.NORMAL)
                        }
                    )
                    DevToggle("Enemies Enabled", gameState.isEnemiesEnabled, onToggleEnemies)
                    DevToggle("Show Hitboxes", gameState.showHitboxes, onToggleHitboxes)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text("GAME ACTIONS", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                
                Button(
                    onClick = onUnlockAll,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Text("UNLOCK ALL WEAPONS")
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onHealPlayer,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Text("HEAL")
                    }
                    Button(
                        onClick = onClearEnemies,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("CLEAR")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("CLOSE") }
        }
    )
}

@Composable
fun DevToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun GameOverOverlay(onRestart: () -> Unit, onBackToMenu: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("MISSION FAILED", color = Color.Red, fontSize = 48.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(24.dp))
            Row {
                Button(onClick = onRestart) {
                    Text("RETRY")
                }
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedButton(onClick = onBackToMenu, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)) {
                    Text("MAIN MENU")
                }
            }
        }
    }
}

@Composable
fun FireworksEffect() {
    val particles = remember { mutableStateListOf<FireworkParticle>() }
    
    LaunchedEffect(Unit) {
        while (true) {
            // Create a new firework at a random position
            val centerX = Random.nextFloat() * 1000f // Will be scaled in draw
            val centerY = Random.nextFloat() * 800f
            val color = Color(
                red = Random.nextFloat(),
                green = Random.nextFloat(),
                blue = Random.nextFloat(),
                alpha = 1f
            )
            
            val newParticles = List(30) {
                val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
                val speed = 2f + Random.nextFloat() * 5f
                FireworkParticle(
                    position = Offset(centerX, centerY),
                    velocity = Offset(cos(angle) * speed, sin(angle) * speed),
                    color = color,
                    life = 1f
                )
            }
            particles.addAll(newParticles)
            delay(500)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val iterator = particles.listIterator()
            while (iterator.hasNext()) {
                val p = iterator.next()
                if (p.life <= 0f) {
                    iterator.remove()
                } else {
                    iterator.set(
                        p.copy(
                            position = p.position + p.velocity,
                            velocity = p.velocity + Offset(0f, 0.1f), // Gravity
                            life = p.life - 0.02f
                        )
                    )
                }
            }
            delay(16)
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            drawCircle(
                color = p.color.copy(alpha = p.life),
                radius = 4f,
                center = Offset(
                    p.position.x / 1000f * size.width,
                    p.position.y / 800f * size.height
                )
            )
        }
    }
}

data class FireworkParticle(
    val position: Offset,
    val velocity: Offset,
    val color: Color,
    val life: Float
)

@Composable
fun VictoryOverlay(
    onPlayAgain: () -> Unit, 
    onNextLevel: (() -> Unit)?, 
    isFinalLevel: Boolean = false, 
    onBackToMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center
    ) {
        if (isFinalLevel) {
            FireworksEffect()
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isFinalLevel) "GAME COMPLETE" else "MISSION ACCOMPLISHED",
                color = Color.White,
                fontSize = 42.sp,
                fontWeight = FontWeight.ExtraBold
            )
            
            if (isFinalLevel) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "From everyone at BlazestudiosBS",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Thanks for playing my game",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
            Row {
                if (onNextLevel != null) {
                    Button(
                        onClick = onNextLevel,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) {
                        Text("NEXT LEVEL", fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                }
                Button(
                    onClick = onPlayAgain,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = MaterialTheme.colorScheme.onSurface)
                ) {
                    Text(if (isFinalLevel) "PLAY AGAIN" else "REPLAY", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Button(
                    onClick = onBackToMenu,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer)
                ) {
                    Text("MAIN MENU", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GameCanvas(gameState: GameState, playerColor: Color, textMeasurer: androidx.compose.ui.text.TextMeasurer) {
    val time = System.currentTimeMillis()
    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        // 1. Parallax Background Layers
        // Layer 1: Distant Mountains (slowest)
        val mountainPath = Path().apply {
            moveTo(0f, height * 0.7f)
            lineTo(width * 0.2f, height * 0.5f)
            lineTo(width * 0.4f, height * 0.65f)
            lineTo(width * 0.6f, height * 0.45f)
            lineTo(width * 0.8f, height * 0.6f)
            lineTo(width, height * 0.55f)
            lineTo(width, height)
            lineTo(0f, height)
            close()
        }
        
        // Draw distant mountains with parallax
        withTransform({
            translate(left = -gameState.cameraOffset * 0.2f)
        }) {
            // Repeat background for continuity
            for (i in 0..5) {
                withTransform({ translate(left = i * width) }) {
                    drawPath(
                        path = mountainPath,
                        color = Color(0xFF90A4AE)
                    )
                }
            }
        }

        // Layer 2: Clouds (medium speed)
        withTransform({
            translate(left = -gameState.cameraOffset * 0.5f)
        }) {
            for (i in 0..10) {
                val cloudX = i * 600f
                drawCircle(Color.White.copy(alpha = 0.5f), 50f, Offset(cloudX, 150f))
                drawCircle(Color.White.copy(alpha = 0.5f), 70f, Offset(cloudX + 40f, 170f))
                drawCircle(Color.White.copy(alpha = 0.5f), 50f, Offset(cloudX + 80f, 150f))
            }
        }

        // 2. Main Game Layer (translated by camera)
        withTransform({
            translate(left = -gameState.cameraOffset)
        }) {
            // Draw Platforms
            val isSecretLevel = gameState.currentLevelIndex == 5
            val rainbowTime = time / 1000f
            
            for (platform in gameState.platforms) {
                if (isSecretLevel) {
                    // Rainbow platforms!
                    val rainbowBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                        ),
                        start = Offset(platform.x + sin(rainbowTime) * 100f, platform.y),
                        end = Offset(platform.x + platform.width + sin(rainbowTime) * 100f, platform.y + platform.height),
                        tileMode = TileMode.Mirror
                    )
                    drawRoundRect(
                        brush = rainbowBrush,
                        topLeft = Offset(platform.x, platform.y),
                        size = Size(platform.width, platform.height),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // White glow top
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.5f),
                        topLeft = Offset(platform.x, platform.y),
                        size = Size(platform.width, 8f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                } else {
                    // Main body with gradient
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF795548), Color(0xFF5D4037))
                        ),
                        topLeft = Offset(platform.x, platform.y),
                        size = Size(platform.width, platform.height),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Grass top with rounded corners
                    drawRoundRect(
                        color = Color(0xFF4CAF50),
                        topLeft = Offset(platform.x, platform.y),
                        size = Size(platform.width, 12f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }

            // Draw Enemies
            for (enemy in gameState.enemies) {
                drawEnemy(enemy, time)
            }

            // Draw Health Packs
            for (hp in gameState.healthPacks) {
                drawHealthPack(hp)
            }

            // Draw Player
            drawPlayer(gameState.player, playerColor, time)

            // Draw Particles
            for (particle in gameState.particles) {
                drawCircle(
                    color = particle.color.copy(alpha = particle.life),
                    radius = particle.size * particle.life,
                    center = particle.position
                )
            }

            // Draw All Projectiles
            (gameState.projectiles + gameState.enemyProjectiles).forEach { projectile ->
                if (projectile.isBeam) {
                    val beamWidth = 80f
                    val beamHeight = projectile.radius * 2
                    drawRoundRect(
                        color = Color(projectile.color),
                        topLeft = Offset(projectile.position.x - beamWidth / 2, projectile.position.y - beamHeight / 2),
                        size = Size(beamWidth, beamHeight),
                        cornerRadius = CornerRadius(beamHeight / 2, beamHeight / 2)
                    )
                } else {
                    drawCircle(
                        color = if (projectile.ownerIsPlayer) Color(projectile.color) else Color.Red,
                        radius = projectile.radius,
                        center = projectile.position
                    )
                }
            }

            // Draw Weapon Pickups
            for (pickup in gameState.pickups) {
                val bounce = sin(time / 200f) * 10f
                val rotation = (time / 5f) % 360f
                
                withTransform({
                    translate(pickup.position.x + pickup.width / 2, pickup.position.y + pickup.height / 2 + bounce)
                    rotate(rotation)
                }) {
                    drawRect(
                        color = Color.Cyan,
                        topLeft = Offset(-pickup.width / 2, -pickup.height / 2),
                        size = Size(pickup.width, pickup.height),
                        style = Stroke(width = 4f)
                    )
                    
                    val label = pickup.weapon.weaponName.first().uppercase()
                    val textLayoutResult = textMeasurer.measure(
                        text = label,
                        style = TextStyle(color = Color.Cyan, fontWeight = FontWeight.Bold, fontSize = 24.sp),
                        constraints = Constraints(maxWidth = size.width.toInt().coerceAtLeast(0))
                    )
                    drawText(
                        textLayoutResult = textLayoutResult,
                        topLeft = Offset(-8f, -16f)
                    )
                }
            }

            // Draw Victory Marker (Extraction Point / Flag)
            val victoryX = gameState.levelWidth - 200f
            val victoryY = 800f // Most levels have a floor around here
            
            // Find the platform at the end to place the flag correctly
            val endPlatform = gameState.platforms.lastOrNull { it.x <= victoryX && it.x + it.width >= victoryX }
            val flagBaseY = endPlatform?.y ?: victoryY
            
            // Draw Flag Pole
            drawLine(
                color = Color.DarkGray,
                start = Offset(victoryX, flagBaseY),
                end = Offset(victoryX, flagBaseY - 150f),
                strokeWidth = 8f
            )
            
            // Draw Flag (Animated waving)
            val wave = sin(time / 300f) * 10f
            val flagPath = Path().apply {
                moveTo(victoryX, flagBaseY - 150f)
                lineTo(victoryX + 60f, flagBaseY - 125f + wave)
                lineTo(victoryX, flagBaseY - 100f)
                close()
            }
            drawPath(path = flagPath, color = Color.Red)
            
            // Draw "FINISH" text
            val finishTextLayout = textMeasurer.measure(
                text = "FINISH",
                style = TextStyle(color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp),
                constraints = Constraints(maxWidth = size.width.toInt().coerceAtLeast(0))
            )
            drawText(
                textLayoutResult = finishTextLayout,
                topLeft = Offset(victoryX - 30f, flagBaseY - 190f)
            )

            // 3. DEBUG: Draw Hitboxes
            if (gameState.showHitboxes) {
                // Player Hitbox
                drawRect(
                    color = Color.Green,
                    topLeft = gameState.player.position,
                    size = Size(gameState.player.width, gameState.player.height),
                    style = Stroke(width = 2f)
                )

                // Enemy Hitboxes
                for (enemy in gameState.enemies) {
                    drawRect(
                        color = Color.Red,
                        topLeft = enemy.position,
                        size = Size(enemy.width, enemy.height),
                        style = Stroke(width = 2f)
                    )
                }

                // Platform Hitboxes
                for (platform in gameState.platforms) {
                    drawRect(
                        color = Color.Blue,
                        topLeft = Offset(platform.x, platform.y),
                        size = Size(platform.width, platform.height),
                        style = Stroke(width = 2f)
                    )
                }

                // Projectile Hitboxes
                (gameState.projectiles + gameState.enemyProjectiles).forEach { projectile ->
                    val rect = projectile.getRect()
                    drawRect(
                        color = if (projectile.ownerIsPlayer) Color.Cyan else Color.Magenta,
                        topLeft = Offset(rect.left, rect.top),
                        size = Size(rect.width, rect.height),
                        style = Stroke(width = 1f)
                    )
                }
                
                // Pickup & Health Pack Hitboxes
                for (pickup in gameState.pickups) {
                    drawRect(
                        color = Color.Yellow,
                        topLeft = pickup.position,
                        size = Size(pickup.width, pickup.height),
                        style = Stroke(width = 2f)
                    )
                }
                for (hp in gameState.healthPacks) {
                    drawRect(
                        color = Color.White,
                        topLeft = hp.position,
                        size = Size(hp.width, hp.height),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPlayer(player: Player, color: Color, time: Long) {
    val pos = player.position
    val w = player.width
    val h = player.height
    val drawColor = if (player.invincibilityFrames % 4 > 1) Color.Transparent else color
    
    val headRadius = w / 2
    val headCenter = Offset(pos.x + w / 2, pos.y + headRadius)
    
    // Animation calculations
    val isMoving = player.velocity.x != 0f
    val walkSpeed = 0.01f
    val walkAngle = if (isMoving) sin(time * walkSpeed) * 30f else 0f
    val armAngle = if (isMoving) cos(time * walkSpeed) * 20f else 0f
    
    // Head
    drawCircle(color = drawColor, radius = headRadius, center = headCenter, style = Stroke(width = 4f))
    
    // Torso
    val neckPos = Offset(headCenter.x, headCenter.y + headRadius)
    val hipPos = Offset(headCenter.x, pos.y + h * 0.7f)
    drawLine(color = drawColor, start = neckPos, end = hipPos, strokeWidth = 4f)
    
    // Arms
    val armY = neckPos.y + 10f
    val armLength = w
    val rightArmEnd = Offset(
        neckPos.x + (if(player.facingRight) armLength else -armLength) * cos(Math.toRadians(armAngle.toDouble())).toFloat(),
        armY + armLength * sin(Math.toRadians(armAngle.toDouble())).toFloat()
    )
    val leftArmEnd = Offset(
        neckPos.x - (if(player.facingRight) armLength * 0.5f else -armLength * 0.5f),
        armY + 15f
    )
    
    // Draw "Firing" arm (pointing forward) or just swinging
    drawLine(color = drawColor, start = Offset(headCenter.x, armY), end = rightArmEnd, strokeWidth = 4f)
    drawLine(color = drawColor, start = Offset(headCenter.x, armY), end = leftArmEnd, strokeWidth = 4f)

    // Legs
    val legLength = h * 0.3f
    val leftLegEnd = Offset(
        hipPos.x + legLength * sin(Math.toRadians(walkAngle.toDouble())).toFloat(),
        hipPos.y + legLength * cos(Math.toRadians(walkAngle.toDouble())).toFloat()
    )
    val rightLegEnd = Offset(
        hipPos.x - legLength * sin(Math.toRadians(walkAngle.toDouble())).toFloat(),
        hipPos.y + legLength * cos(Math.toRadians(walkAngle.toDouble())).toFloat()
    )
    
    drawLine(color = drawColor, start = hipPos, end = leftLegEnd, strokeWidth = 4f)
    drawLine(color = drawColor, start = hipPos, end = rightLegEnd, strokeWidth = 4f)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEnemy(enemy: Enemy, time: Long) {
    val pos = enemy.position
    val w = enemy.width
    val h = enemy.height
    val color = Color.Red
    
    val headRadius = w / 2
    val headCenter = Offset(pos.x + w / 2, pos.y + headRadius)
    
    // Animation calculations
    val isMoving = enemy.velocity.x != 0f
    val walkSpeed = 0.008f
    val walkAngle = if (isMoving) sin(time * walkSpeed) * 25f else 0f
    
    // Head
    drawCircle(color = color, radius = headRadius, center = headCenter, style = Stroke(width = 4f))
    
    // Torso
    val neckPos = Offset(headCenter.x, headCenter.y + headRadius)
    val hipPos = Offset(headCenter.x, pos.y + h * 0.7f)
    drawLine(color = color, start = neckPos, end = hipPos, strokeWidth = 4f)
    
    // Arms
    val armY = neckPos.y + 10f
    val armLength = w
    drawLine(color = color, start = Offset(headCenter.x, armY), end = Offset(headCenter.x + (if(enemy.facingRight) armLength else -armLength), armY + 10f), strokeWidth = 4f)

    // Legs
    val legLength = h * 0.3f
    val leftLegEnd = Offset(
        hipPos.x + legLength * sin(Math.toRadians(walkAngle.toDouble())).toFloat(),
        hipPos.y + legLength * cos(Math.toRadians(walkAngle.toDouble())).toFloat()
    )
    val rightLegEnd = Offset(
        hipPos.x - legLength * sin(Math.toRadians(walkAngle.toDouble())).toFloat(),
        hipPos.y + legLength * cos(Math.toRadians(walkAngle.toDouble())).toFloat()
    )
    
    drawLine(color = color, start = hipPos, end = leftLegEnd, strokeWidth = 4f)
    drawLine(color = color, start = hipPos, end = rightLegEnd, strokeWidth = 4f)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHealthPack(hp: HealthPack) {
    val pos = hp.position
    val w = hp.width
    val h = hp.height
    
    // Draw white background
    drawRect(
        color = Color.White,
        topLeft = pos,
        size = Size(w, h),
        style = Stroke(width = 2f)
    )
    drawRect(
        color = Color.White.copy(alpha = 0.3f),
        topLeft = pos,
        size = Size(w, h)
    )
    
    // Draw red cross
    val crossWidth = w * 0.6f
    val crossThickness = h * 0.2f
    
    // Horizontal bar
    drawRect(
        color = Color.Red,
        topLeft = Offset(pos.x + (w - crossWidth) / 2, pos.y + (h - crossThickness) / 2),
        size = Size(crossWidth, crossThickness)
    )
    // Vertical bar
    drawRect(
        color = Color.Red,
        topLeft = Offset(pos.x + (w - crossThickness) / 2, pos.y + (h - crossWidth) / 2),
        size = Size(crossThickness, crossWidth)
    )
}

@Composable
fun GameControls(
    onMoveLeft: (Boolean) -> Unit,
    onMoveRight: (Boolean) -> Unit,
    onJump: () -> Unit,
    onShoot: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Row {
            ControlButton(icon = Icons.Default.ArrowBack, onPress = { onMoveLeft(true) }, onRelease = { onMoveLeft(false) })
            Spacer(modifier = Modifier.width(16.dp))
            ControlButton(icon = Icons.Default.ArrowForward, onPress = { onMoveRight(true) }, onRelease = { onMoveRight(false) })
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onShoot,
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(40.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("FIRE", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(16.dp))
            FloatingActionButton(
                onClick = onJump,
                containerColor = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(72.dp)
            ) {
                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Jump", modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
fun ControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onPress: () -> Unit,
    onRelease: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onPress()
                        tryAwaitRelease()
                        onRelease()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.padding(16.dp))
        }
    }
}
