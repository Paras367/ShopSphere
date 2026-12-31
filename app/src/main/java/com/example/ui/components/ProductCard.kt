package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PricingCalculator
import com.example.model.Product
import com.example.ui.theme.AmberRating
import com.example.ui.theme.DiscountCoral
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun ProductGridCard(
  product: Product,
  isWishlisted: Boolean,
  onClick: () -> Unit,
  onToggleWishlist: () -> Unit,
  onAddToCart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var justAdded by remember { mutableStateOf(false) }
  LaunchedEffect(justAdded) {
    if (justAdded) {
      delay(1200)
      justAdded = false
    }
  }

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val cardScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.968f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "grid_card_press",
    )

  val heartScale by
    animateFloatAsState(
      targetValue = if (isWishlisted) 1.22f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "heart_scale",
    )

  val buttonColor by
    animateColorAsState(
      targetValue =
        if (justAdded) EmeraldSuccess
        else if (product.inStock) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant,
      label = "add_btn_color",
    )

  val savings = (product.originalPrice - product.currentPrice).coerceAtLeast(0)
  val cardShape = RoundedCornerShape(22.dp)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = cardScale
          scaleY = cardScale
        }
        .glassPanel(shape = cardShape)
        .testTag("product_card_${product.id}")
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
        ),
  ) {
    Column(modifier = Modifier.padding(9.dp)) {
      Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.02f)) {
        ProductImage(
          imageUrl = product.imageUrl,
          contentDescription = product.name,
          category = product.category,
          brand = product.brand,
          productId = product.id,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.matchParentSize(),
        )

        // Top-left discount tag
        if (product.discountPercent > 0) {
          Surface(
            shape = RoundedCornerShape(9.dp),
            color = DiscountCoral,
            modifier = Modifier.align(Alignment.TopStart).padding(7.dp),
          ) {
            Text(
              text = "${product.discountPercent}% OFF",
              style = MaterialTheme.typography.labelSmall,
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }
        }

        // Unsized 48.dp touch target wrapping frosted glass wishlist heart
        IconButton(
          onClick = onToggleWishlist,
          modifier = Modifier.align(Alignment.TopEnd).testTag("wishlist_btn_${product.id}"),
        ) {
          Box(
            modifier =
              Modifier.size(32.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.86f))
                .border(0.8.dp, Color.White, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector =
                if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
              tint = if (isWishlisted) DiscountCoral else Color(0xFF475569),
              modifier = Modifier.size(16.dp).scale(heartScale),
            )
          }
        }

        // Flipkart-style floating frosted rating pill on bottom-left of image
        if (product.inStock) {
          Row(
            modifier =
              Modifier.align(Alignment.BottomStart)
                .padding(7.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.90f))
                .border(0.6.dp, Color.White, RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = String.format(Locale.US, "%.1f", product.rating),
              style = MaterialTheme.typography.labelSmall,
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A),
            )
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = AmberRating,
              modifier = Modifier.size(11.dp),
            )
            Text(
              text = "| ${formatCompactReviews(product.reviewCount)}",
              style = MaterialTheme.typography.labelSmall,
              fontSize = 9.5.sp,
              color = Color(0xFF475569),
            )
          }
        } else {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White.copy(alpha = 0.94f),
            border = BorderStroke(0.6.dp, DiscountCoral.copy(alpha = 0.4f)),
            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
          ) {
            Text(
              text = "Out of Stock",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = DiscountCoral,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      // Brand + Sphere Assured chip
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = product.brand.uppercase(),
          style = MaterialTheme.typography.labelSmall,
          fontSize = 10.sp,
          letterSpacing = 0.5.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f),
        )
        if (product.rating >= 4.7) {
          Icon(
            imageVector = Icons.Rounded.Verified,
            contentDescription = "Sphere Assured",
            tint = EmeraldSuccess,
            modifier = Modifier.size(13.dp),
          )
        }
      }

      Spacer(modifier = Modifier.height(2.dp))

      Text(
        text = product.name,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        minLines = 2,
      )

      Spacer(modifier = Modifier.height(6.dp))

      PriceDisplayRow(
        currentPrice = product.currentPrice,
        originalPrice = product.originalPrice,
        discountPercent = product.discountPercent,
        showDiscountChip = false,
      )

      Spacer(modifier = Modifier.height(4.dp))

      // Amazon/Flipkart-style savings + free delivery micro-line
      if (savings > 0 && product.inStock) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(5.dp),
            color = EmeraldContainer.copy(alpha = 0.78f),
          ) {
            Text(
              text = "Save ${PricingCalculator.formatCurrency(savings)}",
              style = MaterialTheme.typography.labelSmall,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Bold,
              color = EmeraldSuccess,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.5.dp),
            )
          }
          if (product.currentPrice >= 999) {
            Text(
              text = "FREE Delivery",
              style = MaterialTheme.typography.labelSmall,
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(9.dp))

      Button(
        onClick = {
          if (product.inStock) {
            justAdded = true
            onAddToCart()
          }
        },
        enabled = product.inStock,
        shape = RoundedCornerShape(12.dp),
        colors =
          ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = MaterialTheme.colorScheme.onPrimary,
          ),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 7.dp),
        modifier =
          Modifier.fillMaxWidth().height(40.dp).testTag("add_to_cart_btn_${product.id}"),
      ) {
        Icon(
          imageVector = if (justAdded) Icons.Rounded.Check else Icons.Rounded.AddShoppingCart,
          contentDescription = null,
          modifier = Modifier.size(15.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text =
            when {
              !product.inStock -> "Sold Out"
              justAdded -> "Added to Cart"
              else -> "Add to Cart"
            },
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
        )
      }
    }
  }
}

