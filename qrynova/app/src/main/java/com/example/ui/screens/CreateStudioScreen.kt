package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GenRequestType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CreateTab

@Composable
fun CreateStudioScreen(
    initialPrompt: String,
    onCreateTextPost: (String) -> Unit,
    onSubmitGenRequestWithAdGate: (
        type: GenRequestType,
        prompt: String,
        resolution: String,
        dimensions: String,
        durationSeconds: Int,
        motionStyle: String,
        referenceImagePrompt: String?
    ) -> Unit
) {
    var selectedTab by remember { mutableStateOf(CreateTab.IMAGE_GEN) }
    var promptText by remember { mutableStateOf(initialPrompt) }
    var referenceImagePromptText by remember { mutableStateOf("") }
    var selectedResolution by remember { mutableStateOf("4K UHD") }
    var selectedDimensions by remember { mutableStateOf("16:9") }
    var selectedStyle by remember { mutableStateOf("Cyberpunk") }
    var selectedDuration by remember { mutableIntStateOf(5) }

    val stylePresets = listOf("Cyberpunk", "Anime VFX", "Photorealistic", "3D Render", "Retro Sci-Fi", "Studio Lighting")
    val resolutions = listOf("1080p Full HD", "4K UHD", "8K Cinematic")
    val dimensions = listOf("16:9 Landscape", "1:1 Square", "9:16 Portrait/Reels", "4:3 Standard")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("create_studio_screen")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "QRYNOVA AI Studio",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Text(
                    text = "Request AI Images, Videos or Publish Text Updates",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = null,
                tint = AmberGold,
                modifier = Modifier.size(28.dp)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Creator Studio Tabs
        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            containerColor = DarkSurface,
            contentColor = TextPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab.ordinal]),
                    color = BluePrimary
                )
            }
        ) {
            CreateTab.entries.forEach { tab ->
                Tab(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    modifier = Modifier.testTag("studio_tab_${tab.name}"),
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (tab) {
                                    CreateTab.TEXT_POST -> Icons.Default.TextFields
                                    CreateTab.IMAGE_GEN -> Icons.Default.Image
                                    CreateTab.VIDEO_GEN -> Icons.Default.Movie
                                    CreateTab.IMAGE_TO_VIDEO -> Icons.Default.SlowMotionVideo
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (selectedTab == tab) Color(0xFF60A5FA) else TextMuted
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when (tab) {
                                    CreateTab.TEXT_POST -> "Text"
                                    CreateTab.IMAGE_GEN -> "Image"
                                    CreateTab.VIDEO_GEN -> "Video"
                                    CreateTab.IMAGE_TO_VIDEO -> "Img2Vid"
                                },
                                fontSize = 11.sp,
                                fontWeight = if (selectedTab == tab) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Form Container
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {

                // Primary Prompt Input
                Text(
                    text = when (selectedTab) {
                        CreateTab.TEXT_POST -> "Social Feed Update Text"
                        CreateTab.IMAGE_GEN -> "AI Image Prompt Instructions"
                        CreateTab.VIDEO_GEN -> "AI Video Scene Motion Prompt"
                        CreateTab.IMAGE_TO_VIDEO -> "Motion Animation Instructions"
                    },
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = promptText,
                    onValueChange = { promptText = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("studio_prompt_input"),
                    placeholder = {
                        Text(
                            text = when (selectedTab) {
                                CreateTab.TEXT_POST -> "Write your creator update, AI prompt tips or thoughts..."
                                CreateTab.IMAGE_GEN -> "Describe the image scene, lighting, camera angle & atmospheric details..."
                                CreateTab.VIDEO_GEN -> "Describe the video camera motion, subject movement, volumetric fog..."
                                CreateTab.IMAGE_TO_VIDEO -> "Describe how the image elements should animate and move..."
                            },
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant,
                        focusedBorderColor = BluePrimary,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )

                // Optional Reference Image Prompt Input (For Img2Vid or Reference Image input)
                if (selectedTab == CreateTab.IMAGE_TO_VIDEO || selectedTab == CreateTab.IMAGE_GEN) {
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Optional Reference Concept / Source Details",
                        color = TextPrimary.copy(alpha = 0.9f),
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = referenceImagePromptText,
                        onValueChange = { referenceImagePromptText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("studio_reference_input"),
                        placeholder = { Text("e.g., Use reference image style: Neon Dhaka portrait in rain", color = TextMuted, fontSize = 12.sp) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = DarkSurfaceVariant,
                            unfocusedContainerColor = DarkSurfaceVariant,
                            focusedBorderColor = Color(0xFF60A5FA),
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        singleLine = true
                    )
                }

                // AI Options (Style, Aspect Ratio, Resolution, Duration)
                if (selectedTab != CreateTab.TEXT_POST) {
                    Spacer(modifier = Modifier.height(18.dp))

                    // Style Presets
                    Text("Style Preset", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(stylePresets) { style ->
                            val isSelected = style == selectedStyle
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFF2563EB) else DarkSurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF60A5FA) else DarkBorder),
                                modifier = Modifier.clickable { selectedStyle = style }
                            ) {
                                Text(
                                    text = style,
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Dimensions / Aspect Ratio
                    Text("Dimensions / Aspect Ratio", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(dimensions) { dim ->
                            val isSelected = dim == selectedDimensions
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFF2563EB) else DarkSurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF60A5FA) else DarkBorder),
                                modifier = Modifier.clickable { selectedDimensions = dim }
                            ) {
                                Text(
                                    text = dim,
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Resolutions
                    Text("Render Resolution", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(resolutions) { res ->
                            val isSelected = res == selectedResolution
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) Color(0xFF2563EB) else DarkSurfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF60A5FA) else DarkBorder),
                                modifier = Modifier.clickable { selectedResolution = res }
                            ) {
                                Text(
                                    text = res,
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Duration (If Video or Img2Vid)
                    if (selectedTab == CreateTab.VIDEO_GEN || selectedTab == CreateTab.IMAGE_TO_VIDEO) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Video Duration", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(5, 10).forEach { dur ->
                                val isSelected = dur == selectedDuration
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) Color(0xFF2563EB) else DarkSurfaceVariant,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF60A5FA) else DarkBorder),
                                    modifier = Modifier.clickable { selectedDuration = dur }
                                ) {
                                    Text(
                                        text = "${dur}s High FPS",
                                        color = TextPrimary,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Submit Action Button
                if (selectedTab == CreateTab.TEXT_POST) {
                    Button(
                        onClick = { onCreateTextPost(promptText) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("publish_text_post_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Publish Text Update to Feed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                } else {
                    Button(
                        onClick = {
                            val genType = when (selectedTab) {
                                CreateTab.IMAGE_GEN -> GenRequestType.IMAGE_GEN
                                CreateTab.VIDEO_GEN -> GenRequestType.VIDEO_GEN
                                CreateTab.IMAGE_TO_VIDEO -> GenRequestType.IMAGE_TO_VIDEO
                                else -> GenRequestType.IMAGE_GEN
                            }
                            onSubmitGenRequestWithAdGate(
                                genType,
                                promptText,
                                selectedResolution,
                                selectedDimensions,
                                selectedDuration,
                                selectedStyle,
                                referenceImagePromptText.ifBlank { null }
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("submit_ai_request_adgate_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberGold)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Submit Request via 10s Ad-Gate Queue",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}
