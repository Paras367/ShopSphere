package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ShopSpherePreferences
import com.example.model.Address
import com.example.model.Order
import com.example.model.PaymentMethod
import com.example.model.User
import com.example.repository.AuthRepository
import com.example.repository.CartRepository
import com.example.repository.OrderRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileOrdersUiState(
  val user: User? = null,
  val addresses: List<Address> = emptyList(),
  val orders: List<Order> = emptyList(),
  val wishlistCount: Int = 0,
  val cartCount: Int = 0,
  val notificationsEnabled: Boolean = true,
  val preferredPaymentMethod: PaymentMethod = PaymentMethod.UPI_DEMO,
)

class ProfileOrdersViewModel(
  private val authRepository: AuthRepository,
  private val orderRepository: OrderRepository,
  private val wishlistRepository: WishlistRepository,
  private val cartRepository: CartRepository,
  private val preferences: ShopSpherePreferences,
) : ViewModel() {

  val uiState: StateFlow<ProfileOrdersUiState> =
    combine(
        authRepository.observeCurrentUser(),
        orderRepository.observeAddresses(),
        orderRepository.observeOrders(),
        wishlistRepository.observeWishlistIds(),
        cartRepository.observeTotalItemCount(),
        preferences.notificationsEnabled,
        preferences.preferredPaymentMethod,
      ) { values ->
        val user = values[0] as User?
        @Suppress("UNCHECKED_CAST")
        val addresses = values[1] as List<Address>
        @Suppress("UNCHECKED_CAST")
        val orders = values[2] as List<Order>
        @Suppress("UNCHECKED_CAST")
        val wishlistIds = values[3] as Set<String>
        val cartCount = values[4] as Int
        val notifications = values[5] as Boolean
        val payment = values[6] as PaymentMethod

        ProfileOrdersUiState(
          user = user,
          addresses = addresses,
          orders = orders,
          wishlistCount = wishlistIds.size,
          cartCount = cartCount,
          notificationsEnabled = notifications,
          preferredPaymentMethod = payment,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileOrdersUiState(),
      )

  private val _selectedOrder = MutableStateFlow<Order?>(null)
  val selectedOrder: StateFlow<Order?> = _selectedOrder.asStateFlow()

  fun loadOrder(orderId: String) {
    viewModelScope.launch { _selectedOrder.value = orderRepository.getOrderById(orderId) }
  }

  fun toggleNotifications(enabled: Boolean) {
    viewModelScope.launch { preferences.setNotificationsEnabled(enabled) }
  }

  fun setPreferredPaymentMethod(method: PaymentMethod) {
    viewModelScope.launch { preferences.setPreferredPaymentMethod(method) }
  }

  fun saveAddress(address: Address) {
    viewModelScope.launch { orderRepository.saveAddress(address) }
  }

  fun setDefaultAddress(addressId: String) {
    viewModelScope.launch { orderRepository.setDefaultAddress(addressId) }
  }

  fun deleteAddress(addressId: String) {
    viewModelScope.launch { orderRepository.deleteAddress(addressId) }
  }
}
