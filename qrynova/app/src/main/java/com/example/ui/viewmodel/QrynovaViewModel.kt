package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.QrynovaDatabase
import com.example.data.model.CommentEntity
import com.example.data.model.GenRequestType
import com.example.data.model.GenStatus
import com.example.data.model.GenerationRequestEntity
import com.example.data.model.LeaderboardUser
import com.example.data.model.NotificationEntity
import com.example.data.model.PostEntity
import com.example.data.model.PostType
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserWalletEntity
import com.example.data.model.WithdrawalRequestEntity
import com.example.data.repository.QrynovaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME_FEED,
    EXPLORE,
    CREATE_STUDIO,
    JOBS_TRACKER,
    WALLET_MONETIZATION,
    NOTIFICATIONS,
    PROFILE,
    AUTH,
    ADMIN_PANEL
}

enum class FeedFilter {
    ALL,
    TEXT,
    AI_SHOWCASE,
    TRENDING,
    FOLLOWING
}

enum class CreateTab {
    TEXT_POST,
    IMAGE_GEN,
    VIDEO_GEN,
    IMAGE_TO_VIDEO
}

enum class AdGatePurpose {
    IMAGE_GEN,
    VIDEO_GEN,
    CREATE_TEXT_POST,
    BONUS_REWARD
}

data class PendingGenArgs(
    val type: GenRequestType,
    val prompt: String,
    val resolution: String,
    val dimensions: String,
    val durationSeconds: Int,
    val motionStyle: String,
    val referenceImagePrompt: String?
)

import com.example.data.config.AdProviderConfig

class QrynovaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = QrynovaDatabase.getDatabase(application)
    private val repository = QrynovaRepository(db.qrynovaDao())

    // Active Navigation Tab
    private val _currentTab = MutableStateFlow(AppTab.HOME_FEED)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    // Feed Filter & Search Query
    private val _feedFilter = MutableStateFlow(FeedFilter.ALL)
    val feedFilter: StateFlow<FeedFilter> = _feedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Active User Account Flow
    val activeUserAccount: StateFlow<UserAccountEntity?> = repository.activeUserAccount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isAuthLoading = MutableStateFlow(false)
    val isAuthLoading: StateFlow<Boolean> = _isAuthLoading.asStateFlow()

    private val _authErrorMessage = MutableStateFlow<String?>(null)
    val authErrorMessage: StateFlow<String?> = _authErrorMessage.asStateFlow()

    // Screen Loading / Refreshing State
    private val _isLoadingFeed = MutableStateFlow(false)
    val isLoadingFeed: StateFlow<Boolean> = _isLoadingFeed.asStateFlow()

    // User Message Bar / Toast
    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    // Combined Posts Flow
    val posts: StateFlow<List<PostEntity>> = combine(
        repository.allPosts,
        _feedFilter,
        _searchQuery
    ) { postList, filter, query ->
        postList.filter { post ->
            val matchesFilter = when (filter) {
                FeedFilter.ALL -> true
                FeedFilter.TEXT -> post.postType == PostType.TEXT
                FeedFilter.AI_SHOWCASE -> post.postType != PostType.TEXT
                FeedFilter.TRENDING -> post.likesCount > 200
                FeedFilter.FOLLOWING -> post.isFollowed
            }
            val matchesSearch = query.isBlank() ||
                    post.textContent.contains(query, ignoreCase = true) ||
                    post.authorName.contains(query, ignoreCase = true) ||
                    post.authorHandle.contains(query, ignoreCase = true) ||
                    (post.promptUsed?.contains(query, ignoreCase = true) == true)

            matchesFilter && matchesSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Generation Requests Flow
    val genRequests: StateFlow<List<GenerationRequestEntity>> = repository.allGenRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Wallet Flow
    val userWallet: StateFlow<UserWalletEntity?> = repository.userWallet
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Withdrawals Flow
    val withdrawals: StateFlow<List<WithdrawalRequestEntity>> = repository.withdrawals
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notifications Flow
    val notifications: StateFlow<List<NotificationEntity>> = repository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Ad Placements Flow
    val adPlacements: StateFlow<List<com.example.data.model.AdPlacementEntity>> = repository.allAdPlacements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Text Post Editor Unlocked State
    private val _showTextPostEditorModal = MutableStateFlow(false)
    val showTextPostEditorModal: StateFlow<Boolean> = _showTextPostEditorModal.asStateFlow()

    // Leaderboard
    val leaderboard: List<LeaderboardUser> = repository.getTop10Leaderboard()

    // Active Comment Post Modal
    private val _activeCommentPost = MutableStateFlow<PostEntity?>(null)
    val activeCommentPost: StateFlow<PostEntity?> = _activeCommentPost.asStateFlow()

    private val _commentsForActivePost = MutableStateFlow<List<CommentEntity>>(emptyList())
    val commentsForActivePost: StateFlow<List<CommentEntity>> = _commentsForActivePost.asStateFlow()

    // 10-Second Ad-Gate State
    private val _isAdGateActive = MutableStateFlow(false)
    val isAdGateActive: StateFlow<Boolean> = _isAdGateActive.asStateFlow()

    private val _isAdWatchingStarted = MutableStateFlow(false)
    val isAdWatchingStarted: StateFlow<Boolean> = _isAdWatchingStarted.asStateFlow()

    private val _adGateSecondsLeft = MutableStateFlow(10)
    val adGateSecondsLeft: StateFlow<Int> = _adGateSecondsLeft.asStateFlow()

    private val _adGateTotalSeconds = MutableStateFlow(10)
    val adGateTotalSeconds: StateFlow<Int> = _adGateTotalSeconds.asStateFlow()

    private val _adGatePurpose = MutableStateFlow(AdGatePurpose.IMAGE_GEN)
    val adGatePurpose: StateFlow<AdGatePurpose> = _adGatePurpose.asStateFlow()

    private var pendingArgsForAdGate: PendingGenArgs? = null
    private var adGateTimerJob: Job? = null

    init {
        // Monitor pending generation requests and simulate background processing
        viewModelScope.launch {
            repository.allGenRequests.collect { requests ->
                requests.filter { it.status == GenStatus.PENDING || it.status == GenStatus.IN_PROGRESS }.forEach { req ->
                    simulateGenProgress(req)
                }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setFeedFilter(filter: FeedFilter) {
        _feedFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun showMessage(msg: String) {
        _userMessage.value = msg
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    fun toggleLike(post: PostEntity) {
        viewModelScope.launch {
            repository.toggleLike(post)
        }
    }

    fun toggleFollow(post: PostEntity) {
        viewModelScope.launch {
            repository.toggleFollow(post)
            val msg = if (!post.isFollowed) "Following ${post.authorHandle}" else "Unfollowed ${post.authorHandle}"
            showMessage(msg)
        }
    }

    fun openCommentsForPost(post: PostEntity) {
        _activeCommentPost.value = post
        viewModelScope.launch {
            repository.getCommentsForPost(post.id).collect {
                _commentsForActivePost.value = it
            }
        }
    }

    fun closeComments() {
        _activeCommentPost.value = null
    }

    fun addComment(postId: String, content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.addComment(postId, content)
            showMessage("Comment posted successfully!")
        }
    }

    fun createTextPost(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            val post = repository.createTextPost(content)
            repository.createAdminNotificationForTextPost(post)
            _showTextPostEditorModal.value = false
            showMessage("Text post published to QRYNOVA feed!")
            _currentTab.value = AppTab.HOME_FEED
        }
    }

    fun dismissTextPostEditor() {
        _showTextPostEditorModal.value = false
    }

    // Trigger 10-Second Ad-Gate for Create Text Post
    fun prepareCreateTextPostWithAdGate() {
        pendingArgsForAdGate = null
        val placement = adPlacements.value.find { it.id == "CREATE_TEXT_POST" }
        val duration = placement?.countdownDurationSeconds ?: 10
        _adGateTotalSeconds.value = duration
        _adGateSecondsLeft.value = duration
        _isAdWatchingStarted.value = false
        _adGatePurpose.value = AdGatePurpose.CREATE_TEXT_POST
        _isAdGateActive.value = true
    }

    // Trigger Ad-Gate for AI Generation Request
    fun prepareGenerationRequestWithAdGate(
        type: GenRequestType,
        prompt: String,
        resolution: String,
        dimensions: String,
        durationSeconds: Int = 5,
        motionStyle: String = "Cinematic",
        referenceImagePrompt: String? = null
    ) {
        if (prompt.isBlank()) {
            showMessage("Please enter a valid AI prompt!")
            return
        }

        pendingArgsForAdGate = PendingGenArgs(
            type, prompt, resolution, dimensions, durationSeconds, motionStyle, referenceImagePrompt
        )

        val placementId = if (type == GenRequestType.IMAGE_GEN) "IMAGE_GEN" else "VIDEO_GEN"
        val placement = adPlacements.value.find { it.id == placementId }
        val duration = placement?.countdownDurationSeconds ?: 10

        _adGateTotalSeconds.value = duration
        _adGateSecondsLeft.value = duration
        _isAdWatchingStarted.value = false
        _adGatePurpose.value = if (type == GenRequestType.IMAGE_GEN) AdGatePurpose.IMAGE_GEN else AdGatePurpose.VIDEO_GEN
        _isAdGateActive.value = true
    }

    fun prepareBonusRewardAdGate() {
        pendingArgsForAdGate = null
        val placement = adPlacements.value.find { it.id == "WITHDRAWAL" }
        val duration = placement?.countdownDurationSeconds ?: 10
        _adGateTotalSeconds.value = duration
        _adGateSecondsLeft.value = duration
        _isAdWatchingStarted.value = false
        _adGatePurpose.value = AdGatePurpose.BONUS_REWARD
        _isAdGateActive.value = true
    }

    fun startWatchingAd(context: android.content.Context) {
        if (_isAdWatchingStarted.value) return
        _isAdWatchingStarted.value = true

        val placementId = when (_adGatePurpose.value) {
            AdGatePurpose.IMAGE_GEN -> "IMAGE_GEN"
            AdGatePurpose.VIDEO_GEN -> "VIDEO_GEN"
            AdGatePurpose.CREATE_TEXT_POST -> "CREATE_TEXT_POST"
            AdGatePurpose.BONUS_REWARD -> "WITHDRAWAL"
        }

        val placement = adPlacements.value.find { it.id == placementId }
        val redirectUrl = placement?.adRedirectUrl?.takeIf { it.isNotBlank() } ?: AdProviderConfig.DEFAULT_AD_REDIRECT_URL

        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(redirectUrl)).apply {
                addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Activity fallback
        }

        adGateTimerJob?.cancel()
        adGateTimerJob = viewModelScope.launch {
            while (_adGateSecondsLeft.value > 0) {
                delay(1000)
                _adGateSecondsLeft.value -= 1
            }
            completeAdGateAndSubmit()
        }
    }

    fun cancelAdGate() {
        adGateTimerJob?.cancel()
        _isAdGateActive.value = false
        _isAdWatchingStarted.value = false
        _adGateSecondsLeft.value = _adGateTotalSeconds.value
        showMessage("Ad requirement incomplete. Generation request was not submitted.")
    }

    fun completeAdGateAndSubmit() {
        _isAdGateActive.value = false
        _isAdWatchingStarted.value = false
        adGateTimerJob?.cancel()

        viewModelScope.launch {
            when (_adGatePurpose.value) {
                AdGatePurpose.BONUS_REWARD -> {
                    repository.claimAdGateReward()
                    showMessage("Claimed +15 QRY Credits & +$0.25 bonus!")
                }
                AdGatePurpose.CREATE_TEXT_POST -> {
                    _showTextPostEditorModal.value = true
                    showMessage("10s Ad completed! Text Post Editor unlocked.")
                }
                AdGatePurpose.IMAGE_GEN, AdGatePurpose.VIDEO_GEN -> {
                    pendingArgsForAdGate?.let { args ->
                        val request = repository.submitGenerationRequest(
                            args.type,
                            args.prompt,
                            args.resolution,
                            args.dimensions,
                            args.durationSeconds,
                            args.motionStyle,
                            args.referenceImagePrompt
                        )
                        repository.createAdminNotificationForGenRequest(request)
                        showMessage("10s Ad completed! Generation Request #${request.id.takeLast(6)} submitted for Processing.")
                        _currentTab.value = AppTab.JOBS_TRACKER
                    }
                }
            }
            pendingArgsForAdGate = null
        }
    }

    // Admin Control Functions
    fun updateAdPlacement(placement: com.example.data.model.AdPlacementEntity) {
        viewModelScope.launch {
            repository.updateAdPlacement(placement)
            showMessage("Ad placement '${placement.placementName}' updated successfully!")
        }
    }

    fun adminUpdateGenRequestStatusAndResult(requestId: String, status: GenStatus, resultUrl: String?) {
        viewModelScope.launch {
            repository.adminUpdateGenRequestStatusAndResult(requestId, status, resultUrl)
            showMessage("Request #${requestId.takeLast(6)} status updated to ${status.name}!")
        }
    }

    private fun simulateGenProgress(req: GenerationRequestEntity) {
        if (req.status == GenStatus.COMPLETED || req.status == GenStatus.FAILED) return

        viewModelScope.launch {
            var currentPercent = req.progressPercent
            val totalSteps = 5
            val stepDelay = 2000L

            while (currentPercent < 100) {
                delay(stepDelay)
                currentPercent += (100 - currentPercent) / 2 + 10
                if (currentPercent > 100) currentPercent = 100

                val updatedReq = req.copy(
                    status = if (currentPercent < 100) GenStatus.IN_PROGRESS else GenStatus.COMPLETED,
                    progressPercent = currentPercent,
                    estimatedSecondsRemaining = ((100 - currentPercent) / 10).coerceAtLeast(0),
                    resultMediaUrl = if (currentPercent >= 100) {
                        val seedStr = req.id.hashCode().toString()
                        if (req.requestType == GenRequestType.IMAGE_GEN) {
                            "https://picsum.photos/seed/$seedStr/800/800"
                        } else {
                            "https://picsum.photos/seed/$seedStr/800/450"
                        }
                    } else req.resultMediaUrl
                )
                repository.updateGenRequest(updatedReq)
            }
        }
    }

    fun publishResultToFeed(request: GenerationRequestEntity, userText: String) {
        viewModelScope.launch {
            repository.publishGenResultToFeed(request, userText)
            showMessage("AI Creation published to QRYNOVA Social Feed!")
            _currentTab.value = AppTab.HOME_FEED
        }
    }

    fun requestWithdrawal(amountUsd: Double, method: String, accountNumber: String) {
        if (amountUsd < 10.0) {
            showMessage("Minimum withdrawal threshold is $10.00 USD!")
            return
        }
        val currentWalletVal = userWallet.value?.balanceUsd ?: 0.0
        if (amountUsd > currentWalletVal) {
            showMessage("Insufficient balance in QRYNOVA wallet!")
            return
        }
        if (accountNumber.isBlank()) {
            showMessage("Please enter valid account/phone number!")
            return
        }

        viewModelScope.launch {
            repository.requestWithdrawal(amountUsd, method, accountNumber)
            showMessage("Withdrawal request for $$amountUsd submitted successfully!")
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markNotificationsRead()
            showMessage("Notifications marked as read")
        }
    }

    fun login(email: String, pass: String) {
        _isAuthLoading.value = true
        _authErrorMessage.value = null
        viewModelScope.launch {
            delay(800) // Simulate net latency
            val result = repository.loginUser(email)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                showMessage("Welcome back, ${result.getOrNull()?.name}!")
                _currentTab.value = AppTab.HOME_FEED
            } else {
                _authErrorMessage.value = result.exceptionOrNull()?.message ?: "Login failed"
            }
        }
    }

    fun signUp(name: String, handle: String, email: String, pass: String) {
        _isAuthLoading.value = true
        _authErrorMessage.value = null
        viewModelScope.launch {
            delay(1000)
            val result = repository.signUpUser(name, handle, email)
            _isAuthLoading.value = false
            if (result.isSuccess) {
                showMessage("Account created! Welcome to QRYNOVA, $name")
                _currentTab.value = AppTab.HOME_FEED
            } else {
                _authErrorMessage.value = result.exceptionOrNull()?.message ?: "Registration failed"
            }
        }
    }

    fun resetPassword(email: String, code: String, newPass: String) {
        _isAuthLoading.value = true
        viewModelScope.launch {
            delay(600)
            _isAuthLoading.value = false
            repository.loginUser(email)
            showMessage("Password reset successful! Signed in as $email")
            _currentTab.value = AppTab.HOME_FEED
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logoutUser()
            showMessage("Logged out successfully")
            _currentTab.value = AppTab.AUTH
        }
    }
}
