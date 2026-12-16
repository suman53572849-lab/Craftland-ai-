package com.example.ui.components

import android.app.Activity
import android.os.Build
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameMode
import com.example.data.MapTheme
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceElevated

@Composable
fun CraftlandTopBar(
    currentGameMode: GameMode,
    currentTheme: MapTheme,
    autoSpeakEnabled: Boolean,
    isSpeaking: Boolean,
    onGameModeChange: (GameMode) -> Unit,
    onThemeChange: (MapTheme) -> Unit,
    onToggleAutoSpeak: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showModeMenu by remember { mutableStateOf(false) }
    var showThemeMenu by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Title & Live Screen Status
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .scale(if (isSpeaking) pulseScale else 1f)
                            .clip(CircleShape)
                            .background(if (isSpeaking) NeonGreen else CyberCyan)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "CRAFTLAND",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = CyberCyan,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AI",
                                fontWeight = FontWeight.Black,
                                fontSize = 17.sp,
                                color = FlameOrange,
                                letterSpacing = 1.sp
                            )
                        }
                        Text(
                            text = if (isSpeaking) "Live Voice Guidance Active" else "Screen & Map Assistant",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Actions: Voice Toggle & Picture-in-Picture
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Voice Guidance Toggle
                    IconButton(
                        onClick = onToggleAutoSpeak,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("voice_guidance_button")
                    ) {
                        Icon(
                            imageVector = if (autoSpeakEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                            contentDescription = "Toggle Voice Guidance",
                            tint = if (autoSpeakEnabled) NeonGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Picture-in-Picture (Play Free Fire + Craftland AI side-by-side)
                    IconButton(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                (context as? Activity)?.enterPictureInPictureMode()
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("pip_mode_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureInPicture,
                            contentDescription = "Picture in Picture Mode",
                            tint = CyberCyan
                        )
                    }
                }
            }

            // Quick Filters / Dropdowns
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Game Mode Selector Chip
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceElevated)
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(8.dp))
                            .clickable { showModeMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("game_mode_chip"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = currentGameMode.icon, fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentGameMode.displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DropdownMenu(
                        expanded = showModeMenu,
                        onDismissRequest = { showModeMenu = false },
                        modifier = Modifier.background(SurfaceElevated)
                    ) {
                        GameMode.values().forEach { mode ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(text = mode.icon, fontSize = 14.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = mode.displayName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            Text(text = mode.tag, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                },
                                onClick = {
                                    onGameModeChange(mode)
                                    showModeMenu = false
                                }
                            )
                        }
                    }
                }

                // Theme Selector Chip
                Box {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceElevated)
                            .border(1.dp, currentTheme.primaryColor.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .clickable { showThemeMenu = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("theme_chip"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(currentTheme.primaryColor)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentTheme.displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = currentTheme.primaryColor
                        )
                    }

                    DropdownMenu(
                        expanded = showThemeMenu,
                        onDismissRequest = { showThemeMenu = false },
                        modifier = Modifier.background(SurfaceElevated)
                    ) {
                        MapTheme.values().forEach { theme ->
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(theme.primaryColor)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = theme.displayName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                            Text(text = theme.vibe, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                },
                                onClick = {
                                    onThemeChange(theme)
                                    showThemeMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
