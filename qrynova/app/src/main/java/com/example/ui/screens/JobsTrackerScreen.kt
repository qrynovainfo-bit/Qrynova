package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.GenRequestType
import com.example.data.model.GenStatus
import com.example.data.model.GenerationRequestEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseHeart
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun JobsTrackerScreen(
    genRequests: List<GenerationRequestEntity>,
    onPublishToFeed: (request: GenerationRequestEntity, commentText: String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .testTag("jobs_tracker_screen")
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Generation Queue Tracker",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Text(
                    text = "Track status of your AI Image/Video Requests",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF60A5FA))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.HourglassTop,
                        contentDescription = null,
                        tint = Color(0xFF60A5FA),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${genRequests.size} Jobs",
                        color = Color(0xFF60A5FA),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (genRequests.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Empty Jobs",
                        tint = BluePrimary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Generation Requests Yet",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Submit an Image or Video Request in the Studio tab!",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 90.dp)
            ) {
                items(genRequests, key = { it.id }) { req ->
                    JobTrackerCard(
                        request = req,
                        onPublishToFeed = { commentText ->
                            onPublishToFeed(req, commentText)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun JobTrackerCard(
    request: GenerationRequestEntity,
    onPublishToFeed: (String) -> Unit
) {
    var publishComment by remember { mutableStateOf("") }
    var isPublishSectionOpen by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            when (request.status) {
                GenStatus.COMPLETED -> EmeraldSuccess
                GenStatus.IN_PROGRESS -> Color(0xFF60A5FA)
                GenStatus.PENDING -> AmberGold
                GenStatus.FAILED -> RoseHeart
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("job_card_${request.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Status Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = when (request.status) {
                            GenStatus.COMPLETED -> Icons.Default.CheckCircle
                            GenStatus.IN_PROGRESS -> Icons.Default.Refresh
                            GenStatus.PENDING -> Icons.Default.HourglassTop
                            GenStatus.FAILED -> Icons.Default.HourglassTop
                        },
                        contentDescription = null,
                        tint = when (request.status) {
                            GenStatus.COMPLETED -> EmeraldSuccess
                            GenStatus.IN_PROGRESS -> Color(0xFF60A5FA)
                            GenStatus.PENDING -> AmberGold
                            GenStatus.FAILED -> RoseHeart
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (request.requestType) {
                            GenRequestType.IMAGE_GEN -> "AI IMAGE REQUEST"
                            GenRequestType.VIDEO_GEN -> "AI VIDEO REQUEST"
                            GenRequestType.IMAGE_TO_VIDEO -> "IMG-TO-VIDEO REQUEST"
                        },
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (request.status) {
                        GenStatus.COMPLETED -> EmeraldSuccess.copy(alpha = 0.15f)
                        GenStatus.IN_PROGRESS -> Color(0xFF60A5FA).copy(alpha = 0.15f)
                        GenStatus.PENDING -> AmberGold.copy(alpha = 0.15f)
                        GenStatus.FAILED -> RoseHeart.copy(alpha = 0.15f)
                    }
                ) {
                    Text(
                        text = request.status.name,
                        color = when (request.status) {
                            GenStatus.COMPLETED -> EmeraldSuccess
                            GenStatus.IN_PROGRESS -> Color(0xFF60A5FA)
                            GenStatus.PENDING -> AmberGold
                            GenStatus.FAILED -> RoseHeart
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Prompt
            Text(
                text = request.prompt,
                color = TextPrimary.copy(alpha = 0.9f),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Metadata Row
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Res: ${request.resolution}", color = TextSecondary, fontSize = 11.sp)
                Text(text = "Aspect: ${request.dimensions}", color = TextSecondary, fontSize = 11.sp)
                Text(text = "Style: ${request.motionStyle}", color = TextSecondary, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Bar if in progress
            if (request.status == GenStatus.IN_PROGRESS || request.status == GenStatus.PENDING) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Priority Ad-Gate Rendering: ${request.progressPercent}%",
                            color = Color(0xFF60A5FA),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "~${request.estimatedSecondsRemaining}s left",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = { request.progressPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = Color(0xFF3B82F6),
                        trackColor = DarkSurfaceVariant
                    )
                }
            }

            // Completed Result Preview
            if (request.status == GenStatus.COMPLETED && !request.resultMediaUrl.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                ) {
                    AsyncImage(
                        model = request.resultMediaUrl,
                        contentDescription = "AI Generated Output",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (!isPublishSectionOpen) {
                    Button(
                        onClick = { isPublishSectionOpen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("open_publish_to_feed_button_${request.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Default.Publish, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Publish AI Result to QRYNOVA Feed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DarkSurfaceVariant, RoundedCornerShape(14.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Add Creator Caption to Post",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = publishComment,
                            onValueChange = { publishComment = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("publish_comment_input_${request.id}"),
                            placeholder = { Text("Write a caption for your AI post...", color = TextMuted, fontSize = 12.sp) },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = DarkSurface,
                                unfocusedContainerColor = DarkSurface,
                                focusedBorderColor = Color(0xFF60A5FA),
                                unfocusedBorderColor = DarkBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                onPublishToFeed(publishComment)
                                isPublishSectionOpen = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .testTag("confirm_publish_feed_button_${request.id}"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess)
                        ) {
                            Text("Post Now to Feed", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
