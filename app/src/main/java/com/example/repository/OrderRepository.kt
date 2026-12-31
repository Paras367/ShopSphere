package com.example.repository

import com.example.data.local.AddressDao
import com.example.data.local.AddressEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.sample.SampleCatalogData
import com.example.model.Address
import com.example.model.CartItem
import com.example.model.CartSummary
import com.example.model.Order
import com.example.model.OrderItem
import com.example.model.OrderStatus
import com.example.model.OrderTrackingStep
import com.example.model.PaymentMethod
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

class OrderRepository(
  private val orderDao: OrderDao,
  private val addressDao: AddressDao,
) {

  fun observeOrders(): Flow<List<Order>> =
    orderDao.observeOrders().map { entities -> entities.map { it.toDomain() } }

  suspend fun getOrderById(orderId: String): Order? =
    orderDao.getOrderById(orderId)?.toDomain()

  suspend fun placeOrder(
    cartItems: List<CartItem>,
    summary: CartSummary,
    address: Address,
    paymentMethod: PaymentMethod,
  ): Order {
    val now = System.currentTimeMillis()
    val orderNumber = "SS-${now.toString().takeLast(5)}-${Random.nextInt(100, 999)}"
    val formattedDate =
      SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(now))
    val addressSummary =
      "${address.fullName} • ${address.street}, ${address.city}, ${address.state} - ${address.postalCode} (${address.phone})"

    val orderItems =
      cartItems.map { cart ->
        OrderItem(
          productId = cart.product.id,
          productName = cart.product.name,
          brand = cart.product.brand,
          imageUrl = cart.product.imageUrl,
          unitPrice = cart.product.currentPrice,
          quantity = cart.quantity,
          selectedColor = cart.selectedColor,
          selectedSize = cart.selectedSize,
        )
      }

    val entity =
      OrderEntity(
        orderId = orderNumber,
        createdAtMillis = now,
        formattedDate = formattedDate,
        itemsJson = serializeOrderItems(orderItems),
        addressSummary = addressSummary,
        paymentMethodName = paymentMethod.name,
        subtotal = summary.subtotalOriginal,
        discount = summary.discountSavings,
        deliveryCharge = summary.deliveryCharge,
        totalAmount = summary.finalTotal,
        statusName = OrderStatus.CONFIRMED.name,
      )
    orderDao.insertOrder(entity)
    return entity.toDomain()
  }

  fun observeAddresses(): Flow<List<Address>> =
    addressDao.observeAddresses().map { list -> list.map { it.toDomain() } }

  suspend fun ensureDefaultAddressesSeeded() {
    if (addressDao.getAddressCount() == 0) {
      SampleCatalogData.defaultAddresses.forEach { address ->
        addressDao.upsertAddress(address.toEntity())
      }
    }
  }

  suspend fun saveAddress(address: Address) {
    if (address.isDefault) {
      addressDao.clearDefaults()
    }
    addressDao.upsertAddress(address.toEntity())
  }

  suspend fun setDefaultAddress(addressId: String) {
    addressDao.clearDefaults()
    addressDao.markDefault(addressId)
  }

  suspend fun deleteAddress(addressId: String) {
    addressDao.deleteAddress(addressId)
  }

  private fun OrderEntity.toDomain(): Order {
    val status = OrderStatus.entries.firstOrNull { it.name == statusName } ?: OrderStatus.CONFIRMED
    val payment =
      PaymentMethod.entries.firstOrNull { it.name == paymentMethodName }
        ?: PaymentMethod.CASH_ON_DELIVERY
    return Order(
      orderId = orderId,
      createdAtMillis = createdAtMillis,
      formattedDate = formattedDate,
      items = deserializeOrderItems(itemsJson),
      addressSummary = addressSummary,
      paymentMethod = payment,
      subtotal = subtotal,
      discount = discount,
      deliveryCharge = deliveryCharge,
      totalAmount = totalAmount,
      status = status,
      trackingSteps = buildTrackingSteps(status, formattedDate),
    )
  }

  private fun buildTrackingSteps(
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

  private fun serializeOrderItems(items: List<OrderItem>): String {
    val array = JSONArray()
    items.forEach { item ->
      val obj =
        JSONObject().apply {
          put("productId", item.productId)
          put("productName", item.productName)
          put("brand", item.brand)
          put("imageUrl", item.imageUrl)
          put("unitPrice", item.unitPrice)
          put("quantity", item.quantity)
          put("selectedColor", item.selectedColor)
          put("selectedSize", item.selectedSize)
        }
      array.put(obj)
    }
    return array.toString()
  }

  private fun deserializeOrderItems(raw: String): List<OrderItem> {
    val array = JSONArray(raw)
    return buildList {
      for (i in 0 until array.length()) {
        val obj = array.getJSONObject(i)
        add(
          OrderItem(
            productId = obj.getString("productId"),
            productName = obj.getString("productName"),
            brand = obj.getString("brand"),
            imageUrl = obj.getString("imageUrl"),
            unitPrice = obj.getInt("unitPrice"),
            quantity = obj.getInt("quantity"),
            selectedColor = obj.optString("selectedColor"),
            selectedSize = obj.optString("selectedSize"),
          )
        )
      }
    }
  }

  private fun AddressEntity.toDomain(): Address =
    Address(
      id = id,
      fullName = fullName,
      phone = phone,
      street = street,
      city = city,
      state = state,
      postalCode = postalCode,
      label = label,
      isDefault = isDefault,
    )

  private fun Address.toEntity(): AddressEntity =
    AddressEntity(
      id = id,
      fullName = fullName,
      phone = phone,
      street = street,
      city = city,
      state = state,
      postalCode = postalCode,
      label = label,
      isDefault = isDefault,
    )
}
