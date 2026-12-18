package com.example.data.repository

import com.example.data.catalog.HardwareCatalog
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.data.local.RoboCoreDao
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.WishlistItemEntity
import com.example.data.model.CartLineItem
import com.example.data.model.OrderLineSnapshot
import com.example.data.model.OrderRecord
import com.example.data.model.PaymentMethod
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

class StoreRepository(private val dao: RoboCoreDao) {

    val allProducts: List<Product> = HardwareCatalog.products

    fun getProduct(productId: String): Product? = HardwareCatalog.getById(productId)

    val cartItems: Flow<List<CartLineItem>> = dao.observeCartItems().map { entities ->
        entities.mapNotNull { entity ->
            HardwareCatalog.getById(entity.productId)?.let { product ->
                CartLineItem(product = product, quantity = entity.quantity.coerceAtLeast(1))
            }
        }
    }

    val wishlistIds: Flow<Set<String>> = dao.observeWishlistItems().map { entities ->
        entities.map { it.productId }.toSet()
    }

    val orders: Flow<List<OrderRecord>> = dao.observeOrders().map { entities ->
        entities.map { it.toDomain() }
    }

    val settings: Flow<StoreSettingsEntity> = dao.observeSettings().map { current ->
        current ?: StoreSettingsEntity(
            isSeeded = false,
            shippingAddress = HardwareCatalog.DEFAULT_SHIPPING_ADDRESS
        )
    }

    fun observeOrder(orderId: String): Flow<OrderRecord?> =
        dao.observeOrderById(orderId).map { it?.toDomain() }

    suspend fun ensureSeeded() {
        val existing = dao.getSettings()
        if (existing?.isSeeded == true) return

        val now = System.currentTimeMillis()
        val seedItems = HardwareCatalog.initialCartProductIds.mapIndexed { index, productId ->
            CartItemEntity(
                productId = productId,
                quantity = 1,
                addedAtMillis = now + index
            )
        }
        dao.insertCartItemsIgnore(seedItems)
        dao.upsertSettings(
            (existing ?: StoreSettingsEntity(shippingAddress = HardwareCatalog.DEFAULT_SHIPPING_ADDRESS))
                .copy(isSeeded = true)
        )
    }

    suspend fun addToCart(productId: String, quantityDelta: Int = 1) {
        if (quantityDelta <= 0) return
        val existing = dao.getCartItem(productId)
        val nextQty = ((existing?.quantity ?: 0) + quantityDelta).coerceAtMost(99)
        dao.upsertCartItem(
            CartItemEntity(
                productId = productId,
                quantity = nextQty,
                addedAtMillis = existing?.addedAtMillis ?: System.currentTimeMillis()
            )
        )
    }

