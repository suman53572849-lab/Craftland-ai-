package com.example

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.ActiveTab
import com.example.ui.components.CraftlandGridCanvas
import com.example.ui.components.CraftlandTopBar
import com.example.ui.components.HinglishChatPane
import com.example.ui.components.ScreenAnalyzerCard
import com.example.ui.components.SettingsGeneratorCard
import com.example.ui.components.TemplatesSheet
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.FlameOrange
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.util.configureAppCheck
import com.example.viewmodel.CraftlandViewModel

class MainActivity : ComponentActivity() {

    private var isInPipMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check initialization with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val viewModel: CraftlandViewModel = viewModel {
                    CraftlandViewModel(applicationContext)
                }

                if (isInPipMode) {
                    PipCompactHud(viewModel = viewModel)
                } else {
                    CraftlandAppRoot(viewModel = viewModel)
                }
            }
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }
}

@Composable
fun CraftlandAppRoot(viewModel: CraftlandViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()
    val blueprint by viewModel.currentBlueprint.collectAsState()
    val selectedTool by viewModel.selectedTool.collectAsState()
    val isEraserActive by viewModel.isEraserActive.collectAsState()
    val currentScreenshot by viewModel.currentScreenshot.collectAsState()
    val messages by viewModel.chatMessages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val streamingText by viewModel.streamingText.collectAsState()
    val balanceAudit by viewModel.balanceAudit.collectAsState()
    val autoSpeakEnabled by viewModel.autoSpeakEnabled.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        topBar = {
            CraftlandTopBar(
                currentGameMode = blueprint.gameMode,
                currentTheme = blueprint.theme,
                autoSpeakEnabled = autoSpeakEnabled,
                isSpeaking = isSpeaking,
                onGameModeChange = { viewModel.updateGameMode(it) },
                onThemeChange = { viewModel.updateTheme(it) },
                onToggleAutoSpeak = { viewModel.toggleAutoSpeak() }
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.navigationBarsPadding(),
                containerColor = SurfaceElevated,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                NavigationBarItem(
                    selected = activeTab == ActiveTab.AI_LIVE,
                    onClick = { viewModel.setActiveTab(ActiveTab.AI_LIVE) },
                    icon = { Icon(Icons.Default.SmartToy, contentDescription = "Live AI") },
                    label = { Text("Live AI", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyberCyan,
                        indicatorColor = CyberCyan,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("tab_ai_live")
                )

                NavigationBarItem(
                    selected = activeTab == ActiveTab.STUDIO,
                    onClick = { viewModel.setActiveTab(ActiveTab.STUDIO) },
                    icon = { Icon(Icons.Default.GridOn, contentDescription = "Studio") },
                    label = { Text("Studio Grid", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyberCyan,
                        indicatorColor = CyberCyan,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("tab_studio")
                )

                NavigationBarItem(
                    selected = activeTab == ActiveTab.TEMPLATES,
                    onClick = { viewModel.setActiveTab(ActiveTab.TEMPLATES) },
                    icon = { Icon(Icons.Default.ListAlt, contentDescription = "Templates") },
                    label = { Text("Pro Maps", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyberCyan,
                        indicatorColor = CyberCyan,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("tab_templates")
                )

                NavigationBarItem(
                    selected = activeTab == ActiveTab.SETTINGS,
                    onClick = { viewModel.setActiveTab(ActiveTab.SETTINGS) },
                    icon = { Icon(Icons.Default.Tune, contentDescription = "Settings") },
                    label = { Text("Room Rules", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.Black,
                        selectedTextColor = CyberCyan,
                        indicatorColor = CyberCyan,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("tab_settings")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SurfaceDark)
        ) {
            when (activeTab) {
                ActiveTab.AI_LIVE -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ScreenAnalyzerCard(
                            currentScreenshot = currentScreenshot,
                            isGenerating = isGenerating,
                            onScreenshotChange = { viewModel.setScreenshot(it) },
                            onAnalyzeScreen = {
                                viewModel.sendChatMessage(
                                    "Bhai screen ko analyze karo! Batayein kaunsa block next lagana hai, rasta block hai kya, aur covers balanced hain?"
                                )
                            }
                        )

                        HinglishChatPane(
                            messages = messages,
                            isGenerating = isGenerating,
                            streamingText = streamingText,
                            onSendMessage = { viewModel.sendChatMessage(it) },
                            onSpeakText = { viewModel.speakLastMessage() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                ActiveTab.STUDIO -> {
                    CraftlandGridCanvas(
                        blueprint = blueprint,
                        selectedTool = selectedTool,
                        isEraserActive = isEraserActive,
                        balanceAudit = balanceAudit,
                        onCellClick = { x, y -> viewModel.placeGridCell(x, y) },
                        onToolSelect = { viewModel.setSelectedTool(it) },
                        onToggleEraser = { viewModel.toggleEraser() },
                        onClearGrid = { viewModel.clearGrid() },
                        onSendToAi = {
                            viewModel.setActiveTab(ActiveTab.AI_LIVE)
                            viewModel.sendChatMessage(
                                "Maine Studio grid par blocks design kiye hain. Is blueprint ki symmetry, cover peeks aur spawns audit karo!"
                            )
                        }
                    )
                }

                ActiveTab.TEMPLATES -> {
                    TemplatesSheet(
                        onLoadBlueprint = { selectedBp ->
                            viewModel.loadTemplate(selectedBp)
                            viewModel.setActiveTab(ActiveTab.STUDIO)
                        }
                    )
                }

                ActiveTab.SETTINGS -> {
                    SettingsGeneratorCard(
                        blueprint = blueprint,
                        onSettingsChange = { viewModel.updateSettings(it) }
                    )
                }
            }
        }
    }
}

/**
 * Compact HUD for Android Picture-in-Picture mode
 * allowing players to see real-time advice while playing Free Fire.
 */
@Composable
fun PipCompactHud(viewModel: CraftlandViewModel) {
    val messages by viewModel.chatMessages.collectAsState()
    val isSpeaking by viewModel.isSpeaking.collectAsState()
    val lastAiMessage = messages.lastOrNull { it.sender == "ai" }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = SurfaceDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FF CRAFTLAND AI",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = CyberCyan
                )
                IconButton(
                    onClick = { viewModel.speakLastMessage() },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = "Speak",
                        tint = if (isSpeaking) NeonGreen else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Text(
                text = lastAiMessage?.text ?: "Bhai ready! Tap mic to ask next step.",
                fontSize = 11.sp,
                color = TextPrimary,
                maxLines = 4,
                lineHeight = 15.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Live Coach Active",
                    fontSize = 9.sp,
                    color = FlameOrange,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
