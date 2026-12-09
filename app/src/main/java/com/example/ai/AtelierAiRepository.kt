package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.CollarType
import com.example.data.model.JerseyDesign
import com.example.data.model.JerseyPattern
import com.example.data.model.SleeveTrimType
import com.example.data.model.SportCategory
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.Tool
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
import org.json.JSONObject

private const val TAG = "AtelierAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val HIGH_THINKING_TIMEOUT_MS = 42_000L
private const val HIGH_THINKING_FALLBACK_MS = 18_000L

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

data class GroundingSource(
    val title: String,
    val uri: String
)

data class AiStreamUpdate(
    val text: String,
    val sources: List<GroundingSource> = emptyList(),
    val isComplete: Boolean = false
)

data class AiJerseyConcept(
    val title: String,
    val category: SportCategory,
    val pattern: JerseyPattern,
    val collar: CollarType,
    val sleeveTrim: SleeveTrimType,
    val baseColorHex: Long,
    val detailColorHex: Long,
    val collarColorHex: Long,
    val cuffColorHex: Long,
    val sponsorText: String,
    val playerName: String,
    val playerNumber: String,
    val editorialNote: String
)

class AtelierAiRepository {

    private val conceptSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Quiet luxury edition title in 2-3 words"),
            "category" to Schema.enumeration(
                values = listOf("FOOTBALL", "F1"),
                description = "Sport category"
            ),
            "pattern" to Schema.enumeration(
                values = listOf(
                    "SOLID",
                    "SUBTLE_STRIPES",
                    "SOFT_GRADIENT",
                    "HALF_AND_HALF",
                    "CHEVRON",
                    "F1_AERO_PANELS"
                ),
                description = "Minimalist jersey pattern"
            ),
            "collar" to Schema.enumeration(
                values = listOf("CREW", "V_NECK", "POLO", "F1_TECHNICAL"),
                description = "Collar cut"
            ),
            "sleeveTrim" to Schema.enumeration(
                values = listOf("MINIMAL", "CONTRAST_CUFF", "PIPING"),
                description = "Sleeve finish"
            ),
            "baseColorHex" to Schema.string(description = "6-digit hex color like #F3F1EC without alpha"),
            "detailColorHex" to Schema.string(description = "6-digit hex color like #141414 without alpha"),
            "collarColorHex" to Schema.string(description = "6-digit hex color like #141414 without alpha"),
            "cuffColorHex" to Schema.string(description = "6-digit hex color like #8E8E93 without alpha"),
            "sponsorText" to Schema.string(description = "Short luxury sponsor wordmark (max 12 chars)"),
            "playerName" to Schema.string(description = "Short uppercase surname (max 14 chars)"),
            "playerNumber" to Schema.string(description = "Jersey number between 0 and 99"),
            "editorialNote" to Schema.string(description = "2-sentence quiet luxury design rationale in Spanish")
        )
    )

    // 1. Search Grounding models (gemini-4-hydrogen + googleSearch, fallback gemini-3.5-flash-lite)
    private val primaryGroundedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            tools = listOf(Tool.googleSearch()),
            systemInstruction = content {
                text(
                    "Eres el director editorial de Atelier Kit, una casa de sastrería deportiva " +
                        "minimalista (Quiet Luxury) especializada en jerseys de Fútbol y Fórmula 1. " +
                        "Responde siempre en español claro, sobrio y preciso. Cuando uses búsqueda web, " +
                        "cita datos reales y actuales de temporadas, escuderías, dorsales o tendencias."
                )
            }
        )
    }

    private val fallbackGroundedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            tools = listOf(Tool.googleSearch()),
            systemInstruction = content {
                text(
                    "Eres el director editorial de Atelier Kit (Quiet Luxury Fútbol y F1). " +
                        "Responde en español sobrio y conciso con datos actuales."
                )
            }
        )
    }

    // 2. High Thinking model (gemini-4-carbon with ThinkingLevel.HIGH, NO maxOutputTokens)
    private val highThinkingArchitectModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-carbon",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.HIGH
                }
            },
            systemInstruction = content {
                text(
                    "Eres el Maestro Sastre y Director Creativo de Atelier Kit, especializado en " +
                        "indumentaria técnica de lujo silencioso para Fútbol y Fórmula 1. " +
                        "Analiza composición cromática, balance visual, tipografía de dorsal y " +
                        "materiales textiles con rigor arquitectónico. Responde en español refinado " +
                        "en 3 bloques breves: Diagnóstico, Ajustes de Sastrería y Recomendación de Tejido."
                )
            }
        )
    }

    private val highThinkingFallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content {
                text(
                    "Eres el Maestro Sastre y Director Creativo de Atelier Kit (Quiet Luxury Fútbol y F1). " +
                        "Responde en español refinado en 3 bloques breves: Diagnóstico, Ajustes de Sastrería y Tejido."
                )
            }
        )
    }

    // 3. Structured JSON Concept Generator (supports text + optional multimodal image)
    private fun conceptConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = conceptSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryConceptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = conceptConfig(ThinkingLevel.LOW),
            systemInstruction = content {
                text(
                    "Diseña conceptos de jerseys minimalistas Quiet Luxury para Fútbol o Fórmula 1. " +
                        "Evita colores neón estridentes; prioriza tonos hueso, carbón, marfil, verde británico, " +
                        "azul marino profundo, burdeos scuderia, titanio y champán."
                )
            }
        )
    }

    private val fallbackConceptModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = conceptConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content {
                text(
                    "Diseña conceptos de jerseys minimalistas Quiet Luxury para Fútbol o Fórmula 1 " +
                        "en JSON estricto sin colores neón."
                )
            }
        )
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
        primary: GenerativeModel,
        fallback: GenerativeModel,
        primaryTimeoutMs: Long = PRIMARY_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FALLBACK_TIMEOUT_MS,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    fun streamGroundedTrends(query: String): Flow<AiStreamUpdate> = flow {
        val textBuffer = StringBuilder()
        val collectedSources = linkedMapOf<String, GroundingSource>()

        val resultText = runWithFallback(
            primary = primaryGroundedModel,
            fallback = fallbackGroundedModel
        ) { model ->
            textBuffer.clear()
            collectedSources.clear()
            model.generateContentStream(query).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    textBuffer.append(delta)
                }
                chunk.candidates.firstOrNull()?.groundingMetadata?.groundingChunks?.forEach { gChunk ->
                    val web = gChunk.web
                    val uri = web?.uri
                    if (!uri.isNullOrBlank()) {
                        val title = web.title?.takeIf { it.isNotBlank() } ?: uri
                        collectedSources[uri] = GroundingSource(title = title, uri = uri)
                    }
                }
                if (textBuffer.isNotEmpty()) {
                    emit(
                        AiStreamUpdate(
                            text = textBuffer.toString(),
                            sources = collectedSources.values.toList(),
                            isComplete = false
                        )
                    )
                }
            }
            textBuffer.toString()
        }

        if (resultText.isBlank()) {
            error("El modelo no devolvió contenido para esta consulta.")
        }
        emit(
            AiStreamUpdate(
                text = resultText,
                sources = collectedSources.values.toList(),
                isComplete = true
            )
        )
    }

    fun streamDeepDesignCritique(design: JerseyDesign, userFocus: String): Flow<AiStreamUpdate> = flow {
        val prompt = buildString {
            appendLine("Evalúa en profundidad este diseño actual de Atelier Kit:")
            appendLine("- Categoría: ${design.category.labelEs}")
            appendLine("- Patrón: ${design.pattern.labelEs}")
            appendLine("- Cuello: ${design.collar.labelEs}, Mangas: ${design.sleeveTrim.labelEs}")
            appendLine("- Colores (ARGB hex): Base=${hexLabel(design.baseColorHex)}, Detalle=${hexLabel(design.detailColorHex)}, Cuello=${hexLabel(design.collarColorHex)}, Puños=${hexLabel(design.cuffColorHex)}")
            appendLine("- Corte y Talla: ${design.cut.labelEs}, ${design.size.label}")
            appendLine("- Escudo: ${design.crestId.labelEs}, Patrocinador: '${design.sponsorText}' (${design.sponsorStyle.labelEs})")
            appendLine("- Dorsal: #${design.playerNumber} ${design.playerName} (${design.dorsalFont.labelEs})")
            if (userFocus.isNotBlank()) {
                appendLine("- Solicitud específica del cliente: $userFocus")
            }
        }

        val textBuffer = StringBuilder()
        val finalText = runWithFallback(
            primary = highThinkingArchitectModel,
            fallback = highThinkingFallbackModel,
            primaryTimeoutMs = HIGH_THINKING_TIMEOUT_MS,
            fallbackTimeoutMs = HIGH_THINKING_FALLBACK_MS
        ) { model ->
            textBuffer.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    textBuffer.append(delta)
                    emit(AiStreamUpdate(text = textBuffer.toString(), isComplete = false))
                }
            }
            textBuffer.toString()
        }

        if (finalText.isBlank()) {
            error("El director creativo no devolvió respuesta.")
        }
        emit(AiStreamUpdate(text = finalText, isComplete = true))
    }

    suspend fun generateJerseyConcept(
        promptText: String,
        referenceBitmap: Bitmap? = null,
        preferredCategory: SportCategory
    ): AiJerseyConcept {
        val fullPrompt = content {
            if (referenceBitmap != null) {
                image(referenceBitmap)
            }
            text(
                "Crea una propuesta de jersey Quiet Luxury para la categoría ${preferredCategory.name} " +
                    "inspirada en: \"$promptText\". " +
                    "Usa paletas sobrias de lujo silencioso (evita colores neón). " +
                    "Si se adjuntó una imagen, extrae su armonía cromática y esencia visual."
            )
        }

        val jsonString = runWithFallback(
            primary = primaryConceptModel,
            fallback = fallbackConceptModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(fullPrompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            error("El modelo devolvió una respuesta JSON vacía.")
        }

        val json = JSONObject(jsonString)
        return AiJerseyConcept(
            title = json.optString("title", "Atelier Bespoke").take(28),
            category = runCatching { SportCategory.valueOf(json.getString("category")) }
                .getOrDefault(preferredCategory),
            pattern = runCatching { JerseyPattern.valueOf(json.getString("pattern")) }
                .getOrDefault(JerseyPattern.SOLID),
            collar = runCatching { CollarType.valueOf(json.getString("collar")) }
                .getOrDefault(CollarType.CREW),
            sleeveTrim = runCatching { SleeveTrimType.valueOf(json.getString("sleeveTrim")) }
                .getOrDefault(SleeveTrimType.PIPING),
            baseColorHex = parseHexColor(json.optString("baseColorHex", "#F3F1EC"), 0xFFF3F1EC),
            detailColorHex = parseHexColor(json.optString("detailColorHex", "#141414"), 0xFF141414),
            collarColorHex = parseHexColor(json.optString("collarColorHex", "#141414"), 0xFF141414),
            cuffColorHex = parseHexColor(json.optString("cuffColorHex", "#8E8E93"), 0xFF8E8E93),
            sponsorText = json.optString("sponsorText", "ATELIER").uppercase().take(14),
            playerName = json.optString("playerName", "ATELIER").uppercase().take(14),
            playerNumber = json.optString("playerNumber", "10").filter { it.isDigit() }.take(2).ifBlank { "10" },
            editorialNote = json.optString("editorialNote", "Propuesta minimalista calibrada por Atelier AI.")
        )
    }

    private fun parseHexColor(raw: String, fallback: Long): Long {
        val cleaned = raw.trim().removePrefix("#")
        return if (cleaned.length == 6) {
            ("FF$cleaned").toLongOrNull(16) ?: fallback
        } else if (cleaned.length == 8) {
            cleaned.toLongOrNull(16) ?: fallback
        } else {
            fallback
        }
    }

    private fun hexLabel(argb: Long): String {
        val rgb = argb and 0xFFFFFF
        return "#%06X".format(rgb)
    }
}
