package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CraftlandSettings
import com.example.data.MapBlueprint
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated

@Composable
fun SettingsGeneratorCard(
    blueprint: MapBlueprint,
    onSettingsChange: (CraftlandSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings = blueprint.settings
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceDark)
            .verticalScroll(scrollState)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CRAFTLAND ROOM CONFIG",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    color = CyberCyan,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Free Fire custom room settings recommended for ${blueprint.gameMode.displayName}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = "Config",
                tint = FlameOrange,
                modifier = Modifier.size(20.dp)
            )
        }

        // 1. HP & EP Settings Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "HEALTH & ENERGY (HP / EP)", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CyberCyan)
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("200 HP (Standard)", settings.maxHp == 200) {
                        onSettingsChange(settings.copy(maxHp = 200))
                    }
                    ChoiceChip("500 HP (Heavy)", settings.maxHp == 500) {
                        onSettingsChange(settings.copy(maxHp = 500))
                    }
                }
            }
        }

        // 2. Ammo & Gloo Wall Toggles Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "COMBAT MODIFIERS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CyberCyan)
                Spacer(modifier = Modifier.height(6.dp))

                SettingToggleRow(
                    title = "Infinite Ammo (Unlimited Bullets)",
                    description = "Recommended for 1v1 practice & TDM rush",
                    isChecked = settings.infiniteAmmo,
                    onCheckedChange = { onSettingsChange(settings.copy(infiniteAmmo = it)) }
                )

                SettingToggleRow(
                    title = "Infinite Gloo Wall",
                    description = "Unlimited cover placement during rush",
                    isChecked = settings.infiniteGlooWall,
                    onCheckedChange = { onSettingsChange(settings.copy(infiniteGlooWall = it)) }
                )

                SettingToggleRow(
                    title = "Fall Damage",
                    description = "Enable damage when jumping from high towers",
                    isChecked = settings.fallDamage,
                    onCheckedChange = { onSettingsChange(settings.copy(fallDamage = it)) }
                )
            }
        }

        // 3. Movement & Jump Boost
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "MOVEMENT & PHYSICS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CyberCyan)
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Jump Height Modifier:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("100% (Normal)", settings.jumpHeightPercent == 100) {
                        onSettingsChange(settings.copy(jumpHeightPercent = 100))
                    }
                    ChoiceChip("200% (Super Jump)", settings.jumpHeightPercent == 200) {
                        onSettingsChange(settings.copy(jumpHeightPercent = 200))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(text = "Movement Speed Modifier:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("100% (Default)", settings.movementSpeedPercent == 100) {
                        onSettingsChange(settings.copy(movementSpeedPercent = 100))
                    }
                    ChoiceChip("125% (Fast Rush)", settings.movementSpeedPercent == 125) {
                        onSettingsChange(settings.copy(movementSpeedPercent = 125))
                    }
                    ChoiceChip("150% (Flash)", settings.movementSpeedPercent == 150) {
                        onSettingsChange(settings.copy(movementSpeedPercent = 150))
                    }
                }
            }
        }

        // 4. Weapon Preset & Round Time
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = SurfaceElevated,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "ROUND & STORE SETUP", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = CyberCyan)
                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "Round Duration:", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip("120s (Fast)", settings.roundTimeSeconds == 120) {
                        onSettingsChange(settings.copy(roundTimeSeconds = 120))
                    }
                    ChoiceChip("180s (Standard)", settings.roundTimeSeconds == 180) {
                        onSettingsChange(settings.copy(roundTimeSeconds = 180))
                    }
                    ChoiceChip("300s (Extended)", settings.roundTimeSeconds == 300) {
                        onSettingsChange(settings.copy(roundTimeSeconds = 300))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(text = "Weapon Preset: ${settings.weaponPreset}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = FlameOrange)
            }
        }

        // Copy Room Settings Button
        ElevatedButton(
            onClick = {
                val formattedText = """
                    🔥 FREE FIRE CRAFTLAND ROOM RULES 🔥
                    Map: ${blueprint.name}
                    Code: ${blueprint.mapCode}
                    Mode: ${blueprint.gameMode.displayName}
                    Theme: ${blueprint.theme.displayName}
                    
                    ⚙️ Settings:
                    • Round Time: ${settings.roundTimeSeconds}s (${settings.roundsToWin} rounds to win)
                    • HP / EP: ${settings.maxHp} / ${settings.maxEp}
                    • Infinite Ammo: ${if (settings.infiniteAmmo) "YES (Unlimited)" else "NO"}
                    • Infinite Gloo Wall: ${if (settings.infiniteGlooWall) "YES" else "NO"}
                    • Jump Height: ${settings.jumpHeightPercent}%
                    • Movement Speed: ${settings.movementSpeedPercent}%
                    • Fall Damage: ${if (settings.fallDamage) "YES" else "NO"}
                    • Weapon Preset: ${settings.weaponPreset}
                    • Coins per round: ${settings.coinPerRound}
                """.trimIndent()

                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Craftland Settings", formattedText)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(context, "Craftland Room Settings Copied!", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("copy_room_settings_button"),
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = FlameOrange,
                contentColor = Color.Black
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Copy Room Rules to Clipboard", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
fun SettingToggleRow(
    title: String,
    description: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Switch(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CyberCyan,
                checkedTrackColor = CyberCyan.copy(alpha = 0.3f),
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = SurfaceDark
            )
        )
    }
}

@Composable
fun ChoiceChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) CyberCyan.copy(alpha = 0.2f) else SurfaceDark)
            .border(1.dp, if (isSelected) CyberCyan else SurfaceBorder, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) CyberCyan else MaterialTheme.colorScheme.onSurface
        )
    }
}
