package com.example.data.remote

import androidx.annotation.Keep
import com.example.model.Address
import com.example.model.Order
import com.example.model.OrderItem
import com.example.model.OrderStatus
import com.example.model.OrderTrackingStep
import com.example.model.PaymentMethod
import com.example.model.User
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val name: String = "",
  val email: String = "",
  val phone: String = "",
  val photoUrl: String? = null,
  val memberSince: String = "Member since 2026",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(): User =
    User(
      id = userId.ifBlank { id },
      name = name.ifBlank { "ShopSphere Member" },
      email = email,
      phone = phone,
      memberSince = memberSince.ifBlank { "Member since 2026" },
    )
}

@Keep
@IgnoreExtraProperties
data class CartItemDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val productId: String = "",
  val quantity: Long = 1L,
  val selectedColor: String = "",
  val selectedSize: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WishlistItemDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val productId: String = "",
  @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AddressDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val fullName: String = "",
  val phone: String = "",
  val street: String = "",
  val city: String = "",
  val state: String = "",
  val postalCode: String = "",
  val label: String = "Home",
  val defaultAddress: Boolean = false,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(): Address =
    Address(
      id = id,
      fullName = fullName,
      phone = phone,
      street = street,
      city = city,
      state = state,
      postalCode = postalCode,
      label = label.ifBlank { "Home" },
      isDefault = defaultAddress,
    )
}

@Keep
@IgnoreExtraProperties
data class OrderDoc(
  @DocumentId val id: String = "",
  val userId: String = "",
  val formattedDate: String = "",
  val items: List<Map<String, Any>> = emptyList(),
  val addressSummary: String = "",
  val paymentMethod: String = PaymentMethod.CASH_ON_DELIVERY.name,
  val subtotal: Long = 0L,
  val discount: Long = 0L,
  val deliveryCharge: Long = 0L,
  val totalAmount: Long = 0L,
  val status: String = OrderStatus.CONFIRMED.name,
  @ServerTimestamp val createdAt: Timestamp? = null,
  @ServerTimestamp val updatedAt: Timestamp? = null,
) {
  fun toDomain(): Order {
    val parsedStatus =
      OrderStatus.entries.firstOrNull { it.name == status } ?: OrderStatus.CONFIRMED
    val parsedPayment =
      PaymentMethod.entries.firstOrNull { it.name == paymentMethod }
        ?: PaymentMethod.CASH_ON_DELIVERY
    val parsedItems =
      items.map { data ->
        OrderItem(
          productId = (data["productId"] as? String).orEmpty(),
          productName = (data["productName"] as? String).orEmpty(),
          brand = (data["brand"] as? String).orEmpty(),
          imageUrl = (data["imageUrl"] as? String).orEmpty(),
          unitPrice = (data["unitPrice"] as? Number)?.toInt() ?: 0,
          quantity = (data["quantity"] as? Number)?.toInt() ?: 1,
          selectedColor = (data["selectedColor"] as? String).orEmpty(),
          selectedSize = (data["selectedSize"] as? String).orEmpty(),
        )
      }
    return Order(
      orderId = id,
      createdAtMillis = createdAt?.toDate()?.time ?: System.currentTimeMillis(),
      formattedDate = formattedDate,
      items = parsedItems,
      addressSummary = addressSummary,
      paymentMethod = parsedPayment,
      subtotal = subtotal.toInt(),
      discount = discount.toInt(),
      deliveryCharge = deliveryCharge.toInt(),
      totalAmount = totalAmount.toInt(),
      status = parsedStatus,
      trackingSteps = buildOrderTrackingSteps(parsedStatus, formattedDate),
    )
  }
}

fun buildOrderTrackingSteps(
  status: OrderStatus,
  formattedDate: String,
): List<OrderTrackingStep> {
  val stageIndex = status.ordinal
  return listOf(
    OrderTrackingStep(
      title = "Order Placed",
      description = "Demo order received by ShopSphere",
      timestamp = formattedDate,
      isCompleted = stageIndex >= OrderStatus.PLACED.ordinal,
    ),
    OrderTrackingStep(
      title = "Order Confirmed",
      description = "Merchant verified item availability",
      timestamp = formattedDate,
      isCompleted = stageIndex >= OrderStatus.CONFIRMED.ordinal,
    ),
    OrderTrackingStep(
      title = "Packed & Ready",
      description = "Quality checked & sealed for dispatch",
      timestamp = if (stageIndex >= OrderStatus.PACKED.ordinal) "Ready" else "Pending",
      isCompleted = stageIndex >= OrderStatus.PACKED.ordinal,
    ),
    OrderTrackingStep(
      title = "In Transit",
      description = "Assigned to local courier partner",
      timestamp = if (stageIndex >= OrderStatus.SHIPPED.ordinal) "On the way" else "Scheduled",
      isCompleted = stageIndex >= OrderStatus.SHIPPED.ordinal,
    ),
    OrderTrackingStep(
      title = "Delivered",
      description = "Package handed over at destination",
      timestamp = if (stageIndex >= OrderStatus.DELIVERED.ordinal) "Completed" else "Est. 2 days",
      isCompleted = stageIndex >= OrderStatus.DELIVERED.ordinal,
    ),
  )
}
