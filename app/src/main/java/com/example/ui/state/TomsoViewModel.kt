package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.ui.i18n.TomsoLang
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class TomsoViewModel(private val repo: TomsoRepository) : ViewModel() {

    private data class NavState(
        val activeTab: BottomTab = BottomTab.HOME,
        val subScreen: SubScreen = SubScreen.NONE,
        val selectedProductId: String? = null,
        val selectedCategoryId: String? = null,
        val catalogMode: CatalogMode = CatalogMode.ALL,
        val ordersFilter: OrdersFilter = OrdersFilter.INSTANT,
        val searchQuery: String = "",
        val snackbarMessage: String? = null,
        val isSeeded: Boolean = false
    )

    private val nav = MutableStateFlow(NavState())

    private val primaryDataFlow = combine(
        repo.users,
        repo.categories,
        repo.products,
        repo.cartItems,
        repo.favorites
    ) { users, cats, products, cart, favs ->
        PrimaryData(users, cats, products, cart, favs)
    }

    private val secondaryDataFlow = combine(
        repo.recentlyViewed,
        repo.orders,
        repo.subscriptions,
        repo.seasonalOrders,
        repo.reviews
    ) { recent, orders, subs, seasonal, reviews ->
        SecondaryData(recent, orders, subs, seasonal, reviews)
    }

    private val tertiaryDataFlow = combine(
        repo.tickets,
        repo.notifications,
        repo.withdrawals,
        repo.settings
    ) { tickets, notifs, withdrawals, settings ->
        TertiaryData(tickets, notifs, withdrawals, settings)
    }

    val uiState: StateFlow<TomsoUiState> = combine(
        primaryDataFlow,
        secondaryDataFlow,
        tertiaryDataFlow,
        nav
    ) { p, s, t, n ->
        val lang = if (t.settings.activeLanguage == "en") TomsoLang.EN else TomsoLang.SW
        val activeUser = p.users.find { it.id == t.settings.activeUserId } ?: p.users.firstOrNull()
        TomsoUiState(
            isLoading = !n.isSeeded,
            lang = lang,
            activeTab = n.activeTab,
            subScreen = n.subScreen,
            selectedProductId = n.selectedProductId,
            selectedCategoryId = n.selectedCategoryId,
            catalogMode = n.catalogMode,
            ordersFilter = n.ordersFilter,
            searchQuery = n.searchQuery,
            users = p.users,
            activeUser = activeUser,
            categories = p.categories,
            products = p.products,
            cartItems = p.cartItems,
            favorites = p.favorites.map { it.productId }.toSet(),
            recentlyViewedIds = s.recent.map { it.productId },
            orders = s.orders,
            subscriptions = s.subs,
            seasonalOrders = s.seasonal,
            reviews = s.reviews,
            tickets = t.tickets,
            notifications = t.notifs,
            withdrawals = t.withdrawals,
            settings = t.settings,
            snackbarMessage = n.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TomsoUiState()
    )

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            nav.update { it.copy(isSeeded = true) }
        }
    }

    fun selectTab(tab: BottomTab) {
        nav.update { it.copy(activeTab = tab, subScreen = SubScreen.NONE) }
    }

    fun openCatalog(categoryId: String? = null, mode: CatalogMode = CatalogMode.ALL) {
        nav.update {
            it.copy(
                activeTab = BottomTab.PRODUCTS,
                subScreen = SubScreen.NONE,
                selectedCategoryId = categoryId,
                catalogMode = mode
            )
        }
    }

    fun openOrders(filter: OrdersFilter) {
        nav.update {
            it.copy(
                activeTab = BottomTab.ORDERS,
                subScreen = SubScreen.NONE,
                ordersFilter = filter
            )
        }
    }

    fun setOrdersFilter(filter: OrdersFilter) {
        nav.update { it.copy(ordersFilter = filter) }
    }

    fun setSearchQuery(query: String) {
        nav.update { it.copy(searchQuery = query) }
    }

    fun setCategoryFilter(categoryId: String?) {
        nav.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun setCatalogMode(mode: CatalogMode) {
        nav.update { it.copy(catalogMode = mode) }
    }

    fun openProductDetail(productId: String) {
        viewModelScope.launch { repo.markViewed(productId) }
        nav.update { it.copy(selectedProductId = productId, subScreen = SubScreen.PRODUCT_DETAIL) }
    }

    fun openCart() {
        nav.update { it.copy(subScreen = SubScreen.CART_CHECKOUT) }
    }

    fun openRoleDashboard(role: String) {
        val target = when (role) {
            UserRoles.FARMER, UserRoles.SUPPLIER -> SubScreen.SELLER_DASHBOARD
            UserRoles.DELIVERY_AGENT -> SubScreen.DELIVERY_DASHBOARD
            UserRoles.ADMIN -> SubScreen.ADMIN_DASHBOARD
            else -> SubScreen.NONE
        }
        nav.update { it.copy(subScreen = target) }
    }

    fun navigateBack() {
        nav.update { it.copy(subScreen = SubScreen.NONE) }
    }

    fun consumeSnackbar() {
        nav.update { it.copy(snackbarMessage = null) }
    }

    private fun toast(msg: String) {
        nav.update { it.copy(snackbarMessage = msg) }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val current = uiState.value.settings
            val next = if (current.activeLanguage == "sw") "en" else "sw"
            repo.updateSettings(current.copy(activeLanguage = next))
        }
    }

    fun switchDemoUser(userId: String) {
        viewModelScope.launch {
            val current = uiState.value.settings
            repo.updateSettings(current.copy(activeUserId = userId))
            val user = uiState.value.users.find { it.id == userId }
            toast("${if (uiState.value.lang == TomsoLang.SW) "Akaunti imebadilishwa:" else "Switched account:"} ${user?.fullName ?: userId}")
        }
    }

    fun addToCart(product: ProductEntity, qty: Int = 1, openCheckoutAfter: Boolean = false) {
        viewModelScope.launch {
            repo.addToCart(product.id, qty)
            if (openCheckoutAfter) {
                nav.update { it.copy(subScreen = SubScreen.CART_CHECKOUT) }
            } else {
                toast("${product.nameSw} — ${uiState.value.strings.addedToCart}")
            }
        }
    }

    fun updateCartQty(productId: String, qty: Int) {
        viewModelScope.launch { repo.setCartQuantity(productId, qty) }
    }

    fun toggleFavorite(productId: String) {
        val isFav = uiState.value.favorites.contains(productId)
        viewModelScope.launch { repo.toggleFavorite(productId, isFav) }
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        region: String,
        district: String,
        ward: String,
        street: String,
        instructions: String,
        deliveryOption: String,
        paymentMethod: String
    ) {
        val state = uiState.value
        val customer = state.activeUser ?: return
        val lines = state.cartLines
        if (lines.isEmpty()) return

        viewModelScope.launch {
            val order = repo.placeInstantOrder(
                customer = customer,
                customerName = customerName,
                customerPhone = phone,
                region = region,
                district = district,
                ward = ward,
                streetLocation = street,
                instructions = instructions,
                deliveryOption = deliveryOption,
                paymentMethod = paymentMethod,
                cartLines = lines,
                commissionRatePercent = state.settings.commissionRatePercent
            )
            nav.update {
                it.copy(
                    activeTab = BottomTab.ORDERS,
                    ordersFilter = OrdersFilter.INSTANT,
                    subScreen = SubScreen.NONE,
                    snackbarMessage = "${state.strings.orderPlaced}: ${order.orderRef}"
                )
            }
        }
    }

    fun advanceOrder(order: OrderEntity) {
        viewModelScope.launch {
            repo.advanceOrderStatus(order)
            toast("${order.orderRef}: ${if (uiState.value.lang == TomsoLang.SW) "Hali imesasishwa" else "Status updated"}")
        }
    }

    fun rejectOrder(orderId: String) {
        viewModelScope.launch {
            repo.setOrderStatus(orderId, OrderWorkflow.REJECTED)
            toast(if (uiState.value.lang == TomsoLang.SW) "Oda imekataliwa" else "Order rejected")
        }
    }

    fun refundOrder(orderId: String) {
        viewModelScope.launch {
            repo.refundOrder(orderId)
            toast(if (uiState.value.lang == TomsoLang.SW) "Marejesho ya DEMO yamerekodiwa" else "DEMO refund recorded")
        }
    }

    fun assignDeliveryAgent(orderId: String, agent: UserEntity) {
        viewModelScope.launch {
            repo.assignDelivery(orderId, agent)
            toast("${agent.fullName} — ${if (uiState.value.lang == TomsoLang.SW) "amepangiwa oda" else "assigned"}")
        }
    }

    fun createSubscription(
        planName: String,
        productSummary: String,
        frequency: String,
        nextDate: String,
        priceTzs: Long,
        paymentMethod: String
    ) {
        val user = uiState.value.activeUser ?: return
        viewModelScope.launch {
            repo.createSubscription(user, planName, productSummary, frequency, nextDate, priceTzs, paymentMethod)
            toast(if (uiState.value.lang == TomsoLang.SW) "Mpango umehifadhiwa (DEMO)" else "Subscription created (DEMO)")
        }
    }

    fun setSubscriptionStatus(subId: String, status: String) {
        viewModelScope.launch { repo.setSubscriptionStatus(subId, status) }
    }

    fun createSeasonalOrder(
        crop: ProductEntity,
        quantityLabel: String,
        multiplier: Int,
        expectedDate: String,
        payFull: Boolean
    ) {
        val user = uiState.value.activeUser ?: return
        viewModelScope.launch {
            repo.createSeasonalOrder(user, crop, quantityLabel, multiplier, expectedDate, payFull)
            toast(if (uiState.value.lang == TomsoLang.SW) "Mkataba wa msimu umeundwa (DEMO)" else "Seasonal contract created (DEMO)")
        }
    }

    fun updateSeasonalStatus(id: String, status: String) {
        viewModelScope.launch { repo.updateSeasonalStatus(id, status) }
    }

    fun uploadProduct(
        nameSw: String,
        nameEn: String,
        descriptionSw: String,
        categoryId: String,
        priceTzs: Long,
        unit: String,
        stockQty: Int,
        imageKey: String,
        harvestSeason: String,
        isSeasonal: Boolean
    ) {
        val seller = uiState.value.activeUser ?: return
        val isAutoApproved = seller.role == UserRoles.ADMIN
        val product = ProductEntity(
            id = "p_${UUID.randomUUID().toString().take(8)}",
            nameSw = nameSw,
            nameEn = nameEn.ifBlank { nameSw },
            descriptionSw = descriptionSw,
            descriptionEn = descriptionSw,
            categoryId = categoryId,
            sellerId = seller.id,
            sellerName = seller.businessName.ifBlank { seller.fullName },
            sellerRegion = seller.region,
            priceTzs = priceTzs,
            unit = unit,
            stockQty = stockQty,
            imageKey = imageKey,
            harvestSeason = harvestSeason,
            isSeasonal = isSeasonal,
            approvalStatus = if (isAutoApproved) "APPROVED" else "PENDING",
            isDemo = true
        )
        viewModelScope.launch {
            repo.saveProduct(product)
            toast(
                if (isAutoApproved) "Bidhaa imeongezwa"
                else if (uiState.value.lang == TomsoLang.SW) "Bidhaa imetumwa — inasubiri idhini ya Admin"
                else "Product submitted — awaiting Admin approval"
            )
        }
    }

    fun updateProductApproval(productId: String, status: String) {
        viewModelScope.launch { repo.updateProductApproval(productId, status) }
    }

    fun updateUserStatus(userId: String, status: String) {
        viewModelScope.launch { repo.updateUserStatus(userId, status) }
    }

    fun registerDemoAccount(
        fullName: String,
        phone: String,
        email: String,
        role: String,
        region: String,
        businessName: String
    ) {
        val needsApproval = role == UserRoles.FARMER || role == UserRoles.SUPPLIER
        val user = UserEntity(
            id = "usr_${UUID.randomUUID().toString().take(8)}",
            fullName = "$fullName (DEMO)",
            phone = phone,
            email = email,
            role = role,
            region = region,
            businessName = businessName,
            businessType = role,
            verificationStatus = if (needsApproval) "PENDING" else "VERIFIED",
            isDemo = true
        )
        viewModelScope.launch {
            repo.registerDemoUser(user)
            val current = uiState.value.settings
            repo.updateSettings(current.copy(activeUserId = user.id))
            toast(
                if (needsApproval) {
                    if (uiState.value.lang == TomsoLang.SW) "Akaunti ya muuzaji imesajiliwa — inasubiri idhini"
                    else "Seller account registered — awaiting admin verification"
                } else {
                    if (uiState.value.lang == TomsoLang.SW) "Karibu TOMSO! (DEMO)" else "Welcome to TOMSO! (DEMO)"
                }
            )
        }
    }

    fun addCategory(nameSw: String, nameEn: String) {
        viewModelScope.launch {
            repo.addCategory(nameSw, nameEn)
            toast(if (uiState.value.lang == TomsoLang.SW) "Kundi limeongezwa" else "Category added")
        }
    }

    fun addReview(productId: String, rating: Int, comment: String) {
        val author = uiState.value.activeUser?.fullName?.replace(" (DEMO)", "") ?: "Mteja"
        viewModelScope.launch {
            repo.addReview(productId, author, rating, comment)
            toast(if (uiState.value.lang == TomsoLang.SW) "Asante kwa maoni yako!" else "Thanks for your review!")
        }
    }

    fun createTicket(subject: String, message: String) {
        val user = uiState.value.activeUser ?: return
        viewModelScope.launch {
            repo.createTicket(user, subject, message)
            toast(if (uiState.value.lang == TomsoLang.SW) "Tiketi imetumwa" else "Support ticket sent")
        }
    }

    fun resolveTicket(ticketId: String) {
        viewModelScope.launch { repo.resolveTicket(ticketId) }
    }

    fun requestWithdrawal(amountTzs: Long, method: String, account: String) {
        val seller = uiState.value.activeUser ?: return
        viewModelScope.launch {
            repo.createWithdrawal(seller, amountTzs, method, account)
            toast(if (uiState.value.lang == TomsoLang.SW) "Ombi la kutoa pesa limetumwa (DEMO)" else "Withdrawal request sent (DEMO)")
        }
    }

    fun updateWithdrawalStatus(id: String, status: String) {
        viewModelScope.launch { repo.updateWithdrawalStatus(id, status) }
    }

    fun updateCommissionRate(ratePercent: Double) {
        viewModelScope.launch {
            val current = uiState.value.settings
            repo.updateSettings(current.copy(commissionRatePercent = ratePercent))
            toast("Kamisheni: $ratePercent%")
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch { repo.markAllNotificationsRead() }
    }

    private data class PrimaryData(
        val users: List<UserEntity>,
        val categories: List<CategoryEntity>,
        val products: List<ProductEntity>,
        val cartItems: List<CartItemEntity>,
        val favorites: List<FavoriteEntity>
    )

    private data class SecondaryData(
        val recent: List<RecentlyViewedEntity>,
        val orders: List<OrderEntity>,
        val subs: List<SubscriptionEntity>,
        val seasonal: List<SeasonalOrderEntity>,
        val reviews: List<ReviewEntity>
    )

    private data class TertiaryData(
        val tickets: List<SupportTicketEntity>,
        val notifs: List<NotificationEntity>,
        val withdrawals: List<WithdrawalRequestEntity>,
        val settings: MarketplaceSettingsEntity
    )

    class Factory(private val repo: TomsoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TomsoViewModel(repo) as T
        }
    }
}
