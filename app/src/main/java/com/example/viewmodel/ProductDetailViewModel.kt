package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Product
import com.example.repository.CartRepository
import com.example.repository.ProductRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProductDetailUiState(
  val product: Product? = null,
  val similarProducts: List<Product> = emptyList(),
  val selectedColor: String = "",
  val selectedSize: String = "",
  val quantity: Int = 1,
  val isWishlisted: Boolean = false,
  val wishlistIds: Set<String> = emptySet(),
  val addedToCartFeedback: Boolean = false,
)

class ProductDetailViewModel(
  private val productRepository: ProductRepository,
  private val cartRepository: CartRepository,
  private val wishlistRepository: WishlistRepository,
) : ViewModel() {

  private val productState = MutableStateFlow<Product?>(null)
  private val selectedColorState = MutableStateFlow("")
  private val selectedSizeState = MutableStateFlow("")
  private val quantityState = MutableStateFlow(1)
  private val feedbackState = MutableStateFlow(false)

  val uiState: StateFlow<ProductDetailUiState> =
    combine(
        productState,
        selectedColorState,
        selectedSizeState,
        quantityState,
        wishlistRepository.observeWishlistIds().catch { error ->
          if (com.example.data.remote.isPureCancellation(error)) throw error
          emit(emptySet())
        },
      ) { product, color, size, qty, wishlistIds ->
        val similar =
          if (product != null) productRepository.getSimilarProducts(product) else emptyList()
        ProductDetailUiState(
          product = product,
          similarProducts = similar,
          selectedColor = color,
          selectedSize = size,
          quantity = qty,
          isWishlisted = product != null && product.id in wishlistIds,
          wishlistIds = wishlistIds,
          addedToCartFeedback = feedbackState.value,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProductDetailUiState(),
      )

  fun loadProduct(productId: String) {
    val found = productRepository.getProductById(productId)
    productState.value = found
    selectedColorState.value = found?.availableColors?.firstOrNull().orEmpty()
    selectedSizeState.value = found?.availableSizes?.firstOrNull().orEmpty()
    quantityState.value = 1
    feedbackState.value = false
    if (found != null) {
      viewModelScope.launch { productRepository.recordProductView(found.id) }
    }
  }

  fun selectColor(color: String) {
    selectedColorState.value = color
  }

  fun selectSize(size: String) {
    selectedSizeState.value = size
  }

  fun incrementQuantity() {
    val maxStock = productState.value?.stockCount ?: 10
    if (quantityState.value < maxStock) {
      quantityState.value += 1
    }
  }

  fun decrementQuantity() {
    if (quantityState.value > 1) {
      quantityState.value -= 1
    }
  }

  fun toggleWishlist(productId: String) {
    viewModelScope.launch { wishlistRepository.toggleWishlist(productId) }
  }

  fun addToCart(onComplete: (() -> Unit)? = null) {
    val product = productState.value ?: return
    if (!product.inStock) return
    viewModelScope.launch {
      cartRepository.addToCart(
        product = product,
        quantity = quantityState.value,
        selectedColor = selectedColorState.value,
        selectedSize = selectedSizeState.value,
      )
      feedbackState.value = true
      onComplete?.invoke()
    }
  }

  fun addSimilarToCart(product: Product) {
    viewModelScope.launch { cartRepository.addToCart(product) }
  }

  fun resetFeedback() {
    feedbackState.value = false
  }
}
