package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Clean repository abstraction so the local Room SQLite store can later
 * be backed by Supabase or Firebase Firestore without changing UI code.
 */
class TomsoRepository(private val dao: TomsoDao) {
    val users: Flow<List<UserEntity>> = dao.observeUsers()
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val favorites: Flow<List<FavoriteEntity>> = dao.observeFavorites()
    val recentlyViewed: Flow<List<RecentlyViewedEntity>> = dao.observeRecentlyViewed()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val subscriptions: Flow<List<SubscriptionEntity>> = dao.observeSubscriptions()
    val seasonalOrders: Flow<List<SeasonalOrderEntity>> = dao.observeSeasonalOrders()
    val reviews: Flow<List<ReviewEntity>> = dao.observeReviews()
    val tickets: Flow<List<SupportTicketEntity>> = dao.observeTickets()
    val notifications: Flow<List<NotificationEntity>> = dao.observeNotifications()
    val withdrawals: Flow<List<WithdrawalRequestEntity>> = dao.observeWithdrawals()
    val settings: Flow<MarketplaceSettingsEntity> = dao.observeSettings().map {
        it ?: MarketplaceSettingsEntity()
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (dao.countCategories() == 0) {
            dao.insertCategories(TomsoSeedData.categories)
            dao.insertUsers(TomsoSeedData.users)
            dao.insertProducts(TomsoSeedData.products)
            dao.insertOrders(TomsoSeedData.orders)
            dao.insertSubscriptions(TomsoSeedData.subscriptions)
            dao.insertSeasonalOrders(TomsoSeedData.seasonalOrders)
            dao.insertReviews(TomsoSeedData.reviews)
            dao.insertTickets(TomsoSeedData.tickets)
            dao.insertNotifications(TomsoSeedData.notifications)
            dao.insertWithdrawals(TomsoSeedData.withdrawals)
            dao.upsertSettings(MarketplaceSettingsEntity())
        }
    }

    suspend fun updateSettings(settings: MarketplaceSettingsEntity) = dao.upsertSettings(settings)

    suspend fun addToCart(productId: String, delta: Int = 1) = withContext(Dispatchers.IO) {
        val existing = dao.getCartItem(productId)
        val nextQty = (existing?.quantity ?: 0) + delta
        if (nextQty <= 0) {
            dao.deleteCartItem(productId)
        } else {
            dao.upsertCartItem(CartItemEntity(productId, nextQty, System.currentTimeMillis()))
        }
    }

    suspend fun setCartQuantity(productId: String, qty: Int) = withContext(Dispatchers.IO) {
        if (qty <= 0) dao.deleteCartItem(productId)
        else dao.upsertCartItem(CartItemEntity(productId, qty, System.currentTimeMillis()))
    }

    suspend fun removeFromCart(productId: String) = dao.deleteCartItem(productId)

    suspend fun toggleFavorite(productId: String, currentlyFavorite: Boolean) = withContext(Dispatchers.IO) {
        if (currentlyFavorite) dao.removeFavorite(productId)
        else dao.addFavorite(FavoriteEntity(productId))
    }

    suspend fun markViewed(productId: String) = withContext(Dispatchers.IO) {
        dao.upsertRecentlyViewed(RecentlyViewedEntity(productId, System.currentTimeMillis()))
    }

    suspend fun placeInstantOrder(
        customer: UserEntity,
        customerName: String,
        customerPhone: String,
        region: String,
        district: String,
        ward: String,
        streetLocation: String,
        instructions: String,
        deliveryOption: String,
        paymentMethod: String,
        cartLines: List<Pair<ProductEntity, Int>>,
        commissionRatePercent: Double
    ): OrderEntity = withContext(Dispatchers.IO) {
        val orderId = "ord_${UUID.randomUUID().toString().take(8)}"
        val orderRef = "TMS-${(1011..9999).random()}"
        val productTotal = cartLines.sumOf { (p, q) -> p.priceTzs * q }
        val deliveryFee = DeliveryOptions.feeTzs(deliveryOption)
        val commission = ((productTotal * commissionRatePercent) / 100.0).toLong()
        val firstSeller = cartLines.firstOrNull()?.first
        val summary = cartLines.joinToString(", ") { (p, q) -> "${q}x ${p.nameSw}" }
        val txRef = "TEST-${paymentMethod.take(2).uppercase()}-${(10000..99999).random()}"

        val order = OrderEntity(
            id = orderId,
            orderRef = orderRef,
            orderType = "INSTANT",
            customerId = customer.id,
            customerName = customerName.ifBlank { customer.fullName },
            customerPhone = customerPhone.ifBlank { customer.phone },
            sellerId = firstSeller?.sellerId ?: "sell_1",
            sellerName = firstSeller?.sellerName ?: "TOMSO Partner",
            region = region,
            district = district,
            ward = ward,
            streetLocation = streetLocation,
            deliveryInstructions = instructions,
            deliveryOption = deliveryOption,
            paymentMethod = paymentMethod,
            paymentStatus = "TEST_VERIFIED",
            transactionRef = txRef,
            status = OrderWorkflow.RECEIVED,
            itemsSummary = summary,
            productTotalTzs = productTotal,
            deliveryFeeTzs = deliveryFee,
            commissionTzs = commission,
            totalTzs = productTotal + deliveryFee,
            isDemo = true
        )
        dao.insertOrder(order)
        dao.insertOrderItems(
            cartLines.map { (p, q) ->
                OrderItemEntity(
                    orderId = orderId,
                    productId = p.id,
                    productName = p.nameSw,
                    quantity = q,
                    unit = p.unit,
                    unitPriceTzs = p.priceTzs
                )
            }
        )
        cartLines.forEach { (p, q) -> dao.decrementStock(p.id, q) }
        dao.clearCart()
        dao.insertNotification(
            NotificationEntity(
                id = "ntf_${UUID.randomUUID().toString().take(8)}",
                titleSw = "Oda $orderRef imepokelewa (DEMO)",
                titleEn = "Order $orderRef received (DEMO)",
                bodySw = "Muamala wa majaribio $txRef • Jumla TZS ${order.totalTzs}.",
                bodyEn = "Test transaction $txRef • Total TZS ${order.totalTzs}."
            )
        )
        order
    }

