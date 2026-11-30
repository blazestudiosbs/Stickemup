package com.example.stickemup.game.model

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

import com.example.stickemup.BuildConfig

data class GameState(
    val player: Player = Player(),
    val projectiles: List<Projectile> = emptyList(),
    val enemyProjectiles: List<Projectile> = emptyList(),
    val enemies: List<Enemy> = emptyList(),
    val platforms: List<Platform> = emptyList(),
    val particles: List<Particle> = emptyList(),
    val pickups: List<WeaponPickup> = emptyList(),
    val healthPacks: List<HealthPack> = emptyList(),
    val screenWidth: Float = 0f,
    val screenHeight: Float = 0f,
    val cameraOffset: Float = 0f,
    val isGameOver: Boolean = false,
    val isVictory: Boolean = false,
    val levelWidth: Float = 5000f,
    val currentLevelIndex: Int = 0,
    val levelName: String = "Level 1",
    val currentWeapon: Weapon = Weapon.STANDARD,
    val currentSkin: Skin = Skin.DEFAULT,
    val difficulty: com.example.stickemup.data.Difficulty = com.example.stickemup.data.Difficulty.NORMAL,
    val isTestMode: Boolean = BuildConfig.DEBUG,
    val isPaused: Boolean = true,
    val isGodMode: Boolean = false,
    val isBgmEnabled: Boolean = true,
    val isSfxEnabled: Boolean = true,
    val isEnemiesEnabled: Boolean = true,
    val showHitboxes: Boolean = false
)

enum class Skin(
    val id: String,
    val skinName: String,
    val colorHex: String,
    val speedMultiplier: Float = 1.0f,
    val jumpMultiplier: Float = 1.0f,
    val healthBonus: Int = 0,
    val price: Int = 0,
    val description: String = "No special abilities."
) {
    DEFAULT("default", "Standard Issue", "FF000000", price = 0),
    CYAN("cyan", "Speed Demon", "FF00BCD4", speedMultiplier = 1.25f, price = 100, description = "+25% Move Speed"),
    ORANGE("orange", "Sky Jumper", "FFFF9800", jumpMultiplier = 1.2f, price = 150, description = "+20% Jump Height"),
    GREEN("green", "Tank Armor", "FF4CAF50", healthBonus = 50, price = 200, description = "+50 Max Health"),
    HOT_PINK("pink", "Neon Elite", "FFFF1493", speedMultiplier = 1.15f, jumpMultiplier = 1.15f, healthBonus = 25, price = 500, description = "All-rounder: Buffs to all stats!");

    /** Total score needed to unlock this suit. A stage clear scores about 1,000 to 7,000. */
    val requiredScore: Long get() = price * 20L
}

enum class Weapon(
    val id: String,
    val weaponName: String,
    val fireRate: Long, // cooldown in ms
    val projectileSpeed: Float,
    val damage: Int,
    val isSecret: Boolean = false,
    val projectileColor: Long = 0xFFFFFF00, // Yellow
    val projectileSize: Float = 8f,
    val isBeam: Boolean = false
) {
    STANDARD("std", "Handgun", 250L, 1400f, 10, projectileColor = 0xFFFFFF00, projectileSize = 10f),
    RAPID("rapid", "SMG", 120L, 1600f, 8, projectileColor = 0xFFFFA000, projectileSize = 8f),
    HEAVY("heavy", "Shotgun", 700L, 1100f, 40, projectileColor = 0xFFFF5722, projectileSize = 18f),
    REVOLVER("rev", "Heavy Revolver", 500L, 1800f, 25, projectileColor = 0xFFE91E63, projectileSize = 14f),
    SNIPER("sniper", "Anti-Materiel", 1500L, 5000f, 200, isSecret = true, projectileColor = 0xFF00E5FF, projectileSize = 20f),
    RAILGUN("rail", "Railgun", 1200L, 3000f, 100, isSecret = true, projectileColor = 0xFFD500F9, projectileSize = 25f, isBeam = true)
}

data class Player(
    val position: Offset = Offset(100f, 0f),
    val velocity: Offset = Offset.Zero,
    val width: Float = 40f,
    val height: Float = 80f,
    val isJumping: Boolean = false,
    val facingRight: Boolean = true,
    val health: Int = 100,
    val lastShotTime: Long = 0,
    val invincibilityFrames: Int = 0
) {
    fun getRect() = Rect(position.x, position.y, position.x + width, position.y + height)
}

data class Projectile(
    val position: Offset,
    val velocity: Offset,
    val radius: Float = 8f,
    val damage: Int,
    val ownerIsPlayer: Boolean = true,
    val color: Long = 0xFFFFFF00,
    val isBeam: Boolean = false
) {
    fun getRect() = if (isBeam) {
        val width = 80f
        val height = radius * 2
        Rect(position.x - width / 2, position.y - height / 2, position.x + width / 2, position.y + height / 2)
    } else {
        Rect(position.x - radius, position.y - radius, position.x + radius, position.y + radius)
    }
}

data class Enemy(
    val id: Int,
    val position: Offset,
    val velocity: Offset = Offset.Zero,
    val health: Int = 30,
    val width: Float = 65f,
    val height: Float = 100f,
    val patrolRange: Float = 200f,
    val startX: Float,
    val facingRight: Boolean = false,
    val lastShotTime: Long = 0
) {
    fun getRect() = Rect(position.x, position.y, position.x + width, position.y + height)
    
    // HURTBOX: Used for player projectile collision check. Larger than the visual rect.
    fun getHurtbox() = Rect(
        position.x - 20f, 
        position.y - 20f, 
        position.x + width + 20f, 
        position.y + height + 20f
    )
}

data class Platform(
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
) {
    fun getRect() = Rect(x, y, x + width, y + height)
}

data class WeaponPickup(
    val id: Int,
    val position: Offset,
    val weapon: Weapon,
    val width: Float = 40f,
    val height: Float = 40f
) {
    fun getRect() = Rect(position.x, position.y, position.x + width, position.y + height)
}

data class HealthPack(
    val id: Int,
    val position: Offset,
    val width: Float = 30f,
    val height: Float = 30f,
    val healAmount: Int = 20
) {
    fun getRect() = Rect(position.x, position.y, position.x + width, position.y + height)
}

data class Particle(
    val position: Offset,
    val velocity: Offset,
    val color: androidx.compose.ui.graphics.Color,
    val life: Float, // 1.0 to 0.0
    val size: Float
)

data class Level(
    val id: Int,
    val name: String,
    val platforms: List<Platform>,
    val enemies: List<Enemy>,
    val pickups: List<WeaponPickup>,
    val healthPacks: List<HealthPack> = emptyList(),
    val levelWidth: Float,
    val startPosition: Offset = Offset(100f, 0f)
)
