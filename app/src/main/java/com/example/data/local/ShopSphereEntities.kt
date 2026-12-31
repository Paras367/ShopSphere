package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
  @PrimaryKey val cartKey: String,
  val productId: String,
  val quantity: Int,
  val selectedColor: String,
  val selectedSize: String,
  val addedAtMillis: Long,
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
  @PrimaryKey val productId: String,
  val addedAtMillis: Long,
)

@Entity(tableName = "orders")
data class OrderEntity(
  @PrimaryKey val orderId: String,
  val createdAtMillis: Long,
  val formattedDate: String,
  val itemsJson: String,
  val addressSummary: String,
  val paymentMethodName: String,
  val subtotal: Int,
  val discount: Int,
  val deliveryCharge: Int,
  val totalAmount: Int,
  val statusName: String,
)

@Entity(tableName = "addresses")
data class AddressEntity(
  @PrimaryKey val id: String,
  val fullName: String,
  val phone: String,
  val street: String,
  val city: String,
  val state: String,
  val postalCode: String,
  val label: String,
  val isDefault: Boolean,
)

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey val email: String,
  val id: String,
  val name: String,
  val passwordHash: String,
  val phone: String,
  val memberSince: String,
)

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
  @PrimaryKey val query: String,
  val searchedAtMillis: Long,
)

@Entity(tableName = "recently_viewed")
data class RecentlyViewedEntity(
  @PrimaryKey val productId: String,
  val viewedAtMillis: Long,
)
