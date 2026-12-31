package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ShopSpherePreferences
import com.example.data.remote.isPureCancellation
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductSectionTag
import com.example.model.PromoBanner
import com.example.repository.CartRepository
import com.example.repository.ProductRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
  val selectedLocation: String = "",
  val availableLocations: List<String> = emptyList(),
  val promoBanners: List<PromoBanner> = emptyList(),
  val categories: List<ProductCategory> = ProductCategory.entries,
  val trendingProducts: List<Product> = emptyList(),
  val bestSellers: List<Product> = emptyList(),
  val recommendedProducts: List<Product> = emptyList(),
  val specialDiscounts: List<Product> = emptyList(),
  val recentlyViewed: List<Product> = emptyList(),
  val wishlistIds: Set<String> = emptySet(),
  val cartItemCount: Int = 0,
)

class HomeViewModel(
  private val productRepository: ProductRepository,
  private val cartRepository: CartRepository,
  private val wishlistRepository: WishlistRepository,
  private val preferences: ShopSpherePreferences,
) : ViewModel() {

  val uiState: StateFlow<HomeUiState> =
    combine(
        preferences.selectedLocation,
        productRepository.observeRecentlyViewed(),
        wishlistRepository.observeWishlistIds().catch { error ->
          if (isPureCancellation(error)) throw error
          emit(emptySet())
        },
        cartRepository.observeTotalItemCount().catch { error ->
          if (isPureCancellation(error)) throw error
          emit(0)
        },
      ) { location, recentlyViewed, wishlistIds, cartCount ->
        HomeUiState(
          selectedLocation = location,
          availableLocations = productRepository.getDeliveryLocations(),
          promoBanners = productRepository.getPromoBanners(),
          categories = ProductCategory.entries,
          trendingProducts = productRepository.getProductsByTag(ProductSectionTag.TRENDING),
          bestSellers = productRepository.getProductsByTag(ProductSectionTag.BEST_SELLER),
          recommendedProducts = productRepository.getProductsByTag(ProductSectionTag.RECOMMENDED),
          specialDiscounts = productRepository.getProductsByTag(ProductSectionTag.SPECIAL_DISCOUNT),
          recentlyViewed = recentlyViewed,
          wishlistIds = wishlistIds,
          cartItemCount = cartCount,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue =
          HomeUiState(
            availableLocations = productRepository.getDeliveryLocations(),
            promoBanners = productRepository.getPromoBanners(),
            trendingProducts = productRepository.getProductsByTag(ProductSectionTag.TRENDING),
            bestSellers = productRepository.getProductsByTag(ProductSectionTag.BEST_SELLER),
            recommendedProducts =
              productRepository.getProductsByTag(ProductSectionTag.RECOMMENDED),
            specialDiscounts =
              productRepository.getProductsByTag(ProductSectionTag.SPECIAL_DISCOUNT),
          ),
      )

  fun updateLocation(location: String) {
    viewModelScope.launch { preferences.setSelectedLocation(location) }
  }

  fun toggleWishlist(productId: String) {
    viewModelScope.launch { wishlistRepository.toggleWishlist(productId) }
  }

  fun addToCart(product: Product) {
    viewModelScope.launch { cartRepository.addToCart(product) }
  }
}
