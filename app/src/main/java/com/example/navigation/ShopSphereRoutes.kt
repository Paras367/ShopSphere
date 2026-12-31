package com.example.navigation

import android.net.Uri
import com.example.model.ProductCategory
import com.example.model.ProductSectionTag

object ShopSphereRoutes {
  const val WELCOME = "welcome"
  const val LOGIN = "login"
  const val SIGN_UP = "signup"
  const val FORGOT_PASSWORD = "forgot_password"

  const val HOME = "home"
  const val CATALOG = "catalog?category={category}&section={section}"
  const val SEARCH = "search"
  const val PRODUCT_DETAIL = "product/{productId}"
  const val CART = "cart"
  const val WISHLIST = "wishlist"
  const val CHECKOUT = "checkout"

  const val PROFILE = "profile"
  const val EDIT_PROFILE = "edit_profile"
  const val SAVED_ADDRESSES = "saved_addresses"
  const val ORDERS = "orders"
  const val ORDER_DETAIL = "order/{orderId}"
  const val HELP_SUPPORT = "help_support"
  const val ABOUT = "about"

  fun catalog(category: ProductCategory? = null, section: ProductSectionTag? = null): String {
    val catParam = Uri.encode(category?.name.orEmpty())
    val secParam = Uri.encode(section?.name.orEmpty())
    return "catalog?category=$catParam&section=$secParam"
  }

  fun productDetail(productId: String): String = "product/${Uri.encode(productId)}"

  fun orderDetail(orderId: String): String = "order/${Uri.encode(orderId)}"
}
