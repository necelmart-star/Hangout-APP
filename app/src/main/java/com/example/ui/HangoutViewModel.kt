package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.AppDatabase
import com.example.data.ContentPart
import com.example.data.GeminiClient
import com.example.data.GeminiRequest
import com.example.data.HangoutEntity
import com.example.data.HangoutRepository
import com.example.data.TextPart
import com.example.model.ChatMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class HangoutViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = HangoutRepository(db.hangoutDao())

    // UI Tab selection: "discover", "chat", "map", "profile"
    val currentTab = MutableStateFlow("discover")

    // Filter controls
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow("All") // "All", "Sports", "Study", "Food/Drink", "Arts", "Wellness"

    // Raw hangouts from DB
    val allHangouts: StateFlow<List<HangoutEntity>> = repository.allHangouts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered Hangouts
    val filteredHangouts: StateFlow<List<HangoutEntity>> = combine(
        allHangouts,
        searchQuery,
        selectedCategory
    ) { list, query, category ->
        var result = list

        // Apply Search query
        if (query.isNotBlank()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                        it.location.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true)
            }
        }

        // Apply Category category filter
        if (category != "All") {
            result = result.filter {
                val cat = mapIconToCategory(it.iconName)
                cat.equals(category, ignoreCase = true)
            }
        }

        result
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Detailed event view & creator visibility
    val selectedHangout = MutableStateFlow<HangoutEntity?>(null)
    val showAddDialog = MutableStateFlow(false)

    // Chat Session logs
    val chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome",
                sender = "companion",
                content = "👋 Hello! I am your AI Hangout Companion. Ask me about custom activities in Tokyo, NYC or Paris, what to wear to a volley match, or help planning your next event!"
            )
        )
    )
    val chatLoading = MutableStateFlow(false)

    init {
        // Automatically prepopulate Room on launch
        viewModelScope.launch {
            repository.prepopulateIfNeeded()
        }
    }

    fun toggleJoinHangout(hangout: HangoutEntity) {
        viewModelScope.launch {
            repository.toggleJoin(hangout)
            // If the currently selected detail is this hangout, update it too
            val currentSelected = selectedHangout.value
            if (currentSelected != null && currentSelected.id == hangout.id) {
                selectedHangout.value = currentSelected.copy(
                    isJoined = !currentSelected.isJoined,
                    participantsCurrent = if (!currentSelected.isJoined) {
                        (currentSelected.participantsCurrent + 1).coerceAtMost(currentSelected.participantsMax)
                    } else {
                        (currentSelected.participantsCurrent - 1).coerceAtLeast(0)
                    }
                )
            }
        }
    }

    fun createHangout(
        title: String,
        location: String,
        description: String,
        category: String,
        countryFlag: String = "🇺🇸",
        participantsMax: Int = 10
    ) {
        viewModelScope.launch {
            val iconName = mapCategoryToIcon(category)
            val newHangout = HangoutEntity(
                title = title,
                location = location,
                countryCode = mapFlagToCountryCode(countryFlag),
                description = description,
                imageUrl = getMockUrlForCategory(category),
                iconName = iconName,
                participantsMax = participantsMax,
                participantsCurrent = 1,
                timeAgo = "Just Now",
                isTrending = false,
                isJoined = true,
                hostName = "Me (Organizer)",
                hostAvatarUrl = "" // Empty will render clean custom initials avatar
            )
            repository.insert(newHangout)
            showAddDialog.value = false
        }
    }

    fun sendMessageToChat(text: String) {
        if (text.isBlank()) return
        val userMsgId = UUID.randomUUID().toString()
        val userMsg = ChatMessage(id = userMsgId, sender = "user", content = text)
        chatMessages.value = chatMessages.value + userMsg

        viewModelScope.launch {
            chatLoading.value = true
            val responseText = try {
                callGeminiAPI(text)
            } catch (e: Exception) {
                Log.e("HangoutViewModel", "Gemini error", e)
                "Pardon, I had a small connection issue. Let's try again! ☕"
            }
            chatMessages.value = chatMessages.value + ChatMessage(
                id = UUID.randomUUID().toString(),
                sender = "companion",
                content = responseText
            )
            chatLoading.value = false
        }
    }

    private suspend fun callGeminiAPI(userPrompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Note: Gemini API key is not configured in the Secrets pane, but I can simulate a friendly response! That sounds like an incredible idea. A cozy hangout like that is perfect to meet creative minds!"
        }

        // Build simple conversational prompt with context
        val contextPrompt = buildString {
            append("You are the interactive 'Hangout Companion' inside a real-world social discovery Android application. ")
            append("Here are some active hangouts in our system:\n")
            allHangouts.value.forEach {
                append("- ${it.title} in ${it.location} (${it.participantsCurrent}/${it.participantsMax} joined)\n")
            }
            append("\nUser query: $userPrompt\n")
            append("Answer as a warm, concise community organizer. Suggest specific activities or tell them what to bring to standard sports, arts, or food meetups. Be extremely supportive, positive, and conversational. Keep it under 4 paragraphs so it fits comfortably on mobile screen.")
        }

        val systemInstructionText = "You are a friendly, encouraging organizer, specializing in planning custom meetups, matching interests, and advising attendees."

        val request = GeminiRequest(
            contents = listOf(ContentPart(parts = listOf(TextPart(text = contextPrompt)))),
            systemInstruction = ContentPart(parts = listOf(TextPart(text = systemInstructionText)))
        )

        val response = GeminiClient.api.generateContent(apiKey, request)
        return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: "I couldn't generate a recommendation right now, but let's plan a meetup anyway! 🚀"
    }

    // Helper mappings
    fun mapIconToCategory(icon: String): String {
        return when (icon) {
            "sports_volleyball", "sports_soccer", "groups", "self_improvement" -> "Sports"
            "code", "laptop_mac" -> "Study"
            "coffee", "wine_bar", "restaurant" -> "Food & Drink"
            "star", "palette", "brush" -> "Arts"
            else -> "Wellness"
        }
    }

    private fun mapCategoryToIcon(category: String): String {
        return when (category) {
            "Sports" -> "sports_volleyball"
            "Study" -> "code"
            "Food & Drink" -> "coffee"
            "Arts" -> "palette"
            else -> "self_improvement"
        }
    }

    private fun mapFlagToCountryCode(flag: String): String {
        return when (flag) {
            "🇪🇸" -> "ES"
            "🇮🇹" -> "IT"
            "🇯🇵" -> "JP"
            "🇫🇷" -> "FR"
            "🇺🇸" -> "US"
            else -> "ID"
        }
    }

    private fun getMockUrlForCategory(category: String): String {
        return when (category) {
            "Sports" -> "https://lh3.googleusercontent.com/aida-public/AB6AXuBo2WudZmF1P_v9vAOLVF91F1SQVLVwtH3ooIcy6LKIlaRkSKxlAS9lZSeHEMtmrx1FZZqbRLyxEiFR8IyJtdbB-fJWwBlyz2ZS20YR5Q7gptetFpljCmC1Uiq5JIZmGX8Gux5QfBEwqINt4VcbMdsJ_FnMPx--jGg-Pn1Qz05CcQNPGNNuAdJ2HYijMICr53FMrAFm0sCkxs3rE3I4NJVUT4wQnOqZfqW7mLxJ7zwiTdFirDVTGnQ_e7e4xtVfhtcNmgTkGhO7QdI"
            "Food & Drink" -> "https://lh3.googleusercontent.com/aida-public/AB6AXuARDSYvWCQG3R0-8Kv6TEE8VMxE4l9S88lvbKh-7rSkw8oIoLqPbyJjGAdMgIycpDdmgwr6-6lsZrtSTgGOFwq8ehwCjmm7J07LP6IdphCdOWAuLC0QCv2RmjFJdIwhCiemGO1xh4HKaQiGbHGyUcs2c8k6XjiaQlafGEg9pncGmVWNtRBxf3YSYNjv_Y6jwHPnCJ7XSX68UvdlXOCs7a51C7-j4CoB6ftuMqgRZN77hRSSbaZcf7EV6H4EkCn1HkmQ8vkKIC7maL8"
            "Arts" -> "https://lh3.googleusercontent.com/aida-public/AB6AXuBKmyy2yGwTuNETA1DD-lHiYko86GYZdYQxeT556QH0AHxE5ZeF57JXzKLsZ1zv5NOnKf932lmCYHAV7O71n4JSOUOkbU-sqjioIsQFBxqjW22UImIgU-Zs33ssTgZFOIBZyPFiG1KSir3KiQsCuT5HC87YZIz4br5Mm2ID5yz-yZCq75UvMFaDYKlXq_rXL6v_vgpZWZHHrQztY8OE0xLyntyVcuRn8nG5YVZblQan0s8yBXZn8vsG7Z6_8hnRu1-pY1bUsTMyimE"
            else -> "https://lh3.googleusercontent.com/aida-public/AB6AXuDt3pX59hHR4kh6LxOs1CcILmlz_XrTJ1h5rS1_loBbKMO6uBOGN6bEKJQZWSQPETHPtizLFDismNd2mWkje_JFAsB_orwVBKVYajGf7LJz1nGZSkri0-sevPa1Y_yi87jsa1H-R592uNAmd2Y4oASm5mzPVPPBPTZJn24E9m77oByie0ymBkxglPOzH-uYoR4F9xLLgoRIxoZ0DFDWAVC5IauUWxwHyOhw1be-uKzbJ1dSLWMrOta1WDTWGPhPmuTCk6zdtxd_Bvk"
        }
    }
}
