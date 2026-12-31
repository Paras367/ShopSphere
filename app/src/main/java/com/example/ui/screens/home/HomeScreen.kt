package com.example.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductSectionTag
import com.example.model.PromoBanner
import com.example.ui.components.LocationPickerSheet
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ShopSphereLogo
import com.example.ui.components.categoryVisuals
import com.example.viewmodel.HomeUiState
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
  uiState: HomeUiState,
  onOpenSearch: () -> Unit,
  onOpenCart: () -> Unit,
  onSelectLocation: (String) -> Unit,
  onOpenCategory: (ProductCategory) -> Unit,
  onOpenSection: (ProductSectionTag) -> Unit,
  onOpenProduct: (String) -> Unit,
  onToggleWishlist: (String) -> Unit,
  onAddToCart: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showLocationSheet by remember { mutableStateOf(false) }

  if (showLocationSheet) {
    LocationPickerSheet(
      locations = uiState.availableLocations,
      selectedLocation = uiState.selectedLocation,
      onSelectLocation = onSelectLocation,
      onDismiss = { showLocationSheet = false },
    )
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    contentPadding = PaddingValues(bottom = 24.dp),
  ) {
    // Header: Brand logo, location selector, cart icon with badge, and search bar
    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp,
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ShopSphereLogo()

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier =
                  Modifier.clickable { showLocationSheet = true }.testTag("location_selector"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Delivery location",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = uiState.selectedLocation.ifBlank { "Select City" },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                  )
                }
              }

              IconButton(
                onClick = onOpenCart,
                modifier = Modifier.testTag("home_cart_button"),
              ) {
                BadgedBox(
                  badge = {
                    if (uiState.cartItemCount > 0) {
                      Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                      ) {
                        Text(uiState.cartItemCount.toString())
                      }
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ShoppingCart,
                    contentDescription = "Open cart",
                    tint = MaterialTheme.colorScheme.onSurface,
                  )
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Search Bar
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenSearch)
                .testTag("home_search_bar"),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = "Search products, brands, categories…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    // Promotional Banner Carousel
    item {
      Spacer(modifier = Modifier.height(16.dp))
      PromoBannerCarousel(
        banners = uiState.promoBanners,
        onBannerClick = { banner -> onOpenCategory(banner.targetCategory) },
      )
    }

    // Shop by Category
    item {
      Spacer(modifier = Modifier.height(22.dp))
      SectionHeader(
        title = "Shop by Category",
        actionLabel = "All Items",
        onAction = { onOpenSection(ProductSectionTag.TRENDING) },
      )
      Spacer(modifier = Modifier.height(10.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(uiState.categories, key = { it.name }) { category ->
          CategoryTile(category = category, onClick = { onOpenCategory(category) })
        }
      }
    }

    // Trending Products
    item {
      ProductCarouselSection(
        title = "Trending Now",
        products = uiState.trendingProducts,
        wishlistIds = uiState.wishlistIds,
        onSeeAll = { onOpenSection(ProductSectionTag.TRENDING) },
        onOpenProduct = onOpenProduct,
        onToggleWishlist = onToggleWishlist,
        onAddToCart = onAddToCart,
      )
    }

    // Best Sellers
    item {
      ProductCarouselSection(
        title = "Best Sellers",
        products = uiState.bestSellers,
        wishlistIds = uiState.wishlistIds,
        onSeeAll = { onOpenSection(ProductSectionTag.BEST_SELLER) },
        onOpenProduct = onOpenProduct,
        onToggleWishlist = onToggleWishlist,
        onAddToCart = onAddToCart,
      )
    }

    // Special Discounts
    item {
      ProductCarouselSection(
        title = "Special Discounts",
        products = uiState.specialDiscounts,
        wishlistIds = uiState.wishlistIds,
        onSeeAll = { onOpenSection(ProductSectionTag.SPECIAL_DISCOUNT) },
        onOpenProduct = onOpenProduct,
        onToggleWishlist = onToggleWishlist,
        onAddToCart = onAddToCart,
      )
    }

    // Recommended for You
    item {
      ProductCarouselSection(
        title = "Recommended for You",
        products = uiState.recommendedProducts,
        wishlistIds = uiState.wishlistIds,
        onSeeAll = { onOpenSection(ProductSectionTag.RECOMMENDED) },
        onOpenProduct = onOpenProduct,
        onToggleWishlist = onToggleWishlist,
        onAddToCart = onAddToCart,
      )
    }

    // Recently Viewed Products (auto-populated as user browses)
    if (uiState.recentlyViewed.isNotEmpty()) {
      item {
        ProductCarouselSection(
          title = "Recently Viewed",
          products = uiState.recentlyViewed,
          wishlistIds = uiState.wishlistIds,
          onSeeAll = null,
          onOpenProduct = onOpenProduct,
          onToggleWishlist = onToggleWishlist,
          onAddToCart = onAddToCart,
        )
      }
    }
  }
}

