package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ClipEntity
import com.example.ui.components.VideoCanvasPlayer
import com.example.ui.components.ViralityBadge
import com.example.ui.theme.ElectricCyanSecondary
import com.example.ui.theme.FlameOrangeAccent
import com.example.ui.theme.NeonPurplePrimary
import com.example.ui.theme.SaASCardBorder
import com.example.ui.theme.SaASCardDark
import com.example.ui.theme.SaASSurfaceDark
import com.example.ui.theme.SubtitleCyan
import com.example.ui.theme.SubtitleGreen
import com.example.ui.theme.SubtitleYellow
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.ClipperViewModel

@Composable
fun ClipEditorScreen(
    viewModel: ClipperViewModel
) {
    val clips by viewModel.clips.collectAsState()
    val activeClip by viewModel.activeClip.collectAsState()
    val renderingState by viewModel.renderingState.collectAsState()
    val context = LocalContext.current

    // If active clip is null, select the first available clip
    val currentClip = activeClip ?: clips.firstOrNull()

    if (currentClip == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(com.example.ui.theme.SaaSBackgroundDark),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No clips available to edit.",
                    color = TextWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Go to 'Studio' tab to import or auto-generate clips!",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }
        }
        return
    }

    var editableHook by remember(currentClip.id) { mutableStateOf(currentClip.hookText) }
    var editableTranscript by remember(currentClip.id) { mutableStateOf(currentClip.transcript) }
    var selectedRatio by remember(currentClip.id) { mutableStateOf(currentClip.aspectRatio) }
    var selectedCaptionStyle by remember(currentClip.id) { mutableStateOf(currentClip.captionStyle) }
    var selectedPlatform by remember(currentClip.id) { mutableStateOf(currentClip.targetPlatform) }

    var sliderRange by remember(currentClip.id) {
        mutableStateOf(0f..30f)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(com.example.ui.theme.SaaSBackgroundDark)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Clip Selector Row
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Canvas & Multi-Track Studio",
                            color = TextWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Format, trim & style live captions",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }

                    ViralityBadge(score = currentClip.viralityScore)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Horizontal list of clip selector cards
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(clips) { clip ->
                        val isSelected = clip.id == currentClip.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) NeonPurplePrimary else SaASCardDark)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) ElectricCyanSecondary else SaASCardBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setActiveClip(clip) }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = clip.title.take(20) + "...",
                                color = if (isSelected) Color.White else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }

            // Interactive Video Canvas Player Preview
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    contentAlignment = Alignment.Center
                ) {
                    VideoCanvasPlayer(
                        thumbnailResName = "tech_podcast_thumb",
                        hookText = editableHook,
                        transcriptText = editableTranscript,
                        aspectRatioStr = selectedRatio,
                        captionStyle = selectedCaptionStyle,
                        targetPlatform = selectedPlatform,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Aspect Ratio Selector
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ContentCut, contentDescription = null, tint = ElectricCyanSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Aspect Ratio & Auto-Reframing", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                "9:16" to "9:16 (TikTok/Reels)",
                                "1:1" to "1:1 (Square)",
                                "16:9" to "16:9 (YouTube)",
                                "4:5" to "4:5 (FB Feed)"
                            ).forEach { (ratio, label) ->
                                val isSel = selectedRatio == ratio
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) NeonPurplePrimary else SaASCardDark)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSel) ElectricCyanSecondary else SaASCardBorder,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            selectedRatio = ratio
                                            viewModel.updateClipDetails(
                                                clipId = currentClip.id,
                                                aspectRatio = ratio,
                                                captionStyle = selectedCaptionStyle,
                                                hookText = editableHook,
                                                transcript = editableTranscript,
                                                startTimeMs = currentClip.startTimeMs,
                                                endTimeMs = currentClip.endTimeMs,
                                                targetPlatform = selectedPlatform
                                            )
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = ratio,
                                        color = if (isSel) Color.White else TextMuted,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Caption Style Selector
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = NeonPurplePrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Animated Subtitle Style Preset", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                "HORMOZI" to ("Hormozi Pop" to SubtitleYellow),
                                "CYBER_NEON" to ("Cyber Neon" to SubtitleCyan),
                                "MRBEAST" to ("MrBeast Bold" to SubtitleGreen),
                                "MINIMAL" to ("Clean Minimal" to Color.White)
                            ).forEach { (style, pair) ->
                                val (name, color) = pair
                                val isSel = selectedCaptionStyle == style
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) SaASCardDark else SaASCardDark.copy(alpha = 0.5f))
                                        .border(
                                            width = if (isSel) 2.dp else 1.dp,
                                            color = if (isSel) color else SaASCardBorder,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable {
                                            selectedCaptionStyle = style
                                            viewModel.updateClipDetails(
                                                clipId = currentClip.id,
                                                aspectRatio = selectedRatio,
                                                captionStyle = style,
                                                hookText = editableHook,
                                                transcript = editableTranscript,
                                                startTimeMs = currentClip.startTimeMs,
                                                endTimeMs = currentClip.endTimeMs,
                                                targetPlatform = selectedPlatform
                                            )
                                        }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = name,
                                        color = color,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hook Banner Editor
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Title, contentDescription = null, tint = FlameOrangeAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Top Hook Text Banner", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editableHook,
                            onValueChange = {
                                editableHook = it
                                viewModel.updateClipDetails(
                                    clipId = currentClip.id,
                                    aspectRatio = selectedRatio,
                                    captionStyle = selectedCaptionStyle,
                                    hookText = it,
                                    transcript = editableTranscript,
                                    startTimeMs = currentClip.startTimeMs,
                                    endTimeMs = currentClip.endTimeMs,
                                    targetPlatform = selectedPlatform
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FlameOrangeAccent,
                                unfocusedBorderColor = SaASCardBorder,
                                focusedContainerColor = SaASCardDark,
                                unfocusedContainerColor = SaASCardDark,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Transcript / Subtitles Editor
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Subtitles, contentDescription = null, tint = ElectricCyanSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Speech Transcript & Subtitles", color = TextWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = editableTranscript,
                            onValueChange = {
                                editableTranscript = it
                                viewModel.updateClipDetails(
                                    clipId = currentClip.id,
                                    aspectRatio = selectedRatio,
                                    captionStyle = selectedCaptionStyle,
                                    hookText = editableHook,
                                    transcript = it,
                                    startTimeMs = currentClip.startTimeMs,
                                    endTimeMs = currentClip.endTimeMs,
                                    targetPlatform = selectedPlatform
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ElectricCyanSecondary,
                                unfocusedBorderColor = SaASCardBorder,
                                focusedContainerColor = SaASCardDark,
                                unfocusedContainerColor = SaASCardDark,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Timeline Trim Slider
                        Text("Timeline Trimming (0s - 30s)", color = TextMuted, fontSize = 11.sp)
                        RangeSlider(
                            value = sliderRange,
                            onValueChange = { sliderRange = it },
                            valueRange = 0f..30f,
                            colors = SliderDefaults.colors(
                                thumbColor = ElectricCyanSecondary,
                                activeTrackColor = NeonPurplePrimary,
                                inactiveTrackColor = SaASCardBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Target Social Platform
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Target Export Platform:", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf("TIKTOK", "REELS", "SHORTS", "FB_REELS").forEach { p ->
                                val isSel = selectedPlatform == p
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) ElectricCyanSecondary else SaASCardDark)
                                        .clickable {
                                            selectedPlatform = p
                                            viewModel.updateClipDetails(
                                                clipId = currentClip.id,
                                                aspectRatio = selectedRatio,
                                                captionStyle = selectedCaptionStyle,
                                                hookText = editableHook,
                                                transcript = editableTranscript,
                                                startTimeMs = currentClip.startTimeMs,
                                                endTimeMs = currentClip.endTimeMs,
                                                targetPlatform = p
                                            )
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = p,
                                        color = if (isSel) Color.Black else TextWhite,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Export CTA Button
            item {
                Button(
                    onClick = {
                        viewModel.exportAndRenderClip(currentClip.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Unspecified),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(
                            brush = Brush.horizontalGradient(listOf(NeonPurplePrimary, ElectricCyanSecondary)),
                            shape = RoundedCornerShape(14.dp)
                        )
                ) {
                    Icon(Icons.Default.FileDownload, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (currentClip.isExported) "Re-Render & Export 4K Short" else "Render & Export 4K Short",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // Rendering Progress Dialog / Render Finish Sheet
        if (renderingState.isRendering || renderingState.completedClipId != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.88f))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(24.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(NeonPurplePrimary, ElectricCyanSecondary))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (renderingState.isRendering) {
                            CircularProgressIndicator(
                                color = NeonPurplePrimary,
                                strokeWidth = 4.dp,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("AI Video Rendering...", color = TextWhite, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(renderingState.statusText, color = ElectricCyanSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(16.dp))
                            LinearProgressIndicator(
                                progress = { renderingState.renderProgress / 100f },
                                color = ElectricCyanSecondary,
                                trackColor = SaASCardDark,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        } else {
                            // Completed Render
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(ElectricCyanSecondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(32.dp))
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Render Complete! 🚀", color = TextWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Your 4K 60FPS video clip is ready for $selectedPlatform!", color = TextMuted, fontSize = 12.sp)

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, "${currentClip.title}\n\n${currentClip.hashtags}")
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Share Video Clip"))
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurplePrimary),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Share Clip", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = {
                                        Toast.makeText(context, "Saved MP4 to Gallery!", Toast.LENGTH_SHORT).show()
                                        viewModel.resetRenderingState()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SaASCardDark),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = TextWhite)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Close", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
