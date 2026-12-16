package com.example.data

import androidx.compose.ui.graphics.Color

enum class GameMode(val displayName: String, val icon: String, val tag: String) {
    CLASH_SQUAD_1V1("1v1 Clash Squad", "🎯", "Fast Rush & One-Tap"),
    CLASH_SQUAD_4V4("4v4 Clash Squad TDM", "⚔️", "Team Fight & Lanes"),
    PARKOUR_RUSH("Parkour Rush", "🧗", "Jumps & Bounce Pads"),
    ZOMBIE_SURVIVAL("Zombie Survival", "🧟", "Choke Points & Bunker"),
    SNIPER_ARENA("Sniper Sky Arena", "🔭", "Elevated High-Ground"),
    FUN_RACE("Fun Obstacle Race", "🏎️", "Speed Boosts & Traps")
}

enum class MapTheme(val displayName: String, val primaryColor: Color, val skybox: String, val vibe: String) {
    NEON_CYBERPUNK("Neon Cyberpunk", Color(0xFF00E5FF), "Night City Neon Sky", "Glowing neon pillars, dark asphalt, cyber blue & purple"),
    DESERT_RUINS("Desert Ruins", Color(0xFFFFB300), "Kalahari Scorching Sun", "Sandstone barricades, ruined columns, warm amber glow"),
    SKY_ARENA("Sky Arena", Color(0xFF40C4FF), "Floating Cloud Horizon", "Airborne floating blocks, launch pads, electric fences"),
    HAUNTED_MAZE("Haunted Maze", Color(0xFFB388FF), "Midnight Fog & Mist", "Dim lanterns, maze barriers, spooky shadows"),
    WINTER_WONDERLAND("Winter Ice Fortress", Color(0xFF80DEEA), "Snowfall Blizzard", "Ice blocks, frosted containers, snow cover"),
    INDUSTRIAL_OUTPOST("Industrial Outpost", Color(0xFFFF7043), "Sunset Overcast", "Rust containers, hazard stripes, crane towers")
}

enum class ObjectCategory(val title: String) {
    SPAWN("Spawn Points"),
    COVER("Cover & Walls"),
    ELEVATION("High Ground & Jumps"),
    TACTICAL("Interactive & Supply"),
    THEME("Theme & Props")
}

enum class ObjectType(
    val title: String,
    val shortCode: String,
    val category: ObjectCategory,
    val iconEmoji: String,
    val defaultColor: Color,
    val isSolid: Boolean,
    val description: String
) {
    SPAWN_A("Blue Spawn (Team 1)", "SP-A", ObjectCategory.SPAWN, "🔵", Color(0xFF00E5FF), false, "Blue team start location"),
    SPAWN_B("Red Spawn (Team 2)", "SP-B", ObjectCategory.SPAWN, "🔴", Color(0xFFFF3D00), false, "Red team start location"),
    CONTAINER("Cargo Container", "CONT", ObjectCategory.COVER, "📦", Color(0xFF37474F), true, "Tall full-body impenetrable cover"),
    GLOO_WALL("Concrete Wall", "WALL", ObjectCategory.COVER, "🧱", Color(0xFF78909C), true, "Medium height tactical wall"),
    WOOD_CRATE("Wooden Boxes", "CRAT", ObjectCategory.COVER, "🪵", Color(0xFF8D6E63), true, "Low crouch cover / headshot peek"),
    TOWER("Sniper Tower", "TOWR", ObjectCategory.ELEVATION, "🗼", Color(0xFF651FFF), true, "High ground vantage point"),
    BOUNCE_PAD("Bounce Jump Pad", "BOUN", ObjectCategory.ELEVATION, "🌀", Color(0xFF00E676), false, "Super jump launcher trigger"),
    SPEED_PAD("Speed Booster", "SPED", ObjectCategory.ELEVATION, "⚡", Color(0xFFFFD600), false, "Movement acceleration strip"),
    WEAPON_SHOP("Vending Store", "SHOP", ObjectCategory.TACTICAL, "🛒", Color(0xFFFF9100), true, "Weapon purchase kiosk"),
    AMMO_SUPPLY("Ammo Drop", "AMMO", ObjectCategory.TACTICAL, "💼", Color(0xFF26C6DA), false, "Instant refill station"),
    EXPLOSIVE_BARREL("Explosive Barrel", "BOOM", ObjectCategory.TACTICAL, "💥", Color(0xFFD50000), true, "Destructible hazard with splash damage"),
    NEON_PILLAR("Neon Light Pillar", "NEON", ObjectCategory.THEME, "💡", Color(0xFFE040FB), false, "Glowing decorative cyber prop"),
    ELECTRIC_FENCE("Electric Barrier", "FENC", ObjectCategory.THEME, "⚠️", Color(0xFFFF5252), true, "Map border danger zone")
}

data class PlacedObject(
    val id: String,
    val type: ObjectType,
    val x: Int,
    val y: Int,
    val rotation: Int = 0 // 0, 90, 180, 270 degrees
)

data class CraftlandSettings(
    val roundTimeSeconds: Int = 180,
    val roundsToWin: Int = 7,
    val maxHp: Int = 200,
    val maxEp: Int = 200,
    val infiniteAmmo: Boolean = true,
    val infiniteGlooWall: Boolean = true,
    val jumpHeightPercent: Int = 100,
    val movementSpeedPercent: Int = 100,
    val fallDamage: Boolean = false,
    val weaponPreset: String = "M1887 + Desert Eagle (Pro 1v1)",
    val zoneShrinkDelaySeconds: Int = 60,
    val coinPerRound: Int = 9999
)

data class MapBlueprint(
    val id: String,
    val name: String,
    val gameMode: GameMode,
    val theme: MapTheme,
    val gridSize: Int = 14,
    val objects: List<PlacedObject> = emptyList(),
    val settings: CraftlandSettings = CraftlandSettings(),
    val mapCode: String = "#FF-CRFT-${(1000..9999).random()}-${(100..999).random()}",
    val description: String = ""
)

data class ChatMessage(
    val id: String,
    val sender: String, // "user", "ai", "system"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val stepLabel: String? = null,
    val suggestedAction: String? = null,
    val imageBase64: String? = null
)

data class BalanceAudit(
    val symmetryScore: Int,
    val coverDensityScore: Int,
    val highGroundBalance: String,
    val spawnDistanceTiles: Double,
    val warnings: List<String>,
    val tips: List<String>
)
