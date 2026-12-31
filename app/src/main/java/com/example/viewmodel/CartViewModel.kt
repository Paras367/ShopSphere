package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.extractFirestoreRootError
import com.example.data.remote.isPureCancellation
import com.example.domain.PricingCalculator
import com.example.model.CartItem
import com.example.model.CartSummary
import com.example.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartUiState(
  val items: List<CartItem> = emptyList(),
  val summary: CartSummary = PricingCalculator.calculateCartSummary(emptyList()),
  val errorMessage: String? = null,
)

class CartViewModel(private val cartRepository: CartRepository) : ViewModel() {

  private val errorState = MutableStateFlow<String?>(null)

  val uiState: StateFlow<CartUiState> =
    combine(
        cartRepository.observeCartItems().catch { error ->
          if (isPureCancellation(error)) throw error
          val root = extractFirestoreRootError(error)
          errorState.value = root.localizedMessage ?: "Unable to sync cart"
          emit(emptyList())
        },
        errorState,
      ) { items, error ->
        CartUiState(
          items = items,
          summary = PricingCalculator.calculateCartSummary(items),
          errorMessage = error,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CartUiState(),
      )

  fun incrementQuantity(item: CartItem) {
    viewModelScope.launch {
      cartRepository.updateQuantity(item.cartKey, item.quantity + 1).onFailure { err ->
        errorState.value = err.localizedMessage ?: "Could not update quantity"
      }
    }
  }

  fun decrementQuantity(item: CartItem) {
    viewModelScope.launch {
      cartRepository.updateQuantity(item.cartKey, item.quantity - 1).onFailure { err ->
        errorState.value = err.localizedMessage ?: "Could not update quantity"
      }
    }
  }

  fun removeItem(cartKey: String) {
    viewModelScope.launch {
      cartRepository.removeFromCart(cartKey).onFailure { err ->
        errorState.value = err.localizedMessage ?: "Could not remove item"
      }
    }
  }

  fun clearCart() {
    viewModelScope.launch {
      cartRepository.clearCart().onFailure { err ->
        errorState.value = err.localizedMessage ?: "Could not clear cart"
      }
    }
  }
}
