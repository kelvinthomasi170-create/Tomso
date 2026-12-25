package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        CategoryEntity::class,
        ProductEntity::class,
        CartItemEntity::class,
        FavoriteEntity::class,
        RecentlyViewedEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        SubscriptionEntity::class,
        SeasonalOrderEntity::class,
        ReviewEntity::class,
        SupportTicketEntity::class,
        NotificationEntity::class,
        WithdrawalRequestEntity::class,
        MarketplaceSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class TomsoDatabase : RoomDatabase() {
    abstract fun dao(): TomsoDao

    companion object {
        @Volatile
        private var INSTANCE: TomsoDatabase? = null

        fun getInstance(context: Context): TomsoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TomsoDatabase::class.java,
                    "tomso_marketplace.db"
                ).fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