    suspend fun advanceOrderStatus(order: OrderEntity) = withContext(Dispatchers.IO) {
        val next = OrderWorkflow.nextStep(order.status) ?: return@withContext
        val paymentStatus = if (next == OrderWorkflow.PAYMENT_VERIFIED) "TEST_VERIFIED" else order.paymentStatus
        dao.updateOrderStatusAndPayment(order.id, next, paymentStatus)
    }

    suspend fun setOrderStatus(orderId: String, status: String) = dao.updateOrderStatus(orderId, status)

    suspend fun refundOrder(orderId: String) = dao.updateOrderStatusAndPayment(orderId, OrderWorkflow.REJECTED, "REFUNDED")

    suspend fun assignDelivery(orderId: String, agent: UserEntity) =
        dao.assignDeliveryAgent(orderId, agent.id, agent.fullName, OrderWorkflow.ASSIGNED)

    suspend fun createSubscription(
        customer: UserEntity,
        planName: String,
        productSummary: String,
        frequency: String,
        nextDate: String,
        priceTzs: Long,
        paymentMethod: String
    ) = withContext(Dispatchers.IO) {
        dao.insertSubscription(
            SubscriptionEntity(
                id = "sub_${UUID.randomUUID().toString().take(8)}",
                customerId = customer.id,
                customerName = customer.fullName,
                planName = planName,
                productSummary = productSummary,
                frequency = frequency,
                nextDeliveryDate = nextDate,
                region = customer.region,
                pricePerCycleTzs = priceTzs,
                paymentMethod = paymentMethod,
                status = "ACTIVE",
                lastPaymentRef = "TEST-SUB-${(1000..9999).random()}"
            )
        )
    }

    suspend fun setSubscriptionStatus(subId: String, status: String) = dao.updateSubscriptionStatus(subId, status)

    suspend fun createSeasonalOrder(
        customer: UserEntity,
        crop: ProductEntity,
        quantityLabel: String,
        multiplier: Int,
        expectedDate: String,
        payFull: Boolean
    ) = withContext(Dispatchers.IO) {
        val total = crop.priceTzs * multiplier
        val deposit = if (payFull) total else (total * 0.30).toLong()
        dao.insertSeasonalOrder(
            SeasonalOrderEntity(
                id = "sea_${UUID.randomUUID().toString().take(8)}",
                contractRef = "MSV-2027-${(10..99).random()}",
                customerId = customer.id,
                customerName = customer.fullName,
                sellerId = crop.sellerId,
                sellerName = crop.sellerName,
                cropName = crop.nameSw,
                region = crop.sellerRegion,
                quantityLabel = quantityLabel,
                expectedDeliveryDate = expectedDate,
                totalAmountTzs = total,
                depositPaidTzs = deposit,
                paymentOption = if (payFull) "FULL" else "DEPOSIT_30",
                status = if (payFull) "DEPOSIT_TEST_PAID" else "CONTRACT_PENDING"
            )
        )
    }

    suspend fun updateSeasonalStatus(id: String, status: String) = dao.updateSeasonalOrderStatus(id, status)

    suspend fun saveProduct(product: ProductEntity) = dao.insertProduct(product)

    suspend fun updateProductApproval(productId: String, status: String) = dao.updateProductApproval(productId, status)

    suspend fun updateUserStatus(userId: String, status: String) = dao.updateUserStatus(userId, status)

    suspend fun registerDemoUser(user: UserEntity) = dao.insertUser(user)

    suspend fun addCategory(nameSw: String, nameEn: String) = withContext(Dispatchers.IO) {
        dao.insertCategory(
            CategoryEntity(
                id = "cat_${UUID.randomUUID().toString().take(6)}",
                nameSw = nameSw,
                nameEn = nameEn.ifBlank { nameSw },
                iconKey = "other",
                sortOrder = 99
            )
        )
    }

    suspend fun addReview(productId: String, authorName: String, rating: Int, comment: String) =
        dao.insertReview(ReviewEntity("rev_${UUID.randomUUID().toString().take(8)}", productId, authorName, rating, comment))

    suspend fun createTicket(user: UserEntity, subject: String, message: String) =
        dao.insertTicket(SupportTicketEntity("tkt_${UUID.randomUUID().toString().take(8)}", user.id, user.fullName, subject, message))

    suspend fun resolveTicket(ticketId: String) = dao.updateTicketStatus(ticketId, "RESOLVED")

    suspend fun createWithdrawal(seller: UserEntity, amountTzs: Long, method: String, account: String) =
        dao.insertWithdrawal(WithdrawalRequestEntity("wd_${UUID.randomUUID().toString().take(8)}", seller.id, seller.fullName, amountTzs, method, account))

    suspend fun updateWithdrawalStatus(id: String, status: String) = dao.updateWithdrawalStatus(id, status)

    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()
}
