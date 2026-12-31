package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.ui.theme.DiscountCoral
import com.example.ui.theme.EmeraldSuccess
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

  val heartScale by
    animateFloatAsState(
      targetValue = if (isWishlisted) 1.18f else 1f,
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

  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("product_card_${product.id}")
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(modifier = Modifier.padding(10.dp)) {
      Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
        ProductImage(
          imageUrl = product.imageUrl,
          contentDescription = product.name,
          category = product.category,
          brand = product.brand,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.matchParentSize(),
        )

        if (product.discountPercent > 0) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = DiscountCoral,
            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
          ) {
            Text(
              text = "${product.discountPercent}% OFF",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onError,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }
        }

        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
          shadowElevation = 2.dp,
          modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(36.dp),
        ) {
          IconButton(
            onClick = onToggleWishlist,
            modifier = Modifier.testTag("wishlist_btn_${product.id}"),
          ) {
            Icon(
              imageVector =
                if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
              tint =
                if (isWishlisted) DiscountCoral else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp).scale(heartScale),
            )
          }
        }

        if (!product.inStock) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
          ) {
            Text(
              text = "Out of Stock",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = DiscountCoral,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      Text(
        text = product.brand.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )

      Spacer(modifier = Modifier.height(2.dp))

      Text(
        text = product.name,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        minLines = 2,
      )

      Spacer(modifier = Modifier.height(6.dp))

      RatingBadge(rating = product.rating, reviewCount = product.reviewCount)

      Spacer(modifier = Modifier.height(6.dp))

      PriceDisplayRow(
        currentPrice = product.currentPrice,
        originalPrice = product.originalPrice,
        discountPercent = product.discountPercent,
        showDiscountChip = false,
      )

      Spacer(modifier = Modifier.height(10.dp))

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
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier =
          Modifier.fillMaxWidth().height(40.dp).testTag("add_to_cart_btn_${product.id}"),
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
          fontWeight = FontWeight.SemiBold,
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

  Card(
    modifier =
      modifier
        .fillMaxWidth()
        .testTag("product_list_card_${product.id}")
        .clickable(onClick = onClick),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(modifier = Modifier.size(116.dp)) {
        ProductImage(
          imageUrl = product.imageUrl,
          contentDescription = product.name,
          category = product.category,
          brand = product.brand,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.matchParentSize(),
        )
        if (product.discountPercent > 0) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = DiscountCoral,
            modifier = Modifier.align(Alignment.TopStart).padding(6.dp),
          ) {
            Text(
              text = "-${product.discountPercent}%",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onError,
              modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
            )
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
            color = MaterialTheme.colorScheme.primary,
          )
          IconButton(
            onClick = onToggleWishlist,
            modifier = Modifier.size(32.dp),
          ) {
            Icon(
              imageVector =
                if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription =
                if (isWishlisted) "Remove from wishlist" else "Add to wishlist",
              tint =
                if (isWishlisted) DiscountCoral else MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        Text(
          text = product.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(4.dp))
        RatingBadge(rating = product.rating, reviewCount = product.reviewCount)
        Spacer(modifier = Modifier.height(6.dp))

        PriceDisplayRow(
          currentPrice = product.currentPrice,
          originalPrice = product.originalPrice,
          discountPercent = product.discountPercent,
          showDiscountChip = false,
        )

        Spacer(modifier = Modifier.height(10.dp))

        Button(
          onClick = {
            if (product.inStock) {
              justAdded = true
              onAddToCart()
            }
          },
          enabled = product.inStock,
          shape = RoundedCornerShape(10.dp),
          colors =
            ButtonDefaults.buttonColors(
              containerColor =
                if (justAdded) EmeraldSuccess else MaterialTheme.colorScheme.primary
            ),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
          modifier = Modifier.height(38.dp),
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
                justAdded -> "Added"
                else -> "Add to Cart"
              },
            style = MaterialTheme.typography.labelMedium,
          )
        }
      }
    }
  }
}
