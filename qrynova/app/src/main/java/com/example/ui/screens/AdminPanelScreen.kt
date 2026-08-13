package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AdPlacementEntity
import com.example.data.model.GenRequestType
import com.example.data.model.GenStatus
import com.example.data.model.GenerationRequestEntity
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPanelScreen(
    genRequests: List<GenerationRequestEntity>,
    adPlacements: List<AdPlacementEntity>,
    onUpdateGenStatusAndResult: (requestId: String, status: GenStatus, resultUrl: String?) -> Unit,
    onSaveAdPlacement: (AdPlacementEntity) -> Unit,
    onTestAdGate: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val dateFormat = remember { SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(16.dp)
            .testTag("admin_panel_screen")
    ) {
        // Admin Header Banner
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFD97706)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "QRYNOVA Admin Control Panel",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "Manage AI Requests Queue & Admin Ad Placements",
                        color = AmberGold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation Tabs
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = DarkSurface,
            contentColor = TextPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = AmberGold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.testTag("admin_tab_queue"),
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.HourglassTop, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (selectedTab == 0) AmberGold else TextMuted)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Requests Queue (${genRequests.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.testTag("admin_tab_ads"),
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (selectedTab == 1) AmberGold else TextMuted)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ad Management", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (selectedTab) {
            0 -> {
                // Generation Requests List for Admin
                if (genRequests.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No generation requests currently in database queue.", color = TextMuted)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(genRequests) { request ->
                            AdminGenRequestCard(
                                request = request,
                                formattedTime = dateFormat.format(Date(request.createdAt)),
                                onUpdateStatusAndResult = { status, resultUrl ->
                                    onUpdateGenStatusAndResult(request.id, status, resultUrl)
                                }
                            )
                        }
                    }
                }
            }
            1 -> {
                // Ad Placement Configurations List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Button(
                            onClick = onTestAdGate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("admin_test_ad_gate_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                        ) {
                            Icon(imageVector = Icons.Default.Code, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Current 10s Ad Gate Modal", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    items(adPlacements) { placement ->
                        AdminAdPlacementCard(
                            placement = placement,
                            onSave = onSaveAdPlacement
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminGenRequestCard(
    request: GenerationRequestEntity,
    formattedTime: String,
    onUpdateStatusAndResult: (GenStatus, String?) -> Unit
) {
    var resultMediaInput by remember { mutableStateOf(request.resultMediaUrl ?: "") }
    var selectedStatus by remember { mutableStateOf(request.status) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (request.requestType == GenRequestType.IMAGE_GEN) Icons.Default.Image else Icons.Default.Movie,
                        contentDescription = null,
                        tint = if (request.requestType == GenRequestType.IMAGE_GEN) Color(0xFF60A5FA) else Color(0xFFC084FC),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${request.requestType.name} — #${request.id.takeLast(6)}",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = when (request.status) {
                        GenStatus.PENDING -> Color(0xFFF59E0B).copy(alpha = 0.2f)
                        GenStatus.IN_PROGRESS -> Color(0xFF3B82F6).copy(alpha = 0.2f)
                        GenStatus.COMPLETED -> Color(0xFF10B981).copy(alpha = 0.2f)
                        GenStatus.FAILED -> Color(0xFFEF4444).copy(alpha = 0.2f)
                    }
                ) {
                    Text(
                        text = if (request.status == GenStatus.IN_PROGRESS) "PROCESSING" else request.status.name,
                        color = when (request.status) {
                            GenStatus.PENDING -> AmberGold
                            GenStatus.IN_PROGRESS -> Color(0xFF60A5FA)
                            GenStatus.COMPLETED -> Color(0xFF34D399)
                            GenStatus.FAILED -> Color(0xFFF87171)
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Details
            Text(text = "User: ${request.username} (${request.userId}) | Submitted: $formattedTime", color = TextMuted, fontSize = 11.5.sp)
            Text(text = "Prompt: ${request.prompt}", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(vertical = 4.dp))
            Text(text = "Resolution: ${request.resolution} | Ratio: ${request.aspectRatio} | Pixels: ${request.pixelSize}", color = TextSecondary, fontSize = 11.sp)
            Text(text = "Duration: ${request.durationSeconds}s | Motion: ${request.motionStyle}", color = TextSecondary, fontSize = 11.sp)

            if (!request.referenceImagePrompt.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Ref Image Prompt: ${request.referenceImagePrompt}", color = Color(0xFF93C5FD), fontSize = 11.sp)
            }

            Row(modifier = Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (request.adCompleted) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f)
                ) {
                    Text(
                        text = if (request.adCompleted) "✓ 10s Ad Watched" else "⚠ Ad Pending",
                        color = if (request.adCompleted) Color(0xFF34D399) else Color(0xFFF87171),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Result Attachment Field
            OutlinedTextField(
                value = resultMediaInput,
                onValueChange = { resultMediaInput = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Enter generated result file URL (e.g. https://...)", fontSize = 12.sp, color = TextMuted) },
                label = { Text("Result File / Media URL", fontSize = 11.sp) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurfaceVariant,
                    unfocusedContainerColor = DarkSurfaceVariant,
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Admin Status Buttons & Attach Button
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(GenStatus.PENDING, GenStatus.IN_PROGRESS, GenStatus.COMPLETED, GenStatus.FAILED).forEach { status ->
                        OutlinedButton(
                            onClick = {
                                selectedStatus = status
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedStatus == status) BluePrimary.copy(alpha = 0.3f) else Color.Transparent,
                                contentColor = if (selectedStatus == status) BluePrimary else TextSecondary
                            )
                        ) {
                            Text(
                                text = if (status == GenStatus.IN_PROGRESS) "PROC" else status.name.take(4),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        onUpdateStatusAndResult(selectedStatus, resultMediaInput.ifBlank { null })
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Attach Result & Notify User", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }
        }
    }
}

@Composable
fun AdminAdPlacementCard(
    placement: AdPlacementEntity,
    onSave: (AdPlacementEntity) -> Unit
) {
    var isEnabled by remember { mutableStateOf(placement.isEnabled) }
    var adCode by remember { mutableStateOf(placement.adCodeConfig) }
    var adRedirectUrl by remember { mutableStateOf(placement.adRedirectUrl) }
    var durationText by remember { mutableStateOf(placement.countdownDurationSeconds.toString()) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = placement.placementName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = "Placement ID: ${placement.id}", color = TextMuted, fontSize = 11.sp)
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = { isEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = BluePrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Watch Duration (Seconds):", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.weight(1f))
                OutlinedTextField(
                    value = durationText,
                    onValueChange = { durationText = it },
                    modifier = Modifier.width(80.dp),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = DarkSurfaceVariant,
                        unfocusedContainerColor = DarkSurfaceVariant,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Ad Redirect / Sponsor Destination URL:", color = TextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = adRedirectUrl,
                onValueChange = { adRedirectUrl = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("https://example.com/sponsor-ad", color = TextMuted, fontSize = 12.sp) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurfaceVariant,
                    unfocusedContainerColor = DarkSurfaceVariant,
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(text = "Ad Unit Network Code / Config Script:", color = TextSecondary, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = adCode,
                onValueChange = { adCode = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurfaceVariant,
                    unfocusedContainerColor = DarkSurfaceVariant,
                    focusedBorderColor = AmberGold,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val updated = placement.copy(
                        isEnabled = isEnabled,
                        adCodeConfig = adCode,
                        adRedirectUrl = adRedirectUrl,
                        countdownDurationSeconds = durationText.toIntOrNull() ?: 10,
                        lastUpdated = System.currentTimeMillis()
                    )
                    onSave(updated)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Placement Configuration", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}
