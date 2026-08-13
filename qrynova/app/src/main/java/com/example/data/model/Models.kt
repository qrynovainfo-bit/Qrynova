package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PostType {
    TEXT,
    IMAGE_GEN_RESULT,
    VIDEO_GEN_RESULT
}

enum class GenRequestType {
    IMAGE_GEN,
    VIDEO_GEN,
    IMAGE_TO_VIDEO
}

enum class GenStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    FAILED
}

enum class MonetizationStatus {
    ELIGIBLE,
    ACTIVE,
    PENDING_REVIEW
}

enum class WithdrawalStatus {
    PENDING,
    APPROVED,
    PROCESSED
}

@Entity(tableName = "user_account")
data class UserAccountEntity(
    @PrimaryKey val id: String,
    val email: String,
    val name: String,
    val handle: String,
    val avatarUrl: String,
    val isLoggedIn: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorHandle: String,
    val authorAvatarUrl: String,
    val postType: PostType,
    val textContent: String,
    val promptUsed: String? = null,
    val mediaUrl: String? = null,
    val resolution: String? = null,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val sharesCount: Int = 0,
    val isLiked: Boolean = false,
    val isFollowed: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "comments")
data class CommentEntity(
    @PrimaryKey val id: String,
    val postId: String,
    val authorName: String,
    val authorHandle: String,
    val authorAvatarUrl: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "generation_requests")
data class GenerationRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val username: String = "Tanvir Ahmed",
    val requestType: GenRequestType,
    val prompt: String,
    val resolution: String, // e.g., "1080p", "4K UHD"
    val dimensions: String, // e.g., "16:9 (3840 x 2160 px)"
    val aspectRatio: String = "16:9",
    val pixelSize: String = "3840 x 2160 px",
    val durationSeconds: Int = 5, // For video
    val motionStyle: String = "Cinematic",
    val referenceImagePrompt: String? = null,
    val status: GenStatus = GenStatus.PENDING,
    val progressPercent: Int = 0,
    val adCompleted: Boolean = false,
    val adCompletedAt: Long? = null,
    val resultMediaUrl: String? = null,
    val adminNote: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val estimatedSecondsRemaining: Int = 10
)

@Entity(tableName = "user_wallet")
data class UserWalletEntity(
    @PrimaryKey val userId: String,
    val balanceUsd: Double,
    val credits: Int,
    val monetizationStatus: MonetizationStatus,
    val totalEarningsUsd: Double,
    val totalViews: Long,
    val monetizedPostsCount: Int,
    val referralCode: String,
    val totalReferrals: Int,
    val referralEarningsUsd: Double
)

@Entity(tableName = "withdrawals")
data class WithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val amountUsd: Double,
    val paymentMethod: String, // e.g. "bKash", "Nagad", "Crypto USDT", "Bank Wire", "PayPal"
    val accountNumber: String,
    val status: WithdrawalStatus = WithdrawalStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val type: String, // e.g., "LIKE", "COMMENT", "EARNING", "GEN_COMPLETE", "REFERRAL", "ADMIN_ALERT"
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

import com.example.data.config.AdProviderConfig

@Entity(tableName = "ad_placements")
data class AdPlacementEntity(
    @PrimaryKey val id: String, // e.g., "CREATE_TEXT_POST", "IMAGE_GEN", "VIDEO_GEN", "WITHDRAWAL"
    val placementName: String,
    val isEnabled: Boolean = true,
    val adCodeConfig: String = AdProviderConfig.DEFAULT_AD_SCRIPT,
    val adRedirectUrl: String = AdProviderConfig.DEFAULT_AD_REDIRECT_URL,
    val countdownDurationSeconds: Int = AdProviderConfig.DEFAULT_WATCH_DURATION_SECONDS,
    val statusText: String = "Active",
    val lastUpdated: Long = System.currentTimeMillis()
)

data class LeaderboardUser(
    val rank: Int,
    val userId: String,
    val name: String,
    val handle: String,
    val avatarUrl: String,
    val creatorScore: Int,
    val totalEarningsUsd: Double,
    val generationCount: Int,
    val badge: String
)