    suspend fun updateCartQuantity(productId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            dao.deleteCartItem(productId)
            return
        }
        val existing = dao.getCartItem(productId)
        dao.upsertCartItem(
            CartItemEntity(
                productId = productId,
                quantity = newQuantity.coerceAtMost(99),
                addedAtMillis = existing?.addedAtMillis ?: System.currentTimeMillis()
            )
        )
    }

    suspend fun removeFromCart(productId: String) {
        dao.deleteCartItem(productId)
    }

    suspend fun toggleWishlist(productId: String): Boolean {
        return if (dao.isWishlisted(productId) > 0) {
            dao.deleteWishlistItem(productId)
            false
        } else {
            dao.insertWishlistItem(WishlistItemEntity(productId = productId))
            true
        }
    }

    suspend fun updateShippingAddress(address: String) {
        val current = dao.getSettings() ?: StoreSettingsEntity(
            isSeeded = true,
            shippingAddress = HardwareCatalog.DEFAULT_SHIPPING_ADDRESS
        )
        dao.upsertSettings(current.copy(shippingAddress = address.trim()))
    }

    suspend fun saveGstin(gstin: String) {
        val current = dao.getSettings() ?: StoreSettingsEntity(
            isSeeded = true,
            shippingAddress = HardwareCatalog.DEFAULT_SHIPPING_ADDRESS
        )
        dao.upsertSettings(current.copy(savedGstin = gstin.trim().uppercase(Locale.US)))
    }

    suspend fun saveNewsletterEmail(email: String) {
        val current = dao.getSettings() ?: StoreSettingsEntity(
            isSeeded = true,
            shippingAddress = HardwareCatalog.DEFAULT_SHIPPING_ADDRESS
        )
        dao.upsertSettings(current.copy(newsletterEmail = email.trim()))
    }

    suspend fun placeOrder(
        items: List<CartLineItem>,
        shippingAddress: String,
        gstin: String,
        paymentMethod: PaymentMethod
    ): OrderRecord {
        val currentSettings = dao.getSettings() ?: StoreSettingsEntity(
            isSeeded = true,
            shippingAddress = HardwareCatalog.DEFAULT_SHIPPING_ADDRESS
        )
        val seq = currentSettings.orderSequence
        val orderNumber = "RC-2026-$seq"
        val awbSuffix = 90481726 + (seq - 88412)
        val awbCode = "BD-$awbSuffix-IN"
        val orderId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val timeFmt = SimpleDateFormat("HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Kolkata")
        }
        val placedTimeIst = "${timeFmt.format(Date(now))} IST"
        val normalizedGstin = gstin.trim().uppercase(Locale.US)
        val normalizedAddress = shippingAddress.trim().ifEmpty { HardwareCatalog.DEFAULT_SHIPPING_ADDRESS }

        val snapshots = items.map { line ->
            OrderLineSnapshot(
                productId = line.product.id,
                title = line.product.titleFull,
                sku = line.product.sku,
                imageUrl = line.product.imageUrl,
                quantity = line.quantity,
                unitPriceInr = line.unitPriceInr
            )
        }
        val totalInr = snapshots.sumOf { it.lineTotalInr }
        val itemCount = snapshots.sumOf { it.quantity }

        val entity = OrderEntity(
            orderId = orderId,
            orderNumber = orderNumber,
            awbCode = awbCode,
            placedTimeIst = placedTimeIst,
            shippingAddress = normalizedAddress,
            gstin = normalizedGstin,
            paymentMethodId = paymentMethod.id,
            totalInr = totalInr,
            itemCount = itemCount,
            itemsEncoded = encodeSnapshots(snapshots),
            createdAtMillis = now
        )
        dao.insertOrder(entity)
        dao.clearCart()
        dao.upsertSettings(
            currentSettings.copy(
                shippingAddress = normalizedAddress,
                savedGstin = normalizedGstin,
                orderSequence = seq + 1
            )
        )
        return entity.toDomain()
    }

    private fun encodeSnapshots(snapshots: List<OrderLineSnapshot>): String {
        return snapshots.joinToString(separator = "\n") { snap ->
            listOf(
                snap.productId.sanitizeField(),
                snap.title.sanitizeField(),
                snap.sku.sanitizeField(),
                snap.quantity.toString(),
                snap.unitPriceInr.toString()
            ).joinToString(separator = "\t")
        }
    }

    private fun decodeSnapshots(encoded: String): List<OrderLineSnapshot> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split("\n").mapNotNull { row ->
            val parts = row.split("\t")
            if (parts.size < 5) return@mapNotNull null
            val productId = parts[0]
            val imageUrl = HardwareCatalog.getById(productId)?.imageUrl.orEmpty()
            OrderLineSnapshot(
                productId = productId,
                title = parts[1],
                sku = parts[2],
                imageUrl = imageUrl,
                quantity = parts[3].toIntOrNull()?.coerceAtLeast(1) ?: 1,
                unitPriceInr = parts[4].toIntOrNull()?.coerceAtLeast(0) ?: 0
            )
        }
    }

    private fun String.sanitizeField(): String = replace("\t", " ").replace("\n", " ")

    private fun OrderEntity.toDomain(): OrderRecord = OrderRecord(
        orderId = orderId,
        orderNumber = orderNumber,
        awbCode = awbCode,
        placedTimeIst = placedTimeIst,
        shippingAddress = shippingAddress,
        gstin = gstin,
        paymentMethod = PaymentMethod.fromId(paymentMethodId),
        totalInr = totalInr,
        itemCount = itemCount,
        items = decodeSnapshots(itemsEncoded),
        createdAtMillis = createdAtMillis
    )
}
