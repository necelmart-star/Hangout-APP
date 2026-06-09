package com.example.model

data class ChatMessage(
    val id: String,
    val sender: String, // "user" or "companion"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
