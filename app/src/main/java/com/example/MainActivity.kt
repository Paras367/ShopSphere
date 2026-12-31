package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.navigation.ShopSphereNavHost
import com.example.ui.screens.splash.ShopSphereSplashScreen
import com.example.ui.theme.ShopSphereTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    val container = (application as ShopSphereApp).container
    setContent {
      ShopSphereTheme {
        var showSplash by rememberSaveable { mutableStateOf(true) }
        Box(modifier = Modifier.fillMaxSize()) {
          ShopSphereNavHost(container = container)
          AnimatedVisibility(
            visible = showSplash,
            exit =
              fadeOut(animationSpec = tween(420)) +
                scaleOut(targetScale = 1.04f, animationSpec = tween(420)),
          ) {
            ShopSphereSplashScreen(onFinished = { showSplash = false })
          }
        }
      }
    }
  }
}
