package com.example.ui.state

import com.example.data.*
import com.example.ui.i18n.TomsoLang
import com.example.ui.i18n.TomsoStrings

enum class BottomTab { HOME, PRODUCTS, ORDERS, FAVORITES, ACCOUNT }

enum class SubScreen {
    NONE,
    PRODUCT_DETAIL,
    CART_CHECKOUT,
    SELLER_DASHBOARD,
    DELIVERY_DASHBOARD,
    ADMIN_DASHBOARD
}

enum class OrdersFilter { INSTANT, SUBSCRIPTIONS, SEASONAL }

enum class CatalogMode { ALL, INSTANT, SEASONAL, OFFERS }

data class TomsoUiState(
    val isLoading: Boolean = true,
    val lang: TomsoLang = TomsoLang.SW,
    val activeTab: BottomTab = BottomTab.HOME,
    val subScreen: SubScreen = SubScreen.NONE,
    val selectedProductId: String? = null,
    val selectedCategoryId: String? = null,
    val catalogMode: CatalogMode = CatalogMode.ALL,
    val ordersFilter: OrdersFilter = OrdersFilter.INSTANT,
    val searchQuery: String = "",
    val users: List<UserEntity> = emptyList(),
    val activeUser: UserEntity? = null,
    val categories: List<CategoryEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val cartItems: List<CartItemEntity> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val recentlyViewedIds: List<String> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val subscriptions: List<SubscriptionEntity> = emptyList(),
    val seasonalOrders: List<SeasonalOrderEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val tickets: List<SupportTicketEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val withdrawals: List<WithdrawalRequestEntity> = emptyList(),
    val settings: MarketplaceSettingsEntity = MarketplaceSettingsEntity(),
    val snackbarMessage: String? = null
) {
    val strings: TomsoStrings get() = TomsoStrings.forLang(lang)

    val cartLines: List<Pair<ProductEntity, Int>>
        get() = cartItems.mapNotNull { item ->
            products.find { it.id == item.productId }?.let { it to item.quantity }
        }

    val cartCount: Int get() = cartItems.sumOf { it.quantity }
    val cartSubtotalTzs: Long get() = cartLines.sumOf { (p, q) -> p.priceTzs * q }
    val unreadNotificationsCount: Int get() = notifications.count { !it.isRead }

    val selectedProduct: ProductEntity?
        get() = selectedProductId?.let { id -> products.find { it.id == id } }

    val approvedProducts: List<ProductEntity>
        get() = products.filter { it.approvalStatus == "APPROVED" }

    val deliveryAgents: List<UserEntity>
        get() = users.filter { it.role == UserRoles.DELIVERY_AGENT && it.verificationStatus == "VERIFIED" }

    val filteredProducts: List<ProductEntity>
        get() = approvedProducts.filter { p ->
            val matchCat = selectedCategoryId == null || p.categoryId == selectedCategoryId
            val matchMode = when (catalogMode) {
                CatalogMode.ALL -> true
                CatalogMode.INSTANT -> !p.isSeasonal || p.stockQty > 0
                CatalogMode.SEASONAL -> p.isSeasonal
                CatalogMode.OFFERS -> p.isSpecialOffer
            }
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                p.nameSw.lowercase().contains(q) ||
                p.nameEn.lowercase().contains(q) ||
                p.sellerName.lowercase().contains(q) ||
                p.sellerRegion.lowercase().contains(q)
            matchCat && matchMode && matchQuery
        }
}
