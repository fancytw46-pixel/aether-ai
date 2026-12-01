package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AiModelOption
import com.example.model.AiPersona
import com.example.model.ChatMessage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiChatService"
private const val STREAM_TIMEOUT_MS = 60_000L
private const val TITLE_TIMEOUT_MS = 30_000L

class GeminiChatService {

    private val modelCache = mutableMapOf<Pair<String, String>, GenerativeModel>()

    private val titleSchema by lazy {
        Schema.obj(
            properties = mapOf(
                "title" to Schema.string(
                    description = "A concise 2 to 5 word conversation title summarizing the topic, with no quotes or punctuation."
                )
            )
        )
    }

    private val titleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = AiModelOption.FLASH_LITE_3_5.modelId,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = titleSchema
                temperature = 0.3f
                maxOutputTokens = 40
            }
        )
    }

    private fun getOrCreateModel(
        modelOption: AiModelOption,
        persona: AiPersona
    ): GenerativeModel {
        val key = modelOption.modelId to persona.id
        return modelCache.getOrPut(key) {
            Firebase.ai.generativeModel(
                modelName = modelOption.modelId,
                generationConfig = generationConfig {
                    temperature = when (persona) {
                        AiPersona.CREATIVE -> 0.95f
                        AiPersona.CODER -> 0.35f
                        AiPersona.CONCISE -> 0.4f
                        else -> 0.7f
                    }
                    topP = 0.95f
                },
                systemInstruction = content {
                    text(persona.systemInstruction)
                }
            )
        }
    }

    fun streamReply(
        historyMessages: List<ChatMessage>,
        promptText: String,
        attachedImage: Bitmap?,
        persona: AiPersona,
        modelOption: AiModelOption
    ): Flow<String> = flow {
        val model = getOrCreateModel(modelOption, persona)
        val sdkHistory = buildSdkHistory(historyMessages)
        val chat = model.startChat(history = sdkHistory)

        val userContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            if (promptText.isNotBlank()) {
                text(promptText)
            } else if (attachedImage != null) {
                text("Please analyze and describe this image thoughtfully.")
            }
        }

        val accumulated = StringBuilder()
        try {
            withTimeout(STREAM_TIMEOUT_MS) {
                chat.sendMessageStream(userContent).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("Aether received an empty response from the model.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Streaming response timed out", e)
            throw IllegalStateException("Response timed out after 60 seconds. Please try again.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            throw e
        }
    }

    suspend fun generateConversationTitle(
        firstUserPrompt: String,
        firstModelReply: String
    ): String {
        val fallback = firstUserPrompt.trim()
            .replace("\n", " ")
            .take(44)
            .ifBlank { "Image Conversation" }
        return try {
            val response = withTimeout(TITLE_TIMEOUT_MS) {
                titleModel.generateContent(
                    "Create a short 2-5 word title for this chat.\nUser: ${firstUserPrompt.take(300)}\nAssistant: ${firstModelReply.take(300)}"
                )
            }
            val jsonString = response.text ?: return fallback
            val parsedTitle = JSONObject(jsonString).optString("title", "").trim()
            if (parsedTitle.isNotBlank()) parsedTitle.take(100) else fallback
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Auto-title generation failed; using fallback", e)
            fallback
        }
    }

    private fun buildSdkHistory(messages: List<ChatMessage>): List<Content> {
        val filtered = messages.filter { it.text.isNotBlank() }
        if (filtered.isEmpty()) return emptyList()

        val result = mutableListOf<Content>()
        for (msg in filtered) {
            val role = if (msg.isUser) "user" else "model"
            val displayText = if (msg.hasImageAttachment && msg.isUser) {
                "[User attached an image earlier]\n${msg.text}"
            } else {
                msg.text
            }
            // Keep alternating turns cleanly so startChat history is always well-formed
            if (result.isEmpty() && role != "user") continue
            if (result.isNotEmpty() && result.last().role == role) {
                val previousText = result.last().parts
                    .filterIsInstance<com.google.firebase.ai.type.TextPart>()
                    .joinToString("\n") { it.text }
                result[result.lastIndex] = content(role) {
                    text("$previousText\n\n$displayText")
                }
            } else {
                result.add(
                    content(role) {
                        text(displayText)
                    }
                )
            }
        }
        // History passed to startChat should end on a model turn if possible
        if (result.isNotEmpty() && result.last().role == "user") {
            result.removeAt(result.lastIndex)
        }
        return result
    }
}
