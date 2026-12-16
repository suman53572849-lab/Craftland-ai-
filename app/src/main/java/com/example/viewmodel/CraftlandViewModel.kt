package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.BalanceAudit
import com.example.data.ChatMessage
import com.example.data.CraftlandSettings
import com.example.data.GameMode
import com.example.data.MapBlueprint
import com.example.data.MapTheme
import com.example.data.ObjectType
import com.example.data.PlacedObject
import com.example.data.TemplatesData
import com.example.util.TtsManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.abs
import kotlin.math.hypot

private const val TAG = "CraftlandViewModel"

enum class ActiveTab {
    STUDIO,
    AI_LIVE,
    TEMPLATES,
    SETTINGS
}

class CraftlandViewModel(
    context: Context,
    private val aiRepository: AiRepository = AiRepository(),
    private val ttsManager: TtsManager = TtsManager(context)
) : ViewModel() {

    private val _activeTab = MutableStateFlow(ActiveTab.AI_LIVE)
    val activeTab: StateFlow<ActiveTab> = _activeTab.asStateFlow()

    private val _currentBlueprint = MutableStateFlow(TemplatesData.proTemplates.first())
    val currentBlueprint: StateFlow<MapBlueprint> = _currentBlueprint.asStateFlow()

    private val _selectedTool = MutableStateFlow<ObjectType>(ObjectType.GLOO_WALL)
    val selectedTool: StateFlow<ObjectType> = _selectedTool.asStateFlow()

    private val _isEraserActive = MutableStateFlow(false)
    val isEraserActive: StateFlow<Boolean> = _isEraserActive.asStateFlow()

    private val _currentScreenshot = MutableStateFlow<Bitmap?>(null)
    val currentScreenshot: StateFlow<Bitmap?> = _currentScreenshot.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome_msg",
                sender = "ai",
                text = "Namaste bhai! Main hoon aapka Free Fire Craftland Map Architect AI 🎮.\n\nAapki screen dekh raha hoon. Batao aaj kaunsa map build kar rahe ho — 1v1 Clash Squad, Parkour, TDM ya Zombie mode? Screen share / screenshot upload karo ya grid par blocks lagana shuru karo!",
                suggestedAction = "1v1 Clash Squad Build"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _balanceAudit = MutableStateFlow(computeBalance(TemplatesData.proTemplates.first()))
    val balanceAudit: StateFlow<BalanceAudit> = _balanceAudit.asStateFlow()

    private val _autoSpeakEnabled = MutableStateFlow(true)
    val autoSpeakEnabled: StateFlow<Boolean> = _autoSpeakEnabled.asStateFlow()

    val isSpeaking: StateFlow<Boolean> = ttsManager.isSpeaking

    fun setActiveTab(tab: ActiveTab) {
        _activeTab.value = tab
    }

    fun setSelectedTool(type: ObjectType) {
        _selectedTool.value = type
        _isEraserActive.value = false
    }

    fun toggleEraser() {
        _isEraserActive.value = !_isEraserActive.value
    }

    fun toggleAutoSpeak() {
        val newState = !_autoSpeakEnabled.value
        _autoSpeakEnabled.value = newState
        if (!newState) {
            ttsManager.stop()
        }
    }

    fun speakLastMessage() {
        val lastAiMessage = _chatMessages.value.lastOrNull { it.sender == "ai" }
        lastAiMessage?.let {
            ttsManager.speak(it.text)
        }
    }

    fun stopSpeaking() {
        ttsManager.stop()
    }

    fun setScreenshot(bitmap: Bitmap?) {
        _currentScreenshot.value = bitmap
        if (bitmap != null) {
            // Automatically prompt the assistant to inspect the new screen capture
            sendChatMessage(
                prompt = "Bhai maine Craftland editor screen share kiya hai. Dekho aur batao next block kaunsa lagau aur koi flaw ya glitched cover hai kya?",
                fromSystemTrigger = true
            )
        }
    }

    fun placeGridCell(x: Int, y: Int) {
        val bp = _currentBlueprint.value
        val existing = bp.objects.find { it.x == x && it.y == y }

        val newObjects = bp.objects.toMutableList()
        if (_isEraserActive.value) {
            if (existing != null) {
                newObjects.remove(existing)
            }
        } else {
            val tool = _selectedTool.value
            if (existing != null) {
                newObjects.remove(existing)
            }
            newObjects.add(
                PlacedObject(
                    id = UUID.randomUUID().toString(),
                    type = tool,
                    x = x,
                    y = y
                )
            )
        }

        val updatedBp = bp.copy(objects = newObjects)
        _currentBlueprint.value = updatedBp
        _balanceAudit.value = computeBalance(updatedBp)
    }

    fun clearGrid() {
        val updated = _currentBlueprint.value.copy(objects = emptyList())
        _currentBlueprint.value = updated
        _balanceAudit.value = computeBalance(updated)
    }

    fun loadTemplate(template: MapBlueprint) {
        _currentBlueprint.value = template
        _balanceAudit.value = computeBalance(template)
        addChatMessage(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = "system",
                text = "Map template '${template.name}' loaded! ${template.objects.size} blocks placed."
            )
        )
    }

    fun updateGameMode(mode: GameMode) {
        val updated = _currentBlueprint.value.copy(gameMode = mode)
        _currentBlueprint.value = updated
        _balanceAudit.value = computeBalance(updated)
    }

    fun updateTheme(theme: MapTheme) {
        val updated = _currentBlueprint.value.copy(theme = theme)
        _currentBlueprint.value = updated
    }

    fun updateSettings(settings: CraftlandSettings) {
        val updated = _currentBlueprint.value.copy(settings = settings)
        _currentBlueprint.value = updated
    }

    fun sendChatMessage(prompt: String, fromSystemTrigger: Boolean = false) {
        if (prompt.isBlank() || _isGenerating.value) return

        if (!fromSystemTrigger) {
            addChatMessage(
                ChatMessage(
                    id = UUID.randomUUID().toString(),
                    sender = "user",
                    text = prompt
                )
            )
        }

        viewModelScope.launch {
            _isGenerating.value = true
            _streamingText.value = ""

            try {
                val flow = aiRepository.streamChatGuidance(
                    userPrompt = prompt,
                    contextBlueprint = _currentBlueprint.value,
                    screenshotBitmap = _currentScreenshot.value
                )

                var latestText = ""
                flow.collect { accumulated ->
                    latestText = accumulated
                    _streamingText.value = accumulated
                }

                if (latestText.isNotBlank()) {
                    addChatMessage(
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            sender = "ai",
                            text = latestText
                        )
                    )
                    if (_autoSpeakEnabled.value) {
                        ttsManager.speak(latestText)
                    }
                } else {
                    addChatMessage(
                        ChatMessage(
                            id = UUID.randomUUID().toString(),
                            sender = "ai",
                            text = "Bhai instruction generate ho rahi hai, please try again!"
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Generation timed out", e)
                addChatMessage(
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        sender = "ai",
                        text = "Network thoda slow hai bhai! AI response time out ho gaya. Dobara try karo."
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Generation failed", e)
                addChatMessage(
                    ChatMessage(
                        id = UUID.randomUUID().toString(),
                        sender = "ai",
                        text = "Bhai error aaya: ${e.localizedMessage ?: "Unknown issue"}. Ek baar retry karo."
                    )
                )
            } finally {
                _isGenerating.value = false
                _streamingText.value = ""
            }
        }
    }

    private fun addChatMessage(msg: ChatMessage) {
        _chatMessages.value = _chatMessages.value + msg
    }

    private fun computeBalance(bp: MapBlueprint): BalanceAudit {
        val objects = bp.objects
        val spawnsA = objects.filter { it.type == ObjectType.SPAWN_A }
        val spawnsB = objects.filter { it.type == ObjectType.SPAWN_B }

        val warnings = mutableListOf<String>()
        val tips = mutableListOf<String>()

        // 1. Spawn Checks
        var spawnDist = 0.0
        if (spawnsA.isEmpty()) {
            warnings.add("Team 1 (Blue) spawn point missing hai! Grid par SP-A lagao.")
        }
        if (spawnsB.isEmpty()) {
            warnings.add("Team 2 (Red) spawn point missing hai! Grid par SP-B lagao.")
        }
        if (spawnsA.isNotEmpty() && spawnsB.isNotEmpty()) {
            val avgAx = spawnsA.map { it.x }.average()
            val avgAy = spawnsA.map { it.y }.average()
            val avgBx = spawnsB.map { it.x }.average()
            val avgBy = spawnsB.map { it.y }.average()
            spawnDist = hypot(avgAx - avgBx, avgAy - avgBy)

            if (spawnDist < 6.0) {
                warnings.add("Spawns bahut nazdeek hain (${String.format("%.1f", spawnDist)} tiles). Spawn pe instant rush / grenade kill ho sakta hai!")
            } else if (spawnDist > 12.0) {
                tips.add("Spawns kaafi door hain (${String.format("%.1f", spawnDist)} tiles). Mid-zone speed pads ya bounce pads lagane se pacing fast hogi.")
            } else {
                tips.add("Spawn distance perfectly balanced hai (${String.format("%.1f", spawnDist)} tiles).")
            }
        }

        // 2. Cover Symmetry Check
        val halfY = bp.gridSize / 2
        val sideACovers = objects.count { it.type.isSolid && it.y < halfY }
        val sideBCovers = objects.count { it.type.isSolid && it.y >= halfY }
        val diff = abs(sideACovers - sideBCovers)
        val symmetryScore = when {
            sideACovers == 0 && sideBCovers == 0 -> 50
            diff <= 1 -> 98
            diff <= 2 -> 85
            diff <= 4 -> 65
            else -> 40
        }
        if (diff > 2) {
            warnings.add("Cover imbalance: Team 1 side ($sideACovers covers) vs Team 2 side ($sideBCovers covers). Unequal peek advantage!")
        }

        // 3. Density Score
        val totalCells = bp.gridSize * bp.gridSize
        val occupiedPercent = (objects.size.toDouble() / totalCells) * 100
        val coverDensityScore = when {
            occupiedPercent in 10.0..30.0 -> 95
            occupiedPercent < 10.0 -> 60
            else -> 70
        }
        if (occupiedPercent < 10.0) {
            tips.add("Map kaafi open hai. Mid lane mein containers aur gloo walls add karo headshot peeks ke liye.")
        } else if (occupiedPercent > 35.0) {
            warnings.add("Map overcrowded lag raha hai. Movement rasta block hone ka risk hai.")
        }

        // 4. High Ground Check
        val towersA = objects.count { it.type == ObjectType.TOWER && it.y < halfY }
        val towersB = objects.count { it.type == ObjectType.TOWER && it.y >= halfY }
        val highGroundText = when {
            towersA == 0 && towersB == 0 -> "Even Ground (No sniper towers placed)"
            towersA == towersB -> "Perfect Equal High Ground ($towersA towers each side)"
            towersA > towersB -> "Biased toward Blue side ($towersA vs $towersB towers)"
            else -> "Biased toward Red side ($towersB vs $towersA towers)"
        }
        if (towersA != towersB) {
            warnings.add("Sniper tower advantage unbalanced hai! Dono sides barabar towers hone chahiye.")
        }

        return BalanceAudit(
            symmetryScore = symmetryScore,
            coverDensityScore = coverDensityScore,
            highGroundBalance = highGroundText,
            spawnDistanceTiles = spawnDist,
            warnings = warnings,
            tips = tips
        )
    }

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
