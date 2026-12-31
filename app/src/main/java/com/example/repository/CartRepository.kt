package com.example.repository

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.model.CartItem
import com.example.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CartRepository(
  private val cartDao: CartDao,
  private val productRepository: ProductRepository,
) {

  fun observeCartItems(): Flow<List<CartItem>> =
    cartDao.observeCartItems().map { entities ->
      entities.mapNotNull { entity ->
        val product = productRepository.getProductById(entity.productId) ?: return@mapNotNull null
        CartItem(
          cartKey = entity.cartKey,
          product = product,
          quantity = entity.quantity,
          selectedColor = entity.selectedColor,
          selectedSize = entity.selectedSize,
        )
      }
    }

  fun observeTotalItemCount(): Flow<Int> =
    cartDao.observeCartItems().map { entities -> entities.sumOf { it.quantity } }

  suspend fun addToCart(
    product: Product,
    quantity: Int = 1,
    selectedColor: String = product.availableColors.firstOrNull().orEmpty(),
    selectedSize: String = product.availableSizes.firstOrNull().orEmpty(),
  ) {
    if (!product.inStock) return
    val key = buildCartKey(product.id, selectedColor, selectedSize)
    val existing = cartDao.getCartItem(key)
    val updatedQty = ((existing?.quantity ?: 0) + quantity).coerceIn(1, product.stockCount.coerceAtLeast(1))
    cartDao.upsertCartItem(
      CartItemEntity(
        cartKey = key,
        productId = product.id,
        quantity = updatedQty,
        selectedColor = selectedColor,
        selectedSize = selectedSize,
        addedAtMillis = existing?.addedAtMillis ?: System.currentTimeMillis(),
      )
    )
  }

  suspend fun updateQuantity(cartKey: String, newQuantity: Int) {
    if (newQuantity <= 0) {
      cartDao.deleteCartItem(cartKey)
      return
    }
    val existing = cartDao.getCartItem(cartKey) ?: return
    val maxStock = productRepository.getProductById(existing.productId)?.stockCount ?: 20
    cartDao.upsertCartItem(existing.copy(quantity = newQuantity.coerceIn(1, maxStock.coerceAtLeast(1))))
  }

  suspend fun removeFromCart(cartKey: String) {
    cartDao.deleteCartItem(cartKey)
  }

  suspend fun clearCart() {
    cartDao.clearCart()
  }

  private fun buildCartKey(productId: String, color: String, size: String): String =
    "$productId|${color.ifBlank { "default" }}|${size.ifBlank { "default" }}"
}
