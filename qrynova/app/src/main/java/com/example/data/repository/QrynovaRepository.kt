package com.example.data.repository

import com.example.data.local.QrynovaDao
import com.example.data.model.AdPlacementEntity
import com.example.data.model.CommentEntity
import com.example.data.model.GenRequestType
import com.example.data.model.GenStatus
import com.example.data.model.GenerationRequestEntity
import com.example.data.model.LeaderboardUser
import com.example.data.model.MonetizationStatus
import com.example.data.model.NotificationEntity
import com.example.data.model.PostEntity
import com.example.data.model.PostType
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserWalletEntity
import com.example.data.model.WithdrawalRequestEntity
import com.example.data.model.WithdrawalStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID

import com.example.data.config.AdProviderConfig

class QrynovaRepository(private val dao: QrynovaDao) {

    val activeUserAccount: Flow<UserAccountEntity?> = dao.getActiveUserAccount()
    val allPosts: Flow<List<PostEntity>> = dao.getAllPosts()
    val allGenRequests: Flow<List<GenerationRequestEntity>> = dao.getAllGenRequests()
    val userWallet: Flow<UserWalletEntity?> = dao.getUserWallet("current_user")
    val withdrawals: Flow<List<WithdrawalRequestEntity>> = dao.getWithdrawals("current_user")
    val notifications: Flow<List<NotificationEntity>> = dao.getAllNotifications()
    val allAdPlacements: Flow<List<AdPlacementEntity>> = dao.getAllAdPlacements()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfEmpty()
        }
    }

    private suspend fun seedInitialDataIfEmpty() {
        val currentAccount = activeUserAccount.firstOrNull()
        if (currentAccount == null) {
            dao.insertUserAccount(
                UserAccountEntity(
                    id = "current_user",
                    email = "creator@qrynova.ai",
                    name = "Tanvir Ahmed",
                    handle = "@tanvir_creator",
                    avatarUrl = "https://picsum.photos/seed/tanvir/120/120",
                    isLoggedIn = true
                )
            )
        }

        val currentPosts = allPosts.firstOrNull()
        if (currentPosts.isNullOrEmpty()) {
            val initialPosts = listOf(
                PostEntity(
                    id = "post_1",
                    authorId = "user_aura",
                    authorName = "Aura Cybernetics",
                    authorHandle = "@aura_ai",
                    authorAvatarUrl = "https://picsum.photos/seed/aura/120/120",
                    postType = PostType.IMAGE_GEN_RESULT,
                    textContent = "Rendered a hyper-futuristic neon cityscape using QRYNOVA Image Gen engine v3.2. Notice the volumetric light shafts!",
                    promptUsed = "Cyberpunk AI futuristic city skyline with purple glowing neon lights, volumetric rain fog, 8k resolution raytracing",
                    mediaUrl = "android.resource://com.aistudio.qrynova.app/drawable/qrynova_hero_1786607241749", // Fallback or draw asset
                    resolution = "4K UHD (16:9)",
                    likesCount = 342,
                    commentsCount = 28,
                    sharesCount = 14,
                    isLiked = true,
                    isFollowed = true,
                    timestamp = System.currentTimeMillis() - 3600000
                ),
                PostEntity(
                    id = "post_2",
                    authorId = "user_monetizer",
                    authorName = "Rahim Chowdhury",
                    authorHandle = "@rahim_dev",
                    authorAvatarUrl = "https://picsum.photos/seed/rahim/120/120",
                    postType = PostType.TEXT,
                    textContent = "Monetization payout received from QRYNOVA Ad-Gate program! $145.50 credited directly to bKash wallet. Keep creating high engagement AI prompts guys! 🚀🔥",
                    promptUsed = null,
                    mediaUrl = null,
                    resolution = null,
                    likesCount = 512,
                    commentsCount = 89,
                    sharesCount = 42,
                    isLiked = false,
                    isFollowed = false,
                    timestamp = System.currentTimeMillis() - 7200000
                ),
                PostEntity(
                    id = "post_3",
                    authorId = "user_vfx",
                    authorName = "Nova Motion Studio",
                    authorHandle = "@novamotion",
                    authorAvatarUrl = "https://picsum.photos/seed/nova/120/120",
                    postType = PostType.VIDEO_GEN_RESULT,
                    textContent = "10-second AI Video generation output: 'Ethereal astronaut floating through a crystal galaxy Nebula'. Ad-gate priority rendering took only 12 seconds!",
                    promptUsed = "Photorealistic astronaut in zero gravity, glowing crystal particles, nebula explosion, cinematic slow motion 60fps",
                    mediaUrl = "https://picsum.photos/seed/space_nebula/800/450",
                    resolution = "1080p HD (16:9)",
                    likesCount = 829,
                    commentsCount = 112,
                    sharesCount = 95,
                    isLiked = true,
                    isFollowed = false,
                    timestamp = System.currentTimeMillis() - 14400000
                ),
                PostEntity(
                    id = "post_4",
                    authorId = "user_samira",
                    authorName = "Samira Rahman",
                    authorHandle = "@samira_arts",
                    authorAvatarUrl = "https://picsum.photos/seed/samira/120/120",
                    postType = PostType.TEXT,
                    textContent = "Pro tip for QRYNOVA Creators: Adding exact lighting descriptors like 'soft studio illumination, 85mm portrait lens' doubles generation consistency and community likes!",
                    promptUsed = null,
                    mediaUrl = null,
                    resolution = null,
                    likesCount = 198,
                    commentsCount = 15,
                    sharesCount = 8,
                    isLiked = false,
                    isFollowed = true,
                    timestamp = System.currentTimeMillis() - 28800000
                )
            )
            dao.insertPosts(initialPosts)
        }

        val wallet = dao.getUserWallet("current_user").firstOrNull()
        if (wallet == null) {
            dao.insertOrUpdateWallet(
                UserWalletEntity(
                    userId = "current_user",
                    balanceUsd = 48.75,
                    credits = 120,
                    monetizationStatus = MonetizationStatus.ACTIVE,
                    totalEarningsUsd = 215.30,
                    totalViews = 18450,
                    monetizedPostsCount = 12,
                    referralCode = "QRY-8821X",
                    totalReferrals = 9,
                    referralEarningsUsd = 27.00
                )
            )
        }

        val requests = dao.getAllGenRequests().firstOrNull()
        if (requests.isNullOrEmpty()) {
            dao.insertGenRequest(
                GenerationRequestEntity(
                    id = "req_demo_1",
                    userId = "current_user",
                    requestType = GenRequestType.IMAGE_GEN,
                    prompt = "Cybernetic Bengali tiger with glowing blue circuitry lines standing on a rain-slicked Dhaka street at night, hyperrealistic",
                    resolution = "4K UHD",
                    dimensions = "16:9",
                    status = GenStatus.COMPLETED,
                    progressPercent = 100,
                    resultMediaUrl = "https://picsum.photos/seed/cyber_tiger/800/450",
                    createdAt = System.currentTimeMillis() - 1800000,
                    estimatedSecondsRemaining = 0
                )
            )
        }

        val notifs = dao.getAllNotifications().firstOrNull()
        if (notifs.isNullOrEmpty()) {
            dao.insertNotifications(
                listOf(
                    NotificationEntity(
                        id = "notif_1",
                        title = "Ad-Gate Bonus Credited",
                        message = "You earned +10 QRY Credits for completing the 10s sponsored video ad-gate!",
                        type = "EARNING",
                        isRead = false,
                        timestamp = System.currentTimeMillis() - 1200000
                    ),
                    NotificationEntity(
                        id = "notif_2",
                        title = "New Follower",
                        message = "@aura_ai started following your QRYNOVA prompt showcase.",
                        type = "FOLLOW",
                        isRead = false,
                        timestamp = System.currentTimeMillis() - 3600000
                    ),
                    NotificationEntity(
                        id = "notif_3",
                        title = "Withdrawal Processed",
                        message = "Your $25.00 withdrawal request to bKash wallet was successfully processed.",
                        type = "WITHDRAWAL",
                        isRead = true,
                        timestamp = System.currentTimeMillis() - 86400000
                    )
                )
            )
        }

        val placements = dao.getAllAdPlacements().firstOrNull()
        if (placements.isNullOrEmpty()) {
            dao.insertOrUpdateAdPlacements(
                listOf(
                    AdPlacementEntity(
                        id = "CREATE_TEXT_POST",
                        placementName = "Create Text Post Ad Gate",
                        isEnabled = true,
                        adCodeConfig = AdProviderConfig.DEFAULT_AD_SCRIPT,
                        adRedirectUrl = AdProviderConfig.DEFAULT_AD_REDIRECT_URL,
                        countdownDurationSeconds = AdProviderConfig.DEFAULT_WATCH_DURATION_SECONDS,
                        statusText = "Active"
                    ),
                    AdPlacementEntity(
                        id = "IMAGE_GEN",
                        placementName = "Image Generation Ad Gate",
                        isEnabled = true,
                        adCodeConfig = AdProviderConfig.DEFAULT_AD_SCRIPT,
                        adRedirectUrl = AdProviderConfig.DEFAULT_AD_REDIRECT_URL,
                        countdownDurationSeconds = AdProviderConfig.DEFAULT_WATCH_DURATION_SECONDS,
                        statusText = "Active"
                    ),
                    AdPlacementEntity(
                        id = "VIDEO_GEN",
                        placementName = "Video Generation Ad Gate",
                        isEnabled = true,
                        adCodeConfig = AdProviderConfig.DEFAULT_AD_SCRIPT,
                        adRedirectUrl = AdProviderConfig.DEFAULT_AD_REDIRECT_URL,
                        countdownDurationSeconds = AdProviderConfig.DEFAULT_WATCH_DURATION_SECONDS,
                        statusText = "Active"
                    ),
                    AdPlacementEntity(
                        id = "WITHDRAWAL",
                        placementName = "Withdrawal Ad Gate",
                        isEnabled = true,
                        adCodeConfig = AdProviderConfig.DEFAULT_AD_SCRIPT,
                        adRedirectUrl = AdProviderConfig.DEFAULT_AD_REDIRECT_URL,
                        countdownDurationSeconds = AdProviderConfig.DEFAULT_WATCH_DURATION_SECONDS,
                        statusText = "Active"
                    )
                )
            )
        }
    }

    suspend fun createTextPost(content: String): PostEntity {
        val newPost = PostEntity(
            id = "post_${UUID.randomUUID()}",
            authorId = "current_user",
            authorName = "Tanvir Ahmed (You)",
            authorHandle = "@tanvir_creator",
            authorAvatarUrl = "https://picsum.photos/seed/tanvir/120/120",
            postType = PostType.TEXT,
            textContent = content,
            likesCount = 0,
            commentsCount = 0,
            sharesCount = 0,
            isLiked = false,
            isFollowed = false,
            timestamp = System.currentTimeMillis()
        )
        dao.insertPost(newPost)
        return newPost
    }

    suspend fun toggleLike(post: PostEntity) {
        val updatedPost = post.copy(
            isLiked = !post.isLiked,
            likesCount = if (post.isLiked) post.likesCount - 1 else post.likesCount + 1
        )
        dao.updatePost(updatedPost)
    }

    suspend fun toggleFollow(post: PostEntity) {
        val updatedPost = post.copy(
            isFollowed = !post.isFollowed
        )
        dao.updatePost(updatedPost)
    }

    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>> {
        return dao.getCommentsForPost(postId)
    }

    suspend fun addComment(postId: String, content: String) {
        val comment = CommentEntity(
            id = "comm_${UUID.randomUUID()}",
            postId = postId,
            authorName = "Tanvir Ahmed",
            authorHandle = "@tanvir_creator",
            authorAvatarUrl = "https://picsum.photos/seed/tanvir/120/120",
            content = content,
            timestamp = System.currentTimeMillis()
        )
        dao.insertComment(comment)
    }

    suspend fun submitGenerationRequest(
        requestType: GenRequestType,
        prompt: String,
        resolution: String,
        dimensions: String,
        durationSeconds: Int,
        motionStyle: String,
        referenceImagePrompt: String?
    ): GenerationRequestEntity {
        val aspectPart = if (dimensions.contains("(")) dimensions.substringBefore("(").trim() else dimensions
        val pixelPart = if (dimensions.contains("(")) dimensions.substringAfter("(").substringBefore(")").trim() else "3840 x 2160 px"

        val request = GenerationRequestEntity(
            id = "req_${UUID.randomUUID().toString().take(8)}",
            userId = "current_user",
            username = "Tanvir Ahmed",
            requestType = requestType,
            prompt = prompt,
            resolution = resolution,
            dimensions = dimensions,
            aspectRatio = aspectPart,
            pixelSize = pixelPart,
            durationSeconds = durationSeconds,
            motionStyle = motionStyle,
            referenceImagePrompt = referenceImagePrompt,
            status = GenStatus.IN_PROGRESS, // Shown as Processing in UI
            progressPercent = 15,
            adCompleted = true,
            adCompletedAt = System.currentTimeMillis(),
            createdAt = System.currentTimeMillis(),
            estimatedSecondsRemaining = if (requestType == GenRequestType.IMAGE_GEN) 8 else 15
        )
        dao.insertGenRequest(request)
        return request
    }

    suspend fun updateGenRequest(request: GenerationRequestEntity) {
        dao.updateGenRequest(request)
    }

    suspend fun publishGenResultToFeed(request: GenerationRequestEntity, textComment: String): PostEntity {
        val postType = if (request.requestType == GenRequestType.VIDEO_GEN || request.requestType == GenRequestType.IMAGE_TO_VIDEO) {
            PostType.VIDEO_GEN_RESULT
        } else {
            PostType.IMAGE_GEN_RESULT
        }

        val newPost = PostEntity(
            id = "post_${UUID.randomUUID().toString().take(8)}",
            authorId = "current_user",
            authorName = "Tanvir Ahmed (You)",
            authorHandle = "@tanvir_creator",
            authorAvatarUrl = "https://picsum.photos/seed/tanvir/120/120",
            postType = postType,
            textContent = textComment.ifEmpty { "Check out my new AI creation generated on QRYNOVA! 🌟" },
            promptUsed = request.prompt,
            mediaUrl = request.resultMediaUrl ?: "https://picsum.photos/seed/${request.id}/800/450",
            resolution = "${request.resolution} (${request.dimensions})",
            likesCount = 1,
            commentsCount = 0,
            sharesCount = 0,
            isLiked = true,
            isFollowed = false,
            timestamp = System.currentTimeMillis()
        )
        dao.insertPost(newPost)
        return newPost
    }

    suspend fun requestWithdrawal(amountUsd: Double, method: String, accountNumber: String) {
        val withdrawal = WithdrawalRequestEntity(
            id = "wth_${UUID.randomUUID().toString().take(6)}",
            userId = "current_user",
            amountUsd = amountUsd,
            paymentMethod = method,
            accountNumber = accountNumber,
            status = WithdrawalStatus.PENDING,
            timestamp = System.currentTimeMillis()
        )
        dao.insertWithdrawal(withdrawal)

        val currentWallet = dao.getUserWallet("current_user").firstOrNull()
        if (currentWallet != null) {
            val updated = currentWallet.copy(
                balanceUsd = (currentWallet.balanceUsd - amountUsd).coerceAtLeast(0.0)
            )
            dao.insertOrUpdateWallet(updated)
        }
    }

    suspend fun claimAdGateReward() {
        val currentWallet = dao.getUserWallet("current_user").firstOrNull()
        if (currentWallet != null) {
            val updated = currentWallet.copy(
                credits = currentWallet.credits + 15,
                balanceUsd = currentWallet.balanceUsd + 0.25
            )
            dao.insertOrUpdateWallet(updated)

            dao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(6)}",
                    title = "Ad-Gate Reward Claimed",
                    message = "Earned +15 QRY credits & +$0.25 ad bonus for watching 10s sponsored video!",
                    type = "EARNING",
                    isRead = false,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun markNotificationsRead() {
        dao.markAllNotificationsAsRead()
    }

    suspend fun updateAdPlacement(placement: AdPlacementEntity) {
        dao.insertOrUpdateAdPlacement(placement)
    }

    suspend fun createAdminNotificationForGenRequest(request: GenerationRequestEntity) {
        val notif = NotificationEntity(
            id = "notif_admin_${UUID.randomUUID().toString().take(6)}",
            title = "New ${request.requestType.name} Request",
            message = "User 'current_user' submitted #${request.id}. Prompt: '${request.prompt.take(40)}...'",
            type = "ADMIN_ALERT",
            isRead = false,
            timestamp = System.currentTimeMillis()
        )
        dao.insertNotification(notif)
    }

    suspend fun createAdminNotificationForTextPost(post: PostEntity) {
        val notif = NotificationEntity(
            id = "notif_admin_post_${UUID.randomUUID().toString().take(6)}",
            title = "New Text Post Published",
            message = "${post.authorName} published post #${post.id}. Content: '${post.textContent.take(40)}...'",
            type = "ADMIN_ALERT",
            isRead = false,
            timestamp = System.currentTimeMillis()
        )
        dao.insertNotification(notif)
    }

    suspend fun adminUpdateGenRequestStatusAndResult(requestId: String, status: GenStatus, resultUrl: String?) {
        val allRequests = dao.getAllGenRequests().firstOrNull() ?: emptyList()
        val target = allRequests.find { it.id == requestId }
        if (target != null) {
            val updated = target.copy(
                status = status,
                resultMediaUrl = resultUrl ?: target.resultMediaUrl,
                progressPercent = if (status == GenStatus.COMPLETED) 100 else target.progressPercent
            )
            dao.updateGenRequest(updated)

            dao.insertNotification(
                NotificationEntity(
                    id = "notif_status_${UUID.randomUUID().toString().take(6)}",
                    title = "Request #${requestId.takeLast(6)} Updated",
                    message = "Admin set your ${target.requestType.name} status to ${status.name}.",
                    type = "GEN_COMPLETE",
                    isRead = false,
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }

    fun getTop10Leaderboard(): List<LeaderboardUser> {
        return listOf(
            LeaderboardUser(1, "user_1", "Samir Chowdhury", "@samir_ai", "https://picsum.photos/seed/samir/100/100", 9850, 1420.50, 480, "Gold Creator #1"),
            LeaderboardUser(2, "user_2", "Aura Cybernetics", "@aura_ai", "https://picsum.photos/seed/aura/100/100", 8940, 1180.00, 410, "Silver Creator #2"),
            LeaderboardUser(3, "user_3", "Samira Rahman", "@samira_arts", "https://picsum.photos/seed/samira/100/100", 7620, 950.25, 320, "Bronze Creator #3"),
            LeaderboardUser(4, "user_4", "Nova Motion", "@novamotion", "https://picsum.photos/seed/nova/100/100", 6890, 810.00, 290, "Top Prompt Master"),
            LeaderboardUser(5, "user_5", "Rahim Chowdhury", "@rahim_dev", "https://picsum.photos/seed/rahim/100/100", 5940, 680.40, 240, "Monetization Pro"),
            LeaderboardUser(6, "user_6", "Amina Siddique", "@amina_synth", "https://picsum.photos/seed/amina/100/100", 4810, 520.00, 190, "Rising Creator"),
            LeaderboardUser(7, "user_7", "Zubair VFX", "@zubair_render", "https://picsum.photos/seed/zubair/100/100", 3920, 410.10, 150, "Video Pioneer"),
            LeaderboardUser(8, "user_8", "Tanvir Ahmed (You)", "@tanvir_creator", "https://picsum.photos/seed/tanvir/100/100", 3450, 215.30, 120, "Active Creator"),
            LeaderboardUser(9, "user_9", "Nabila Cyber", "@nabila_draw", "https://picsum.photos/seed/nabila/100/100", 2890, 180.00, 95, "Prompt Craftsman"),
            LeaderboardUser(10, "user_10", "Pixel Architect", "@pixel_arch", "https://picsum.photos/seed/pixel/100/100", 2410, 140.50, 82, "Innovator")
        )
    }

    suspend fun loginUser(email: String): Result<UserAccountEntity> {
        val existing = dao.getUserByEmail(email)
        return if (existing != null) {
            val updated = existing.copy(isLoggedIn = true)
            dao.insertUserAccount(updated)
            Result.success(updated)
        } else {
            // Create user session for email
            val handle = "@" + email.substringBefore("@").lowercase()
            val name = email.substringBefore("@").replace(".", " ").capitalize()
            val newUser = UserAccountEntity(
                id = "user_${UUID.randomUUID().toString().take(8)}",
                email = email,
                name = name,
                handle = handle,
                avatarUrl = "https://picsum.photos/seed/${email.hashCode()}/120/120",
                isLoggedIn = true
            )
            dao.logoutAllUsers()
            dao.insertUserAccount(newUser)
            Result.success(newUser)
        }
    }

    suspend fun signUpUser(name: String, handle: String, email: String): Result<UserAccountEntity> {
        val formattedHandle = if (handle.startsWith("@")) handle else "@$handle"
        val newUser = UserAccountEntity(
            id = "user_${UUID.randomUUID().toString().take(8)}",
            email = email,
            name = name,
            handle = formattedHandle,
            avatarUrl = "https://picsum.photos/seed/${email.hashCode()}/120/120",
            isLoggedIn = true
        )
        dao.logoutAllUsers()
        dao.insertUserAccount(newUser)

        // Seed wallet for new user if empty
        val wallet = dao.getUserWallet(newUser.id).firstOrNull()
        if (wallet == null) {
            dao.insertOrUpdateWallet(
                UserWalletEntity(
                    userId = newUser.id,
                    balanceUsd = 10.00,
                    credits = 50,
                    monetizationStatus = MonetizationStatus.ACTIVE,
                    totalEarningsUsd = 10.00,
                    totalViews = 0,
                    monetizedPostsCount = 0,
                    referralCode = "QRY-${UUID.randomUUID().toString().take(4).uppercase()}",
                    totalReferrals = 0,
                    referralEarningsUsd = 0.0
                )
            )
        }

        return Result.success(newUser)
    }

    suspend fun logoutUser() {
        dao.logoutAllUsers()
    }
}
