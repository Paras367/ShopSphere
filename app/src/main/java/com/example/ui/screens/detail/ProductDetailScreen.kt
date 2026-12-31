package com.example.ui.screens.detail

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.AssignmentReturn
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PricingCalculator
import com.example.model.Product
import com.example.model.ProductReview
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PriceDisplayRow
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ProductImage
import com.example.ui.components.RatingBadge
import com.example.ui.theme.DiscountCoral
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.viewmodel.ProductDetailUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProductDetailScreen(
  uiState: ProductDetailUiState,
  onBack: () -> Unit,
  onOpenCart: () -> Unit,
  onSelectColor: (String) -> Unit,
  onSelectSize: (String) -> Unit,
  onIncrementQty: () -> Unit,
  onDecrementQty: () -> Unit,
  onToggleWishlist: (String) -> Unit,
  onAddToCart: () -> Unit,
  onBuyNow: () -> Unit,
  onResetFeedback: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onAddSimilarToCart: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  val product = uiState.product
  if (product == null) {
    EmptyStateView(
      icon = Icons.Rounded.Inventory2,
      title = "Product not found",
      subtitle = "This item is currently unavailable.",
      actionLabel = "Go Back",
      onAction = onBack,
      modifier = modifier.fillMaxSize(),
    )
    return
  }

  LaunchedEffect(uiState.addedToCartFeedback) {
    if (uiState.addedToCartFeedback) {
      delay(1500)
      onResetFeedback()
    }
  }

  val addBtnColor by
    animateColorAsState(
      targetValue =
        if (uiState.addedToCartFeedback) EmeraldSuccess else MaterialTheme.colorScheme.secondary,
      label = "detail_add_btn",
    )

  val savings = (product.originalPrice - product.currentPrice).coerceAtLeast(0)

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        title = {
          Text(
            product.brand,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        },
        actions = {
          IconButton(
            onClick = { onToggleWishlist(product.id) },
            modifier = Modifier.testTag("detail_wishlist_btn"),
          ) {
            Icon(
              imageVector =
                if (uiState.isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
              contentDescription = "Wishlist",
              tint =
                if (uiState.isWishlisted) DiscountCoral
                else MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(onClick = onOpenCart, modifier = Modifier.testTag("detail_cart_btn")) {
            Icon(Icons.Rounded.ShoppingCart, contentDescription = "Open cart")
          }
        },
        colors =
          TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    bottomBar = {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
      ) {
        Column(
          modifier =
            Modifier.fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (savings > 0 && product.inStock) {
            Text(
              text =
                "You save ${PricingCalculator.formatCurrency(savings * uiState.quantity)} on this order",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = EmeraldSuccess,
            )
          }
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            OutlinedButton(
              onClick = onAddToCart,
              enabled = product.inStock,
              shape = RoundedCornerShape(14.dp),
              border = BorderStroke(1.5.dp, addBtnColor),
              colors = ButtonDefaults.outlinedButtonColors(contentColor = addBtnColor),
              modifier = Modifier.weight(1f).height(52.dp).testTag("detail_add_to_cart"),
            ) {
              Icon(
                imageVector =
                  if (uiState.addedToCartFeedback) Icons.Rounded.Check
                  else Icons.Rounded.AddShoppingCart,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text =
                  when {
                    !product.inStock -> "Out of Stock"
                    uiState.addedToCartFeedback -> "Added!"
                    else -> "Add to Cart"
                  },
                fontWeight = FontWeight.Bold,
              )
            }

            Button(
              onClick = onBuyNow,
              enabled = product.inStock,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.weight(1f).height(52.dp).testTag("detail_buy_now"),
            ) {
              Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Buy Now", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier =
        Modifier.fillMaxSize()
          .background(MaterialTheme.colorScheme.background)
          .padding(innerPadding),
      contentPadding = PaddingValues(bottom = 24.dp),
    ) {
      // Immersive Image Gallery with Counter & Thumbnail Strip
      item {
        val images = product.galleryUrls.ifEmpty { listOf(product.imageUrl) }
        val pagerState = rememberPagerState(pageCount = { images.size })
        val scope = rememberCoroutineScope()

        Surface(color = MaterialTheme.colorScheme.surface) {
          Column(modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .padding(horizontal = 16.dp, vertical = 8.dp)
                  .clip(RoundedCornerShape(22.dp))
                  .aspectRatio(1.1f)
            ) {
              HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                ProductImage(
                  imageUrl = images[page],
                  contentDescription = product.name,
                  category = product.category,
                  brand = product.brand,
                  productId = if (page == 0) product.id else "",
                  shape = RoundedCornerShape(22.dp),
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize(),
                )
              }
              if (product.discountPercent > 0) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = DiscountCoral,
                  modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
                ) {
                  Text(
                    text = "${product.discountPercent}% OFF",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onError,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
              if (images.size > 1) {
                Surface(
                  shape = RoundedCornerShape(50),
                  color = Color(0xB30B1B3B),
                  modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                ) {
                  Text(
                    text = "${pagerState.currentPage + 1} / ${images.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                  )
                }
              }
            }

            if (images.size > 1) {
              Spacer(modifier = Modifier.height(6.dp))
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                images.forEachIndexed { idx, imgKey ->
                  val selected = pagerState.currentPage == idx
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    border =
                      BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color =
                          if (selected) MaterialTheme.colorScheme.primary
                          else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                      ),
                    modifier =
                      Modifier.size(58.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                          scope.launch { pagerState.animateScrollToPage(idx) }
                        },
                  ) {
                    ProductImage(
                      imageUrl = imgKey,
                      contentDescription = "Thumbnail ${idx + 1}",
                      category = product.category,
                      brand = product.brand,
                      shape = RoundedCornerShape(12.dp),
                      modifier = Modifier.fillMaxSize(),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Main Info Block
      item {
        Surface(color = MaterialTheme.colorScheme.surface) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = product.brand.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
              Surface(
                shape = RoundedCornerShape(8.dp),
                color =
                  if (product.inStock) EmeraldContainer
                  else MaterialTheme.colorScheme.errorContainer,
              ) {
                Text(
                  text =
                    if (product.inStock) "In Stock • ${product.stockCount} left"
                    else "Out of Stock",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color =
                    if (product.inStock) EmeraldSuccess else MaterialTheme.colorScheme.error,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
              }
            }

            Text(
              text = product.name,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.ExtraBold,
              color = MaterialTheme.colorScheme.onSurface,
            )

            RatingBadge(rating = product.rating, reviewCount = product.reviewCount)

            PriceDisplayRow(
              currentPrice = product.currentPrice,
              originalPrice = product.originalPrice,
              discountPercent = product.discountPercent,
            )

            // Delivery Assurance Card
            Surface(
              shape = RoundedCornerShape(14.dp),
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.LocalShipping,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = product.deliveryInfo,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }

            // Guarantee Mini Strip
            Row(
              modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              DetailAssuranceChip(
                icon = Icons.AutoMirrored.Rounded.AssignmentReturn,
                label = "7-Day Returns",
                modifier = Modifier.weight(1f),
              )
              DetailAssuranceChip(
                icon = Icons.Rounded.Security,
                label = "Authentic Brand",
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }

      // Color, Size, Quantity Selector
      item {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(color = MaterialTheme.colorScheme.surface) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            if (product.availableColors.isNotEmpty()) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = "Color / Edition: ${uiState.selectedColor}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  product.availableColors.forEach { colorOption ->
                    FilterChip(
                      selected = uiState.selectedColor == colorOption,
                      onClick = { onSelectColor(colorOption) },
                      label = { Text(colorOption) },
                    )
                  }
                }
              }
            }

            if (product.availableSizes.isNotEmpty()) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                  text = "Size: ${uiState.selectedSize}",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  product.availableSizes.forEach { sizeOption ->
                    FilterChip(
                      selected = uiState.selectedSize == sizeOption,
                      onClick = { onSelectSize(sizeOption) },
                      label = { Text(sizeOption) },
                    )
                  }
                }
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Quantity",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
              Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                color = MaterialTheme.colorScheme.background,
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  IconButton(
                    onClick = onDecrementQty,
                    enabled = uiState.quantity > 1,
                    modifier = Modifier.testTag("detail_qty_minus"),
                  ) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Decrease quantity")
                  }
                  Text(
                    text = uiState.quantity.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp).testTag("detail_qty_text"),
                  )
                  IconButton(
                    onClick = onIncrementQty,
                    enabled = uiState.quantity < product.stockCount,
                    modifier = Modifier.testTag("detail_qty_plus"),
                  ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Increase quantity")
                  }
                }
              }
            }
          }
        }
      }

      // Description & Alternating-Row Specifications
      item {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(color = MaterialTheme.colorScheme.surface) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Text(
              text = "Product Overview",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
            )
            Text(
              text = product.description,
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (product.specifications.isNotEmpty()) {
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
              Text(
                text = "Specifications",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Column(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
              ) {
                product.specifications.entries.forEachIndexed { idx, (key, value) ->
                  val rowBg =
                    if (idx % 2 == 0) MaterialTheme.colorScheme.background
                    else MaterialTheme.colorScheme.surface
                  Row(
                    modifier =
                      Modifier.fillMaxWidth()
                        .background(rowBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Text(
                      text = key,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                      modifier = Modifier.weight(0.45f),
                    )
                    Text(
                      text = value,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurface,
                      modifier = Modifier.weight(0.55f),
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Customer Reviews
      item {
        Spacer(modifier = Modifier.height(10.dp))
        Surface(color = MaterialTheme.colorScheme.surface) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = "Customer Reviews",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
              )
              RatingBadge(rating = product.rating, reviewCount = product.reviewCount)
            }
            product.reviews.forEach { review -> ReviewCard(review = review) }
          }
        }
      }

      // Similar Products
      if (uiState.similarProducts.isNotEmpty()) {
        item {
          Spacer(modifier = Modifier.height(20.dp))
          Text(
            text = "Similar Products",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 16.dp),
          )
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(uiState.similarProducts, key = { it.id }) { similar ->
              ProductGridCard(
                product = similar,
                isWishlisted = similar.id in uiState.wishlistIds,
                onClick = { onOpenProduct(similar.id) },
                onToggleWishlist = { onToggleWishlist(similar.id) },
                onAddToCart = { onAddSimilarToCart(similar) },
                modifier = Modifier.width(178.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun DetailAssuranceChip(
  icon: ImageVector,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.background,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun ReviewCard(review: ProductReview) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.background,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(30.dp),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = review.authorName.take(1).uppercase(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = review.authorName,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
            if (review.verifiedPurchase) {
              Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = "Verified purchase",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
        Text(
          text = review.dateLabel,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      RatingBadge(rating = review.rating)
      Text(
        text = review.comment,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
