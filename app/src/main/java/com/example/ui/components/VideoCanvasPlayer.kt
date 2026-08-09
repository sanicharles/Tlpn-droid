package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ElectricCyanSecondary
import com.example.ui.theme.FlameOrangeAccent
import com.example.ui.theme.NeonPurplePrimary
import com.example.ui.theme.SaASCardDark
import com.example.ui.theme.SubtitleCyan
import com.example.ui.theme.SubtitleGreen
import com.example.ui.theme.SubtitleYellow
import com.example.ui.theme.TextWhite
import kotlinx.coroutines.delay

@Composable
fun VideoCanvasPlayer(
    thumbnailResName: String,
    hookText: String,
    transcriptText: String,
    aspectRatioStr: String = "9:16",
    captionStyle: String = "HORMOZI",
    targetPlatform: String = "TIKTOK",
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.35f) }
    var activeWordIndex by remember { mutableStateOf(0) }

    val words = remember(transcriptText) {
        transcriptText.split(" ").filter { it.isNotBlank() }
    }

    // Subtitle word animation loop
    LaunchedEffect(isPlaying, words) {
        if (isPlaying && words.isNotEmpty()) {
            while (true) {
                delay(320)
                activeWordIndex = (activeWordIndex + 1) % words.size
                progress = (activeWordIndex.toFloat() / words.size.coerceAtLeast(1))
            }
        }
    }

    // Infinite pulse transition for active subtitle pop
    val infiniteTransition = rememberInfiniteTransition(label = "subtitle_pop")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val aspectRatioValue = when (aspectRatioStr) {
        "1:1" -> 1.0f
        "16:9" -> 16f / 9f
        "4:5" -> 4f / 5f
        else -> 9f / 16f // Default vertical 9:16
    }

    Box(
        modifier = modifier
            .aspectRatio(aspectRatioValue)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.Black)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(NeonPurplePrimary, ElectricCyanSecondary)),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        // Thumbnail / Simulated video background
        val context = LocalContext.current
        val drawableId = remember(thumbnailResName) {
            val id = context.resources.getIdentifier(thumbnailResName, "drawable", context.packageName)
            if (id != 0) id else R.drawable.ic_launcher_background
        }

        Image(
            painter = painterResource(id = drawableId),
            contentDescription = "Video Stream Preview",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark Vignette Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.65f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Top Bar: Target Platform Badge + AI Face Tracking Indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .border(0.5.dp, ElectricCyanSecondary, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "📱 $targetPlatform ($aspectRatioStr)",
                    color = ElectricCyanSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(FlameOrangeAccent)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "AI Reframing",
                    color = TextWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Top Hook Banner (If Present)
        if (hookText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 46.dp, start = 16.dp, end = 16.dp)
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                FlameOrangeAccent.copy(alpha = 0.95f),
                                Color(0xFF9333EA).copy(alpha = 0.95f)
                            )
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "🔥 HOOK: $hookText",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Center Animated Captions / Subtitle Overlay
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (words.isNotEmpty()) {
                    val currentWord = words.getOrElse(activeWordIndex) { "" }
                    val prevWord = words.getOrElse((activeWordIndex - 1 + words.size) % words.size) { "" }
                    val nextWord = words.getOrElse((activeWordIndex + 1) % words.size) { "" }

                    when (captionStyle) {
                        "HORMOZI" -> {
                            // Alex Hormozi Style: Big Bold Yellow/Green Highlighting
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$prevWord ",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentWord.uppercase(),
                                    color = SubtitleYellow,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.SansSerif,
                                    modifier = Modifier
                                        .scale(pulseScale)
                                        .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                                Text(
                                    text = " $nextWord",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        "CYBER_NEON" -> {
                            // Cyber Neon Glow
                            Text(
                                text = "✨ $currentWord ✨".uppercase(),
                                color = SubtitleCyan,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier
                                    .scale(pulseScale)
                                    .background(SaASCardDark.copy(alpha = 0.9f), RoundedCornerShape(10.dp))
                                    .border(1.dp, SubtitleCyan, RoundedCornerShape(10.dp))
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        "MRBEAST" -> {
                            // MrBeast Style: Green/White High Energy
                            Text(
                                text = currentWord,
                                color = SubtitleGreen,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier
                                    .scale(pulseScale)
                                    .background(Color.Black, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        else -> {
                            // Minimal Clean
                            Text(
                                text = "$prevWord $currentWord $nextWord",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Watermark logo
        Text(
            text = "⚡ CLIPPER PRO AI",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 44.dp, end = 12.dp)
        )

        // Bottom Controls Scrubber Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = TextWhite
                    )
                }

                Slider(
                    value = progress,
                    onValueChange = { progress = it },
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyanSecondary,
                        activeTrackColor = NeonPurplePrimary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = "Audio Volume",
                    tint = TextWhite,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
