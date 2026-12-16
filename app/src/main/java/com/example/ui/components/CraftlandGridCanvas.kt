package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BalanceAudit
import com.example.data.MapBlueprint
import com.example.data.ObjectCategory
import com.example.data.ObjectType
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.HazardRed
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated

@Composable
fun CraftlandGridCanvas(
    blueprint: MapBlueprint,
    selectedTool: ObjectType,
    isEraserActive: Boolean,
    balanceAudit: BalanceAudit,
    onCellClick: (Int, Int) -> Unit,
    onToolSelect: (ObjectType) -> Unit,
    onToggleEraser: () -> Unit,
    onClearGrid: () -> Unit,
    onSendToAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var selectedCategory by remember { mutableStateOf(ObjectCategory.COVER) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(12.dp)
    ) {
        // 1. Balance Radar Bar
        BalanceScoreHeader(
            balanceAudit = balanceAudit,
            onSendToAi = onSendToAi
        )

        Spacer(modifier = Modifier.height(10.dp))

        // 2. Interactive Grid Canvas
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(12.dp))
                .border(1.5.dp, SurfaceBorder, RoundedCornerShape(12.dp)),
            color = SurfaceDark
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val gridSize = blueprint.gridSize
                val cellSize = maxWidth / gridSize

                Column(modifier = Modifier.fillMaxSize()) {
                    for (row in 0 until gridSize) {
                        Row(modifier = Modifier.weight(1f)) {
                            for (col in 0 until gridSize) {
                                val placed = blueprint.objects.find { it.x == col && it.y == row }
                                val isMidLine = row == gridSize / 2

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .border(
                                            width = if (isMidLine) 1.dp else 0.5.dp,
                                            color = if (isMidLine) CyberCyan.copy(alpha = 0.4f) else SurfaceBorder.copy(alpha = 0.5f)
                                        )
                                        .background(
                                            when {
                                                placed != null -> placed.type.defaultColor.copy(alpha = 0.35f)
                                                (row + col) % 2 == 0 -> Color(0xFF101624)
                                                else -> Color(0xFF0C101A)
                                            }
                                        )
                                        .clickable { onCellClick(col, row) }
                                        .testTag("grid_cell_${col}_$row"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (placed != null) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = placed.type.iconEmoji,
                                                fontSize = 13.sp
                                            )
                                            Text(
                                                text = placed.type.shortCode,
                                                fontSize = 7.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = placed.type.defaultColor
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Category Selector Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ObjectCategory.values().forEach { cat ->
                val isSelected = cat == selectedCategory && !isEraserActive
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) CyberCyan.copy(alpha = 0.2f) else SurfaceElevated)
                        .border(1.dp, if (isSelected) CyberCyan else SurfaceBorder, RoundedCornerShape(8.dp))
                        .clickable {
                            selectedCategory = cat
                            if (isEraserActive) onToggleEraser()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = cat.title,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) CyberCyan else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Eraser Tool Button
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isEraserActive) HazardRed.copy(alpha = 0.25f) else SurfaceElevated)
                    .border(1.dp, if (isEraserActive) HazardRed else SurfaceBorder, RoundedCornerShape(8.dp))
                    .clickable { onToggleEraser() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
                    .testTag("eraser_tool_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eraser",
                        tint = if (isEraserActive) HazardRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Eraser",
                        fontSize = 12.sp,
                        fontWeight = if (isEraserActive) FontWeight.Bold else FontWeight.Normal,
                        color = if (isEraserActive) HazardRed else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 4. Object Palette for Selected Category
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val availableTools = ObjectType.values().filter { it.category == selectedCategory }
            availableTools.forEach { tool ->
                val isSelected = !isEraserActive && tool == selectedTool

                Box(
                    modifier = Modifier
                        .width(100.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) tool.defaultColor.copy(alpha = 0.2f) else SurfaceElevated)
                        .border(1.5.dp, if (isSelected) tool.defaultColor else SurfaceBorder, RoundedCornerShape(10.dp))
                        .clickable { onToolSelect(tool) }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("tool_${tool.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = tool.iconEmoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tool.title,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Grid Actions (Clear & Ask AI)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onClearGrid,
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .testTag("clear_grid_button"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clear Grid", fontSize = 13.sp)
            }

            ElevatedButton(
                onClick = onSendToAi,
                modifier = Modifier
                    .weight(1.5f)
                    .height(46.dp)
                    .testTag("audit_with_ai_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.elevatedButtonColors(
                    containerColor = CyberCyan,
                    contentColor = Color.Black
                )
            ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("AI Blueprint Audit", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun BalanceScoreHeader(
    balanceAudit: BalanceAudit,
    onSendToAi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceElevated,
        shape = RoundedCornerShape(10.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MAP BALANCE RADAR",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = CyberCyan,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "${balanceAudit.symmetryScore}% Symmetry",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (balanceAudit.symmetryScore >= 80) NeonGreen else FlameOrange
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScoreBadge(
                    label = "Cover Density",
                    value = "${balanceAudit.coverDensityScore}%",
                    isGood = balanceAudit.coverDensityScore >= 70,
                    modifier = Modifier.weight(1f)
                )
                ScoreBadge(
                    label = "Spawn Distance",
                    value = if (balanceAudit.spawnDistanceTiles > 0) "${String.format("%.1f", balanceAudit.spawnDistanceTiles)} Tiles" else "N/A",
                    isGood = balanceAudit.spawnDistanceTiles in 6.0..14.0,
                    modifier = Modifier.weight(1f)
                )
                ScoreBadge(
                    label = "High Ground",
                    value = if (balanceAudit.highGroundBalance.startsWith("Perfect")) "Equal" else "Biased",
                    isGood = balanceAudit.highGroundBalance.startsWith("Perfect") || balanceAudit.highGroundBalance.startsWith("Even"),
                    modifier = Modifier.weight(1f)
                )
            }

            if (balanceAudit.warnings.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = FlameOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = balanceAudit.warnings.first(),
                        fontSize = 11.sp,
                        color = FlameOrange,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun ScoreBadge(
    label: String,
    value: String,
    isGood: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFF0F1420))
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = value,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isGood) NeonGreen else FlameOrange
            )
        }
    }
}
