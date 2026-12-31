package com.example.repository

import com.example.data.local.WishlistDao
import com.example.data.local.WishlistEntity
import com.example.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WishlistRepository(
  private val wishlistDao: WishlistDao,
  private val productRepository: ProductRepository,
) {

  fun observeWishlistIds(): Flow<Set<String>> =
    wishlistDao.observeWishlist().map { items -> items.map { it.productId }.toSet() }

  fun observeWishlistProducts(): Flow<List<Product>> =
    wishlistDao.observeWishlist().map { items ->
      items.mapNotNull { entity -> productRepository.getProductById(entity.productId) }
    }

  suspend fun toggleWishlist(productId: String): Boolean {
    return if (wishlistDao.isWishlisted(productId)) {
      wishlistDao.removeFromWishlist(productId)
      false
    } else {
      wishlistDao.addToWishlist(
        WishlistEntity(productId = productId, addedAtMillis = System.currentTimeMillis())
      )
      true
    }
  }

  suspend fun removeFromWishlist(productId: String) {
    wishlistDao.removeFromWishlist(productId)
  }
}