@Composable
private fun PromoBannerCarousel(
  banners: List<PromoBanner>,
  onBannerClick: (PromoBanner) -> Unit,
) {
  if (banners.isEmpty()) return
  val pagerState = rememberPagerState(pageCount = { banners.size })

  LaunchedEffect(pagerState.pageCount) {
    while (true) {
      delay(4200)
      val next = (pagerState.currentPage + 1) % pagerState.pageCount
      pagerState.animateScrollToPage(next)
    }
  }

  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    HorizontalPager(
      state = pagerState,
      contentPadding = PaddingValues(horizontal = 16.dp),
      pageSpacing = 12.dp,
      modifier = Modifier.fillMaxWidth(),
    ) { page ->
      val banner = banners[page]
      Card(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(16f / 8.5f)
            .clickable { onBannerClick(banner) }
            .testTag("promo_banner_${banner.id}"),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Image(
            painter = painterResource(id = banner.imageRes),
            contentDescription = banner.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier =
              Modifier.fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    colors =
                      listOf(
                        Color(0xD90B1B3B),
                        Color(0x880B1B3B),
                        Color.Transparent,
                      )
                  )
                )
          )
          Column(
            modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.72f).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primary,
            ) {
              Text(
                text = banner.badge,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(
              text = banner.title,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = banner.subtitle,
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.88f),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      repeat(banners.size) { index ->
        val selected = pagerState.currentPage == index
        val color by
          animateColorAsState(
            targetValue =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
            label = "dot_color",
          )
        Box(
          modifier =
            Modifier.height(6.dp)
              .width(if (selected) 20.dp else 6.dp)
              .clip(CircleShape)
              .background(color)
        )
      }
    }
  }
}

@Composable
private fun CategoryTile(
  category: ProductCategory,
  onClick: () -> Unit,
) {
  val (tint, icon) = categoryVisuals(category)
  Column(
    modifier =
      Modifier.width(84.dp)
        .clip(RoundedCornerShape(16.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 4.dp)
        .testTag("category_tile_${category.name}"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
      shadowElevation = 1.dp,
      modifier = Modifier.size(64.dp),
    ) {
      Box(
        modifier = Modifier.fillMaxSize().background(tint.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = icon,
          contentDescription = category.displayName,
          tint = tint,
          modifier = Modifier.size(28.dp),
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
      text = category.displayName,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onBackground,
      textAlign = TextAlign.Center,
      maxLines = 2,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
private fun SectionHeader(
  title: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleLarge,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (actionLabel != null && onAction != null) {
      TextButton(onClick = onAction) {
        Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun ProductCarouselSection(
  title: String,
  products: List<Product>,
  wishlistIds: Set<String>,
  onSeeAll: (() -> Unit)?,
  onOpenProduct: (String) -> Unit,
  onToggleWishlist: (String) -> Unit,
  onAddToCart: (Product) -> Unit,
) {
  if (products.isEmpty()) return
  Column(modifier = Modifier.padding(top = 20.dp)) {
    SectionHeader(
      title = title,
      actionLabel = if (onSeeAll != null) "See all" else null,
      onAction = onSeeAll,
    )
    Spacer(modifier = Modifier.height(8.dp))
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(products, key = { it.id }) { product ->
        ProductGridCard(
          product = product,
          isWishlisted = product.id in wishlistIds,
          onClick = { onOpenProduct(product.id) },
          onToggleWishlist = { onToggleWishlist(product.id) },
          onAddToCart = { onAddToCart(product) },
          modifier = Modifier.width(178.dp),
        )
      }
    }
  }
}
