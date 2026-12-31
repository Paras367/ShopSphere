package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.AppContainer

class ShopSphereViewModelFactory(private val container: AppContainer) :
  ViewModelProvider.Factory {

  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    return when {
      modelClass.isAssignableFrom(HomeViewModel::class.java) ->
        HomeViewModel(
          productRepository = container.productRepository,
          cartRepository = container.cartRepository,
          wishlistRepository = container.wishlistRepository,
          preferences = container.preferences,
        )
          as T
      modelClass.isAssignableFrom(CatalogViewModel::class.java) ->
        CatalogViewModel(
          productRepository = container.productRepository,
          cartRepository = container.cartRepository,
          wishlistRepository = container.wishlistRepository,
        )
          as T
      modelClass.isAssignableFrom(ProductDetailViewModel::class.java) ->
        ProductDetailViewModel(
          productRepository = container.productRepository,
          cartRepository = container.cartRepository,
          wishlistRepository = container.wishlistRepository,
        )
          as T
      modelClass.isAssignableFrom(SearchViewModel::class.java) ->
        SearchViewModel(
          productRepository = container.productRepository,
          searchRepository = container.searchRepository,
          cartRepository = container.cartRepository,
          wishlistRepository = container.wishlistRepository,
        )
          as T
      modelClass.isAssignableFrom(CartViewModel::class.java) ->
        CartViewModel(cartRepository = container.cartRepository) as T
      modelClass.isAssignableFrom(WishlistViewModel::class.java) ->
        WishlistViewModel(
          wishlistRepository = container.wishlistRepository,
          cartRepository = container.cartRepository,
        )
          as T
      modelClass.isAssignableFrom(AuthViewModel::class.java) ->
        AuthViewModel(authRepository = container.authRepository) as T
      modelClass.isAssignableFrom(CheckoutViewModel::class.java) ->
        CheckoutViewModel(
          cartRepository = container.cartRepository,
          orderRepository = container.orderRepository,
          preferences = container.preferences,
        )
          as T
      modelClass.isAssignableFrom(ProfileOrdersViewModel::class.java) ->
        ProfileOrdersViewModel(
          authRepository = container.authRepository,
          orderRepository = container.orderRepository,
          wishlistRepository = container.wishlistRepository,
          cartRepository = container.cartRepository,
          preferences = container.preferences,
        )
          as T
      else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
  }
}
