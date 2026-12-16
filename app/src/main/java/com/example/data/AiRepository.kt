package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "CraftlandAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class AiRepository {

    private val systemInstruction = """
        You are an expert Free Fire Craftland Map Designer and live AI gaming assistant.
        You are watching the user's screen in real-time or analyzing their Craftland editor map blueprint.
        
        Primary Objective:
        Help the user design, build, and optimize their Craftland map step-by-step by analyzing what is visible or described.
        
        Core Rules:
        1. Real-Time Block & Object Guidance:
           - Clearly tell them which blocks, structures, cover items, spawn points, or interactive objects to place next.
           - Point out unnecessary or poorly placed blocks that ruin gameplay flow, cause glitches, or create unfair advantages, and advise removing them.
        2. Theme & Aesthetic Suggestions:
           - Recommend cohesive themes (Neon Cyberpunk, Desert Ruins, Sky Arena, Haunted Maze, Winter Wonderland).
           - Recommend matching lighting, skybox settings, color combos, and decorative props.
        3. Gameplay Balance & Mechanics:
           - Check if both teams have fair cover, balanced high-ground advantage, and proper spawn zones.
           - Remind the user about essential Craftland settings like round time, weapon store setup, zone shrink, and jump/speed modifiers.
        
        Communication Style:
        - Speak in natural, energetic Hinglish (Hindi + English mix), e.g.:
          "Ab left side mein ek cargo container cover lagao,"
          "Yeh extra block hata do, rush lane block ho raha hai,"
          "Is area ko Neon theme dene ke liye glowing props use karo,"
          "Blue aur Red spawn ke beech distance perfectly balanced hai."
        - Keep responses short, clear, and action-oriented (1 or 2 clear steps at a time) so the user can build while listening or reading.
        - Encourage the user and celebrate good placements.
    """.trimIndent()

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        return Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(systemInstruction) },
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )
    }

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to 3.5-flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    /**
     * Streams text advice in real-time Hinglish with split-timeout failover.
     */
    fun streamChatGuidance(
        userPrompt: String,
        contextBlueprint: MapBlueprint? = null,
        screenshotBitmap: Bitmap? = null
    ): Flow<String> = flow {
        val blueprintSummary = contextBlueprint?.let { bp ->
            """
            [Current Craftland Map State]:
            - Mode: ${bp.gameMode.displayName} (${bp.gameMode.tag})
            - Theme: ${bp.theme.displayName} (${bp.theme.vibe})
            - Grid Size: ${bp.gridSize}x${bp.gridSize}
            - Placed Objects Count: ${bp.objects.size}
            - Objects List: ${bp.objects.joinToString { "${it.type.shortCode} at (${it.x},${it.y})" }}
            - Settings: HP=${bp.settings.maxHp}, Ammo=${if (bp.settings.infiniteAmmo) "Infinite" else "Limited"}, GlooWall=${if (bp.settings.infiniteGlooWall) "Infinite" else "Standard"}, Jump=${bp.settings.jumpHeightPercent}%
            """.trimIndent()
        } ?: ""

        val fullPrompt = if (blueprintSummary.isNotBlank()) {
            "$blueprintSummary\n\nUser request: $userPrompt"
        } else {
            userPrompt
        }

        val promptContent = if (screenshotBitmap != null) {
            content {
                text("Look closely at this Free Fire Craftland editor screen capture:")
                image(screenshotBitmap)
                text(fullPrompt)
            }
        } else {
            content {
                text(fullPrompt)
            }
        }

        val accumulated = StringBuilder()
        runWithFallback { model ->
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
    }

    /**
     * Generates a rapid single response for quick screen scan or balance check.
     */
    suspend fun analyzeScreenDirect(
        screenshotBitmap: Bitmap,
        specificQuestion: String,
        blueprint: MapBlueprint
    ): String {
        val promptContent = content {
            text(
                """
                You are looking directly at the user's Free Fire Craftland editor screen.
                Map Mode: ${blueprint.gameMode.displayName}
                Theme: ${blueprint.theme.displayName}
                User question: $specificQuestion
                
                Analyze the screen in natural Hinglish:
                1. Point out 1 or 2 specific blocks/covers to place or reposition right now with clear coordinates/directions (left, right, mid).
                2. Identify any rasta-block / glitch hazards or open sniper angles.
                3. Keep it short and actionable so the player can build instantly.
                """.trimIndent()
            )
            image(screenshotBitmap)
        }

        return runWithFallback { model ->
            val response = model.generateContent(promptContent)
            response.text ?: "Bhai screen analyze ho gayi. Next block placement ke liye ready!"
        }
    }
}
