package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
    val addedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: String,
    val addedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val orderId: String,
    val orderNumber: String,
    val awbCode: String,
    val placedTimeIst: String,
    val shippingAddress: String,
    val gstin: String,
    val paymentMethodId: String,
    val totalInr: Int,
    val itemCount: Int,
    val itemsEncoded: String,
    val createdAtMillis: Long
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val isSeeded: Boolean = false,
    val shippingAddress: String,
    val savedGstin: String = "",
    val newsletterEmail: String = "",
    val orderSequence: Int = 88412
)
