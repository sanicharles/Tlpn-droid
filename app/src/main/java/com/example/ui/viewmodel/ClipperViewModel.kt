package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.entity.ClipEntity
import com.example.data.local.entity.SaaSUserSettingEntity
import com.example.data.local.entity.VideoProjectEntity
import com.example.remote.GeminiClipperService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProcessingUiState(
    val isProcessing: Boolean = false,
    val progressPercent: Int = 0,
    val currentStepText: String = "",
    val error: String? = null
)

data class RenderingUiState(
    val isRendering: Boolean = false,
    val renderProgress: Int = 0,
    val statusText: String = "",
    val completedClipId: Long? = null
)

class ClipperViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).clipperDao()
    private val geminiService = GeminiClipperService()

    val projects: StateFlow<List<VideoProjectEntity>> = dao.getAllProjects()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val clips: StateFlow<List<ClipEntity>> = dao.getAllClips()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSettings: StateFlow<SaaSUserSettingEntity?> = dao.getUserSettings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _processingState = MutableStateFlow(ProcessingUiState())
    val processingState: StateFlow<ProcessingUiState> = _processingState.asStateFlow()

    private val _renderingState = MutableStateFlow(RenderingUiState())
    val renderingState: StateFlow<RenderingUiState> = _renderingState.asStateFlow()

    private val _activeClip = MutableStateFlow<ClipEntity?>(null)
    val activeClip: StateFlow<ClipEntity?> = _activeClip.asStateFlow()

    private val _aiGeneratedHooks = MutableStateFlow<List<String>>(emptyList())
    val aiGeneratedHooks: StateFlow<List<String>> = _aiGeneratedHooks.asStateFlow()

    private val _isGeneratingHooks = MutableStateFlow(false)
    val isGeneratingHooks: StateFlow<Boolean> = _isGeneratingHooks.asStateFlow()

    init {
        seedInitialDataIfEmpty()
    }

    private fun seedInitialDataIfEmpty() {
        viewModelScope.launch {
            dao.getUserSettings().collect { settings ->
                if (settings == null) {
                    dao.insertOrUpdateSettings(
                        SaaSUserSettingEntity(
                            id = 1,
                            userName = "Alex Riviera (Creator Pro)",
                            planTier = "PRO_SAAS",
                            creditsRemaining = 180,
                            autoCaptionsEnabled = true,
                            defaultCaptionStyle = "HORMOZI",
                            preferredLanguage = "Indonesian",
                            activeWatermark = false
                        )
                    )
                }
            }
        }

        viewModelScope.launch {
            dao.getAllProjects().collect { projectList ->
                if (projectList.isEmpty()) {
                    // Seed initial sample SaaS video projects
                    val sampleProj1Id = dao.insertProject(
                        VideoProjectEntity(
                            title = "Joe Rogan x Sam Altman: AI Future & Tech Breakthroughs",
                            sourceUrl = "https://youtube.com/watch?v=sample_ai_future",
                            sourceType = "YOUTUBE",
                            durationSeconds = 3600,
                            thumbnailUrl = "tech_podcast_thumb",
                            status = "COMPLETED",
                            viralityScore = 98
                        )
                    )

                    val sampleProj2Id = dao.insertProject(
                        VideoProjectEntity(
                            title = "Alex Hormozi: 0 to \$100M Business Rules You Must Know",
                            sourceUrl = "https://podcast.spotify.com/episode/business_rules",
                            sourceType = "PODCAST",
                            durationSeconds = 2400,
                            thumbnailUrl = "business_talk_thumb",
                            status = "COMPLETED",
                            viralityScore = 96
                        )
                    )

                    // Seed clips for Proj 1
                    dao.insertClips(
                        listOf(
                            ClipEntity(
                                projectId = sampleProj1Id,
                                title = "AGI Arrival Timeline Exposed! 🔥",
                                hookText = "Sam Altman just revealed when AGI will officially arrive!",
                                startTimeMs = 120000,
                                endTimeMs = 155000,
                                viralityScore = 98,
                                aspectRatio = "9:16",
                                captionStyle = "HORMOZI",
                                transcript = "Orang-orang pikir AGI masih 10 tahun lagi. Padahal model AI generasi baru ini udah bisa gantiin 80% pekerjaan rutin dalam hitungan bulan!",
                                hashtags = "#AI #SamAltman #AGI #TechTalk #Shorts #TikTokViral",
                                targetPlatform = "TIKTOK",
                                isExported = true
                            ),
                            ClipEntity(
                                projectId = sampleProj1Id,
                                title = "Kesalahan Utama 99% Programmer 💡",
                                hookText = "Stop coding seperti tahun 2020! Ini rahasianya...",
                                startTimeMs = 450000,
                                endTimeMs = 485000,
                                viralityScore = 94,
                                aspectRatio = "9:16",
                                captionStyle = "CYBER_NEON",
                                transcript = "Kunci sukses programmer tahun 2026 bukan sekadar hapal syntax, tapi seberapa cepat kamu bisa orchestren AI agent!",
                                hashtags = "#CodingTips #SoftwareEngineering #FutureOfWork #Reels",
                                targetPlatform = "REELS",
                                isExported = false
                            ),
                            ClipEntity(
                                projectId = sampleProj2Id,
                                title = "Cara Cari Ide Bisnis 100 Juta Pertama 💸",
                                hookText = "Simpan video ini sebelum kamu ngeluarin modal modal besar!",
                                startTimeMs = 80000,
                                endTimeMs = 115000,
                                viralityScore = 96,
                                aspectRatio = "9:16",
                                captionStyle = "HORMOZI",
                                transcript = "Jangan pernah mulai dari bikin produk! Mulai dari cari 10 orang yang mau bayar kamu sebelum produknya ada!",
                                hashtags = "#AlexHormozi #BusinessTips #Entrepreneurship #ViralClip",
                                targetPlatform = "TIKTOK",
                                isExported = true
                            )
                        )
                    )
                }
            }
        }
    }

    fun setActiveClip(clip: ClipEntity?) {
        _activeClip.value = clip
    }

    fun selectClipById(clipId: Long) {
        viewModelScope.launch {
            val clip = dao.getClipById(clipId)
            _activeClip.value = clip
        }
    }

    fun importAndExtractClips(
        sourceUrlOrTitle: String,
        sourceType: String,
        targetDurationSec: Int = 30,
        language: String = "Indonesian"
    ) {
        viewModelScope.launch {
            _processingState.value = ProcessingUiState(
                isProcessing = true,
                progressPercent = 10,
                currentStepText = "📥 Importing video stream & audio track..."
            )

            delay(800)
            _processingState.value = _processingState.value.copy(
                progressPercent = 35,
                currentStepText = "🎙️ Transcribing audio & generating timestamps..."
            )

            delay(1000)
            _processingState.value = _processingState.value.copy(
                progressPercent = 60,
                currentStepText = "🧠 Gemini AI analyzing virality highlights & hook potential..."
            )

            val cleanTitle = if (sourceUrlOrTitle.contains("http", ignoreCase = true)) {
                "Imported Video (${sourceUrlOrTitle.takeLast(15)})"
            } else if (sourceUrlOrTitle.isNotBlank()) {
                sourceUrlOrTitle
            } else {
                "AI Repurposed Podcast Session"
            }

            val extractedClips = geminiService.extractViralClips(
                videoTitle = cleanTitle,
                videoTopic = "Tech & Business Growth",
                targetDurationSec = targetDurationSec,
                language = language
            )

            _processingState.value = _processingState.value.copy(
                progressPercent = 85,
                currentStepText = "🎨 Auto-formatting 9:16 frames & burning smart captions..."
            )

            delay(800)

            // Save project to Room DB
            val thumb = if (cleanTitle.contains("Tech", ignoreCase = true)) "tech_podcast_thumb" else "business_talk_thumb"
            val projId = dao.insertProject(
                VideoProjectEntity(
                    title = cleanTitle,
                    sourceUrl = sourceUrlOrTitle,
                    sourceType = sourceType,
                    durationSeconds = 1800,
                    thumbnailUrl = thumb,
                    status = "COMPLETED",
                    viralityScore = extractedClips.maxOfOrNull { it.viralityScore } ?: 95
                )
            )

            // Save extracted clips to Room DB
            val newClipEntities = extractedClips.map { data ->
                ClipEntity(
                    projectId = projId,
                    title = data.title,
                    hookText = data.hookText,
                    startTimeMs = data.startTimeSeconds * 1000L,
                    endTimeMs = data.endTimeSeconds * 1000L,
                    viralityScore = data.viralityScore,
                    aspectRatio = "9:16",
                    captionStyle = "HORMOZI",
                    transcript = data.transcript,
                    hashtags = data.hashtags,
                    targetPlatform = data.targetPlatform
                )
            }

            dao.insertClips(newClipEntities)

            // Deduct SaaS credit
            val currentSett = userSettings.value
            if (currentSett != null && currentSett.creditsRemaining > 0) {
                dao.insertOrUpdateSettings(currentSett.copy(creditsRemaining = currentSett.creditsRemaining - 5))
            }

            _processingState.value = ProcessingUiState(
                isProcessing = false,
                progressPercent = 100,
                currentStepText = "Done! Extracted ${extractedClips.size} viral short clips!"
            )

            // Set the first clip as active clip for editing
            val firstClip = dao.getClipById(newClipEntities.firstOrNull()?.id ?: 0L)
            if (firstClip != null) {
                _activeClip.value = firstClip
            }
        }
    }

    fun updateClipDetails(
        clipId: Long,
        aspectRatio: String,
        captionStyle: String,
        hookText: String,
        transcript: String,
        startTimeMs: Long,
        endTimeMs: Long,
        targetPlatform: String
    ) {
        viewModelScope.launch {
            val current = dao.getClipById(clipId)
            if (current != null) {
                val updated = current.copy(
                    aspectRatio = aspectRatio,
                    captionStyle = captionStyle,
                    hookText = hookText,
                    transcript = transcript,
                    startTimeMs = startTimeMs,
                    endTimeMs = endTimeMs,
                    targetPlatform = targetPlatform
                )
                dao.updateClip(updated)
                _activeClip.value = updated
            }
        }
    }

    fun exportAndRenderClip(clipId: Long) {
        viewModelScope.launch {
            _renderingState.value = RenderingUiState(
                isRendering = true,
                renderProgress = 15,
                statusText = "⚡ Applying AI Face Auto-Reframing (9:16)..."
            )

            delay(700)
            _renderingState.value = _renderingState.value.copy(
                renderProgress = 45,
                statusText = "✨ Burning Animated Captions & Word Highlights..."
            )

            delay(800)
            _renderingState.value = _renderingState.value.copy(
                renderProgress = 75,
                statusText = "🔊 Audio Normalization & Noise Removal..."
            )

            delay(700)
            _renderingState.value = _renderingState.value.copy(
                renderProgress = 95,
                statusText = "🎬 Encoding 4K 60FPS Video Stream..."
            )

            delay(500)

            val existing = dao.getClipById(clipId)
            if (existing != null) {
                val exported = existing.copy(isExported = true)
                dao.updateClip(exported)
                _activeClip.value = exported
            }

            _renderingState.value = RenderingUiState(
                isRendering = false,
                renderProgress = 100,
                statusText = "Rendering Complete! Clip is ready for direct sharing.",
                completedClipId = clipId
            )
        }
    }

    fun resetRenderingState() {
        _renderingState.value = RenderingUiState()
    }

    fun generateViralHooksForTopic(topic: String, language: String = "Indonesian") {
        viewModelScope.launch {
            _isGeneratingHooks.value = true
            val hooks = geminiService.generateViralHooks(topic, language)
            _aiGeneratedHooks.value = hooks
            _isGeneratingHooks.value = false
        }
    }

    fun deleteClip(clip: ClipEntity) {
        viewModelScope.launch {
            dao.deleteClip(clip)
            if (_activeClip.value?.id == clip.id) {
                _activeClip.value = null
            }
        }
    }

    fun updateSaaSPlanTier(newTier: String) {
        viewModelScope.launch {
            val current = userSettings.value ?: SaaSUserSettingEntity()
            val newCredits = when(newTier) {
                "PRO_SAAS" -> 500
                "CREATOR" -> 200
                else -> 50
            }
            dao.insertOrUpdateSettings(
                current.copy(
                    planTier = newTier,
                    creditsRemaining = current.creditsRemaining + newCredits
                )
            )
        }
    }
}