@Composable
fun ProductListCard(
  product: Product,
  isWishlisted: Boolean,
  onClick: () -> Unit,
  onToggleWishlist: () -> Unit,
  onAddToCart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var justAdded by remember { mutableStateOf(false) }
  LaunchedEffect(justAdded) {
    if (justAdded) {
      delay(1200)
      justAdded = false
    }
  }

  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val cardScale by
    animateFloatAsState(
      targetValue = if (isPressed) 0.985f else 1f,
      animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
      label = "list_card_press",
    )

  val savings = (product.originalPrice - product.currentPrice).coerceAtLeast(0)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .graphicsLayer {
          scaleX = cardScale
          scaleY = cardScale
        }
        .glassPanel(shape = RoundedCornerShape(22.dp))
        .testTag("product_list_card_${product.id}")
        .clickable(
          interactionSource = interactionSource,
          indication = null,
          onClick = onClick,
        ),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(124.dp)) {
        ProductImage(
          imageUrl = product.imageUrl,
          contentDescription = product.name,
          category = product.category,
          brand = product.brand,
          productId = product.id,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier.matchParentSize(),
        )
        if (product.discountPercent > 0) {
          Surface(
            shape = RoundedCornerShape(7.dp),
            color = DiscountCoral,
            modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
          ) {
            Text(
              text = "-${product.discountPercent}%",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
        if (product.rating >= 4.7) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.align(Alignment.BottomStart).padding(6.dp),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = EmeraldSuccess,
                modifier = Modifier.size(11.dp),
              )
              Text(
                text = "Assured",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = EmeraldSuccess,
              )
            }
          }
        }
      }

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = product.brand.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.6.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          IconButton(onClick = onToggleWishlist) {
            Icon(
              imageVector =
                if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
              tint =
                if (isWishlisted) DiscountCoral else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Text(
          text = product.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(5.dp))
        RatingBadge(rating = product.rating, reviewCount = product.reviewCount)
        Spacer(modifier = Modifier.height(6.dp))

        PriceDisplayRow(
          currentPrice = product.currentPrice,
          originalPrice = product.originalPrice,
          discountPercent = product.discountPercent,
          showDiscountChip = false,
        )

        if (savings > 0 || product.currentPrice >= 999) {
          Spacer(modifier = Modifier.height(4.dp))
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (savings > 0) {
              Text(
                text = "Save ${PricingCalculator.formatCurrency(savings)}",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = EmeraldSuccess,
              )
            }
            if (product.currentPrice >= 999) {
              Icon(
                imageVector = Icons.Rounded.LocalShipping,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(12.dp),
              )
              Text(
                text = "Free Delivery",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
          onClick = {
            if (product.inStock) {
              justAdded = true
              onAddToCart()
            }
          },
          enabled = product.inStock,
          shape = RoundedCornerShape(11.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (justAdded) EmeraldSuccess else MaterialTheme.colorScheme.primary
            ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
          modifier = Modifier.height(40.dp),
        ) {
          Icon(
            imageVector = if (justAdded) Icons.Rounded.Check else Icons.Rounded.AddShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text =
              when {
                !product.inStock -> "Sold Out"
                justAdded -> "Added"
                else -> "Add to Cart"
              },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

private fun formatCompactReviews(count: Int): String =
  if (count >= 1000) String.format(Locale.US, "%.1fk", count / 1000.0) else count.toString()
