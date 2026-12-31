package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Product
import com.example.repository.CartRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WishlistUiState(val products: List<Product> = emptyList())

class WishlistViewModel(
  private val wishlistRepository: WishlistRepository,
  private val cartRepository: CartRepository,
) : ViewModel() {

  val uiState: StateFlow<WishlistUiState> =
    wishlistRepository
      .observeWishlistProducts()
      .map { WishlistUiState(products = it) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WishlistUiState(),
      )

  fun removeFromWishlist(productId: String) {
    viewModelScope.launch { wishlistRepository.removeFromWishlist(productId) }
  }

  fun moveToCart(product: Product) {
    viewModelScope.launch {
      if (product.inStock) {
        cartRepository.addToCart(product)
        wishlistRepository.removeFromWishlist(product.id)
      }
    }
  }
}
