package com.example.stickemup.game.engine

import androidx.compose.ui.geometry.Offset
import com.example.stickemup.game.model.*

object LevelManager {
    val levels = listOf(
        // Level 1: Infiltration
        Level(
            id = 1,
            name = "Infiltration",
            levelWidth = 10000f,
            platforms = listOf(
                Platform(0f, 800f, 1500f, 100f),
                Platform(1900f, 700f, 800f, 50f), // Gap 400f
                Platform(3100f, 800f, 1000f, 100f), // Gap 400f
                Platform(4500f, 600f, 1200f, 50f), // Gap 400f
                Platform(6100f, 750f, 1000f, 40f), // Gap 400f
                Platform(7500f, 550f, 800f, 40f), // Gap 400f
                Platform(8700f, 800f, 1300f, 100f), // Gap 400f, Ends at 10000f
                // Floating/Vertical Platforms (Manual)
                Platform(1000f, 550f, 400f, 40f),
                Platform(2000f, 450f, 400f, 40f),
                Platform(8300f, 600f, 400f, 40f),
                Platform(7500f, 400f, 600f, 40f),
                // Secret platforms
                Platform(500f, 300f, 200f, 20f),
                Platform(1200f, 200f, 150f, 20f),
                Platform(2500f, 350f, 200f, 20f),
                Platform(3500f, 250f, 150f, 20f),
                Platform(6000f, 300f, 150f, 20f),
                Platform(8000f, 200f, 150f, 20f)
            ),
            enemies = listOf(
                Enemy(id = 101, position = Offset(600f, 700f), startX = 400f, patrolRange = 400f),
                Enemy(id = 102, position = Offset(1200f, 700f), startX = 1200f, patrolRange = 300f),
                Enemy(id = 103, position = Offset(1700f, 700f), startX = 1500f, patrolRange = 400f),
                Enemy(id = 104, position = Offset(2200f, 600f), startX = 1700f, patrolRange = 400f),
                Enemy(id = 105, position = Offset(2600f, 700f), startX = 2400f, patrolRange = 400f),
                Enemy(id = 106, position = Offset(3000f, 700f), startX = 2600f, patrolRange = 500f),
                Enemy(id = 107, position = Offset(3700f, 700f), startX = 3500f, patrolRange = 400f),
                Enemy(id = 108, position = Offset(4500f, 500f), startX = 3800f, patrolRange = 600f),
                Enemy(id = 109, position = Offset(5000f, 500f), startX = 4800f, patrolRange = 400f),
                Enemy(id = 110, position = Offset(5500f, 650f), startX = 5200f, patrolRange = 800f),
                Enemy(id = 111, position = Offset(6100f, 650f), startX = 6000f, patrolRange = 400f),
                Enemy(id = 112, position = Offset(6800f, 450f), startX = 6500f, patrolRange = 500f),
                Enemy(id = 113, position = Offset(7300f, 450f), startX = 7100f, patrolRange = 400f),
                Enemy(id = 114, position = Offset(7800f, 300f), startX = 7500f, patrolRange = 400f),
                Enemy(id = 115, position = Offset(8600f, 700f), startX = 8300f, patrolRange = 600f),
                Enemy(id = 116, position = Offset(9500f, 700f), startX = 9000f, patrolRange = 600f)
            ),
            pickups = listOf(
                WeaponPickup(1001, Offset(1250f, 150f), Weapon.RAILGUN),
                WeaponPickup(1002, Offset(3550f, 200f), Weapon.SNIPER),
                WeaponPickup(1003, Offset(6025f, 250f), Weapon.REVOLVER),
                WeaponPickup(1004, Offset(8025f, 150f), Weapon.HEAVY)
            ),
            healthPacks = listOf(
                HealthPack(1101, Offset(1500f, 750f)),
                HealthPack(1102, Offset(3000f, 750f)),
                HealthPack(1103, Offset(5500f, 700f)),
                HealthPack(1104, Offset(8500f, 550f))
            )
        ),
        // Level 2: Neon Heights (Vertical Climb)
        Level(
            id = 2,
            name = "Neon Heights",
            levelWidth = 12000f,
            platforms = listOf(
                Platform(0f, 850f, 1000f, 100f),
                Platform(1400f, 700f, 400f, 40f), // Gap 400f
                Platform(2200f, 550f, 400f, 40f), // Gap 400f
                Platform(3000f, 400f, 400f, 40f), // Gap 400f
                Platform(3800f, 550f, 400f, 40f), // Gap 400f
                Platform(4600f, 800f, 2000f, 100f), // Gap 400f
                Platform(7000f, 650f, 400f, 40f), // Gap 400f
                Platform(7800f, 500f, 400f, 40f), // Gap 400f
                Platform(8600f, 650f, 800f, 40f), // Gap 400f
                Platform(9800f, 800f, 2200f, 100f), // Gap 400f, Ends at 12000f
                // Floating Clusters
                Platform(1400f, 250f, 400f, 40f),
                Platform(2000f, 350f, 600f, 40f),
                Platform(7400f, 350f, 400f, 40f),
                // Secret High Platforms
                Platform(1200f, 100f, 200f, 20f),
                Platform(2200f, 150f, 200f, 20f),
                Platform(7500f, 150f, 200f, 20f),
                Platform(8500f, 100f, 200f, 20f)
            ),
            enemies = listOf(
                Enemy(id = 201, position = Offset(400f, 750f), startX = 200f, patrolRange = 500f),
                Enemy(id = 202, position = Offset(800f, 750f), startX = 600f, patrolRange = 400f),
                Enemy(id = 203, position = Offset(1150f, 600f), startX = 1100f, patrolRange = 300f),
                Enemy(id = 204, position = Offset(1450f, 450f), startX = 1400f, patrolRange = 300f),
                Enemy(id = 205, position = Offset(2100f, 250f), startX = 2000f, patrolRange = 400f),
                Enemy(id = 206, position = Offset(2800f, 750f), startX = 2600f, patrolRange = 400f),
                Enemy(id = 207, position = Offset(3500f, 750f), startX = 3300f, patrolRange = 400f),
                Enemy(id = 208, position = Offset(4500f, 700f), startX = 4400f, patrolRange = 600f),
                Enemy(id = 209, position = Offset(5200f, 700f), startX = 5100f, patrolRange = 600f),
                Enemy(id = 210, position = Offset(5800f, 700f), startX = 5600f, patrolRange = 600f),
                Enemy(id = 211, position = Offset(6300f, 550f), startX = 6200f, patrolRange = 300f),
                Enemy(id = 212, position = Offset(6900f, 700f), startX = 6700f, patrolRange = 500f),
                Enemy(id = 213, position = Offset(7500f, 250f), startX = 7400f, patrolRange = 300f),
                Enemy(id = 214, position = Offset(8300f, 700f), startX = 8100f, patrolRange = 400f),
                Enemy(id = 215, position = Offset(9200f, 550f), startX = 9000f, patrolRange = 600f),
                Enemy(id = 216, position = Offset(9900f, 700f), startX = 9700f, patrolRange = 500f),
                Enemy(id = 217, position = Offset(10500f, 700f), startX = 10000f, patrolRange = 1000f),
                Enemy(id = 218, position = Offset(11200f, 700f), startX = 10000f, patrolRange = 1000f)
            ),
            pickups = listOf(
                WeaponPickup(2001, Offset(1250f, 50f), Weapon.SNIPER), // Secret
                WeaponPickup(2002, Offset(2250f, 100f), Weapon.REVOLVER),
                WeaponPickup(2003, Offset(7550f, 100f), Weapon.RAILGUN),
                WeaponPickup(2004, Offset(8550f, 50f), Weapon.RAPID)
            ),
            healthPacks = listOf(
                HealthPack(2101, Offset(2000f, 300f)),
                HealthPack(2102, Offset(4500f, 750f)),
                HealthPack(2103, Offset(8200f, 450f)),
                HealthPack(2104, Offset(10500f, 750f))
            )
        ),
        // Level 3: Sky Bridge (Large Gaps & Clusters)
        Level(
            id = 3,
            name = "Sky Bridge",
            levelWidth = 16000f,
            platforms = listOf(
                Platform(0f, 800f, 1000f, 100f),
                Platform(1400f, 800f, 800f, 40f), // Gap 400f
                Platform(2600f, 800f, 1200f, 40f), // Gap 400f
                Platform(4200f, 600f, 600f, 40f), // Gap 400f
                Platform(5200f, 800f, 1500f, 100f), // Gap 400f
                Platform(7100f, 800f, 1000f, 40f), // Gap 400f
                Platform(8500f, 600f, 1200f, 40f), // Gap 400f
                Platform(10100f, 750f, 800f, 40f), // Gap 400f
                Platform(11300f, 500f, 1000f, 40f), // Gap 400f
                Platform(12700f, 800f, 3300f, 100f), // Gap 400f, Ends at 16000f
                // Floating clusters for combat
                Platform(1800f, 550f, 200f, 20f),
                Platform(3200f, 550f, 400f, 20f),
                Platform(6000f, 500f, 800f, 40f),
                Platform(9500f, 350f, 400f, 20f),
                Platform(11200f, 500f, 400f, 20f)
            ),
            enemies = listOf(
                Enemy(id = 301, position = Offset(800f, 700f), startX = 600f, patrolRange = 600f),
                Enemy(id = 302, position = Offset(1550f, 700f), startX = 1500f, patrolRange = 700f),
                Enemy(id = 303, position = Offset(1750f, 700f), startX = 1500f, patrolRange = 700f), // Pair
                Enemy(id = 304, position = Offset(2300f, 700f), startX = 2100f, patrolRange = 600f),
                Enemy(id = 305, position = Offset(2900f, 700f), startX = 2800f, patrolRange = 1000f),
                Enemy(id = 306, position = Offset(3200f, 700f), startX = 2800f, patrolRange = 1000f),
                Enemy(id = 307, position = Offset(3500f, 700f), startX = 2800f, patrolRange = 1000f), // Trio
                Enemy(id = 308, position = Offset(4200f, 500f), startX = 4000f, patrolRange = 400f),
                Enemy(id = 309, position = Offset(4800f, 500f), startX = 4600f, patrolRange = 400f),
                Enemy(id = 310, position = Offset(5400f, 700f), startX = 5200f, patrolRange = 1000f),
                Enemy(id = 311, position = Offset(6200f, 400f), startX = 6000f, patrolRange = 700f),
                Enemy(id = 312, position = Offset(6500f, 400f), startX = 6000f, patrolRange = 700f),
                Enemy(id = 313, position = Offset(7300f, 700f), startX = 7100f, patrolRange = 800f),
                Enemy(id = 314, position = Offset(8100f, 700f), startX = 7900f, patrolRange = 600f),
                Enemy(id = 315, position = Offset(8900f, 500f), startX = 8500f, patrolRange = 1000f),
                Enemy(id = 316, position = Offset(9700f, 700f), startX = 9500f, patrolRange = 600f),
                Enemy(id = 317, position = Offset(10300f, 650f), startX = 10100f, patrolRange = 600f),
                Enemy(id = 318, position = Offset(10900f, 700f), startX = 10700f, patrolRange = 600f),
                Enemy(id = 319, position = Offset(11500f, 400f), startX = 11300f, patrolRange = 800f),
                Enemy(id = 320, position = Offset(12200f, 700f), startX = 12000f, patrolRange = 700f),
                Enemy(id = 321, position = Offset(13000f, 700f), startX = 12700f, patrolRange = 1000f),
                Enemy(id = 322, position = Offset(13500f, 700f), startX = 12700f, patrolRange = 1000f),
                Enemy(id = 323, position = Offset(14500f, 700f), startX = 14300f, patrolRange = 800f),
                Enemy(id = 324, position = Offset(15300f, 700f), startX = 15100f, patrolRange = 700f)
            ),
            pickups = listOf(
                WeaponPickup(3001, Offset(3350f, 500f), Weapon.RAILGUN),
                WeaponPickup(3002, Offset(7300f, 750f), Weapon.HEAVY),
                WeaponPickup(3003, Offset(11550f, 450f), Weapon.SNIPER),
                WeaponPickup(3004, Offset(15000f, 750f), Weapon.RAPID)
            ),
            healthPacks = listOf(
                HealthPack(3101, Offset(1600f, 750f)),
                HealthPack(3102, Offset(5400f, 750f)),
                HealthPack(3103, Offset(8900f, 550f)),
                HealthPack(3104, Offset(13000f, 750f))
            )
        ),
        // Level 4: Sector 7 (High-Altitude Precison & Gauntlet)
        Level(
            id = 4,
            name = "Sector 7",
            levelWidth = 18000f,
            platforms = listOf(
                Platform(0f, 800f, 1200f, 100f),
                Platform(1600f, 600f, 400f, 40f), // Gap 400f
                Platform(2400f, 400f, 400f, 40f), // Gap 400f
                Platform(3200f, 550f, 600f, 40f), // Gap 400f
                Platform(4200f, 800f, 3000f, 100f), // Gap 400f
                Platform(7600f, 600f, 600f, 40f), // Gap 400f
                Platform(8600f, 400f, 600f, 40f), // Gap 400f
                Platform(9600f, 250f, 600f, 40f), // Gap 400f
                Platform(10600f, 400f, 600f, 40f), // Gap 400f
                Platform(11600f, 800f, 4000f, 100f), // Gap 400f
                Platform(16000f, 600f, 600f, 40f), // Gap 400f
                Platform(17000f, 800f, 1000f, 100f), // Gap 400f, Ends at 18000f
                // Tiny High Platforms for Secrets
                Platform(2300f, 50f, 100f, 20f),
                Platform(5000f, 300f, 100f, 20f),
                Platform(6000f, 300f, 100f, 20f),
                Platform(9000f, 50f, 100f, 20f),
                Platform(13000f, 300f, 100f, 20f)
            ),
            enemies = listOf(
                Enemy(id = 401, position = Offset(400f, 700f), startX = 100f, patrolRange = 1000f),
                Enemy(id = 402, position = Offset(1000f, 700f), startX = 800f, patrolRange = 400f),
                Enemy(id = 403, position = Offset(1450f, 500f), startX = 1400f, patrolRange = 250f),
                Enemy(id = 404, position = Offset(2100f, 700f), startX = 1900f, patrolRange = 400f),
                Enemy(id = 405, position = Offset(2750f, 300f), startX = 2700f, patrolRange = 350f),
                Enemy(id = 406, position = Offset(3400f, 450f), startX = 3200f, patrolRange = 400f),
                Enemy(id = 407, position = Offset(4000f, 700f), startX = 3900f, patrolRange = 2800f), // The Stalker
                Enemy(id = 408, position = Offset(4500f, 700f), startX = 3900f, patrolRange = 2800f),
                Enemy(id = 409, position = Offset(5000f, 700f), startX = 3900f, patrolRange = 2800f),
                Enemy(id = 410, position = Offset(5500f, 700f), startX = 3900f, patrolRange = 2800f),
                Enemy(id = 411, position = Offset(6200f, 700f), startX = 6000f, patrolRange = 600f),
                Enemy(id = 412, position = Offset(7100f, 500f), startX = 7000f, patrolRange = 500f),
                Enemy(id = 413, position = Offset(7900f, 300f), startX = 7800f, patrolRange = 500f),
                Enemy(id = 414, position = Offset(8700f, 150f), startX = 8600f, patrolRange = 500f),
                Enemy(id = 415, position = Offset(9400f, 700f), startX = 9200f, patrolRange = 400f),
                Enemy(id = 416, position = Offset(10100f, 700f), startX = 9900f, patrolRange = 400f),
                Enemy(id = 417, position = Offset(10800f, 700f), startX = 10600f, patrolRange = 400f),
                Enemy(id = 418, position = Offset(11500f, 700f), startX = 11000f, patrolRange = 3500f),
                Enemy(id = 419, position = Offset(12500f, 700f), startX = 11000f, patrolRange = 3500f),
                Enemy(id = 420, position = Offset(13500f, 700f), startX = 11000f, patrolRange = 3500f),
                Enemy(id = 421, position = Offset(14300f, 700f), startX = 14100f, patrolRange = 600f),
                Enemy(id = 422, position = Offset(15000f, 700f), startX = 14800f, patrolRange = 600f),
                Enemy(id = 423, position = Offset(15600f, 500f), startX = 15500f, patrolRange = 500f),
                Enemy(id = 424, position = Offset(16600f, 300f), startX = 16500f, patrolRange = 500f),
                Enemy(id = 425, position = Offset(17400f, 700f), startX = 17200f, patrolRange = 400f)
            ),
            pickups = listOf(
                WeaponPickup(4001, Offset(2325f, 0f), Weapon.SNIPER),
                WeaponPickup(4002, Offset(5025f, 250f), Weapon.RAILGUN),
                WeaponPickup(4003, Offset(6025f, 250f), Weapon.RAILGUN),
                WeaponPickup(4004, Offset(9025f, 0f), Weapon.RAPID),
                WeaponPickup(4005, Offset(13025f, 250f), Weapon.HEAVY)
            ),
            healthPacks = listOf(
                HealthPack(4101, Offset(4000f, 750f)),
                HealthPack(4102, Offset(11500f, 750f)),
                HealthPack(4103, Offset(16000f, 550f))
            )
        ),
        // Level 5: The Core (The Finale)
        Level(
            id = 5,
            name = "The Core",
            levelWidth = 24000f,
            platforms = listOf(
                Platform(0f, 800f, 800f, 100f),
                Platform(1200f, 600f, 400f, 40f), // Gap 400f
                Platform(2000f, 400f, 400f, 40f), // Gap 400f
                Platform(2800f, 600f, 400f, 40f), // Gap 400f
                Platform(3600f, 400f, 400f, 40f), // Gap 400f
                Platform(4400f, 800f, 1000f, 100f), // Gap 400f
                Platform(5800f, 800f, 1000f, 100f), // Gap 400f
                Platform(7200f, 800f, 1000f, 100f), // Gap 400f
                Platform(8600f, 600f, 1000f, 40f), // Gap 400f
                Platform(10000f, 400f, 1000f, 40f), // Gap 400f
                Platform(11400f, 200f, 1000f, 40f), // Gap 400f
                Platform(12800f, 400f, 1000f, 40f), // Gap 400f
                Platform(14200f, 600f, 1000f, 40f), // Gap 400f
                Platform(15600f, 800f, 1200f, 100f), // Gap 400f
                Platform(17200f, 800f, 1200f, 100f), // Gap 400f
                Platform(18800f, 800f, 1200f, 100f), // Gap 400f
                Platform(20400f, 600f, 600f, 40f), // Gap 400f
                Platform(21400f, 450f, 600f, 40f), // Gap 400f
                Platform(22400f, 850f, 1600f, 150f), // Gap 400f, Ends at 24000f
                // Extra Final Challenge
                Platform(21800f, 300f, 200f, 20f),
                Platform(22200f, 450f, 200f, 20f)
            ),
            enemies = listOf(
                Enemy(id = 501, position = Offset(500f, 700f), startX = 400f, patrolRange = 400f),
                Enemy(id = 502, position = Offset(1100f, 500f), startX = 1000f, patrolRange = 350f),
                Enemy(id = 503, position = Offset(1600f, 300f), startX = 1500f, patrolRange = 350f),
                Enemy(id = 504, position = Offset(2100f, 500f), startX = 2000f, patrolRange = 350f),
                Enemy(id = 505, position = Offset(2600f, 300f), startX = 2500f, patrolRange = 350f),
                Enemy(id = 506, position = Offset(3200f, 700f), startX = 3000f, patrolRange = 600f),
                Enemy(id = 507, position = Offset(3800f, 700f), startX = 3600f, patrolRange = 600f),
                Enemy(id = 508, position = Offset(4200f, 700f), startX = 4000f, patrolRange = 900f),
                Enemy(id = 509, position = Offset(4500f, 700f), startX = 4000f, patrolRange = 900f),
                Enemy(id = 510, position = Offset(5100f, 700f), startX = 4900f, patrolRange = 600f),
                Enemy(id = 511, position = Offset(5700f, 700f), startX = 5500f, patrolRange = 900f),
                Enemy(id = 512, position = Offset(6000f, 700f), startX = 5500f, patrolRange = 900f),
                Enemy(id = 513, position = Offset(6600f, 700f), startX = 6400f, patrolRange = 600f),
                Enemy(id = 514, position = Offset(7200f, 700f), startX = 7000f, patrolRange = 900f),
                Enemy(id = 515, position = Offset(7500f, 700f), startX = 7000f, patrolRange = 900f),
                Enemy(id = 516, position = Offset(8100f, 700f), startX = 7900f, patrolRange = 600f),
                Enemy(id = 517, position = Offset(8700f, 500f), startX = 8500f, patrolRange = 800f),
                Enemy(id = 518, position = Offset(9400f, 500f), startX = 9200f, patrolRange = 600f),
                Enemy(id = 519, position = Offset(10200f, 300f), startX = 10000f, patrolRange = 800f),
                Enemy(id = 520, position = Offset(11000f, 300f), startX = 10800f, patrolRange = 600f),
                Enemy(id = 521, position = Offset(11700f, 100f), startX = 11500f, patrolRange = 800f),
                Enemy(id = 522, position = Offset(12400f, 300f), startX = 12200f, patrolRange = 600f),
                Enemy(id = 523, position = Offset(13200f, 300f), startX = 13000f, patrolRange = 800f),
                Enemy(id = 524, position = Offset(14000f, 300f), startX = 13800f, patrolRange = 600f),
                Enemy(id = 525, position = Offset(14700f, 500f), startX = 14500f, patrolRange = 800f),
                Enemy(id = 526, position = Offset(15500f, 700f), startX = 15300f, patrolRange = 800f),
                Enemy(id = 527, position = Offset(16200f, 700f), startX = 16000f, patrolRange = 1000f),
                Enemy(id = 528, position = Offset(17000f, 700f), startX = 16800f, patrolRange = 1000f),
                Enemy(id = 529, position = Offset(17900f, 700f), startX = 17700f, patrolRange = 1000f),
                Enemy(id = 530, position = Offset(18700f, 700f), startX = 18500f, patrolRange = 1000f),
                Enemy(id = 531, position = Offset(19600f, 700f), startX = 19400f, patrolRange = 1000f),
                Enemy(id = 532, position = Offset(20500f, 500f), startX = 20300f, patrolRange = 600f),
                Enemy(id = 533, position = Offset(21400f, 350f), startX = 21200f, patrolRange = 600f),
                Enemy(id = 534, position = Offset(22200f, 700f), startX = 22000f, patrolRange = 600f),
                // Final Ambush
                Enemy(id = 535, position = Offset(23100f, 750f), startX = 23000f, patrolRange = 900f),
                Enemy(id = 536, position = Offset(23300f, 750f), startX = 23000f, patrolRange = 900f),
                Enemy(id = 537, position = Offset(23500f, 750f), startX = 23000f, patrolRange = 900f),
                Enemy(id = 538, position = Offset(23700f, 750f), startX = 23000f, patrolRange = 900f),
                Enemy(id = 539, position = Offset(23900f, 750f), startX = 23000f, patrolRange = 900f)
            ),
            pickups = listOf(
                WeaponPickup(5001, Offset(2500f, 300f), Weapon.RAILGUN),
                WeaponPickup(5002, Offset(21850f, 250f), Weapon.SNIPER),
                WeaponPickup(5003, Offset(23800f, 800f), Weapon.RAPID)
            ),
            healthPacks = listOf(
                HealthPack(5101, Offset(4500f, 750f)),
                HealthPack(5102, Offset(10500f, 350f)),
                HealthPack(5103, Offset(17000f, 750f)),
                HealthPack(5104, Offset(23500f, 800f))
            )
        ),
        // Level 6: RAINBOW DASH (SECRET SPEEDRUN)
        Level(
            id = 6,
            name = "Rainbow Dash",
            levelWidth = 15000f,
            platforms = listOf(
                Platform(0f, 800f, 800f, 100f),
                Platform(1000f, 650f, 200f, 40f),
                Platform(1400f, 500f, 200f, 40f),
                Platform(1800f, 350f, 200f, 40f),
                Platform(2200f, 200f, 200f, 40f),
                Platform(2800f, 200f, 600f, 40f), // High flat
                Platform(3800f, 400f, 300f, 40f),
                Platform(4500f, 600f, 300f, 40f),
                Platform(5200f, 800f, 1000f, 100f), // Checkpoint-ish
                Platform(6500f, 650f, 100f, 20f),
                Platform(6800f, 500f, 100f, 20f),
                Platform(7100f, 350f, 100f, 20f),
                Platform(7400f, 200f, 100f, 20f),
                Platform(7700f, 350f, 100f, 20f),
                Platform(8000f, 500f, 100f, 20f),
                Platform(8300f, 650f, 100f, 20f),
                Platform(8800f, 800f, 1200f, 100f),
                Platform(10400f, 600f, 400f, 40f),
                Platform(11200f, 400f, 400f, 40f),
                Platform(12000f, 200f, 400f, 40f),
                Platform(12800f, 400f, 400f, 40f),
                Platform(13600f, 750f, 800f, 150f) // End
            ),
            enemies = emptyList(), // No enemies in the speedrun level
            pickups = listOf(
                WeaponPickup(6001, Offset(3000f, 100f), Weapon.RAPID)
            ),
            healthPacks = listOf(
                HealthPack(6101, Offset(5300f, 750f)),
                HealthPack(6102, Offset(8900f, 750f))
            )
        )
    )

    fun getLevel(index: Int): Level {
        return levels.getOrElse(index) { levels.first() }
    }
}
