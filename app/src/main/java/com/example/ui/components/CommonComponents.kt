package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.PricingCalculator
import com.example.ui.theme.AmberRating
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DiscountCoral
import com.example.ui.theme.DiscountCoralSoft
import com.example.ui.theme.ElectricBlue

@Composable
fun ShopSphereLogo(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = DeepNavy,
      modifier = Modifier.size(34.dp),
    ) {
      Canvas(modifier = Modifier.padding(6.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
          color = Color.White,
          radius = size.minDimension * 0.36f,
          center = center,
          style = Stroke(width = 2.4.dp.toPx()),
        )
        drawArc(
          color = ElectricBlue,
          startAngle = -35f,
          sweepAngle = 210f,
          useCenter = false,
          style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
        )
      }
    }
    Column {
      Text(
        text = "ShopSphere",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun RatingBadge(
  rating: Double,
  reviewCount: Int? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
      imageVector = Icons.Filled.Star,
      contentDescription = "Rating",
      tint = AmberRating,
      modifier = Modifier.size(14.dp),
    )
    Text(
      text = String.format(java.util.Locale.US, "%.1f", rating),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
    )
    if (reviewCount != null) {
      Text(
        text = "($reviewCount)",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun PriceDisplayRow(
  currentPrice: Int,
  originalPrice: Int,
  discountPercent: Int,
  modifier: Modifier = Modifier,
  showDiscountChip: Boolean = true,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    Text(
      text = PricingCalculator.formatCurrency(currentPrice),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
      color = MaterialTheme.colorScheme.onSurface,
    )
    if (originalPrice > currentPrice) {
      Text(
        text = PricingCalculator.formatCurrency(originalPrice),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textDecoration = TextDecoration.LineThrough,
      )
    }
    if (showDiscountChip && discountPercent > 0) {
      Surface(
        shape = RoundedCornerShape(6.dp),
        color = DiscountCoralSoft,
      ) {
        Text(
          text = "-$discountPercent%",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = DiscountCoral,
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
      }
    }
  }
}

@Composable
fun EmptyStateView(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.fillMaxWidth().padding(32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = MaterialTheme.colorScheme.primaryContainer,
      modifier = Modifier.size(84.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(40.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(20.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = subtitle,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )
    if (actionLabel != null && onAction != null) {
      Spacer(modifier = Modifier.height(24.dp))
      Button(
        onClick = onAction,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.height(48.dp).testTag("empty_state_action"),
      ) {
        Text(text = actionLabel)
      }
    }
  }
}

enum class BottomNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
) {
  HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
  SHOP("catalog", "Shop", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
  WISHLIST("wishlist", "Wishlist", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
  CART("cart", "Cart", Icons.Filled.ShoppingCart, Icons.Outlined.ShoppingCart),
  PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person),
}

@Composable
fun ShopSphereBottomBar(
  currentRoute: String?,
  cartItemCount: Int,
  wishlistCount: Int,
  onNavigateTab: (BottomNavTab) -> Unit,
) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 3.dp,
    shadowElevation = 8.dp,
  ) {
    NavigationBar(
      containerColor = MaterialTheme.colorScheme.surface,
      windowInsets = WindowInsets.navigationBars,
    ) {
      BottomNavTab.entries.forEach { tab ->
        val selected =
          when (tab) {
            BottomNavTab.HOME -> currentRoute == "home"
            BottomNavTab.SHOP -> currentRoute?.startsWith("catalog") == true
            BottomNavTab.WISHLIST -> currentRoute == "wishlist"
            BottomNavTab.CART -> currentRoute == "cart"
            BottomNavTab.PROFILE -> currentRoute == "profile"
          }

        NavigationBarItem(
          selected = selected,
          onClick = { onNavigateTab(tab) },
          modifier = Modifier.testTag("bottom_nav_${tab.route}"),
          icon = {
            val badgeCount =
              when (tab) {
                BottomNavTab.CART -> cartItemCount
                BottomNavTab.WISHLIST -> wishlistCount
                else -> 0
              }
            if (badgeCount > 0) {
              BadgedBox(
                badge = {
                  Badge(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                  ) {
                    AnimatedContent(
                      targetState = badgeCount,
                      transitionSpec = {
                        (scaleIn() + fadeIn()).togetherWith(scaleOut() + fadeOut())
                      },
                      label = "badge_count",
                    ) { count ->
                      Text(text = if (count > 99) "99+" else count.toString())
                    }
                  }
                }
              ) {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                )
              }
            } else {
              Icon(
                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                contentDescription = tab.label,
              )
            }
          },
          label = {
            Text(
              text = tab.label,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            )
          },
          colors =
            NavigationBarItemDefaults.colors(
              selectedIconColor = MaterialTheme.colorScheme.primary,
              selectedTextColor = MaterialTheme.colorScheme.primary,
              indicatorColor = MaterialTheme.colorScheme.primaryContainer,
              unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
              unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationPickerSheet(
  locations: List<String>,
  selectedLocation: String,
  onSelectLocation: (String) -> Unit,
  onDismiss: () -> Unit,
) {
  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
      Text(
        text = "Choose Delivery Location",
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = "Delivery timelines and availability adapt to your selected pincode.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(modifier = Modifier.height(16.dp))
      locations.forEach { location ->
        val isSelected = location == selectedLocation
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .clickable {
                onSelectLocation(location)
                onDismiss()
              }
              .padding(vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.LocationOn,
              contentDescription = null,
              tint =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = location,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
              color =
                if (isSelected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
            )
          }
          if (isSelected) {
            Icon(
              imageVector = Icons.Rounded.CheckCircle,
              contentDescription = "Selected",
              tint = MaterialTheme.colorScheme.primary,
            )
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
