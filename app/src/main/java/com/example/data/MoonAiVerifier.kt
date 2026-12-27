package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.ui.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "MoonAiVerifier"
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
    "deadline exceeded",
)

class MoonAiVerifier {

    private val verificationSchema = Schema.obj(
        properties = mapOf(
            "moonDetected" to Schema.boolean(
                description = "True only if the real Moon in the sky (daytime blue sky, twilight, dusk, dawn, or night) is visible in the photo — NOT a lamp, drawing, ceiling light, screen, or empty room."
            ),
            "confidence" to Schema.integer(description = "Detection confidence between 0 and 100."),
            "clarityScore" to Schema.integer(description = "Photo clarity/sharpness score between 1 and 100."),
            "moonPhase" to Schema.string(description = "Detected lunar phase in the requested language."),
            "comment" to Schema.string(description = "Short friendly verdict or tip in the requested language (max 180 chars).")
        )
    )

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = verificationSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = buildConfig(level),
            systemInstruction = content {
                text(
                    "You are the official referee of the game Prems. " +
                        "Players are allowed to photograph the Moon at ANY hour of the day or night — " +
                        "including a faint white crescent/gibbous Moon against a bright blue daytime sky, at sunrise/sunset, behind light clouds, or at night! " +
                        "Analyze EVERY photo carefully and strictly: accept real sky photos of the Moon (even small or daytime), " +
                        "and reject non-Moon photos (lamps, walls, screens, drawings, clouds without a Moon, selfies, objects, blank darkness). " +
                        "Always respond strictly in the JSON schema and in the exact language requested by the prompt."
                )
            }
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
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
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun verifyMoonPhoto(
        bitmap: Bitmap,
        language: AppLanguage = AppLanguage.FR
    ): Result<MoonVerificationResult> {
        val langName = when (language) {
            AppLanguage.FR -> "French"
            AppLanguage.EN -> "English"
            AppLanguage.FI -> "Finnish"
        }
        val defaultRejected = when (language) {
            AppLanguage.FR -> "La Lune n'a pas été détectée sur cette photo."
            AppLanguage.EN -> "The Moon was not detected in this photo."
            AppLanguage.FI -> "Kuuta ei havaittu tässä kuvassa."
        }
        val defaultAccepted = when (language) {
            AppLanguage.FR -> "Superbe observation lunaire !"
            AppLanguage.EN -> "Great lunar capture!"
            AppLanguage.FI -> "Hieno kuukuva!"
        }
        val timeoutMsg = when (language) {
            AppLanguage.FR -> "L'analyse a expiré. Vérifiez votre connexion et réessayez."
            AppLanguage.EN -> "Analysis timed out. Check your connection and try again."
            AppLanguage.FI -> "Analyysi aikakatkaistiin. Tarkista yhteys ja yritä uudelleen."
        }

        return try {
            val scaledBitmap = scaleForUpload(bitmap, maxSide = 1024)
            val prompt = content {
                image(scaledBitmap)
                text(
                    "Inspect this photo for the game Prems (photos may be taken at ANY hour: daytime blue sky, dusk, dawn, or night). " +
                        "Is the real Moon visible in the sky? Rate clarity (1 to 100), name the moon phase, and write a short comment. " +
                        "Reply in $langName."
                )
            }

            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                return Result.failure(IllegalStateException("Empty analysis response."))
            }

            val json = JSONObject(jsonString)
            val detected = json.optBoolean("moonDetected", false)
            val confidence = json.optInt("confidence", 0).coerceIn(0, 100)
            val clarity = json.optInt("clarityScore", if (detected) 65 else 15).coerceIn(1, 100)
            val fallbackPhase = PremsCatalog.computeCurrentMoonPhase(language).first
            val phase = json.optString("moonPhase", fallbackPhase)
                .trim()
                .ifBlank { fallbackPhase }
                .take(40)
            val comment = json.optString("comment", if (detected) defaultAccepted else defaultRejected)
                .trim()
                .ifBlank { if (detected) defaultAccepted else defaultRejected }
                .take(240)

            Result.success(
                MoonVerificationResult(
                    moonDetected = detected && confidence >= 45,
                    confidence = confidence,
                    clarityScore = clarity,
                    moonPhase = phase,
                    comment = comment
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Moon verification timed out", e)
            Result.failure(Exception(timeoutMsg))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Moon verification failed", e)
            val fallback = when (language) {
                AppLanguage.FR -> "Erreur lors de l'analyse. Réessayez."
                AppLanguage.EN -> "Analysis error. Please try again."
                AppLanguage.FI -> "Analyysivirhe. Yritä uudelleen."
            }
            Result.failure(Exception(fallback))
        }
    }

    private fun scaleForUpload(source: Bitmap, maxSide: Int): Bitmap {
        val width = source.width
        val height = source.height
        val largest = maxOf(width, height)
        if (largest <= maxSide) return source
        val scale = maxSide.toFloat() / largest.toFloat()
        val newW = (width * scale).toInt().coerceAtLeast(1)
        val newH = (height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }
}
