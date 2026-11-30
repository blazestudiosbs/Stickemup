package com.example.stickemup.game.engine

import android.app.Application
import android.util.Log
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stickemup.data.SkinPreferences
import com.example.stickemup.data.WeaponPreferences
import com.example.stickemup.game.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.abs

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    private val _unlockedWeapons = MutableStateFlow<List<Weapon>>(listOf(Weapon.STANDARD))
    val unlockedWeapons: StateFlow<List<Weapon>> = _unlockedWeapons.asStateFlow()

    private val _highScores = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val highScores: StateFlow<Map<Int, Int>> = _highScores.asStateFlow()

    private val _purchasedSkins = MutableStateFlow<List<Skin>>(listOf(Skin.DEFAULT))
    val purchasedSkins: StateFlow<List<Skin>> = _purchasedSkins.asStateFlow()

    private val _stats = MutableStateFlow(com.example.stickemup.data.PlayerStats())
    val stats: StateFlow<com.example.stickemup.data.PlayerStats> = _stats.asStateFlow()

    private val weaponPrefs = WeaponPreferences(application)
    private val skinPrefs = SkinPreferences(application)
    private val gamePrefs = com.example.stickemup.data.GamePreferences(application)
    private val statsPrefs = com.example.stickemup.data.StatsPreferences(application)
    val audioManager = AudioManager(application)
    val billing = com.example.stickemup.billing.BillingRepository(application, viewModelScope)

    /** True when the player hit something that needs the full game (shows the unlock dialog). */
    private val _unlockRequested = MutableStateFlow(false)
    val unlockRequested: StateFlow<Boolean> = _unlockRequested.asStateFlow()

    companion object {
        /** Levels 1 and 2 (index 0 and 1) are free. Everything after needs the full-game unlock. */
        const val FREE_LEVEL_COUNT = 2
    }

    fun isLevelLocked(index: Int): Boolean =
        index >= FREE_LEVEL_COUNT && !billing.isUnlocked.value

    fun requestUnlock() { _unlockRequested.value = true }

    fun dismissUnlock() {
        _unlockRequested.value = false
        billing.clearStatus()
    }

    private var lastFrameTime = System.currentTimeMillis()
    private val baseGravity = 2500f
    private val baseJumpVelocity = -1300f
    private val baseMoveSpeed = 500f
    private val enemyMoveSpeed = 120f
    private val enemyShootCooldown = 2200L

    private var isMovingLeft = false
    private var isMovingRight = false
    private var levelStartTime = 0L

    // Jump Feel Variables
    private var jumpBuffered = false
    private var lastJumpPressTime = 0L
    private val jumpBufferThreshold = 200L // ms
    private var lastOnGroundTime = 0L
    private val coyoteTimeThreshold = 150L // ms

    init {
        Log.d("STICKEMUP_DEBUG", "GameViewModel: constructor init starting")
        loadLevel()
        startGameLoop()
        observeWeapon()
        observeSkin()
        observeUnlockedWeapons()
        observeDifficulty()
        observeHighScores()
        observePurchasedSkins()
        observeStats()
        observeEntitlement()
        Log.d("STICKEMUP_DEBUG", "GameViewModel: constructor init finished")
    }

    private fun observeEntitlement() {
        viewModelScope.launch {
            combine(billing.isUnlocked, billing.confirmedByPlay, gamePrefs.difficulty) { unlocked, confirmed, difficulty ->
                Triple(unlocked, confirmed, difficulty)
            }.collect { (unlocked, confirmed, difficulty) ->
                if (unlocked) {
                    _unlockRequested.value = false
                } else if (confirmed && difficulty == com.example.stickemup.data.Difficulty.EXPERT) {
                    // Expert is part of the full game; fall back if Play says it isn't owned (e.g. refunded)
                    gamePrefs.setDifficulty(com.example.stickemup.data.Difficulty.NORMAL)
                }
            }
        }
    }

    private fun observeStats() {
        viewModelScope.launch {
            statsPrefs.stats.collect { _stats.value = it }
        }
    }

    private fun observePurchasedSkins() {
        viewModelScope.launch {
            skinPrefs.purchasedSkins.collect { hexCodes ->
                val skins = Skin.values().filter { hexCodes.contains(it.colorHex) }
                _purchasedSkins.value = skins
            }
        }
    }

    private fun observeHighScores() {
        viewModelScope.launch {
            gamePrefs.highScores.collect { _highScores.value = it }
        }
    }

    private fun observeDifficulty() {
        viewModelScope.launch {
            gamePrefs.difficulty.collect { difficulty ->
                Log.d("STICKEMUP_DEBUG", "GameViewModel: Difficulty observed from DataStore: $difficulty")
                _gameState.update { it.copy(difficulty = difficulty) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioManager.release()
        billing.release()
    }

    fun setPaused(paused: Boolean) {
        _gameState.update { it.copy(isPaused = paused) }
        if (paused) {
            audioManager.pauseBGM()
        } else {
            if (_gameState.value.isBgmEnabled) audioManager.startBGM()
        }
    }

    fun toggleBgm(enabled: Boolean) {
        _gameState.update { it.copy(isBgmEnabled = enabled) }
        if (enabled) {
            if (!_gameState.value.isPaused) audioManager.startBGM()
        } else {
            audioManager.stopBGM()
        }
    }

    fun toggleSfx(enabled: Boolean) {
        _gameState.update { it.copy(isSfxEnabled = enabled) }
    }

    fun toggleGodMode(enabled: Boolean) {
        _gameState.update { it.copy(isGodMode = enabled) }
    }

    fun toggleEnemies(enabled: Boolean) {
        _gameState.update { it.copy(isEnemiesEnabled = enabled) }
    }

    fun toggleHitboxes(enabled: Boolean) {
        _gameState.update { it.copy(showHitboxes = enabled) }
    }

    fun unlockAllWeapons() {
        viewModelScope.launch {
            Weapon.entries.forEach { weapon ->
                if (weapon.isSecret) {
                    weaponPrefs.discoverSecretWeapon(weapon.id)
                } else {
                    weaponPrefs.unlockWeapon(weapon.id)
                }
            }
        }
    }

    fun healPlayer() {
        _gameState.update { state ->
            val maxHealth = 100 + state.currentSkin.healthBonus
            state.copy(player = state.player.copy(health = maxHealth))
        }
    }

    fun clearEnemies() {
        _gameState.update { it.copy(enemies = emptyList()) }
    }

    private fun playSound(name: String) {
        if (_gameState.value.isSfxEnabled) {
            audioManager.playSound(name)
        }
    }

    private fun observeUnlockedWeapons() {
        viewModelScope.launch {
            weaponPrefs.unlockedWeaponIds.collect { ids ->
                val weapons = Weapon.values().filter { ids.contains(it.id) }
                _unlockedWeapons.value = weapons
            }
        }
    }

    private fun observeSkin() {
        viewModelScope.launch {
            skinPrefs.selectedSkin.collect { skin ->
                _gameState.update { it.copy(currentSkin = skin) }
                // Immediately apply skin health bonus if level is already loaded or being loaded
                _gameState.update { s ->
                    s.copy(player = s.player.copy(health = 100 + skin.healthBonus))
                }
            }
        }
    }

    private fun observeWeapon() {
        viewModelScope.launch {
            weaponPrefs.selectedWeaponId.collect { id ->
                val weapon = Weapon.values().find { it.id == id } ?: Weapon.STANDARD
                _gameState.update { it.copy(currentWeapon = weapon) }
            }
        }
    }

    private fun loadLevel() {
        val currentLevelIndex = _gameState.value.currentLevelIndex
        levelStartTime = System.currentTimeMillis()
        val currentDifficulty = _gameState.value.difficulty
        Log.d("STICKEMUP_DEBUG", "GameViewModel: loadLevel() called for index: $currentLevelIndex, difficulty: $currentDifficulty")
        try {
            val level = LevelManager.getLevel(currentLevelIndex)
            val skin = _gameState.value.currentSkin
            val baseHealth = 100 + skin.healthBonus
            
            val isExpert = currentDifficulty == com.example.stickemup.data.Difficulty.EXPERT
            val enemyHealthMult = if (isExpert) 2.2f else 1.0f
            
            isMovingLeft = false
            isMovingRight = false
            
            Log.d("STICKEMUP_DEBUG", "GameViewModel: loadLevel() level retrieved: ${level.name}, width=${level.levelWidth}, isExpert=$isExpert")

            _gameState.update { it.copy(
                platforms = level.platforms, 
                enemies = level.enemies.map { 
                    it.copy(health = (it.health * enemyHealthMult).toInt()) 
                }, 
                pickups = level.pickups.map { it.copy() },
                healthPacks = if (currentDifficulty == com.example.stickemup.data.Difficulty.NORMAL) {
                    level.healthPacks.map { it.copy() }
                } else {
                    emptyList()
                },
                levelWidth = level.levelWidth,
                levelName = level.name,
                player = it.player.copy(
                    health = baseHealth,
                    position = level.startPosition,
                    velocity = Offset.Zero,
                    isJumping = false
                ),
                isVictory = false,
                isGameOver = false,
                projectiles = emptyList(),
                enemyProjectiles = emptyList(),
                particles = emptyList()
            ) }
            Log.d("STICKEMUP_DEBUG", "GameViewModel: loadLevel() finished updating gameState. First enemy health: ${_gameState.value.enemies.firstOrNull()?.health}")
        } catch (e: Exception) {
            Log.e("STICKEMUP_DEBUG", "GameViewModel: loadLevel() EXCEPTION occurred", e)
            // Fallback to avoid complete crash if level data is corrupted
            _gameState.update { it.copy(isGameOver = true) }
        }
    }

    fun startGameLoop() {
        viewModelScope.launch {
            lastFrameTime = System.currentTimeMillis() // Reset time before loop
            while (true) {
                val currentTime = System.currentTimeMillis()
                val deltaTime = (currentTime - lastFrameTime).coerceIn(0, 100) / 1000f
                lastFrameTime = currentTime

                if (!_gameState.value.isGameOver && !_gameState.value.isVictory && !_gameState.value.isPaused) {
                    update(deltaTime)
                }
                delay(16)
            }
        }
    }

    private fun update(deltaTime: Float) {
        val currentTime = System.currentTimeMillis()
        _gameState.update { state ->
            // PRE-LOOP: Apply God Mode immediately to the state being updated
            val godModeActive = state.isGodMode
            val skin = state.currentSkin
            val maxHealthBonus = 100 + skin.healthBonus
            
            val moveSpeed = baseMoveSpeed * skin.speedMultiplier
            val gravity = baseGravity
            
            // Difficulty Multipliers
            val isExpert = state.difficulty == com.example.stickemup.data.Difficulty.EXPERT
            val enemyShootCooldownMult = if (isExpert) 0.4f else 1.0f // Even faster in expert
            val playerDamageMult = if (isExpert) 2.0f else 1.0f // Double damage in expert

            // 1. Player Movement & Physics
            var vx = 0f
            if (isMovingLeft) vx -= moveSpeed
            if (isMovingRight) vx += moveSpeed

            val oldPlayer = state.player
            
            // START OF FRAME GOD MODE: Reset health to max every frame
            // VAL is safer than VAR to ensure it's calculated once based on state
            val currentBaseHealth = if (state.isGodMode) maxHealthBonus else oldPlayer.health

            // Victory Condition Check
            if (oldPlayer.position.x > state.levelWidth - 200f) {
                playSound("victory")
                
                // Save High Score (based on current health and stage)
                val stageScore = (state.currentLevelIndex + 1) * 1000 + (oldPlayer.health * 10)
                val timeTaken = System.currentTimeMillis() - levelStartTime
                
                viewModelScope.launch {
                    gamePrefs.saveHighScore(state.currentLevelIndex, stageScore)
                    statsPrefs.incrementLevelsCompleted()
                    statsPrefs.addCumulativeScore(stageScore.toLong())
                    statsPrefs.saveLevelCompletionTime(
                        state.currentLevelIndex, 
                        timeTaken, 
                        state.difficulty == com.example.stickemup.data.Difficulty.EXPERT
                    )
                }

                // Ensure God Mode health is full in the victory state too
                val victoryState = state.copy(isVictory = true)
                return@update if (victoryState.isGodMode) {
                    val maxH = 100 + victoryState.currentSkin.healthBonus
                    victoryState.copy(player = victoryState.player.copy(health = maxH))
                } else {
                    victoryState
                }
            }
            val newVy = oldPlayer.velocity.y + gravity * deltaTime
            var newX = oldPlayer.position.x + vx * deltaTime
            var newY = oldPlayer.position.y + newVy * deltaTime
            
            var currentVelocityY = newVy
            var jumping = true

            // Floor/Platform Collision
            for (platform in state.platforms) {
                val pRect = platform.getRect()
                // Vertical collision
                if (newVy >= 0 && 
                    oldPlayer.position.y + oldPlayer.height <= platform.y &&
                    newY + oldPlayer.height >= platform.y &&
                    newX + oldPlayer.width > platform.x &&
                    newX < platform.x + platform.width) {
                    newY = platform.y - oldPlayer.height
                    currentVelocityY = 0f
                    jumping = false
                }
            }

            if (!jumping) {
                lastOnGroundTime = currentTime
            }

            // Apply Jump Buffer: If we pressed jump recently and just hit the ground, jump again!
            if (!jumping && jumpBuffered && currentTime - lastJumpPressTime < jumpBufferThreshold) {
                val jumpVelocity = baseJumpVelocity * skin.jumpMultiplier
                currentVelocityY = jumpVelocity
                jumping = true
                jumpBuffered = false
                playSound("jump")
                viewModelScope.launch { statsPrefs.incrementJumps() }
            }

            // Keep in level bounds
            if (newX < 0) newX = 0f
            if (newX > state.levelWidth - oldPlayer.width) newX = state.levelWidth - oldPlayer.width
            
            // MODIFIED: Falling check with God Mode protection
            if (newY > 2000f) { // Fell off map
                if (state.isGodMode) {
                    // Teleport back to safe height instead of dying
                    newY = 600f
                    currentVelocityY = 0f
                } else {
                    playSound("defeat")
                    // DOUBLE CHECK GOD MODE here as a safety measure before early return
                    if (state.isGodMode) {
                        newY = 600f
                        currentVelocityY = 0f
                    } else {
                        return@update state.copy(isGameOver = true)
                    }
                }
            }

            val invincibility = if (oldPlayer.invincibilityFrames > 0) oldPlayer.invincibilityFrames - 1 else 0

            val updatedPlayer = oldPlayer.copy(
                position = Offset(newX, newY),
                velocity = Offset(vx, currentVelocityY),
                isJumping = jumping,
                facingRight = if (vx > 0) true else if (vx < 0) false else oldPlayer.facingRight,
                invincibilityFrames = invincibility,
                health = currentBaseHealth
            )

            // 2. Camera Logic
            val playerCenterX = newX + oldPlayer.width / 2
            val maxCameraOffset = (state.levelWidth - state.screenWidth).coerceAtLeast(0f)
            val targetCameraOffset = if (state.screenWidth > 0) {
                (playerCenterX - state.screenWidth / 2).coerceIn(0f, maxCameraOffset)
            } else {
                0f
            }
            val finalCameraOffset = targetCameraOffset

            // 3. Enemy AI
            
            // DEV: Conditional Enemies
            val activeEnemies = if (state.isEnemiesEnabled) state.enemies else emptyList()
            
            val updatedEnemies = activeEnemies.map { enemy ->
                var ex = enemy.position.x
                var ey = enemy.position.y
                var eFacingRight = enemy.facingRight
                var evy = enemy.velocity.y
                
                val detectionRange = if (isExpert) 1500f else 800f
                val chaseSpeed = if (isExpert) enemyMoveSpeed * 2.2f else enemyMoveSpeed
                val distToPlayer = updatedPlayer.position.x - enemy.position.x
                val absDist = abs(distToPlayer)
                
                // Expert Dodging Logic
                var isDodging = false
                // NOTE: We disable projectile dodging in EXPERT mode to make hitting enemies more consistent 
                // but keep the navigation jumping for platforming.
                if (isExpert && false) { // Set to false to disable dodge-jumping
                    val incomingProjectiles = state.projectiles.filter { p ->
                        val pToEnemy = enemy.position.x - p.position.x
                        val pYDist = abs(p.position.y - (enemy.position.y + enemy.height / 2))
                        // Projectile is moving towards enemy and is close
                        (pToEnemy * p.velocity.x > 0) && abs(pToEnemy) < 400f && pYDist < 100f
                    }
                    
                    if (incomingProjectiles.isNotEmpty() && evy == 0f) {
                        // SAFETY: Only dodge-jump if there's a platform above or we aren't at a ledge
                        val dodgeSafe = state.platforms.any { p ->
                            ex + enemy.width / 2 > p.x && ex + enemy.width / 2 < p.x + p.width && p.y < ey
                        } || state.platforms.any { p ->
                            ex + enemy.width / 2 > p.x && ex + enemy.width / 2 < p.x + p.width && abs(p.y - (ey + enemy.height)) < 20f
                        }
                        
                        if (dodgeSafe) {
                            evy = -1200f // Higher panic jump
                            isDodging = true
                            playSound("jump")
                        }
                    }
                }

                if (!isDodging && isExpert && absDist < detectionRange) {
                    // Chase Player
                    val nextEx = if (distToPlayer > 30f) ex + chaseSpeed * deltaTime else if (distToPlayer < -30f) ex - chaseSpeed * deltaTime else ex
                    val nextFacingRight = if (distToPlayer > 30f) true else if (distToPlayer < -30f) false else eFacingRight
                    
                    // SAFETY: Pit check before moving
                    val checkX = if (nextFacingRight) nextEx + enemy.width else nextEx
                    val hasGroundAhead = state.platforms.any { p ->
                        checkX > p.x && checkX < p.x + p.width && p.y >= ey + enemy.height - 50f
                    }
                    
                    if (hasGroundAhead || evy != 0f) {
                        ex = nextEx
                        eFacingRight = nextFacingRight
                    }
                    
                    // Advanced Navigation: Jump over gaps or up to platforms
                    if (evy == 0f) {
                        // Check if about to walk off a ledge
                        val feetX = if (eFacingRight) ex + enemy.width + 40f else ex - 40f
                        val isSupportedAhead = state.platforms.any { p ->
                            feetX > p.x && feetX < p.x + p.width && 
                            ey + enemy.height + 10f > p.y && ey + enemy.height < p.y + 20f
                        }
                        
                        // Jump if:
                        // 1. About to fall into a gap while chasing
                        // 2. Player is significantly higher
                        val shouldJumpForHeight = updatedPlayer.position.y < enemy.position.y - 150f && Math.random() < 0.02
                        val shouldJumpForGap = !isSupportedAhead && absDist > 80f && Math.random() < 0.3
                        
                        // SAFETY: Only jump if there's a platform to land on (either ahead or above)
                        val jumpSafe = state.platforms.any { p ->
                            val jumpLandingX = if (eFacingRight) ex + 200f else ex - 200f
                            jumpLandingX > p.x && jumpLandingX < p.x + p.width && p.y <= ey + 200f
                        }
                        
                        if ((shouldJumpForGap || shouldJumpForHeight) && jumpSafe) {
                            evy = -1000f
                        }
                    }
                } else if (!isDodging) {
                    // Standard Patrolling
                    val nextEx = if (eFacingRight) ex + enemyMoveSpeed * deltaTime else ex - enemyMoveSpeed * deltaTime
                    
                    // SAFETY: Ledge check for patrolling
                    val checkX = if (eFacingRight) nextEx + enemy.width else nextEx
                    val hasGroundAhead = state.platforms.any { p ->
                        checkX > p.x && checkX < p.x + p.width && p.y >= ey + enemy.height - 50f
                    }
                    
                    if (hasGroundAhead) {
                        ex = nextEx
                        if (eFacingRight && ex > enemy.startX + enemy.patrolRange) eFacingRight = false
                        else if (!eFacingRight && ex < enemy.startX) eFacingRight = true
                    } else {
                        // Turn around at ledge
                        eFacingRight = !eFacingRight
                    }
                }

                // Gravity and Movement
                evy += gravity * deltaTime
                ey += evy * deltaTime
                
                // Platform collision for enemies
                for (platform in state.platforms) {
                    if (evy >= 0 && 
                        enemy.position.y + enemy.height <= platform.y &&
                        ey + enemy.height >= platform.y &&
                        ex + enemy.width > platform.x &&
                        ex < platform.x + platform.width) {
                        ey = platform.y - enemy.height
                        evy = 0f
                    }
                }

                // Keep in level bounds
                if (ex < 0) ex = 0f
                if (ex > state.levelWidth - enemy.width) ex = state.levelWidth - enemy.width

                // Shooting AI (Conditionally disabled in Test Mode)
                val canShoot = !state.isTestMode && 
                               abs(ey - updatedPlayer.position.y) < 200f && 
                               absDist < detectionRange &&
                               currentTime - enemy.lastShotTime > (enemyShootCooldown * enemyShootCooldownMult).toLong()
                
                var enemyLastShot = enemy.lastShotTime
                if (canShoot) {
                    enemyLastShot = currentTime
                }

                enemy.copy(
                    position = Offset(ex, ey),
                    velocity = Offset(0f, evy),
                    facingRight = eFacingRight,
                    lastShotTime = enemyLastShot
                )
            }

            // Spawn Enemy Projectiles
            val newEnemyProjectiles = mutableListOf<Projectile>()
            updatedEnemies.forEach { enemy ->
                if (enemy.lastShotTime == currentTime) {
                    val pDir = if (updatedPlayer.position.x > enemy.position.x) 1f else -1f
                    newEnemyProjectiles.add(Projectile(
                        position = Offset(enemy.position.x + enemy.width/2, enemy.position.y + enemy.height/3),
                        velocity = Offset(pDir * (if (isExpert) 900f else 600f), 0f),
                        damage = if (isExpert) 15 else 10,
                        ownerIsPlayer = false
                    ))
                }
            }


            // 4. Update Projectiles & Collisions
            val allProjectiles = (state.projectiles + state.enemyProjectiles + newEnemyProjectiles).map {
                it.copy(position = it.position + it.velocity * deltaTime)
            }.filter { 
                it.position.x in 0f..state.levelWidth && it.position.y in 0f..1500f
            }

            val playerProjectiles = allProjectiles.filter { it.ownerIsPlayer }.toMutableList()
            val enemyProjectiles = allProjectiles.filter { !it.ownerIsPlayer }.toMutableList()
            
            var finalPlayerHealth = updatedPlayer.health
            val remainingEnemies = updatedEnemies.toMutableList()
            val newParticles = mutableListOf<Particle>()

            // 5. Particles Update
            val updatedParticles = state.particles.map {
                it.copy(
                    position = it.position + it.velocity * deltaTime,
                    life = it.life - deltaTime * 2f
                )
            }.filter { it.life > 0 }

            // Player Projectile vs Enemy Collision
            val projectilesToRemove = mutableListOf<Projectile>()
            
            playerProjectiles.forEach { p ->
                // Inflation to help land shots (Hitbox Forgiveness)
                val pRect = p.getRect().let {
                    androidx.compose.ui.geometry.Rect(
                        it.left - 35f, 
                        it.top - 35f, 
                        it.right + 35f, 
                        it.bottom + 35f
                    )
                }

                remainingEnemies.forEachIndexed { index, e ->
                    // MAJOR HITBOX FORGIVENESS: Use hurtbox (larger) and inflated projectile
                    if (e.getHurtbox().overlaps(pRect)) {
                        projectilesToRemove.add(p)
                        val damage = (p.damage * playerDamageMult).toInt()
                        val updatedEnemy = e.copy(health = e.health - damage)
                        remainingEnemies[index] = updatedEnemy
                        
                        if (updatedEnemy.health <= 0) {
                            playSound("enemy_death")
                            viewModelScope.launch { statsPrefs.incrementEnemiesDefeated() }
                            // Enemy Hit Particles
                            repeat(8) {
                                newParticles.add(Particle(
                                    position = e.position + Offset(e.width/2, e.height/2),
                                    velocity = Offset((Math.random() * 500 - 250).toFloat(), (Math.random() * 500 - 250).toFloat()),
                                    color = androidx.compose.ui.graphics.Color.Red,
                                    life = 1f,
                                    size = (Math.random() * 12 + 6).toFloat()
                                ))
                            }
                        } else {
                            playSound("hit")
                            // Small spark particles
                            repeat(3) {
                                newParticles.add(Particle(
                                    position = p.position,
                                    velocity = Offset((Math.random() * 200 - 100).toFloat(), (Math.random() * 200 - 100).toFloat()),
                                    color = androidx.compose.ui.graphics.Color.LightGray,
                                    life = 0.5f,
                                    size = 5f
                                ))
                            }
                        }
                    }
                }
                remainingEnemies.removeAll { it.health <= 0 }
            }
            playerProjectiles.removeAll(projectilesToRemove)

            // Enemy Projectile vs Player Collision
            val enemyProjectilesToRemove = mutableListOf<Projectile>()
            if (updatedPlayer.invincibilityFrames <= 0) {
                enemyProjectiles.forEach { p ->
                    if (p.getRect().overlaps(updatedPlayer.getRect())) {
                        if (!state.isGodMode) {
                            finalPlayerHealth -= (p.damage * playerDamageMult).toInt()
                            playSound("hit")
                        }
                        enemyProjectilesToRemove.add(p)
                        // Player Hit Particles
                        repeat(5) {
                            newParticles.add(Particle(
                                position = updatedPlayer.position + Offset(updatedPlayer.width/2, updatedPlayer.height/2),
                                velocity = Offset((Math.random() * 400 - 200).toFloat(), (Math.random() * 400 - 200).toFloat()),
                                color = androidx.compose.ui.graphics.Color.Yellow,
                                life = 1f,
                                size = (Math.random() * 8 + 4).toFloat()
                            ))
                        }
                    }
                }
            }
            enemyProjectiles.removeAll(enemyProjectilesToRemove)

            // Enemy Body vs Player Collision
            var newInvincibility = updatedPlayer.invincibilityFrames
            if (newInvincibility <= 0) {
                remainingEnemies.forEach { e ->
                    if (e.getRect().overlaps(updatedPlayer.getRect())) {
                        if (!state.isGodMode) {
                            finalPlayerHealth -= (20 * playerDamageMult).toInt()
                            playSound("hit")
                            newInvincibility = 60 // ~1 second at 60fps
                        }
                        // Collision Particles
                        repeat(3) {
                            newParticles.add(Particle(
                                position = updatedPlayer.position + Offset(updatedPlayer.width/2, updatedPlayer.height/2),
                                velocity = Offset((Math.random() * 300 - 150).toFloat(), (Math.random() * 300 - 150).toFloat()),
                                color = androidx.compose.ui.graphics.Color.White,
                                life = 0.5f,
                                size = 10f
                            ))
                        }
                    }
                }
            }

            // Pickup Collision
            var newWeapon = state.currentWeapon
            val remainingPickups = state.pickups.toMutableList()
            remainingPickups.removeAll { pickup ->
                if (pickup.getRect().overlaps(updatedPlayer.getRect())) {
                    newWeapon = pickup.weapon
                    
                    // NEW: If picking up a secret weapon, permanently unlock it
                    if (pickup.weapon.isSecret) {
                        viewModelScope.launch {
                            weaponPrefs.discoverSecretWeapon(pickup.weapon.id)
                        }
                    }

                    // Pickup Particles
                    repeat(15) {
                        newParticles.add(Particle(
                            position = pickup.position + Offset(pickup.width/2, pickup.height/2),
                            velocity = Offset((Math.random() * 800 - 400).toFloat(), (Math.random() * 800 - 400).toFloat()),
                            color = androidx.compose.ui.graphics.Color.Cyan,
                            life = 1.5f,
                            size = 14f
                        ))
                    }
                    true
                } else false
            }

            // Health Pack Collision
            var finalHealthAfterHeal = if (state.isGodMode) (100 + skin.healthBonus) else finalPlayerHealth
            val maxHealth = 100 + skin.healthBonus
            val remainingHealthPacks = state.healthPacks.toMutableList()
            
            remainingHealthPacks.removeAll { hp ->
                if (hp.getRect().overlaps(updatedPlayer.getRect())) {
                    if (finalHealthAfterHeal < maxHealth) {
                        finalHealthAfterHeal = (finalHealthAfterHeal + hp.healAmount).coerceAtMost(maxHealth)
                        playSound("powerup") // Using powerup sound for health
                        
                        // Heal Particles
                        repeat(10) {
                            newParticles.add(Particle(
                                position = hp.position + Offset(hp.width/2, hp.height/2),
                                velocity = Offset((Math.random() * 400 - 200).toFloat(), (Math.random() * -600).toFloat()),
                                color = androidx.compose.ui.graphics.Color.Green,
                                life = 1.0f,
                                size = 10f
                            ))
                        }
                        true
                    } else false
                } else false
            }

            // FALLING PROTECTION: Teleport player back up if they fall off screen bottom
            var finalPlayerPos = updatedPlayer.position
            var finalPlayerVel = updatedPlayer.velocity
            if (state.isGodMode && finalPlayerPos.y > 1100f) {
                finalPlayerPos = Offset(finalPlayerPos.x, 600f)
                finalPlayerVel = Offset(finalPlayerVel.x, 0f)
            }

            val isGameOver = (finalHealthAfterHeal <= 0) && !state.isGodMode
            if (isGameOver && !state.isGameOver) {
                playSound("defeat")
                viewModelScope.launch { statsPrefs.incrementDeaths() }
            }

            val resultState = state.copy(
                player = updatedPlayer.copy(
                    position = finalPlayerPos,
                    velocity = finalPlayerVel,
                    health = finalHealthAfterHeal, 
                    invincibilityFrames = newInvincibility,
                    lastShotTime = if (newWeapon != state.currentWeapon) 0 else updatedPlayer.lastShotTime
                ),
                projectiles = playerProjectiles,
                enemyProjectiles = enemyProjectiles,
                enemies = remainingEnemies,
                pickups = remainingPickups,
                healthPacks = remainingHealthPacks,
                particles = updatedParticles + newParticles,
                cameraOffset = finalCameraOffset,
                isGameOver = isGameOver,
                currentWeapon = newWeapon
            )

            // FINAL TRULY GLOBAL GOD MODE PROTECTION:
            // No matter what happens in the logic above, if God Mode is on, 
            // the state emitted to the UI MUST have isGameOver = false and full health.
            if (state.isGodMode) {
                val maxH = 100 + state.currentSkin.healthBonus
                resultState.copy(
                    isGameOver = false,
                    player = resultState.player.copy(health = maxH)
                )
            } else {
                resultState
            }
        }
    }

    fun moveLeft(active: Boolean) { isMovingLeft = active }
    fun moveRight(active: Boolean) { isMovingRight = active }

    fun jump() {
        val currentTime = System.currentTimeMillis()
        val state = _gameState.value
        val player = state.player
        val skin = state.currentSkin
        val jumpVelocity = baseJumpVelocity * skin.jumpMultiplier
        
        val isCoyoteTimeActive = (currentTime - lastOnGroundTime) < coyoteTimeThreshold
        
        // TEST MODE: Infinite jump (allow jumping if in air)
        if (!player.isJumping || state.isTestMode || isCoyoteTimeActive) {
            playSound("jump")
            viewModelScope.launch { statsPrefs.incrementJumps() }
            _gameState.update { s ->
                s.copy(player = s.player.copy(velocity = s.player.velocity.copy(y = jumpVelocity), isJumping = true))
            }
            jumpBuffered = false
        } else {
            // Buffer the jump if pressed slightly before landing
            jumpBuffered = true
            lastJumpPressTime = currentTime
        }
    }

    fun shoot() {
        val currentTime = System.currentTimeMillis()
        val currentWeapon = _gameState.value.currentWeapon
        if (currentTime - _gameState.value.player.lastShotTime < currentWeapon.fireRate) return
        
        playSound("shoot")
        viewModelScope.launch { statsPrefs.incrementShotsFired() }

        _gameState.update { state ->
            val player = state.player
            val startX = if (player.facingRight) player.position.x + player.width else player.position.x
            val startY = player.position.y + player.height / 3
            val projectileVelocityX = if (player.facingRight) currentWeapon.projectileSpeed else -currentWeapon.projectileSpeed
            
            val newProjectiles = mutableListOf<Projectile>()
            
            if (currentWeapon == Weapon.HEAVY) {
                // Shotgun Spread Pattern: 5 pellets with varied vertical speeds
                val pelletCount = 5
                val spreadIntensity = 0.15f // Controls how much the pellets spread vertically
                
                for (i in 0 until pelletCount) {
                    // Calculate a vertical offset based on index to create a fan shape
                    // For 5 pellets: -0.3, -0.15, 0, 0.15, 0.3
                    val spreadFactor = (i - (pelletCount - 1) / 2f) * spreadIntensity
                    val vy = abs(projectileVelocityX) * spreadFactor
                    
                    newProjectiles.add(Projectile(
                        position = Offset(startX, startY),
                        velocity = Offset(projectileVelocityX, vy),
                        damage = currentWeapon.damage / 2, // Balance: pellets do half the base shotgun damage
                        ownerIsPlayer = true,
                        radius = currentWeapon.projectileSize * 0.7f, // Smaller pellets
                        color = currentWeapon.projectileColor,
                        isBeam = currentWeapon.isBeam
                    ))
                }
            } else {
                // Standard single projectile for other weapons
                newProjectiles.add(Projectile(
                    position = Offset(startX, startY),
                    velocity = Offset(projectileVelocityX, 0f),
                    damage = currentWeapon.damage,
                    ownerIsPlayer = true,
                    radius = currentWeapon.projectileSize,
                    color = currentWeapon.projectileColor,
                    isBeam = currentWeapon.isBeam
                ))
            }
            
            state.copy(
                projectiles = state.projectiles + newProjectiles,
                player = player.copy(lastShotTime = currentTime)
            )
        }
    }

    fun toggleTestMode(enabled: Boolean) {
        _gameState.update { it.copy(isTestMode = enabled) }
    }

    fun setDifficulty(difficulty: com.example.stickemup.data.Difficulty) {
        if (difficulty == com.example.stickemup.data.Difficulty.EXPERT && !billing.isUnlocked.value) {
            requestUnlock()
            return
        }
        viewModelScope.launch {
            gamePrefs.setDifficulty(difficulty)
        }
    }

    fun setScreenSize(width: Float, height: Float) {
        _gameState.update { it.copy(screenWidth = width, screenHeight = height) }
    }

    fun selectWeapon(weapon: Weapon) {
        viewModelScope.launch {
            weaponPrefs.selectWeapon(weapon.id)
        }
    }

    fun selectSkin(skin: Skin) {
        viewModelScope.launch {
            skinPrefs.saveSelectedSkin(skin.colorHex)
        }
    }

    fun jumpToLevel(index: Int) {
        if (index in LevelManager.levels.indices) {
            if (isLevelLocked(index)) {
                requestUnlock()
                return
            }
            Log.d("STICKEMUP_DEBUG", "GameViewModel: jumpToLevel($index) triggered")
            resetGame(toInitialLevel = false, forcedLevelIndex = index)
        }
    }

    fun nextLevel() {
        val currentIndex = _gameState.value.currentLevelIndex
        if (currentIndex < LevelManager.levels.size - 1) {
            if (isLevelLocked(currentIndex + 1)) {
                requestUnlock()
                return
            }
            _gameState.update { it.copy(currentLevelIndex = currentIndex + 1) }
            loadLevel()
        }
    }

    fun playVictorySfx() {
        playSound("victory")
    }

    fun startVictoryBGM() {
        audioManager.startVictoryBGM()
    }

    fun clearAllStats() {
        viewModelScope.launch {
            statsPrefs.clearAllStats()
        }
    }

    fun clearCumulativeScore() {
        viewModelScope.launch {
            statsPrefs.clearCumulativeScore()
        }
    }

    fun resetGame(toInitialLevel: Boolean = true, forcedLevelIndex: Int? = null) {
        Log.d("STICKEMUP_DEBUG", "GameViewModel: resetGame(toInitialLevel=$toInitialLevel, forcedLevelIndex=$forcedLevelIndex) called")
        isMovingLeft = false
        isMovingRight = false
        
        // Use update to ensure we don't accidentally revert settings like difficulty
        _gameState.update { currentState ->
            val targetLevelIndex = forcedLevelIndex ?: if (toInitialLevel) 0 else currentState.currentLevelIndex
            Log.d("STICKEMUP_DEBUG", "GameViewModel: resetGame() updating state, targetLevelIndex=$targetLevelIndex, difficulty is ${currentState.difficulty}")
            
            GameState(
                currentWeapon = currentState.currentWeapon, 
                currentSkin = currentState.currentSkin,
                screenWidth = currentState.screenWidth,
                screenHeight = currentState.screenHeight,
                currentLevelIndex = targetLevelIndex,
                difficulty = currentState.difficulty,
                isTestMode = currentState.isTestMode,
                isBgmEnabled = currentState.isBgmEnabled,
                isSfxEnabled = currentState.isSfxEnabled,
                isGodMode = currentState.isGodMode,
                isEnemiesEnabled = currentState.isEnemiesEnabled,
                showHitboxes = currentState.showHitboxes
            )
        }
        
        Log.d("STICKEMUP_DEBUG", "GameViewModel: resetGame() state cleared, now calling loadLevel()")
        loadLevel()
        Log.d("STICKEMUP_DEBUG", "GameViewModel: resetGame() finished")
    }
}
