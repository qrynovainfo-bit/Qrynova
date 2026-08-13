package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.CommentEntity
import com.example.data.model.GenRequestType
import com.example.data.model.PostEntity
import com.example.data.model.PostType
import com.example.ui.theme.AmberGold
import com.example.ui.theme.BluePrimary
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseHeart
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FeedFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    posts: List<PostEntity>,
    activeFilter: FeedFilter,
    searchQuery: String,
    activeCommentPost: PostEntity?,
    commentsForPost: List<CommentEntity>,
    showTextPostEditorModal: Boolean = false,
    onFilterSelect: (FeedFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onLikeToggle: (PostEntity) -> Unit,
    onFollowToggle: (PostEntity) -> Unit,
    onOpenComments: (PostEntity) -> Unit,
    onCloseComments: () -> Unit,
    onAddComment: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onCreateTextPost: (String) -> Unit = {},
    onPrepareCreateTextPostWithAdGate: () -> Unit = {},
    onDismissTextPostEditor: () -> Unit = {},
    onSubmitGenRequestWithAdGate: (
        type: GenRequestType,
        prompt: String,
        resolution: String,
        dimensions: String,
        durationSeconds: Int,
        motionStyle: String,
        referenceImagePrompt: String?
    ) -> Unit = { _, _, _, _, _, _, _ -> }
) {
    val clipboardManager = LocalClipboardManager.current
    val commentSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Modal Sheet states for direct generation & creation
    var showImageGenModal by remember { mutableStateOf(false) }
    var showVideoGenModal by remember { mutableStateOf(false) }
    var showTextPostModal by remember { mutableStateOf(false) }
    var showCreateMenuModal by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .testTag("home_screen")
    ) {
        // Search & Header Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // PROMINENT TOP GENERATION ACTION AREA (Directly above Search Bar)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .testTag("top_generation_action_area"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // [ IMAGE GENERATION ] Button
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("home_image_gen_button")
                        .clickable { showImageGenModal = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.6f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF1E3A8A).copy(alpha = 0.9f),
                                        Color(0xFF2563EB).copy(alpha = 0.8f)
                                    )
                                )
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = "Image Generation",
                                tint = Color(0xFF93C5FD),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "IMAGE GENERATION",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = "4K / 8K AI Visuals",
                                    color = Color(0xFFBFDBFE),
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    }
                }

                // [ VIDEO GENERATION ] Button
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .testTag("home_video_gen_button")
                        .clickable { showVideoGenModal = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.6f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF4C1D95).copy(alpha = 0.9f),
                                        Color(0xFF7C3AED).copy(alpha = 0.8f)
                                    )
                                )
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = "Video Generation",
                                tint = Color(0xFFC084FC),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "VIDEO GENERATION",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                                Text(
                                    text = "Text & Image to Video",
                                    color = Color(0xFFE9D5FF),
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                    }
                }

                // [ + CREATE ] Button
                Surface(
                    modifier = Modifier
                        .size(58.dp)
                        .testTag("home_plus_create_button")
                        .clickable { showCreateMenuModal = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, AmberGold)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFFD97706),
                                        Color(0xFFF59E0B)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Create Menu",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = "CREATE",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 8.5.sp
                            )
                        }
                    }
                }
            }

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_search_input"),
                placeholder = { Text("Search prompts, creators, #Cyberpunk...", color = TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Search", tint = Color(0xFF60A5FA)) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(FeedFilter.entries.toTypedArray()) { filter ->
                    val isSelected = filter == activeFilter
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFilterSelect(filter) },
                        label = {
                            Text(
                                text = when (filter) {
                                    FeedFilter.ALL -> "⚡ All Feed"
                                    FeedFilter.TEXT -> "💬 Text Posts"
                                    FeedFilter.AI_SHOWCASE -> "✨ AI Showcase"
                                    FeedFilter.TRENDING -> "🔥 Trending"
                                    FeedFilter.FOLLOWING -> "👥 Following"
                                },
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF2563EB),
                            selectedLabelColor = Color.White,
                            containerColor = DarkSurface,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            selectedBorderColor = Color(0xFF60A5FA),
                            borderColor = DarkBorder
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("filter_chip_${filter.name}")
                    )
                }
            }
        }

        // Main Feed List
        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Empty Feed",
                        tint = BluePrimary,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No feed posts match your current filter",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Try switching filter tabs or search query",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    bottom = 90.dp,
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp
                )
            ) {
                items(posts, key = { it.id }) { post ->
                    PostCardItem(
                        post = post,
                        onLikeToggle = { onLikeToggle(post) },
                        onFollowToggle = { onFollowToggle(post) },
                        onOpenComments = { onOpenComments(post) },
                        onCopyPrompt = { prompt ->
                            clipboardManager.setText(AnnotatedString(prompt))
                            onShowMessage("Prompt copied to clipboard!")
                        },
                        onShare = {
                            onShowMessage("Shared QRYNOVA post link!")
                        }
                    )
                }
            }
        }
    }

    // Comment Modal Sheet
    if (activeCommentPost != null) {
        ModalBottomSheet(
            onDismissRequest = onCloseComments,
            sheetState = commentSheetState,
            containerColor = DarkSurface
        ) {
            CommentSheetContent(
                post = activeCommentPost,
                comments = commentsForPost,
                onAddComment = { text ->
                    onAddComment(activeCommentPost.id, text)
                }
            )
        }
    }

    // Creation & Generation Modal Sheets
    if (showCreateMenuModal) {
        ModalBottomSheet(
            onDismissRequest = { showCreateMenuModal = false },
            containerColor = DarkSurface
        ) {
            CreateMenuContent(
                onSelectImageGen = {
                    showCreateMenuModal = false
                    showImageGenModal = true
                },
                onSelectVideoGen = {
                    showCreateMenuModal = false
                    showVideoGenModal = true
                },
                onSelectTextPost = {
                    showCreateMenuModal = false
                    onPrepareCreateTextPostWithAdGate()
                }
            )
        }
    }

    if (showImageGenModal) {
        ModalBottomSheet(
            onDismissRequest = { showImageGenModal = false },
            containerColor = DarkSurface
        ) {
            ImageGenModalContent(
                onDismiss = { showImageGenModal = false },
                onSubmit = { prompt, res, dim, refImg ->
                    showImageGenModal = false
                    onSubmitGenRequestWithAdGate(
                        GenRequestType.IMAGE_GEN,
                        prompt,
                        res,
                        dim,
                        0,
                        "Photorealistic",
                        refImg
                    )
                }
            )
        }
    }

    if (showVideoGenModal) {
        ModalBottomSheet(
            onDismissRequest = { showVideoGenModal = false },
            containerColor = DarkSurface
        ) {
            VideoGenModalContent(
                onDismiss = { showVideoGenModal = false },
                onSubmit = { isImgToVideo, prompt, res, dim, dur, style, refImg ->
                    showVideoGenModal = false
                    val reqType = if (isImgToVideo) GenRequestType.IMAGE_TO_VIDEO else GenRequestType.VIDEO_GEN
                    onSubmitGenRequestWithAdGate(
                        reqType,
                        prompt,
                        res,
                        dim,
                        dur,
                        style,
                        refImg
                    )
                }
            )
        }
    }

    if (showTextPostModal || showTextPostEditorModal) {
        ModalBottomSheet(
            onDismissRequest = {
                showTextPostModal = false
                onDismissTextPostEditor()
            },
            containerColor = DarkSurface
        ) {
            TextPostModalContent(
                onDismiss = {
                    showTextPostModal = false
                    onDismissTextPostEditor()
                },
                onSubmit = { text ->
                    showTextPostModal = false
                    onCreateTextPost(text)
                }
            )
        }
    }
}

