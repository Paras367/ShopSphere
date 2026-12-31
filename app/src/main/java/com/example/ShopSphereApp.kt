package com.example

import android.app.Application
import android.content.Context
import com.example.data.local.ShopSphereDatabase
import com.example.data.local.ShopSpherePreferences
import com.example.repository.AuthRepository
import com.example.repository.CartRepository
import com.example.repository.FirebaseUserRepository
import com.example.repository.OrderRepository
import com.example.repository.ProductRepository
import com.example.repository.SearchRepository
import com.example.repository.WishlistRepository
import com.google.firebase.firestore.FirebaseFirestore

class AppContainer(context: Context) {
  private val appContext: Context = context.applicationContext

  private val database: ShopSphereDatabase by lazy { ShopSphereDatabase.getInstance(appContext) }
  private val firestore: FirebaseFirestore by lazy {
    FirebaseFirestore.getInstance(appContext.getString(R.string.firestore_database_id))
  }

  val preferences: ShopSpherePreferences by lazy { ShopSpherePreferences(appContext) }
  val productRepository: ProductRepository by lazy {
    ProductRepository(database.recentlyViewedDao())
  }
  val cartRepository: CartRepository by lazy {
    CartRepository(firestore, productRepository, database.cartDao())
  }
  val wishlistRepository: WishlistRepository by lazy {
    WishlistRepository(firestore, productRepository, database.wishlistDao())
  }
  val searchRepository: SearchRepository by lazy { SearchRepository(database.searchDao()) }
  val authRepository: AuthRepository by lazy { FirebaseUserRepository(firestore) }
  val orderRepository: OrderRepository by lazy {
    OrderRepository(firestore, database.orderDao(), database.addressDao())
  }
}

class ShopSphereApp : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}
