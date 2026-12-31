package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.PricingCalculator
import com.example.model.CartItem
import com.example.model.CartSummary
import com.example.repository.CartRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartUiState(
  val items: List<CartItem> = emptyList(),
  val summary: CartSummary = PricingCalculator.calculateCartSummary(emptyList()),
)

class CartViewModel(private val cartRepository: CartRepository) : ViewModel() {

  val uiState: StateFlow<CartUiState> =
    cartRepository
      .observeCartItems()
      .map { items ->
        CartUiState(
          items = items,
          summary = PricingCalculator.calculateCartSummary(items),
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CartUiState(),
      )

  fun incrementQuantity(item: CartItem) {
    viewModelScope.launch { cartRepository.updateQuantity(item.cartKey, item.quantity + 1) }
  }

  fun decrementQuantity(item: CartItem) {
    viewModelScope.launch { cartRepository.updateQuantity(item.cartKey, item.quantity - 1) }
  }

  fun removeItem(cartKey: String) {
    viewModelScope.launch { cartRepository.removeFromCart(cartKey) }
  }

  fun clearCart() {
    viewModelScope.launch { cartRepository.clearCart() }
  }
}
