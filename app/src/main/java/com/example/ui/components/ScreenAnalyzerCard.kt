package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated

@Composable
fun ScreenAnalyzerCard(
    currentScreenshot: Bitmap?,
    isGenerating: Boolean,
    onScreenshotChange: (Bitmap?) -> Unit,
    onAnalyzeScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Zero-permission Android Photo Picker contract per Play Policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                @Suppress("DEPRECATION")
                val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                onScreenshotChange(bitmap)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceElevated,
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Visibility,
                        contentDescription = "Screen",
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE SCREEN SHARE & VISION ANALYZER",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberCyan,
                        letterSpacing = 0.5.sp
                    )
                }

                if (currentScreenshot != null) {
                    Text(
                        text = "Screen Connected",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Screen Preview Box or Empty Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(SurfaceDark)
                    .border(1.dp, if (currentScreenshot != null) CyberCyan.copy(alpha = 0.5f) else SurfaceBorder, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (currentScreenshot != null) {
                    Image(
                        bitmap = currentScreenshot.asImageBitmap(),
                        contentDescription = "Craftland Screen",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Cyber HUD Scan Overlay
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        CyberCyan.copy(alpha = 0.15f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.7f)
                                    )
                                )
                            )
                    )

                    // HUD Reticle Overlay
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "🔴 LIVE FEED • 60 FPS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = FlameOrange
                            )
                            Text(
                                text = "GEMINI MULTIMODAL ACTIVE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        }

                        Text(
                            text = "Analyzing inventory bar & block layout...",
                            fontSize = 10.sp,
                            color = Color.White
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Capture",
                            tint = CyberCyan.copy(alpha = 0.7f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Aapki Craftland Screen Share Karein",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Free Fire Craftland editor ka screenshot upload karein ya test preset select karein",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Preset Screenshots Row
            Text(
                text = "Quick Test Editor Screens:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SampleScreenChip(
                    title = "🎯 1v1 Rush Screen",
                    onClick = {
                        onScreenshotChange(generateSampleEditorBitmap("1v1 M1887 Rush Arena", "Clash Squad"))
                    }
                )
                SampleScreenChip(
                    title = "🧗 Parkour Editor",
                    onClick = {
                        onScreenshotChange(generateSampleEditorBitmap("Parkour Stage 2 Jumps", "Parkour"))
                    }
                )
                SampleScreenChip(
                    title = "⚠️ Flawed Spawn Screen",
                    onClick = {
                        onScreenshotChange(generateSampleEditorBitmap("Unbalanced Spawns Hazard", "4v4 TDM"))
                    }
                )
                SampleScreenChip(
                    title = "🌃 Cyberpunk Neon Sky",
                    onClick = {
                        onScreenshotChange(generateSampleEditorBitmap("Neon Pillars Setup", "Theme Check"))
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("upload_screenshot_button"),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Upload", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Upload Photo", fontSize = 12.sp)
                }

                ElevatedButton(
                    onClick = onAnalyzeScreen,
                    enabled = !isGenerating,
                    modifier = Modifier
                        .weight(1.3f)
                        .height(44.dp)
                        .testTag("scan_screen_button"),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = if (currentScreenshot != null) FlameOrange else CyberCyan,
                        contentColor = Color.Black
                    )
                ) {
                    Icon(Icons.Default.CenterFocusStrong, contentDescription = "Scan", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isGenerating) "Analyzing..." else "Scan Screen with AI",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SampleScreenChip(
    title: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF161F33))
            .border(1.dp, SurfaceBorder, RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Generates an authentic simulation of a Free Fire Craftland editor screen
 * with grid coordinates, container blocks, inventory bar, and compass.
 */
fun generateSampleEditorBitmap(title: String, mode: String): Bitmap {
    val width = 640
    val height = 360
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // 1. Terrain / Sky background
    val bgPaint = Paint().apply { color = android.graphics.Color.parseColor("#1B2232") }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    // 2. Editor 3D Grid Lines
    val gridPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#2A364F")
        strokeWidth = 2f
    }
    for (i in 0..width step 40) {
        canvas.drawLine(i.toFloat(), 40f, i.toFloat(), (height - 60).toFloat(), gridPaint)
    }
    for (j in 40..(height - 60) step 30) {
        canvas.drawLine(0f, j.toFloat(), width.toFloat(), j.toFloat(), gridPaint)
    }

    // 3. Blocks in the scene
    val containerPaint = Paint().apply { color = android.graphics.Color.parseColor("#37474F") }
    val orangePaint = Paint().apply { color = android.graphics.Color.parseColor("#FF6D00") }
    val cyanPaint = Paint().apply { color = android.graphics.Color.parseColor("#00E5FF") }
    val greenPaint = Paint().apply { color = android.graphics.Color.parseColor("#00E676") }

    // Left Container
    canvas.drawRect(RectF(140f, 130f, 220f, 210f), containerPaint)
    // Right Container
    canvas.drawRect(RectF(420f, 130f, 500f, 210f), containerPaint)
    // Mid Gloo Wall
    canvas.drawRect(RectF(280f, 160f, 360f, 190f), orangePaint)
    // Spawns
    canvas.drawCircle(180f, 70f, 18f, cyanPaint)
    canvas.drawCircle(460f, 270f, 18f, orangePaint)

    // 4. Editor HUD & Inventory Bar at Bottom
    val barPaint = Paint().apply { color = android.graphics.Color.parseColor("#0D111A") }
    canvas.drawRect(0f, (height - 50).toFloat(), width.toFloat(), height.toFloat(), barPaint)

    val textPaint = Paint().apply {
        color = android.graphics.Color.WHITE
        textSize = 18f
        isFakeBoldText = true
    }
    canvas.drawText("Free Fire Craftland Editor [$mode]", 20f, 30f, textPaint)

    val labelPaint = Paint().apply {
        color = android.graphics.Color.parseColor("#00E5FF")
        textSize = 14f
    }
    canvas.drawText("Scene: $title  |  Inventory: [Containers] [Walls] [Spawns] [Props]", 20f, (height - 20).toFloat(), labelPaint)

    return bitmap
}
