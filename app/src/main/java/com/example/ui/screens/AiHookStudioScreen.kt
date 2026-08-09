package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElectricCyanSecondary
import com.example.ui.theme.FlameOrangeAccent
import com.example.ui.theme.NeonPurplePrimary
import com.example.ui.theme.SaASCardBorder
import com.example.ui.theme.SaASCardDark
import com.example.ui.theme.SaASSurfaceDark
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextWhite
import com.example.ui.viewmodel.ClipperViewModel

@Composable
fun AiHookStudioScreen(
    viewModel: ClipperViewModel,
    onNavigateToCanvas: () -> Unit
) {
    val aiHooks by viewModel.aiGeneratedHooks.collectAsState()
    val isGenerating by viewModel.isGeneratingHooks.collectAsState()
    val activeClip by viewModel.activeClip.collectAsState()

    var topicInput by remember { mutableStateOf("Investasi Crypto & AI Agent") }
    var selectedLanguage by remember { mutableStateOf("Indonesian") }

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    val promptTemplates = remember {
        listOf(
            "Curiosity Gap" to "Stop doing this mistake!",
            "Contrarian" to "Why 99% of people fail at this...",
            "Secret Hack" to "3 secret tricks the pros hide!",
            "Urgency" to "Watch this before starting..."
        )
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
            // Header
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Viral Hook & Script Studio",
                            color = TextWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "Powered by Gemini 3.5 Flash AI",
                            color = ElectricCyanSecondary,
                            fontSize = 12.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = NeonPurplePrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            // Topic Form Input
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(20.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(NeonPurplePrimary, ElectricCyanSecondary))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = FlameOrangeAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enter Video Topic or Niche:", color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = topicInput,
                            onValueChange = { topicInput = it },
                            placeholder = { Text("e.g. Real Estate, Fitness Tips, AI SaaS...", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonPurplePrimary,
                                unfocusedBorderColor = SaASCardBorder,
                                focusedContainerColor = SaASCardDark,
                                unfocusedContainerColor = SaASCardDark,
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite
                            ),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Quick angle templates
                        Text("Hook Angle Presets:", color = TextMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            promptTemplates.take(2).forEach { (title, subtitle) ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SaASCardDark)
                                        .border(1.dp, SaASCardBorder, RoundedCornerShape(10.dp))
                                        .clickable {
                                            topicInput = "$topicInput ($title Angle)"
                                        }
                                        .padding(8.dp)
                                ) {
                                    Column {
                                        Text(title, color = ElectricCyanSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(subtitle, color = TextMuted, fontSize = 9.sp, maxLines = 1)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.generateViralHooksForTopic(topicInput, selectedLanguage)
                            },
                            enabled = !isGenerating,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Unspecified),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(
                                    brush = Brush.horizontalGradient(listOf(FlameOrangeAccent, NeonPurplePrimary)),
                                    shape = RoundedCornerShape(14.dp)
                                )
                        ) {
                            if (isGenerating) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Gemini Thinking...", color = Color.White, fontSize = 14.sp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Generate 5 Viral Hooks", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Results List
            item {
                Text(
                    text = "AI Generated Viral Openers:",
                    color = TextWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (aiHooks.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tap 'Generate 5 Viral Hooks' above to create high-conversion video openers!",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(aiHooks) { hook ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🔥",
                                fontSize = 20.sp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = hook,
                                color = TextWhite,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(hook))
                                    Toast.makeText(context, "Hook copied!", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = ElectricCyanSecondary, modifier = Modifier.size(18.dp))
                            }

                            if (activeClip != null) {
                                Button(
                                    onClick = {
                                        viewModel.updateClipDetails(
                                            clipId = activeClip!!.id,
                                            aspectRatio = activeClip!!.aspectRatio,
                                            captionStyle = activeClip!!.captionStyle,
                                            hookText = hook,
                                            transcript = activeClip!!.transcript,
                                            startTimeMs = activeClip!!.startTimeMs,
                                            endTimeMs = activeClip!!.endTimeMs,
                                            targetPlatform = activeClip!!.targetPlatform
                                        )
                                        Toast.makeText(context, "Applied hook to active canvas clip!", Toast.LENGTH_SHORT).show()
                                        onNavigateToCanvas()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPurplePrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(start = 4.dp)
                                ) {
                                    Text("Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}
