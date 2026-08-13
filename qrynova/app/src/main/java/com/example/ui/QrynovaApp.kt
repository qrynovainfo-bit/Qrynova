package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.ui.components.AdGateDialog
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateStudioScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JobsTrackerScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WalletMonetizationScreen
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.QrynovaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrynovaApp(viewModel: QrynovaViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val feedFilter by viewModel.feedFilter.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val genRequests by viewModel.genRequests.collectAsStateWithLifecycle()
    val wallet by viewModel.userWallet.collectAsStateWithLifecycle()
    val withdrawals by viewModel.withdrawals.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val adPlacements by viewModel.adPlacements.collectAsStateWithLifecycle()
    val showTextPostEditorModal by viewModel.showTextPostEditorModal.collectAsStateWithLifecycle()
    val userMessage by viewModel.userMessage.collectAsStateWithLifecycle()

    val activeUserAccount by viewModel.activeUserAccount.collectAsStateWithLifecycle()
    val isAuthLoading by viewModel.isAuthLoading.collectAsStateWithLifecycle()
    val authErrorMessage by viewModel.authErrorMessage.collectAsStateWithLifecycle()

    val isAdGateActive by viewModel.isAdGateActive.collectAsStateWithLifecycle()
    val isAdWatchingStarted by viewModel.isAdWatchingStarted.collectAsStateWithLifecycle()
    val adGateSecondsLeft by viewModel.adGateSecondsLeft.collectAsStateWithLifecycle()
    val adGateTotalSeconds by viewModel.adGateTotalSeconds.collectAsStateWithLifecycle()
    val adGatePurpose by viewModel.adGatePurpose.collectAsStateWithLifecycle()

    val activeCommentPost by viewModel.activeCommentPost.collectAsStateWithLifecycle()
    val commentsForPost by viewModel.commentsForActivePost.collectAsStateWithLifecycle()

    var studioInitialPrompt by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1A1C1E),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x1AFFFFFF))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF2563EB), Color(0xFF4F46E5))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Q",
                                        color = Color.White,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "QRY",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "NOVA",
                                    color = Color(0xFF60A5FA),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Wallet Balance Badge
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1A1C1E),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f)),
                        modifier = Modifier.clickable { viewModel.selectTab(AppTab.WALLET_MONETIZATION) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MonetizationOn,
                                contentDescription = "Wallet Balance",
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$${String.format("%.2f", wallet?.balanceUsd ?: 0.0)}",
                                color = Color(0xFFF59E0B),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Notifications Bell
                    val unreadCount = notifications.count { !it.isRead }
                    IconButton(
                        onClick = { viewModel.selectTab(AppTab.NOTIFICATIONS) },
                        modifier = Modifier.testTag("notification_bell_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadCount > 0) {
                                    Badge(
                                        containerColor = Color(0xFFF43F5E),
                                        contentColor = Color.White
                                    ) {
                                        Text("$unreadCount", fontSize = 10.sp)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = if (currentTab == AppTab.NOTIFICATIONS) Color(0xFF60A5FA) else Color(0xFF94A3B8)
                            )
                        }
                    }

                    // Admin Panel Button
                    IconButton(
                        onClick = { viewModel.selectTab(AppTab.ADMIN_PANEL) },
                        modifier = Modifier.testTag("admin_panel_top_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = if (currentTab == AppTab.ADMIN_PANEL) Color(0xFFF59E0B) else Color(0xFF94A3B8)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Profile Avatar
                    AsyncImage(
                        model = activeUserAccount?.avatarUrl ?: "https://picsum.photos/seed/tanvir/120/120",
                        contentDescription = "Profile",
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .border(1.dp, Color(0x33FFFFFF), CircleShape)
                            .clickable {
                                if (activeUserAccount == null) {
                                    viewModel.selectTab(AppTab.AUTH)
                                } else {
                                    viewModel.selectTab(AppTab.PROFILE)
                                }
                            }
                    )

                    Spacer(modifier = Modifier.width(12.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D0D0D),
                    titleContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF1A1C1E),
                contentColor = Color.White
            ) {
                val navItems = listOf(
                    Triple(AppTab.HOME_FEED, "Home", Icons.Default.Home),
                    Triple(AppTab.EXPLORE, "Search", Icons.Default.Explore),
                    Triple(AppTab.CREATE_STUDIO, "Studio", Icons.Default.Bolt),
                    Triple(AppTab.JOBS_TRACKER, "Jobs", Icons.Default.HourglassTop),
                    Triple(AppTab.WALLET_MONETIZATION, "Wallet", Icons.Default.AccountBalanceWallet)
                )

                navItems.forEach { (tab, label, icon) ->
                    val isSelected = currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { viewModel.selectTab(tab) },
                        modifier = Modifier.testTag("nav_tab_${tab.name}"),
                        icon = {
                            if (tab == AppTab.CREATE_STUDIO) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(Color(0xFF2563EB), Color(0xFF3B82F6))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = "Studio",
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = label,
                                    tint = if (isSelected) Color(0xFF60A5FA) else Color(0xFF64748B),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = label.uppercase(),
                                fontSize = 9.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color(0xFF60A5FA) else Color(0xFF64748B)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = Color(0xFF2563EB).copy(alpha = 0.2f)
                        )
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF0D0D0D)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppTab.HOME_FEED -> HomeScreen(
                    posts = posts,
                    activeFilter = feedFilter,
                    searchQuery = searchQuery,
                    activeCommentPost = activeCommentPost,
                    commentsForPost = commentsForPost,
                    showTextPostEditorModal = showTextPostEditorModal,
                    onFilterSelect = { viewModel.setFeedFilter(it) },
                    onSearchChange = { viewModel.setSearchQuery(it) },
                    onLikeToggle = { viewModel.toggleLike(it) },
                    onFollowToggle = { viewModel.toggleFollow(it) },
                    onOpenComments = { viewModel.openCommentsForPost(it) },
                    onCloseComments = { viewModel.closeComments() },
                    onAddComment = { postId, text -> viewModel.addComment(postId, text) },
                    onShowMessage = { viewModel.showMessage(it) },
                    onCreateTextPost = { text -> viewModel.createTextPost(text) },
                    onPrepareCreateTextPostWithAdGate = { viewModel.prepareCreateTextPostWithAdGate() },
                    onDismissTextPostEditor = { viewModel.dismissTextPostEditor() },
                    onSubmitGenRequestWithAdGate = { type, prompt, res, dim, dur, motion, refPrompt ->
                        viewModel.prepareGenerationRequestWithAdGate(
                            type, prompt, res, dim, dur, motion, refPrompt
                        )
                    }
                )

                AppTab.ADMIN_PANEL -> AdminPanelScreen(
                    genRequests = genRequests,
                    adPlacements = adPlacements,
                    onUpdateGenStatusAndResult = { reqId, status, url ->
                        viewModel.adminUpdateGenRequestStatusAndResult(reqId, status, url)
                    },
                    onSaveAdPlacement = { placement ->
                        viewModel.updateAdPlacement(placement)
                    },
                    onTestAdGate = { viewModel.prepareBonusRewardAdGate() }
                )

                AppTab.EXPLORE -> ExploreScreen(
                    searchQuery = searchQuery,
                    leaderboard = viewModel.leaderboard,
                    onSearchChange = { viewModel.setSearchQuery(it) },
                    onTryPromptInStudio = { prompt ->
                        studioInitialPrompt = prompt
                        viewModel.selectTab(AppTab.CREATE_STUDIO)
                    }
                )

                AppTab.CREATE_STUDIO -> CreateStudioScreen(
                    initialPrompt = studioInitialPrompt,
                    onCreateTextPost = { text -> viewModel.createTextPost(text) },
                    onSubmitGenRequestWithAdGate = { type, prompt, res, dim, dur, motion, refPrompt ->
                        viewModel.prepareGenerationRequestWithAdGate(
                            type, prompt, res, dim, dur, motion, refPrompt
                        )
                    }
                )

                AppTab.JOBS_TRACKER -> JobsTrackerScreen(
                    genRequests = genRequests,
                    onPublishToFeed = { req, comment -> viewModel.publishResultToFeed(req, comment) }
                )

                AppTab.WALLET_MONETIZATION -> WalletMonetizationScreen(
                    wallet = wallet,
                    withdrawals = withdrawals,
                    leaderboard = viewModel.leaderboard,
                    onClaimBonusAdGate = { viewModel.prepareBonusRewardAdGate() },
                    onRequestWithdrawal = { amount, method, acct ->
                        viewModel.requestWithdrawal(amount, method, acct)
                    },
                    onShowMessage = { viewModel.showMessage(it) }
                )

                AppTab.NOTIFICATIONS -> NotificationsScreen(
                    notifications = notifications,
                    onMarkAllRead = { viewModel.markAllNotificationsRead() }
                )

                AppTab.PROFILE -> ProfileScreen(
                    userAccount = activeUserAccount,
                    userWallet = wallet,
                    userPosts = posts,
                    onLikeToggle = { viewModel.toggleLike(it) },
                    onOpenComments = { viewModel.openCommentsForPost(it) },
                    onLogout = { viewModel.logout() }
                )

                AppTab.AUTH -> AuthScreen(
                    isLoading = isAuthLoading,
                    errorMessage = authErrorMessage,
                    onLogin = { email, pass -> viewModel.login(email, pass) },
                    onSignUp = { name, handle, email, pass -> viewModel.signUp(name, handle, email, pass) },
                    onForgotPasswordReset = { email, code, pass -> viewModel.resetPassword(email, code, pass) },
                    onDismissOrContinueGuest = { viewModel.selectTab(AppTab.HOME_FEED) }
                )
            }

            // 10-Second Ad Gate Modal Dialog Overlay
            if (isAdGateActive) {
                AdGateDialog(
                    secondsLeft = adGateSecondsLeft,
                    totalSeconds = adGateTotalSeconds,
                    isWatchingStarted = isAdWatchingStarted,
                    purpose = adGatePurpose,
                    adPlacements = adPlacements,
                    onStartWatchingAd = { context -> viewModel.startWatchingAd(context) },
                    onCancel = { viewModel.cancelAdGate() },
                    onComplete = { viewModel.completeAdGateAndSubmit() }
                )
            }
        }
    }
}