@Composable
fun CreateMenuContent(
    onSelectImageGen: () -> Unit,
    onSelectVideoGen: () -> Unit,
    onSelectTextPost: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("create_menu_sheet")
    ) {
        Text(
            text = "✨ QRYNOVA Creation Menu",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = "Select what you would like to generate or publish",
            color = TextSecondary,
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Image Gen Option
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectImageGen() }
                .testTag("create_menu_image_gen_option"),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2563EB).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = Color(0xFF60A5FA))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("✨ Image Generation", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Create 4K/8K AI images with custom dimensions & prompts", color = TextSecondary, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Video Gen Option
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectVideoGen() }
                .testTag("create_menu_video_gen_option"),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF7C3AED).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Movie, contentDescription = null, tint = Color(0xFFC084FC))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("🎬 Video Generation", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Text-to-Video and Image-to-Video AI engine", color = TextSecondary, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Text Post Option
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSelectTextPost() }
                .testTag("create_menu_text_post_option"),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurfaceVariant,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF59E0B).copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.TextFields, contentDescription = null, tint = AmberGold)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text("📝 Text Post", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Share text updates, prompt tips or questions to the feed", color = TextSecondary, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun ImageGenModalContent(
    onDismiss: () -> Unit,
    onSubmit: (prompt: String, resolution: String, dimensions: String, refImage: String?) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var refImgUrl by remember { mutableStateOf("") }
    var selectedRes by remember { mutableStateOf("4K UHD") }
    var selectedAspect by remember { mutableStateOf("16:9") }
    var showError by remember { mutableStateOf(false) }

    val resolutions = listOf("1080p Full HD", "4K UHD", "8K Cinematic")
    val aspectRatios = listOf("16:9", "1:1", "9:16", "4:3")

    val calculatedWidthHeight = when (selectedAspect) {
        "16:9" -> if (selectedRes.contains("8K")) "7680 x 4320 px" else if (selectedRes.contains("4K")) "3840 x 2160 px" else "1920 x 1080 px"
        "1:1" -> if (selectedRes.contains("8K")) "4096 x 4096 px" else if (selectedRes.contains("4K")) "2048 x 2048 px" else "1080 x 1080 px"
        "9:16" -> if (selectedRes.contains("8K")) "4320 x 7680 px" else if (selectedRes.contains("4K")) "2160 x 3840 px" else "1080 x 1920 px"
        else -> "1440 x 1080 px"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("image_gen_modal_content")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Image, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("✨ AI Image Generation", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Prompt Input
        Text("AI Generation Prompt *", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = prompt,
            onValueChange = {
                prompt = it
                if (showError && it.isNotBlank()) showError = false
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("image_prompt_input"),
            placeholder = { Text("Describe the image you want QRYNOVA AI to generate...", color = TextMuted, fontSize = 12.sp) },
            shape = RoundedCornerShape(12.dp),
            isError = showError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurfaceVariant,
                unfocusedContainerColor = DarkSurfaceVariant,
                focusedBorderColor = Color(0xFF3B82F6),
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            minLines = 3
        )
        if (showError) {
            Text("Please enter a prompt before generating!", color = RoseHeart, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Aspect Ratio
        Text("Aspect Ratio", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            aspectRatios.forEach { aspect ->
                FilterChip(
                    selected = selectedAspect == aspect,
                    onClick = { selectedAspect = aspect },
                    label = { Text(aspect, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF2563EB),
                        selectedLabelColor = Color.White,
                        containerColor = DarkSurfaceVariant,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Resolution & Calculated Dimensions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Target Resolution", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(resolutions) { res ->
                        FilterChip(
                            selected = selectedRes == res,
                            onClick = { selectedRes = res },
                            label = { Text(res, fontSize = 10.5.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF2563EB),
                                selectedLabelColor = Color.White,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF1E293B),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calculated Dimensions:", color = TextSecondary, fontSize = 11.sp)
                Text(calculatedWidthHeight, color = Color(0xFF60A5FA), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Optional Reference Image URL
        Text("Reference Image URL (Optional - Generation Only)", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = refImgUrl,
            onValueChange = { refImgUrl = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("image_ref_url_input"),
            placeholder = { Text("https://... image reference for style/structure", color = TextMuted, fontSize = 11.sp) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurfaceVariant,
                unfocusedContainerColor = DarkSurfaceVariant,
                focusedBorderColor = Color(0xFF3B82F6),
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Submit Button with 10s Ad Gate Indicator
        Button(
            onClick = {
                if (prompt.isBlank()) {
                    showError = true
                } else {
                    onSubmit(prompt, selectedRes, "$selectedAspect ($calculatedWidthHeight)", refImgUrl.ifBlank { null })
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_image_submit_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Image (10s Ad-Gate)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun VideoGenModalContent(
    onDismiss: () -> Unit,
    onSubmit: (isImgToVideo: Boolean, prompt: String, resolution: String, dimensions: String, duration: Int, style: String, refImage: String?) -> Unit
) {
    var isImageToVideo by remember { mutableStateOf(false) }
    var prompt by remember { mutableStateOf("") }
    var refImgUrl by remember { mutableStateOf("") }
    var selectedRes by remember { mutableStateOf("1080p Full HD") }
    var selectedAspect by remember { mutableStateOf("16:9") }
    var selectedDuration by remember { mutableIntStateOf(5) }
    var selectedStyle by remember { mutableStateOf("Cinematic") }
    var showError by remember { mutableStateOf(false) }

    val motionStyles = listOf("Cinematic", "Cyberpunk", "Anime VFX", "3D Render", "Studio Lighting", "Slow Motion")
    val durations = listOf(5, 10, 15)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("video_gen_modal_content")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Movie, contentDescription = null, tint = Color(0xFFC084FC), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("🎬 AI Video Generation", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Mode Switcher: Text-to-Video vs Image-to-Video
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { isImageToVideo = false }
                    .testTag("text_to_video_tab"),
                shape = RoundedCornerShape(10.dp),
                color = if (!isImageToVideo) Color(0xFF7C3AED) else Color.Transparent
            ) {
                Text(
                    text = "TEXT TO VIDEO",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { isImageToVideo = true }
                    .testTag("image_to_video_tab"),
                shape = RoundedCornerShape(10.dp),
                color = if (isImageToVideo) Color(0xFF7C3AED) else Color.Transparent
            ) {
                Text(
                    text = "IMAGE TO VIDEO",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Prompt Input
        Text("Video Scene Prompt *", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = prompt,
            onValueChange = {
                prompt = it
                if (showError && it.isNotBlank()) showError = false
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("video_prompt_input"),
            placeholder = { Text(if (isImageToVideo) "Describe camera motion and animation for image..." else "Describe AI video motion and atmosphere...", color = TextMuted, fontSize = 12.sp) },
            shape = RoundedCornerShape(12.dp),
            isError = showError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurfaceVariant,
                unfocusedContainerColor = DarkSurfaceVariant,
                focusedBorderColor = Color(0xFF8B5CF6),
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            minLines = 2
        )
        if (showError) {
            Text("Please enter a scene prompt!", color = RoseHeart, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Reference Image input
        Text(
            text = if (isImageToVideo) "Source Image URL (Required for Image-to-Video) *" else "Source Image URL (Optional Reference)",
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = refImgUrl,
            onValueChange = { refImgUrl = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("video_ref_url_input"),
            placeholder = { Text("https://... source image to animate", color = TextMuted, fontSize = 11.sp) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurfaceVariant,
                unfocusedContainerColor = DarkSurfaceVariant,
                focusedBorderColor = Color(0xFF8B5CF6),
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Duration & Aspect Ratio Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Duration", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    durations.forEach { dur ->
                        FilterChip(
                            selected = selectedDuration == dur,
                            onClick = { selectedDuration = dur },
                            label = { Text("${dur}s", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF7C3AED),
                                selectedLabelColor = Color.White,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }

            Column {
                Text("Aspect Ratio", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("16:9", "9:16").forEach { aspect ->
                        FilterChip(
                            selected = selectedAspect == aspect,
                            onClick = { selectedAspect = aspect },
                            label = { Text(aspect, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF7C3AED),
                                selectedLabelColor = Color.White,
                                containerColor = DarkSurfaceVariant,
                                labelColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Motion / Generation Style
        Text("Camera Motion & Style", color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(4.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(motionStyles) { style ->
                FilterChip(
                    selected = selectedStyle == style,
                    onClick = { selectedStyle = style },
                    label = { Text(style, fontSize = 11.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF7C3AED),
                        selectedLabelColor = Color.White,
                        containerColor = DarkSurfaceVariant,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Submit Button
        Button(
            onClick = {
                if (prompt.isBlank()) {
                    showError = true
                } else {
                    onSubmit(isImageToVideo, prompt, selectedRes, selectedAspect, selectedDuration, selectedStyle, refImgUrl.ifBlank { null })
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("generate_video_submit_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate Video (10s Ad-Gate)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun TextPostModalContent(
    onDismiss: () -> Unit,
    onSubmit: (content: String) -> Unit
) {
    var textContent by remember { mutableStateOf("") }
    var optionalUrl by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val maxCharLimit = 500

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .testTag("text_post_modal_content")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.TextFields, contentDescription = null, tint = AmberGold, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("📝 Text Post Editor", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Text input with 500-char limit
        OutlinedTextField(
            value = textContent,
            onValueChange = {
                if (it.length <= maxCharLimit) {
                    textContent = it
                    if (showError) showError = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("text_post_input"),
            placeholder = { Text("What's on your mind or prompt tip to share with the QRYNOVA community?", color = TextMuted, fontSize = 13.sp) },
            shape = RoundedCornerShape(14.dp),
            isError = showError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurfaceVariant,
                unfocusedContainerColor = DarkSurfaceVariant,
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            minLines = 4,
            maxLines = 8
        )

        // Counter & Validation Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showError) {
                Text(errorMessage, color = RoseHeart, fontSize = 11.sp)
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }

            Text(
                text = "${textContent.length} / $maxCharLimit",
                color = if (textContent.length >= 480) RoseHeart else TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Optional URL / Reference Link field
        Text("Optional Link / URL Reference", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = optionalUrl,
            onValueChange = { optionalUrl = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("text_post_url_input"),
            placeholder = { Text("https://example.com/reference-link", color = TextMuted, fontSize = 11.sp) },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = DarkSurfaceVariant,
                unfocusedContainerColor = DarkSurfaceVariant,
                focusedBorderColor = AmberGold,
                unfocusedBorderColor = DarkBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Live Feed Card Preview
        if (textContent.isNotBlank()) {
            Text("Live Feed Preview:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = "Tanvir Ahmed (You)", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(text = textContent, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.padding(vertical = 4.dp))
                    if (optionalUrl.isNotBlank()) {
                        Text(text = "🔗 $optionalUrl", color = Color(0xFF60A5FA), fontSize = 11.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Submit & Cancel Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("cancel_text_post_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    if (textContent.isBlank()) {
                        showError = true
                        errorMessage = "Post content cannot be empty!"
                    } else if (textContent.length < 5) {
                        showError = true
                        errorMessage = "Post must be at least 5 characters long!"
                    } else {
                        val fullPostContent = if (optionalUrl.isNotBlank()) "$textContent\n\nLink: $optionalUrl" else textContent
                        onSubmit(fullPostContent)
                    }
                },
                modifier = Modifier
                    .weight(1.5f)
                    .height(48.dp)
                    .testTag("publish_text_post_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold)
            ) {
                Text("Publish Post", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun PostCardItem(
    post: PostEntity,
    onLikeToggle: () -> Unit,
    onFollowToggle: () -> Unit,
    onOpenComments: () -> Unit,
    onCopyPrompt: (String) -> Unit,
    onShare: () -> Unit
) {
    var isPromptExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("post_card_${post.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (post.postType != PostType.TEXT) Color(0xFF2563EB).copy(alpha = 0.5f) else DarkBorder
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Author Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    AsyncImage(
                        model = post.authorAvatarUrl,
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color(0x33FFFFFF), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = post.authorName,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (post.postType != PostType.TEXT) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFF2563EB).copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "AI CREATOR",
                                        color = Color(0xFF60A5FA),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = post.authorHandle,
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                if (post.authorId != "current_user") {
                    OutlinedButton(
                        onClick = onFollowToggle,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(34.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (post.isFollowed) DarkSurfaceVariant else Color(0xFF2563EB),
                            contentColor = Color.White
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (post.isFollowed) DarkBorder else Color(0xFF3B82F6)
                        )
                    ) {
                        Text(
                            text = if (post.isFollowed) "Following" else "+ Follow",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Post Text
            Text(
                text = post.textContent,
                color = TextPrimary.copy(alpha = 0.95f),
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            // AI Media Preview (If generated)
            if (post.postType != PostType.TEXT && !post.mediaUrl.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .clickable { isPromptExpanded = !isPromptExpanded }
                ) {
                    AsyncImage(
                        model = post.mediaUrl,
                        contentDescription = "AI Generated Media Output",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Crop
                    )

                    if (post.postType == PostType.VIDEO_GEN_RESULT) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .height(220.dp)
                                .background(Color.Black.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleFilled,
                                contentDescription = "Play AI Video",
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }

                    // Resolution Pill
                    if (!post.resolution.isNullOrBlank()) {
                        Surface(
                            modifier = Modifier
                                .padding(10.dp)
                                .align(Alignment.TopEnd),
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Black.copy(alpha = 0.7f)
                        ) {
                            Text(
                                text = post.resolution,
                                color = Color(0xFF60A5FA),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Prompt Card (For AI Generated Content)
            if (!post.promptUsed.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurfaceVariant,
                    border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = AmberGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "AI PROMPT",
                                    color = AmberGold,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row {
                                Text(
                                    text = if (isPromptExpanded) "Hide" else "Expand",
                                    color = Color(0xFF60A5FA),
                                    fontSize = 10.sp,
                                    modifier = Modifier
                                        .clickable { isPromptExpanded = !isPromptExpanded }
                                        .padding(horizontal = 4.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copy Prompt",
                                    tint = TextMuted,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable { onCopyPrompt(post.promptUsed) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = post.promptUsed,
                            color = TextPrimary.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            maxLines = if (isPromptExpanded) Int.MAX_VALUE else 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Social Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Like
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onLikeToggle() }
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .testTag("like_button_${post.id}")
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (post.isLiked) RoseHeart else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${post.likesCount}",
                        color = if (post.isLiked) RoseHeart else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Comment
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onOpenComments() }
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .testTag("comment_button_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Comments",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${post.commentsCount}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }

                // Share
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { onShare() }
                        .padding(vertical = 4.dp, horizontal = 8.dp)
                        .testTag("share_button_${post.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${post.sharesCount}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CommentSheetContent(
    post: PostEntity,
    comments: List<CommentEntity>,
    onAddComment: (String) -> Unit
) {
    var commentText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(450.dp)
    ) {
        Text(
            text = "Comments (${comments.size})",
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(comments) { comment ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    AsyncImage(
                        model = comment.authorAvatarUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        modifier = Modifier
                            .background(DarkSurfaceVariant, RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = comment.authorName,
                            color = Color(0xFF60A5FA),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = comment.content,
                            color = TextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                modifier = Modifier
                    .weight(1f)
                    .testTag("comment_input_field"),
                placeholder = { Text("Write a comment...", color = TextMuted, fontSize = 13.sp) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurface,
                    unfocusedContainerColor = DarkSurface,
                    focusedBorderColor = BluePrimary,
                    unfocusedBorderColor = DarkBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    if (commentText.isNotBlank()) {
                        onAddComment(commentText)
                        commentText = ""
                    }
                },
                modifier = Modifier
                    .background(BluePrimary, CircleShape)
                    .size(44.dp)
                    .testTag("send_comment_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send Comment",
                    tint = Color.White
                )
            }
        }
    }
}
