package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.extractFirestoreRootError
import com.example.data.remote.isPureCancellation
import com.example.model.Product
import com.example.repository.CartRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WishlistUiState(
  val products: List<Product> = emptyList(),
  val errorMessage: String? = null,
)

class WishlistViewModel(
  private val wishlistRepository: WishlistRepository,
  private val cartRepository: CartRepository,
) : ViewModel() {

  private val errorState = MutableStateFlow<String?>(null)

  val uiState: StateFlow<WishlistUiState> =
    combine(
        wishlistRepository.observeWishlistProducts().catch { error ->
          if (isPureCancellation(error)) throw error
          val root = extractFirestoreRootError(error)
          errorState.value = root.localizedMessage ?: "Unable to sync wishlist"
          emit(emptyList())
        },
        errorState,
      ) { products, error ->
        WishlistUiState(products = products, errorMessage = error)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WishlistUiState(),
      )

  fun removeFromWishlist(productId: String) {
    viewModelScope.launch {
      wishlistRepository.removeFromWishlist(productId).onFailure { err ->
        errorState.value = err.localizedMessage ?: "Could not remove from wishlist"
      }
    }
  }

  fun moveToCart(product: Product) {
    viewModelScope.launch {
      if (product.inStock) {
        cartRepository
          .addToCart(product)
          .onSuccess { wishlistRepository.removeFromWishlist(product.id) }
          .onFailure { err ->
            errorState.value = err.localizedMessage ?: "Could not move item to cart"
          }
      }
    }
  }
}
