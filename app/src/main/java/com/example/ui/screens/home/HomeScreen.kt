package com.example.ui.screens.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductSectionTag
import com.example.model.PromoBanner
import com.example.ui.components.LocationPickerSheet
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ShopSphereLogo
import com.example.ui.components.categoryImageRes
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
    contentPadding = PaddingValues(bottom = 28.dp),
  ) {
    // Editorial Header
    item {
      Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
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
              horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier =
                  Modifier.clip(RoundedCornerShape(50))
                    .clickable { showLocationSheet = true }
                    .testTag("location_selector"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Delivery location",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp),
                  )
                  Text(
                    text =
                      (uiState.selectedLocation.ifBlank { "Select City" })
                        .substringBefore(" "),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(15.dp),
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

          // Floating Search Bar
          Surface(
            modifier =
              Modifier.fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenSearch)
                .testTag("home_search_bar"),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.85f)),
          ) {
            Row(
              modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Search,
                  contentDescription = "Search",
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(21.dp),
                )
                Text(
                  text = "Search audio, fashion, sneakers, books…",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                modifier = Modifier.size(34.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Search filters",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(17.dp),
                  )
                }
              }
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

    // Value Assurance Strip
    item {
      Spacer(modifier = Modifier.height(16.dp))
      AssuranceStrip(modifier = Modifier.padding(horizontal = 16.dp))
    }

    // Shop by Category (Photographic Studio Tiles)
    item {
      Spacer(modifier = Modifier.height(22.dp))
      SectionHeader(
        title = "Shop by Category",
        subtitle = "Curated across 8 signature departments",
        actionLabel = "Explore all",
        onAction = { onOpenSection(ProductSectionTag.TRENDING) },
      )
      Spacer(modifier = Modifier.height(12.dp))
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(uiState.categories, key = { it.name }) { category ->
          CategoryPhotoTile(category = category, onClick = { onOpenCategory(category) })
        }
      }
    }

    // Trending Products
    item {
      ProductCarouselSection(
        title = "Trending Now",
        subtitle = "Most-saved picks this week",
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
        subtitle = "Top-rated favorites loved by shoppers",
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
        subtitle = "Limited-time seasonal savings up to 36% off",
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
        subtitle = "Handpicked essentials matching your style",
        products = uiState.recommendedProducts,
        wishlistIds = uiState.wishlistIds,
        onSeeAll = { onOpenSection(ProductSectionTag.RECOMMENDED) },
        onOpenProduct = onOpenProduct,
        onToggleWishlist = onToggleWishlist,
        onAddToCart = onAddToCart,
      )
    }

    // Recently Viewed Products
    if (uiState.recentlyViewed.isNotEmpty()) {
      item {
        ProductCarouselSection(
          title = "Recently Viewed",
          subtitle = "Pick up right where you left off",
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
private fun AssuranceStrip(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AssuranceItem(icon = Icons.Rounded.LocalShipping, label = "Free Delivery")
      Box(
        modifier =
          Modifier.width(1.dp)
            .height(22.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
      )
      AssuranceItem(icon = Icons.Rounded.WorkspacePremium, label = "Curated Quality")
      Box(
        modifier =
          Modifier.width(1.dp)
            .height(22.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
      )
      AssuranceItem(icon = Icons.Rounded.VerifiedUser, label = "Easy Returns")
    }
  }
}

@Composable
private fun AssuranceItem(icon: ImageVector, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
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
      color = MaterialTheme.colorScheme.onSurface,
    )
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
      delay(4500)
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
            .aspectRatio(16f / 8.8f)
            .clickable { onBannerClick(banner) }
            .testTag("promo_banner_${banner.id}"),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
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
                        Color(0xE80B1B3B),
                        Color(0xA80B1B3B),
                        Color(0x180B1B3B),
                      )
                  )
                )
          )
          Column(
            modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.76f).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primary,
            ) {
              Text(
                text = banner.badge,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.8.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
            Text(
              text = banner.title,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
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
            Spacer(modifier = Modifier.height(2.dp))
            Surface(
              shape = RoundedCornerShape(50),
              color = Color.White.copy(alpha = 0.94f),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(
                  text = "Shop Collection",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF0B1B3B),
                )
                Icon(
                  imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                  contentDescription = null,
                  tint = Color(0xFF0B1B3B),
                  modifier = Modifier.size(13.dp),
                )
              }
            }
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
        val dotWidth by
          animateDpAsState(targetValue = if (selected) 22.dp else 6.dp, label = "dot_width")
        Box(
          modifier =
            Modifier.height(6.dp).width(dotWidth).clip(CircleShape).background(color)
        )
      }
    }
  }
}

@Composable
private fun CategoryPhotoTile(
  category: ProductCategory,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.width(86.dp)
        .clip(RoundedCornerShape(18.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 4.dp)
        .testTag("category_tile_${category.name}"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Surface(
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
      modifier = Modifier.size(72.dp),
    ) {
      Image(
        painter = painterResource(id = categoryImageRes(category)),
        contentDescription = category.displayName,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(18.dp)),
      )
    }
    Spacer(modifier = Modifier.height(7.dp))
    Text(
      text = category.displayName,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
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
  subtitle: String? = null,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.3).sp,
        color = MaterialTheme.colorScheme.onBackground,
      )
      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
    if (actionLabel != null && onAction != null) {
      TextButton(onClick = onAction) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(modifier = Modifier.width(3.dp))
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
  subtitle: String,
  products: List<Product>,
  wishlistIds: Set<String>,
  onSeeAll: (() -> Unit)?,
  onOpenProduct: (String) -> Unit,
  onToggleWishlist: (String) -> Unit,
  onAddToCart: (Product) -> Unit,
) {
  if (products.isEmpty()) return
  Column(modifier = Modifier.padding(top = 24.dp)) {
    SectionHeader(
      title = title,
      subtitle = subtitle,
      actionLabel = if (onSeeAll != null) "See all" else null,
      onAction = onSeeAll,
    )
    Spacer(modifier = Modifier.height(10.dp))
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
          modifier = Modifier.width(182.dp),
        )
      }
    }
  }
}
