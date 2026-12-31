package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ShopSpherePreferences
import com.example.data.remote.extractFirestoreRootError
import com.example.data.remote.isPureCancellation
import com.example.domain.PricingCalculator
import com.example.model.Address
import com.example.model.CartItem
import com.example.model.CartSummary
import com.example.model.Order
import com.example.model.PaymentMethod
import com.example.repository.CartRepository
import com.example.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class CheckoutStep(val stepNumber: Int, val title: String) {
  DELIVERY_ADDRESS(1, "Address"),
  ORDER_SUMMARY(2, "Summary"),
  PAYMENT_METHOD(3, "Payment"),
  CONFIRMATION(4, "Confirmed"),
}

data class CheckoutUiState(
  val currentStep: CheckoutStep = CheckoutStep.DELIVERY_ADDRESS,
  val cartItems: List<CartItem> = emptyList(),
  val summary: CartSummary = PricingCalculator.calculateCartSummary(emptyList()),
  val addresses: List<Address> = emptyList(),
  val selectedAddressId: String? = null,
  val selectedPaymentMethod: PaymentMethod = PaymentMethod.UPI_DEMO,
  val upiHandleDemo: String = "aarav@demo-upi",
  val cardLastFourDemo: String = "4242",
  val isPlacingOrder: Boolean = false,
  val placedOrder: Order? = null,
  val errorMessage: String? = null,
) {
  val selectedAddress: Address?
    get() =
      addresses.firstOrNull { it.id == selectedAddressId }
        ?: addresses.firstOrNull { it.isDefault }
        ?: addresses.firstOrNull()
}

class CheckoutViewModel(
  private val cartRepository: CartRepository,
  private val orderRepository: OrderRepository,
  private val preferences: ShopSpherePreferences,
) : ViewModel() {

  private val stepState = MutableStateFlow(CheckoutStep.DELIVERY_ADDRESS)
  private val selectedAddressIdState = MutableStateFlow<String?>(null)
  private val selectedPaymentState = MutableStateFlow<PaymentMethod?>(null)
  private val upiState = MutableStateFlow("aarav@demo-upi")
  private val placingState = MutableStateFlow(false)
  private val placedOrderState = MutableStateFlow<Order?>(null)
  private val errorState = MutableStateFlow<String?>(null)

  val uiState: StateFlow<CheckoutUiState> =
    combine(
        stepState,
        cartRepository.observeCartItems().catch { error ->
          if (isPureCancellation(error)) throw error
          errorState.value = extractFirestoreRootError(error).localizedMessage ?: "Failed to load cart"
          emit(emptyList())
        },
        orderRepository.observeAddresses().catch { error ->
          if (isPureCancellation(error)) throw error
          errorState.value =
            extractFirestoreRootError(error).localizedMessage ?: "Failed to load addresses"
          emit(emptyList())
        },
        selectedAddressIdState,
        selectedPaymentState,
        preferences.preferredPaymentMethod,
        upiState,
        placingState,
        placedOrderState,
        errorState,
      ) { values ->
        val step = values[0] as CheckoutStep
        @Suppress("UNCHECKED_CAST")
        val cart = values[1] as List<CartItem>
        @Suppress("UNCHECKED_CAST")
        val addresses = values[2] as List<Address>
        val selectedAddrId = values[3] as String?
        val chosenPay = values[4] as PaymentMethod?
        val prefPay = values[5] as PaymentMethod
        val upi = values[6] as String
        val placing = values[7] as Boolean
        val order = values[8] as Order?
        val err = values[9] as String?

        CheckoutUiState(
          currentStep = step,
          cartItems = cart,
          summary = PricingCalculator.calculateCartSummary(cart),
          addresses = addresses,
          selectedAddressId = selectedAddrId,
          selectedPaymentMethod = chosenPay ?: prefPay,
          upiHandleDemo = upi,
          isPlacingOrder = placing,
          placedOrder = order,
          errorMessage = err,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CheckoutUiState(),
      )

  fun resetCheckout() {
    stepState.value = CheckoutStep.DELIVERY_ADDRESS
    placingState.value = false
    placedOrderState.value = null
    errorState.value = null
  }

  fun selectAddress(addressId: String) {
    selectedAddressIdState.value = addressId
  }

  fun addAddress(
    fullName: String,
    phone: String,
    street: String,
    city: String,
    state: String,
    postalCode: String,
    label: String,
  ) {
    viewModelScope.launch {
      errorState.value = null
      val id = "addr_${System.currentTimeMillis()}"
      val address =
        Address(
          id = id,
          fullName = fullName.trim(),
          phone = phone.trim(),
          street = street.trim(),
          city = city.trim(),
          state = state.trim().ifBlank { "Karnataka" },
          postalCode = postalCode.trim(),
          label = label.trim().ifBlank { "Home" },
          isDefault = true,
        )
      orderRepository
        .saveAddress(address)
        .onSuccess { selectedAddressIdState.value = id }
        .onFailure { err ->
          errorState.value = err.localizedMessage ?: "Failed to save delivery address"
        }
    }
  }

  fun selectPaymentMethod(method: PaymentMethod) {
    selectedPaymentState.value = method
  }

  fun updateUpiDemo(upi: String) {
    upiState.value = upi
  }

  fun goToStep(step: CheckoutStep) {
    errorState.value = null
    stepState.value = step
  }

  fun placeOrder() {
    val current = uiState.value
    val address = current.selectedAddress ?: return
    if (current.cartItems.isEmpty() || current.isPlacingOrder) return

    viewModelScope.launch {
      placingState.value = true
      errorState.value = null
      orderRepository
        .placeOrder(
          cartItems = current.cartItems,
          summary = current.summary,
          address = address,
          paymentMethod = current.selectedPaymentMethod,
        )
        .fold(
          onSuccess = { createdOrder ->
            cartRepository.clearCart()
            placedOrderState.value = createdOrder
            placingState.value = false
            stepState.value = CheckoutStep.CONFIRMATION
          },
          onFailure = { err ->
            placingState.value = false
            errorState.value = err.localizedMessage ?: "Could not place order. Please try again."
          },
        )
    }
  }
}
