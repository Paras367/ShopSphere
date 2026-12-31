package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.auth.GoogleSignInButton
import com.example.ui.components.ShopSphereLogo
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue

@Composable
fun AuthGateScreen(
  isCheckingSession: Boolean,
  errorMessage: String?,
  onAuthSuccess: () -> Unit,
  onAuthError: (String) -> Unit,
  onDismiss: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(DeepNavy, Color(0xFF102A5E), MaterialTheme.colorScheme.background)
          )
        ),
    contentAlignment = Alignment.Center,
  ) {
    if (onDismiss != null) {
      IconButton(
        onClick = onDismiss,
        modifier =
          Modifier.align(Alignment.TopStart)
            .padding(12.dp)
            .testTag("auth_back_btn"),
      ) {
        Surface(
          shape = CircleShape,
          color = Color.White.copy(alpha = 0.16f),
          modifier = Modifier.size(38.dp),
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back to ShopSphere",
              tint = Color.White,
            )
          }
        }
      }
    }

    Column(
      modifier =
        Modifier.fillMaxWidth()
          .widthIn(max = 460.dp)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 24.dp, vertical = 32.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Spacer(modifier = Modifier.height(20.dp))
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
        modifier = Modifier.padding(bottom = 20.dp),
      ) {
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
          ShopSphereLogo()
        }
      }

      Text(
        text = "Curated Shopping,\nElevated.",
        style = MaterialTheme.typography.displaySmall,
        fontWeight = FontWeight.ExtraBold,
        color = Color.White,
        textAlign = TextAlign.Center,
      )
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text =
          "Sign in with Google to try the demo account flow or sync your cart, wishlist, and orders to the cloud.",
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.86f),
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(28.dp))

      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          AuthHighlightRow(
            icon = Icons.Rounded.ShoppingBag,
            title = "30+ Curated Essentials",
            subtitle = "Browse freely across all 8 categories without login",
          )
          AuthHighlightRow(
            icon = Icons.Rounded.CloudDone,
            title = "Optional Cloud Sync",
            subtitle = "Guest demo data stays saved locally on this device",
          )
          AuthHighlightRow(
            icon = Icons.Rounded.LocalShipping,
            title = "Free Delivery Over ₹999",
            subtitle = "Full demo checkout with instant order tracking timeline",
          )
          AuthHighlightRow(
            icon = Icons.Rounded.Security,
            title = "Demo Sign-In Flow",
            subtitle = "Sign in anytime with Google from your Profile tab",
          )

          if (errorMessage != null) {
            ErrorBanner(message = errorMessage)
          }

          Spacer(modifier = Modifier.height(4.dp))

          if (isCheckingSession) {
            Row(
              modifier = Modifier.fillMaxWidth().height(54.dp),
              horizontalArrangement = Arrangement.Center,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
              Spacer(modifier = Modifier.size(12.dp))
              Text(
                text = "Checking Google session...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          } else {
            GoogleSignInButton(
              onAuthSuccess = onAuthSuccess,
              onAuthError = onAuthError,
            )
          }

          if (onDismiss != null) {
            OutlinedButton(
              onClick = onDismiss,
              shape = RoundedCornerShape(14.dp),
              modifier =
                Modifier.fillMaxWidth()
                  .height(48.dp)
                  .testTag("auth_continue_guest_btn"),
            ) {
              Text("Continue as Guest", fontWeight = FontWeight.SemiBold)
            }
          }

          Text(
            text = "Login is optional for demonstration. Checkout payments are simulated.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
private fun AuthHighlightRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.size(42.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = ElectricBlue, modifier = Modifier.size(22.dp))
      }
    }
    Column {
      Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ErrorBanner(message: String) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.errorContainer,
  ) {
    Text(
      text = message,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.error,
      modifier = Modifier.fillMaxWidth().padding(12.dp),
    )
  }
}
