package com.example.domain

import com.example.model.CartItem
import com.example.model.CartSummary
import java.text.NumberFormat
import java.util.Locale

object PricingCalculator {

  private const val FREE_DELIVERY_THRESHOLD = 999
  private const val STANDARD_DELIVERY_FEE = 79

  fun calculateCartSummary(items: List<CartItem>): CartSummary {
    if (items.isEmpty()) {
      return CartSummary(
        subtotalOriginal = 0,
        discountSavings = 0,
        subtotalAfterDiscount = 0,
        deliveryCharge = 0,
        finalTotal = 0,
        totalItemCount = 0,
        freeDeliveryThreshold = FREE_DELIVERY_THRESHOLD,
      )
    }

    val subtotalOriginal = items.sumOf { it.product.originalPrice * it.quantity }
    val subtotalAfterDiscount = items.sumOf { it.product.currentPrice * it.quantity }
    val discountSavings = (subtotalOriginal - subtotalAfterDiscount).coerceAtLeast(0)
    val deliveryCharge =
      if (subtotalAfterDiscount >= FREE_DELIVERY_THRESHOLD) 0 else STANDARD_DELIVERY_FEE
    val finalTotal = subtotalAfterDiscount + deliveryCharge
    val totalItemCount = items.sumOf { it.quantity }

    return CartSummary(
      subtotalOriginal = subtotalOriginal,
      discountSavings = discountSavings,
      subtotalAfterDiscount = subtotalAfterDiscount,
      deliveryCharge = deliveryCharge,
      finalTotal = finalTotal,
      totalItemCount = totalItemCount,
      freeDeliveryThreshold = FREE_DELIVERY_THRESHOLD,
    )
  }

  fun formatCurrency(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
  }
}
