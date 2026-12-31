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
  private val database: ShopSphereDatabase = ShopSphereDatabase.getInstance(context)
  private val firestore: FirebaseFirestore =
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )

  val preferences: ShopSpherePreferences = ShopSpherePreferences(context)
  val productRepository: ProductRepository = ProductRepository(database.recentlyViewedDao())
  val cartRepository: CartRepository = CartRepository(firestore, productRepository)
  val wishlistRepository: WishlistRepository = WishlistRepository(firestore, productRepository)
  val searchRepository: SearchRepository = SearchRepository(database.searchDao())
  val authRepository: AuthRepository = FirebaseUserRepository(firestore)
  val orderRepository: OrderRepository = OrderRepository(firestore)
}

class ShopSphereApp : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    container = AppContainer(this)
  }
}
