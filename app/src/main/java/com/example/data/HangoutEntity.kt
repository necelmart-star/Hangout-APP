package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hangouts")
data class HangoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val location: String,
    val countryCode: String, // ES, IT, JP, FR, US, ID etc.
    val description: String,
    val imageUrl: String,
    val iconName: String, // coffee, code, self_improvement
    val participantsMax: Int,
    val participantsCurrent: Int,
    val timeAgo: String,
    val isTrending: Boolean,
    val isJoined: Boolean = false,
    val hostName: String? = null,
    val hostAvatarUrl: String? = null
)
