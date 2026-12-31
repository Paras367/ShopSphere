package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CartDao {
  @Query("SELECT * FROM cart_items ORDER BY addedAtMillis DESC")
  fun observeCartItems(): Flow<List<CartItemEntity>>

  @Query("SELECT * FROM cart_items WHERE cartKey = :cartKey LIMIT 1")
  suspend fun getCartItem(cartKey: String): CartItemEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCartItem(item: CartItemEntity)

  @Query("DELETE FROM cart_items WHERE cartKey = :cartKey")
  suspend fun deleteCartItem(cartKey: String)

  @Query("DELETE FROM cart_items")
  suspend fun clearCart()
}

@Dao
interface WishlistDao {
  @Query("SELECT * FROM wishlist_items ORDER BY addedAtMillis DESC")
  fun observeWishlist(): Flow<List<WishlistEntity>>

  @Query("SELECT EXISTS(SELECT 1 FROM wishlist_items WHERE productId = :productId)")
  suspend fun isWishlisted(productId: String): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun addToWishlist(item: WishlistEntity)

  @Query("DELETE FROM wishlist_items WHERE productId = :productId")
  suspend fun removeFromWishlist(productId: String)
}

@Dao
interface OrderDao {
  @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
  fun observeOrders(): Flow<List<OrderEntity>>

  @Query("SELECT * FROM orders WHERE orderId = :orderId LIMIT 1")
  suspend fun getOrderById(orderId: String): OrderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrder(order: OrderEntity)
}

@Dao
interface AddressDao {
  @Query("SELECT * FROM addresses ORDER BY isDefault DESC, id ASC")
  fun observeAddresses(): Flow<List<AddressEntity>>

  @Query("SELECT COUNT(*) FROM addresses")
  suspend fun getAddressCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAddress(address: AddressEntity)

  @Query("UPDATE addresses SET isDefault = 0")
  suspend fun clearDefaults()

  @Query("UPDATE addresses SET isDefault = 1 WHERE id = :id")
  suspend fun markDefault(id: String)

  @Query("DELETE FROM addresses WHERE id = :id")
  suspend fun deleteAddress(id: String)
}

@Dao
interface UserDao {
  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  suspend fun findByEmail(email: String): UserEntity?

  @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
  fun observeByEmail(email: String): Flow<UserEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUser(user: UserEntity)
}

@Dao
interface SearchDao {
  @Query("SELECT * FROM recent_searches ORDER BY searchedAtMillis DESC LIMIT 8")
  fun observeRecentSearches(): Flow<List<RecentSearchEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSearch(search: RecentSearchEntity)

  @Query("DELETE FROM recent_searches WHERE `query` = :query")
  suspend fun deleteSearch(query: String)

  @Query("DELETE FROM recent_searches")
  suspend fun clearSearches()
}

@Dao
interface RecentlyViewedDao {
  @Query("SELECT * FROM recently_viewed ORDER BY viewedAtMillis DESC LIMIT 10")
  fun observeRecentlyViewed(): Flow<List<RecentlyViewedEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun recordView(item: RecentlyViewedEntity)
}
