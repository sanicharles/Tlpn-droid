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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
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
fun SaaSProfileScreen(
    viewModel: ClipperViewModel
) {
    val userSettings by viewModel.userSettings.collectAsState()
    val context = LocalContext.current

    var autoFaceTracking by remember { mutableStateOf(userSettings?.autoFaceTracking ?: true) }
    var activeWatermark by remember { mutableStateOf(userSettings?.activeWatermark ?: false) }
    var hd4kQuality by remember { mutableStateOf(true) }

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
            // Header User Card
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(20.dp),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(NeonPurplePrimary, ElectricCyanSecondary))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(NeonPurplePrimary, FlameOrangeAccent))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = userSettings?.userName ?: "Alex Riviera",
                                        color = TextWhite,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Default.Verified,
                                        contentDescription = "Verified Pro",
                                        tint = ElectricCyanSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = "Plan: ${userSettings?.planTier ?: "PRO_SAAS"}",
                                    color = NeonPurplePrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Credits Info Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SaASCardDark, RoundedCornerShape(12.dp))
                                .border(1.dp, SaASCardBorder, RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = FlameOrangeAccent, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text("AI Fast Credits Remaining", color = TextMuted, fontSize = 11.sp)
                                        Text("${userSettings?.creditsRemaining ?: 180} Credits", color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Button(
                                    onClick = {
                                        viewModel.updateSaaSPlanTier("PRO_SAAS")
                                        Toast.makeText(context, "Added +500 Credits!", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricCyanSecondary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("+ Top Up", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }

            // Analytics Widget
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Analytics, contentDescription = null, tint = ElectricCyanSecondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SaaS Repurposing Analytics", color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AnalyticMetricCard("Estimated Views", "+1.42M", FlameOrangeAccent, Modifier.weight(1f))
                            AnalyticMetricCard("Clips Created", "32 Shorts", ElectricCyanSecondary, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AnalyticMetricCard("Hours Saved", "48 Hours", NeonPurplePrimary, Modifier.weight(1f))
                            AnalyticMetricCard("Avg Virality Score", "96.4%", Color(0xFF10B981), Modifier.weight(1f))
                        }
                    }
                }
            }

            // Subscription Plan Switcher
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = FlameOrangeAccent)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SaaS Plan Tiers", color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        listOf(
                            Triple("PRO_SAAS", "PRO SaaS ($29/mo)", "Unlimited AI Fast Queue, 4K UHD 60FPS, Gemini 3.5 Pro"),
                            Triple("CREATOR", "Creator ($12/mo)", "200 AI Clips/mo, 1080p Export"),
                            Triple("FREE", "Starter Free", "50 Free Credits")
                        ).forEach { (tier, title, desc) ->
                            val isSel = (userSettings?.planTier ?: "PRO_SAAS") == tier
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSel) SaASCardDark else SaASCardDark.copy(alpha = 0.4f))
                                    .border(
                                        width = if (isSel) 1.5.dp else 1.dp,
                                        color = if (isSel) NeonPurplePrimary else SaASCardBorder,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        viewModel.updateSaaSPlanTier(tier)
                                        Toast.makeText(context, "Switched plan to $title", Toast.LENGTH_SHORT).show()
                                    }
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, color = if (isSel) TextWhite else TextMuted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                        Text(desc, color = TextMuted, fontSize = 10.sp)
                                    }
                                    if (isSel) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = ElectricCyanSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // App Settings
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SaASSurfaceDark),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Rendering & AI Settings", color = TextWhite, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("AI Face Auto-Reframing", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Tracks active speaker & centers in 9:16 frame", color = TextMuted, fontSize = 11.sp)
                            }
                            Switch(
                                checked = autoFaceTracking,
                                onCheckedChange = { autoFaceTracking = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyanSecondary, checkedTrackColor = NeonPurplePrimary)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("4K 60FPS High-Bitrate Export", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Maximum resolution for TikTok & Shorts", color = TextMuted, fontSize = 11.sp)
                            }
                            Switch(
                                checked = hd4kQuality,
                                onCheckedChange = { hd4kQuality = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyanSecondary, checkedTrackColor = NeonPurplePrimary)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Watermark Logo Overlay", color = TextWhite, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Text("Add subtle brand watermark on export", color = TextMuted, fontSize = 11.sp)
                            }
                            Switch(
                                checked = activeWatermark,
                                onCheckedChange = { activeWatermark = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = ElectricCyanSecondary, checkedTrackColor = NeonPurplePrimary)
                            )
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

@Composable
fun AnalyticMetricCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(SaASCardDark, RoundedCornerShape(12.dp))
            .border(1.dp, SaASCardBorder, RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(label, color = TextMuted, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = valueColor, fontSize = 15.sp, fontWeight = FontWeight.Black)
        }
    }
}
