package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object UserRoles {
    const val CUSTOMER = "CUSTOMER"
    const val FARMER = "FARMER"
    const val SUPPLIER = "SUPPLIER"
    const val DELIVERY_AGENT = "DELIVERY_AGENT"
    const val ADMIN = "ADMIN"
}

object OrderWorkflow {
    const val RECEIVED = "RECEIVED"
    const val PAYMENT_VERIFIED = "PAYMENT_VERIFIED"
    const val SELLER_CONFIRMED = "SELLER_CONFIRMED"
    const val PREPARED = "PREPARED"
    const val ASSIGNED = "ASSIGNED"
    const val IN_TRANSIT = "IN_TRANSIT"
    const val DELIVERED = "DELIVERED"
    const val COMPLETED = "COMPLETED"
    const val REJECTED = "REJECTED"

    val steps = listOf(
        RECEIVED,
        PAYMENT_VERIFIED,
        SELLER_CONFIRMED,
        PREPARED,
        ASSIGNED,
        IN_TRANSIT,
        DELIVERED,
        COMPLETED
    )

    fun nextStep(current: String): String? {
        val idx = steps.indexOf(current)
        return if (idx in 0 until steps.lastIndex) steps[idx + 1] else null
    }
}

object PaymentMethods {
    const val MPESA = "M-Pesa"
    const val MIXX = "Mixx by Yas"
    const val AIRTEL = "Airtel Money"
    const val TIGO = "Tigo Pesa"
    const val BANK = "Bank Transfer"

    val all = listOf(MPESA, MIXX, AIRTEL, TIGO, BANK)
}

object DeliveryOptions {
    const val HOME = "HOME"
    const val OFFICE = "OFFICE"
    const val PICKUP = "PICKUP"
    const val WHOLESALE = "WHOLESALE"
    const val HARVEST = "HARVEST"

    val all = listOf(HOME, OFFICE, PICKUP, WHOLESALE, HARVEST)

    fun feeTzs(option: String): Long = when (option) {
        PICKUP -> 0L
        OFFICE -> 4500L
        HOME -> 5000L
        WHOLESALE -> 18000L
        HARVEST -> 35000L
        else -> 5000L
    }
}

object TanzaniaRegions {
    val list = listOf(
        "Dar es Salaam", "Arusha", "Dodoma", "Iringa", "Kagera", "Kigoma",
        "Kilimanjaro", "Lindi", "Manyara", "Mara", "Mbeya", "Morogoro",
        "Mtwara", "Mwanza", "Njombe", "Pwani", "Rukwa", "Ruvuma",
        "Shinyanga", "Simiyu", "Singida", "Songwe", "Tabora", "Tanga", "Zanzibar"
    )
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val phone: String,
    val email: String,
    val role: String,
    val region: String,
    val businessName: String = "",
    val businessType: String = "",
    val verificationStatus: String = "VERIFIED", // PENDING, VERIFIED, REJECTED, SUSPENDED
    val rating: Double = 4.8,
    val totalSalesTzs: Long = 0L,
    val isDemo: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val nameSw: String,
    val nameEn: String,
    val iconKey: String,
    val sortOrder: Int
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val nameSw: String,
    val nameEn: String,
    val descriptionSw: String,
    val descriptionEn: String,
    val categoryId: String,
    val sellerId: String,
    val sellerName: String,
    val sellerRegion: String,
    val priceTzs: Long,
    val originalPriceTzs: Long = 0L,
    val unit: String,
    val stockQty: Int,
    val imageKey: String, // "produce", "grains", "dairy", "hero"
    val harvestSeason: String = "",
    val isSeasonal: Boolean = false,
    val isFeatured: Boolean = false,
    val isPopular: Boolean = false,
    val isRecommended: Boolean = false,
    val isSpecialOffer: Boolean = false,
    val approvalStatus: String = "APPROVED", // PENDING, APPROVED, REJECTED
    val rating: Double = 4.7,
    val soldCount: Int = 0,
    val deliveryEstimate: String = "Saa 24 - 48",
    val isDemo: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
    @PrimaryKey val productId: String,
    val viewedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderRef: String,
    val orderType: String, // INSTANT, SUBSCRIPTION, SEASONAL
    val customerId: String,
    val customerName: String,
    val customerPhone: String,
    val sellerId: String,
    val sellerName: String,
    val region: String,
    val district: String,
    val ward: String,
    val streetLocation: String,
    val deliveryInstructions: String,
    val deliveryOption: String,
    val deliveryAgentId: String = "",
    val deliveryAgentName: String = "",
    val paymentMethod: String,
    val paymentStatus: String = "TEST_PENDING", // TEST_PENDING, TEST_VERIFIED, REFUNDED
    val transactionRef: String,
    val status: String = OrderWorkflow.RECEIVED,
    val itemsSummary: String,
    val productTotalTzs: Long,
    val deliveryFeeTzs: Long,
    val commissionTzs: Long,
    val totalTzs: Long,
    val isDemo: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: String,
    val productId: String,
    val productName: String,
    val quantity: Int,
    val unit: String,
    val unitPriceTzs: Long
)

@Entity(tableName = "subscriptions")
data class SubscriptionEntity(
    @PrimaryKey val id: String,
    val customerId: String,
    val customerName: String,
    val planName: String,
    val productSummary: String,
    val frequency: String, // WEEKLY, MONTHLY
    val nextDeliveryDate: String,
    val region: String,
    val pricePerCycleTzs: Long,
    val paymentMethod: String,
    val status: String = "ACTIVE", // ACTIVE, PAUSED, CANCELLED
    val lastPaymentRef: String,
    val isDemo: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "seasonal_orders")
data class SeasonalOrderEntity(
    @PrimaryKey val id: String,
    val contractRef: String,
    val customerId: String,
    val customerName: String,
    val sellerId: String,
    val sellerName: String,
    val cropName: String,
    val region: String,
    val quantityLabel: String,
    val expectedDeliveryDate: String,
    val totalAmountTzs: Long,
    val depositPaidTzs: Long,
    val paymentOption: String, // DEPOSIT_30, FULL
    val status: String = "CONTRACT_PENDING", // CONTRACT_PENDING, DEPOSIT_TEST_PAID, HARVESTING, DELIVERED
    val isDemo: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val userName: String,
    val subject: String,
    val message: String,
    val status: String = "OPEN", // OPEN, RESOLVED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val titleSw: String,
    val titleEn: String,
    val bodySw: String,
    val bodyEn: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawal_requests")
data class WithdrawalRequestEntity(
    @PrimaryKey val id: String,
    val sellerId: String,
    val sellerName: String,
    val amountTzs: Long,
    val payoutMethod: String,
    val accountNumber: String,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "marketplace_settings")
data class MarketplaceSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val commissionRatePercent: Double = 7.5,
    val baseDeliveryFeeTzs: Long = 5000L,
    val testPaymentModeEnabled: Boolean = true,
    val activeLanguage: String = "sw",
    val activeUserId: String = "cust_1"
)
