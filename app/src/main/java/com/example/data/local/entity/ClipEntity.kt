package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clips")
data class ClipEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long,
    val title: String,
    val hookText: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val viralityScore: Int,
    val aspectRatio: String, // "9:16", "1:1", "16:9", "4:5"
    val captionStyle: String, // "HORMOZI", "MRBEAST", "CYBER_NEON", "MINIMAL"
    val transcript: String,
    val hashtags: String,
    val targetPlatform: String, // "TIKTOK", "REELS", "SHORTS", "FB_REELS"
    val isExported: Boolean = false,
    val videoUri: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
