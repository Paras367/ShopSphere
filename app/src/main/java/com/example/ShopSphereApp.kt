package com.example

import android.app.Application
import android.content.Context
import com.example.data.local.ShopSphereDatabase
import com.example.data.local.ShopSpherePreferences
import com.example.repository.AuthRepository
import com.example.repository.CartRepository
import com.example.repository.DemoAuthRepository
import com.example.repository.OrderRepository
import com.example.repository.ProductRepository
import com.example.repository.SearchRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
  private val database: ShopSphereDatabase = ShopSphereDatabase.getInstance(context)
  val preferences: ShopSpherePreferences = ShopSpherePreferences(context)

  val productRepository: ProductRepository = ProductRepository(database.recentlyViewedDao())
  val cartRepository: CartRepository = CartRepository(database.cartDao(), productRepository)
  val wishlistRepository: WishlistRepository =
    WishlistRepository(database.wishlistDao(), productRepository)
  val searchRepository: SearchRepository = SearchRepository(database.searchDao())
  val authRepository: AuthRepository = DemoAuthRepository(database.userDao(), preferences)
  val orderRepository: OrderRepository =
    OrderRepository(database.orderDao(), database.addressDao())
}

class ShopSphereApp : Application() {
  lateinit var container: AppContainer
    private set

  private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
    appScope.launch {
      container.authRepository.ensureDemoAccountSeeded()
      container.orderRepository.ensureDefaultAddressesSeeded()
    }
  }
}
