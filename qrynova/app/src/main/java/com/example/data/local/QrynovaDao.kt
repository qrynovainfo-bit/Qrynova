package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AdPlacementEntity
import com.example.data.model.CommentEntity
import com.example.data.model.GenerationRequestEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PostEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserWalletEntity
import com.example.data.model.WithdrawalRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QrynovaDao {

    // User Account / Auth
    @Query("SELECT * FROM user_account WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveUserAccount(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_account WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(user: UserAccountEntity)

    @Query("UPDATE user_account SET isLoggedIn = 0")
    suspend fun logoutAllUsers()

    // Posts
    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Update
    suspend fun updatePost(post: PostEntity)

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePost(postId: String)

    // Comments
    @Query("SELECT * FROM comments WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: String): Flow<List<CommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: CommentEntity)

    // Generation Requests
    @Query("SELECT * FROM generation_requests ORDER BY createdAt DESC")
    fun getAllGenRequests(): Flow<List<GenerationRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGenRequest(request: GenerationRequestEntity)

    @Update
    suspend fun updateGenRequest(request: GenerationRequestEntity)

    @Query("DELETE FROM generation_requests WHERE id = :requestId")
    suspend fun deleteGenRequest(requestId: String)

    // Wallet
    @Query("SELECT * FROM user_wallet WHERE userId = :userId")
    fun getUserWallet(userId: String): Flow<UserWalletEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateWallet(wallet: UserWalletEntity)

    // Withdrawals
    @Query("SELECT * FROM withdrawals WHERE userId = :userId ORDER BY timestamp DESC")
    fun getWithdrawals(userId: String): Flow<List<WithdrawalRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawal(withdrawal: WithdrawalRequestEntity)

    // Notifications
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsAsRead()

    // Ad Placements
    @Query("SELECT * FROM ad_placements ORDER BY placementName ASC")
    fun getAllAdPlacements(): Flow<List<AdPlacementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAdPlacement(placement: AdPlacementEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAdPlacements(placements: List<AdPlacementEntity>)
}
