package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AdPlacementEntity
import com.example.data.model.CommentEntity
import com.example.data.model.GenerationRequestEntity
import com.example.data.model.NotificationEntity
import com.example.data.model.PostEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserWalletEntity
import com.example.data.model.WithdrawalRequestEntity

@Database(
    entities = [
        UserAccountEntity::class,
        PostEntity::class,
        CommentEntity::class,
        GenerationRequestEntity::class,
        UserWalletEntity::class,
        WithdrawalRequestEntity::class,
        NotificationEntity::class,
        AdPlacementEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class QrynovaDatabase : RoomDatabase() {

    abstract fun qrynovaDao(): QrynovaDao

    companion object {
        @Volatile
        private var INSTANCE: QrynovaDatabase? = null

        fun getDatabase(context: Context): QrynovaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    QrynovaDatabase::class.java,
                    "qrynova_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
