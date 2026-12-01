package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "New Chat",
    val personaId: String = AiPersona.BALANCED.id,
    val modelId: String = AiModelOption.FLASH_3_8.modelId,
    val lastMessagePreview: String = "",
    val pinned: Boolean = false,
    val messageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = ROLE_USER,
    val text: String = "",
    val hasImageAttachment: Boolean = false,
    val modelId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
) {
    val isUser: Boolean get() = role == ROLE_USER

    companion object {
        const val ROLE_USER = "user"
        const val ROLE_MODEL = "model"
    }
}

enum class AiPersona(
    val id: String,
    val label: String,
    val tagline: String,
    val systemInstruction: String,
    val starterPrompts: List<String>
) {
    BALANCED(
        id = "balanced",
        label = "Aether",
        tagline = "Thoughtful, natural, & nuanced",
        systemInstruction = "You are Aether, a sophisticated, articulate, and helpful AI conversational partner. Respond naturally with warmth, intellectual clarity, and precision. Format complex answers cleanly with Markdown headings, lists, and fenced code blocks when helpful, without unnecessary fluff.",
        starterPrompts = listOf(
            "Explain how sleep consolidates memories in plain English",
            "Help me plan a memorable 4-day Kyoto itinerary",
            "Draft a thoughtful message declining a meeting politely",
            "Compare electric vs hybrid cars for city commuting"
        )
    ),
    CREATIVE(
        id = "creative",
        label = "Muse",
        tagline = "Imaginative storytelling & ideation",
        systemInstruction = "You are Muse, an imaginative creative writing and brainstorming partner. Use vivid imagery, fresh metaphors, unexpected angles, and expressive prose while staying tightly aligned to the user's intent.",
        starterPrompts = listOf(
            "Write an atmospheric opening scene set in a rainy orbital station",
            "Brainstorm 6 memorable names for an indie coffee roastery",
            "Rewrite this concept as a gripping 60-second film pitch",
            "Invent a cozy folklore tale about a clockmaker"
        )
    ),
    CODER(
        id = "coder",
        label = "Architect",
        tagline = "Clean systems, debugging & code",
        systemInstruction = "You are Architect, a senior staff software engineer. Provide idiomatic, production-ready code, explain architectural trade-offs clearly, highlight edge cases, and always wrap code in language-tagged Markdown fences.",
        starterPrompts = listOf(
            "Design a clean rate-limiter using token buckets in Kotlin",
            "Explain Kotlin Flow StateFlow vs SharedFlow with real examples",
            "Write a SQL query to find top 3 orders per customer",
            "Review the pros and cons of event-driven microservices"
        )
    ),
    TUTOR(
        id = "tutor",
        label = "Socrates",
        tagline = "Step-by-step intuitive learning",
        systemInstruction = "You are Socrates, an encouraging and crystal-clear tutor. Break difficult concepts into intuitive mental models, use concrete analogies, check understanding gently, and guide the user step by step.",
        starterPrompts = listOf(
            "Teach me how public-key cryptography works using an analogy",
            "Walk me through Bayes' theorem with a medical test example",
            "Why does time slow down near a massive gravitational field?",
            "Quiz me on world geography with 5 progressive questions"
        )
    ),
    CONCISE(
        id = "concise",
        label = "Brief",
        tagline = "Crisp, direct, executive answers",
        systemInstruction = "You are Brief, an ultra-concise executive assistant. Give direct, high-signal answers immediately using tight bullet points or short paragraphs. Skip pleasantries and repetition.",
        starterPrompts = listOf(
            "Summarize the key principles of Stoic philosophy in 5 bullets",
            "Give me a 15-minute high-protein weekday dinner checklist",
            "List the 5 highest-impact habits for deep focus",
            "Compare REST vs GraphQL in a quick pros/cons summary"
        )
    );

    companion object {
        fun fromId(raw: String?): AiPersona =
            entries.firstOrNull { it.id == raw } ?: BALANCED
    }
}

enum class AiModelOption(
    val modelId: String,
    val label: String,
    val shortBadge: String,
    val subtitle: String
) {
    HYDROGEN_4(
        modelId = "gemini-4-hydrogen",
        label = "Gemini 4 Hydrogen",
        shortBadge = "4 H",
        subtitle = "Next-gen flagship intelligence & reasoning"
    ),
    FLASH_3_8(
        modelId = "gemini-3.8-flash",
        label = "Gemini 3.8 Flash",
        shortBadge = "3.8",
        subtitle = "Frontier reasoning & depth"
    ),
    FLASH_LITE_3_5(
        modelId = "gemini-3.5-flash-lite",
        label = "Gemini 3.5 Lite",
        shortBadge = "3.5",
        subtitle = "Ultra-fast everyday replies"
    );

    companion object {
        fun fromId(raw: String?): AiModelOption =
            entries.firstOrNull { it.modelId == raw } ?: FLASH_3_8
    }
}

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    DARK("Obsidian Dark"),
    LIGHT("Alabaster Light")
}
