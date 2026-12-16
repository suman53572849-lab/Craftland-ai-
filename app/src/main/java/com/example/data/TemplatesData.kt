package com.example.data

import java.util.UUID

object TemplatesData {

    val proTemplates: List<MapBlueprint> = listOf(
        // 1. Pro 1v1 M1887 Rush Arena
        MapBlueprint(
            id = "template_1v1_rush",
            name = "Pro 1v1 M1887 Rush Arena",
            gameMode = GameMode.CLASH_SQUAD_1V1,
            theme = MapTheme.NEON_CYBERPUNK,
            gridSize = 14,
            description = "Perfect symmetrical layout designed for competitive 1v1 shotgun & Desert Eagle fights. Equal distance, balanced gloo wall peeks, and zero blind spots.",
            mapCode = "#FF-CRFT-8812-901",
            settings = CraftlandSettings(
                roundTimeSeconds = 120,
                roundsToWin = 7,
                maxHp = 200,
                maxEp = 200,
                infiniteAmmo = true,
                infiniteGlooWall = true,
                jumpHeightPercent = 100,
                movementSpeedPercent = 100,
                fallDamage = false,
                weaponPreset = "M1887 + Desert Eagle (Shotgun Only)",
                coinPerRound = 9999
            ),
            objects = listOf(
                // Team Spawns
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 6, 1),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 7, 1),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 6, 12),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 7, 12),
                // Left Flank Containers
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 3, 3),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 3, 4),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 3, 9),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 3, 10),
                // Right Flank Containers
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 10, 3),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 10, 4),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 10, 9),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 10, 10),
                // Center Mid Cover & Peeks
                PlacedObject(UUID.randomUUID().toString(), ObjectType.GLOO_WALL, 5, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WOOD_CRATE, 6, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WOOD_CRATE, 7, 7),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.GLOO_WALL, 8, 7),
                // Decorative Neon Pillars
                PlacedObject(UUID.randomUUID().toString(), ObjectType.NEON_PILLAR, 1, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.NEON_PILLAR, 12, 7)
            )
        ),

        // 2. Cyberpunk Clash Squad 4v4 TDM
        MapBlueprint(
            id = "template_4v4_cyberpunk",
            name = "Cyberpunk Clash Squad 4v4",
            gameMode = GameMode.CLASH_SQUAD_4V4,
            theme = MapTheme.NEON_CYBERPUNK,
            gridSize = 14,
            description = "Three-lane competitive TDM arena with high-ground vantage towers, mid courtyard control, and tactical supply stations.",
            mapCode = "#FF-CRFT-4491-302",
            settings = CraftlandSettings(
                roundTimeSeconds = 180,
                roundsToWin = 7,
                maxHp = 200,
                maxEp = 200,
                infiniteAmmo = false,
                infiniteGlooWall = false,
                jumpHeightPercent = 100,
                movementSpeedPercent = 100,
                fallDamage = true,
                weaponPreset = "Custom Room Store (UMP, M1887, Woodpecker, AWM)",
                coinPerRound = 1500
            ),
            objects = listOf(
                // Team A Spawns (Blue)
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 5, 0),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 6, 0),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 7, 0),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 8, 0),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WEAPON_SHOP, 4, 1),
                // Team B Spawns (Red)
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 5, 13),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 6, 13),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 7, 13),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 8, 13),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WEAPON_SHOP, 9, 12),
                // Mid Courtyard & Towers
                PlacedObject(UUID.randomUUID().toString(), ObjectType.TOWER, 6, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.TOWER, 7, 7),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.AMMO_SUPPLY, 6, 7),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.AMMO_SUPPLY, 7, 6),
                // Flank Barriers
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 2, 4),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 2, 9),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 11, 4),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 11, 9),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.GLOO_WALL, 4, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.GLOO_WALL, 9, 7)
            )
        ),

        // 3. Ultimate Parkour Rush 2.0
        MapBlueprint(
            id = "template_parkour_rush",
            name = "Ultimate Parkour Rush 2.0",
            gameMode = GameMode.PARKOUR_RUSH,
            theme = MapTheme.SKY_ARENA,
            gridSize = 14,
            description = "Adrenaline-fueled obstacle race across sky platforms, super jump bounce pads, and speed boosters leading to the final victory pedestal.",
            mapCode = "#FF-CRFT-7723-518",
            settings = CraftlandSettings(
                roundTimeSeconds = 300,
                roundsToWin = 1,
                maxHp = 500,
                maxEp = 200,
                infiniteAmmo = false,
                infiniteGlooWall = false,
                jumpHeightPercent = 200,
                movementSpeedPercent = 120,
                fallDamage = false,
                weaponPreset = "No Weapons (Pure Parkour)",
                coinPerRound = 0
            ),
            objects = listOf(
                // Start Line
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 1, 12),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 2, 12),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPEED_PAD, 1, 11),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPEED_PAD, 2, 11),
                // Stage 1: Crate Jumps
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WOOD_CRATE, 2, 9),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WOOD_CRATE, 3, 7),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.BOUNCE_PAD, 4, 6),
                // Stage 2: Elevated Container Launch
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 6, 4),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.BOUNCE_PAD, 7, 4),
                // Stage 3: Zig-zag Mid Blocks
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WOOD_CRATE, 9, 5),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPEED_PAD, 10, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.BOUNCE_PAD, 11, 7),
                // Stage 4: Finish Tower
                PlacedObject(UUID.randomUUID().toString(), ObjectType.TOWER, 12, 2),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.NEON_PILLAR, 12, 1)
            )
        ),

        // 4. Zombie Apocalypse Outpost
        MapBlueprint(
            id = "template_zombie_outpost",
            name = "Zombie Outpost Defense",
            gameMode = GameMode.ZOMBIE_SURVIVAL,
            theme = MapTheme.HAUNTED_MAZE,
            gridSize = 14,
            description = "Hold the central fortified bunker against waves of infected. Narrow choke points, defensive barricades, and explosive traps.",
            mapCode = "#FF-CRFT-3319-440",
            settings = CraftlandSettings(
                roundTimeSeconds = 240,
                roundsToWin = 3,
                maxHp = 250,
                maxEp = 250,
                infiniteAmmo = false,
                infiniteGlooWall = true,
                jumpHeightPercent = 100,
                movementSpeedPercent = 100,
                fallDamage = false,
                weaponPreset = "Shotguns & LMG Heavy Weapons",
                coinPerRound = 3000
            ),
            objects = listOf(
                // Human Bunker Center
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 6, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_A, 7, 6),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.AMMO_SUPPLY, 6, 7),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.WEAPON_SHOP, 7, 7),
                // Bunker Barricades
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 5, 5),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.GLOO_WALL, 6, 5),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 8, 5),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 5, 8),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.GLOO_WALL, 7, 8),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.CONTAINER, 8, 8),
                // Perimeter Explosives
                PlacedObject(UUID.randomUUID().toString(), ObjectType.EXPLOSIVE_BARREL, 3, 3),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.EXPLOSIVE_BARREL, 10, 3),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.EXPLOSIVE_BARREL, 3, 10),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.EXPLOSIVE_BARREL, 10, 10),
                // Zombie Spawn Points
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 1, 1),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 12, 1),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 1, 12),
                PlacedObject(UUID.randomUUID().toString(), ObjectType.SPAWN_B, 12, 12)
            )
        )
    )
}
