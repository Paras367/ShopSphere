package com.example.ui.screens.wishlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PriceDisplayRow
import com.example.ui.components.ProductImage
import com.example.ui.components.RatingBadge
import com.example.ui.theme.DiscountCoral
import com.example.viewmodel.WishlistUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishlistScreen(
  uiState: WishlistUiState,
  showBackButton: Boolean,
  onBack: () -> Unit,
  onExploreProducts: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onRemoveFromWishlist: (String) -> Unit,
  onMoveToCart: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = {
        Text("Wishlist (${uiState.products.size})", fontWeight = FontWeight.Bold)
      },
      navigationIcon = {
        if (showBackButton) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("wishlist_back_btn")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    if (uiState.products.isEmpty()) {
      EmptyStateView(
        icon = Icons.Outlined.FavoriteBorder,
        title = "Your wishlist is empty",
        subtitle = "Save items you love while browsing and move them to your cart anytime.",
        actionLabel = "Discover Products",
        onAction = onExploreProducts,
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(uiState.products, key = { it.id }) { product ->
          WishlistCard(
            product = product,
            onOpenProduct = { onOpenProduct(product.id) },
            onRemove = { onRemoveFromWishlist(product.id) },
            onMoveToCart = { onMoveToCart(product) },
          )
        }
      }
    }
  }
}

@Composable
private fun WishlistCard(
  product: Product,
  onOpenProduct: () -> Unit,
  onRemove: () -> Unit,
  onMoveToCart: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenProduct),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ProductImage(
        imageUrl = product.imageUrl,
        contentDescription = product.name,
        category = product.category,
        brand = product.brand,
        productId = product.id,
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier.size(106.dp),
      )

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = product.brand.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
          )
          // Full 48.dp touch target for accessibility
          IconButton(onClick = onRemove) {
            Icon(
              imageVector = Icons.Filled.Favorite,
              contentDescription = "Remove from wishlist",
              tint = DiscountCoral,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        Text(
          text = product.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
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
        )
        Spacer(modifier = Modifier.height(10.dp))
        Button(
          onClick = onMoveToCart,
          enabled = product.inStock,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.height(42.dp).testTag("wishlist_move_to_cart_${product.id}"),
        ) {
          Icon(
            Icons.Rounded.AddShoppingCart,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            if (product.inStock) "Move to Cart" else "Out of Stock",
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
