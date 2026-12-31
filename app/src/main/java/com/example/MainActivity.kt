package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.navigation.ShopSphereNavHost
import com.example.ui.theme.ShopSphereTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as ShopSphereApp).container
    setContent { ShopSphereTheme { ShopSphereNavHost(container = container) } }
  }
}
