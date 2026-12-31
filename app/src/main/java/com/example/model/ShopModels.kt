package com.example.model

import androidx.annotation.DrawableRes

enum class ProductCategory(val displayName: String) {
  ELECTRONICS("Electronics"),
  FASHION("Fashion"),
  SHOES("Shoes"),
  BEAUTY("Beauty"),
  HOME_KITCHEN("Home & Kitchen"),
  SPORTS("Sports"),
  ACCESSORIES("Accessories"),
  BOOKS("Books");

  companion object {
    fun fromName(value: String?): ProductCategory? =
      entries.firstOrNull {
        it.name.equals(value, ignoreCase = true) ||
          it.displayName.equals(value, ignoreCase = true)
      }
  }
}

enum class ProductSectionTag {
  TRENDING,
  BEST_SELLER,
  RECOMMENDED,
  SPECIAL_DISCOUNT,
}

data class ProductReview(
  val id: String,
  val authorName: String,
  val rating: Double,
  val comment: String,
  val dateLabel: String,
  val verifiedPurchase: Boolean = true,
)

data class Product(
  val id: String,
  val name: String,
  val brand: String,
  val description: String,
  val currentPrice: Int,
  val originalPrice: Int,
  val discountPercent: Int,
  val rating: Double,
  val reviewCount: Int,
  val category: ProductCategory,
  val imageUrl: String,
  val galleryUrls: List<String>,
  val inStock: Boolean,
  val stockCount: Int,
  val availableColors: List<String>,
  val availableSizes: List<String>,
  val deliveryInfo: String,
  val specifications: Map<String, String>,
  val reviews: List<ProductReview>,
  val tags: Set<ProductSectionTag>,
  val popularityScore: Int,
)

data class PromoBanner(
  val id: String,
  val title: String,
  val subtitle: String,
  val badge: String,
  val targetCategory: ProductCategory,
  @DrawableRes val imageRes: Int,
)

data class CartItem(
  val cartKey: String,
  val product: Product,
  val quantity: Int,
  val selectedColor: String,
  val selectedSize: String,
)

data class CartSummary(
  val subtotalOriginal: Int,
  val discountSavings: Int,
  val subtotalAfterDiscount: Int,
  val deliveryCharge: Int,
  val finalTotal: Int,
  val totalItemCount: Int,
  val freeDeliveryThreshold: Int = 999,
)

enum class SortOption(val label: String) {
  POPULARITY("Popularity"),
  PRICE_LOW_HIGH("Price: Low to High"),
  PRICE_HIGH_LOW("Price: High to Low"),
  RATING("Highest Rated"),
  DISCOUNT("Biggest Discount"),
}

data class ProductFilter(
  val category: ProductCategory? = null,
  val minPrice: Int = 0,
  val maxPrice: Int = 50000,
  val minRating: Double = 0.0,
  val selectedBrands: Set<String> = emptySet(),
  val onlyInStock: Boolean = false,
  val sectionTag: ProductSectionTag? = null,
)

data class User(
  val id: String,
  val name: String,
  val email: String,
  val phone: String = "+91 98765 43210",
  val memberSince: String = "Member since 2025",
)

data class Address(
  val id: String,
  val fullName: String,
  val phone: String,
  val street: String,
  val city: String,
  val state: String,
  val postalCode: String,
  val label: String = "Home",
  val isDefault: Boolean = false,
)

enum class PaymentMethod(val title: String, val subtitle: String) {
  CASH_ON_DELIVERY("Cash on Delivery", "Pay with cash or UPI at your doorstep"),
  UPI_DEMO("UPI (Demo)", "Instant payment via demo UPI handle"),
  CARD_DEMO("Debit / Credit Card (Demo)", "Visa, Mastercard, RuPay demo checkout"),
}

enum class OrderStatus(val label: String) {
  PLACED("Order Placed"),
  CONFIRMED("Confirmed"),
  PACKED("Packed & Ready"),
  SHIPPED("In Transit"),
  DELIVERED("Delivered"),
}

data class OrderItem(
  val productId: String,
  val productName: String,
  val brand: String,
  val imageUrl: String,
  val unitPrice: Int,
  val quantity: Int,
  val selectedColor: String,
  val selectedSize: String,
)

data class OrderTrackingStep(
  val title: String,
  val description: String,
  val timestamp: String,
  val isCompleted: Boolean,
)

data class Order(
  val orderId: String,
  val createdAtMillis: Long,
  val formattedDate: String,
  val items: List<OrderItem>,
  val addressSummary: String,
  val paymentMethod: PaymentMethod,
  val subtotal: Int,
  val discount: Int,
  val deliveryCharge: Int,
  val totalAmount: Int,
  val status: OrderStatus,
  val trackingSteps: List<OrderTrackingStep>,
)
