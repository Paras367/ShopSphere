package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.PricingCalculator
import com.example.ui.theme.AmberRating
import com.example.ui.theme.DiscountCoral
import com.example.ui.theme.DiscountCoralSoft
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueDark

@Composable
fun ShopSphereLogo(
  modifier: Modifier = Modifier,
  lightText: Boolean = false,
) {
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(9.dp),
  ) {
    Box(
      modifier =
        Modifier.size(38.dp)
          .clip(RoundedCornerShape(12.dp))
          .border(
            width = 1.dp,
            color =
              if (lightText) Color.White.copy(alpha = 0.45f)
              else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
            shape = RoundedCornerShape(12.dp),
          ),
      contentAlignment = Alignment.Center,
    ) {
      Image(
        painter = painterResource(id = R.drawable.shopsphere_icon_fg_1795888051296),
        contentDescription = "ShopSphere logo",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    }
    Column(verticalArrangement = Arrangement.spacedBy((-2).dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = "Shop",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = (-0.5).sp,
          color = if (lightText) Color.White else MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Sphere",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          letterSpacing = (-0.5).sp,
          color = if (lightText) ElectricBlueDark else ElectricBlue,
        )
      }
      Text(
        text = "CURATED LIVING",
        style = MaterialTheme.typography.labelSmall,
        fontSize = 9.sp,
        letterSpacing = 1.3.sp,
        fontWeight = FontWeight.SemiBold,
        color =
          if (lightText) Color.White.copy(alpha = 0.72f)
          else MaterialTheme.colorScheme.onSurfaceVariant,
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
    Surface(
      shape = RoundedCornerShape(6.dp),
      color = AmberRating.copy(alpha = 0.14f),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.Star,
          contentDescription = "Rating",
          tint = AmberRating,
          modifier = Modifier.size(12.dp),
        )
        Text(
          text = String.format(java.util.Locale.US, "%.1f", rating),
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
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
      fontWeight = FontWeight.ExtraBold,
      letterSpacing = (-0.3).sp,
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
    Box(
      modifier =
        Modifier.size(104.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
      contentAlignment = Alignment.Center,
    ) {
      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
        modifier = Modifier.size(74.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(34.dp),
          )
        }
      }
    }
    Spacer(modifier = Modifier.height(22.dp))
    Text(
      text = title,
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.Bold,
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
      Spacer(modifier = Modifier.height(26.dp))
      Button(
        onClick = onAction,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.height(50.dp).testTag("empty_state_action"),
      ) {
        Text(text = actionLabel, fontWeight = FontWeight.SemiBold)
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
  val dark = isSystemInDarkTheme()
  val barBrush =
    if (dark) {
      Brush.verticalGradient(
        colors = listOf(Color(0xE813203B), Color(0xF50B1428)),
      )
    } else {
      Brush.verticalGradient(
        colors = listOf(Color(0xEBF7FAFF), Color(0xF5FFFFFF)),
      )
    }
  Box(
    modifier =
      Modifier.fillMaxWidth()
        .background(barBrush)
  ) {
    Column {
      HorizontalDivider(
        color =
          if (dark) Color.White.copy(alpha = 0.14f)
          else ElectricBlue.copy(alpha = 0.16f)
      )
      NavigationBar(
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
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
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
        fontWeight = FontWeight.Bold,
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
        Surface(
          shape = RoundedCornerShape(14.dp),
          color =
            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else Color.Transparent,
          modifier =
            Modifier.fillMaxWidth()
              .padding(vertical = 3.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable {
                onSelectLocation(location)
                onDismiss()
              },
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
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
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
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
        }
      }
      Spacer(modifier = Modifier.height(24.dp))
    }
  }
}
