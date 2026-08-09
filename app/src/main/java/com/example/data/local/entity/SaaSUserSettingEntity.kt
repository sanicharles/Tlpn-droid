package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saas_user_settings")
data class SaaSUserSettingEntity(
    @PrimaryKey
    val id: Int = 1,
    val userName: String = "Creator Studio Pro",
    val planTier: String = "PRO_SAAS", // "PRO_SAAS", "CREATOR", "FREE"
    val creditsRemaining: Int = 250,
    val autoCaptionsEnabled: Boolean = true,
    val defaultCaptionStyle: String = "HORMOZI",
    val preferredLanguage: String = "Indonesian",
    val activeWatermark: Boolean = false,
    val autoFaceTracking: Boolean = true
)
