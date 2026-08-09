package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "video_projects")
data class VideoProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val sourceUrl: String,
    val sourceType: String, // "YOUTUBE", "PODCAST", "FILE", "SAMPLE"
    val durationSeconds: Int,
    val thumbnailUrl: String,
    val status: String, // "READY", "PROCESSING", "COMPLETED"
    val viralityScore: Int,
    val createdAt: Long = System.currentTimeMillis()
)
