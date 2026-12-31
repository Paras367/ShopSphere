package com.example.ui.screens.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PricingCalculator
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductSectionTag
import com.example.model.PromoBanner
import com.example.ui.components.HomeSkeletonContent
import com.example.ui.components.LocationPickerSheet
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ProductImage
import com.example.ui.components.ShopSphereLogo
import com.example.ui.components.categoryImageRes
import com.example.ui.components.glassPanel
import com.example.ui.components.storefrontAmbientBrush
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.DiscountCoral
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueDark
import com.example.ui.theme.EmeraldSuccess
import com.example.viewmodel.HomeUiState
import java.util.Locale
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
  // Show enhanced shimmering skeleton once per session launch for a premium commercial feel
  var showInitialSkeleton by rememberSaveable { mutableStateOf(true) }

  LaunchedEffect(Unit) {
    if (showInitialSkeleton) {
      delay(780)
      showInitialSkeleton = false
    }
  }

  if (showLocationSheet) {
    LocationPickerSheet(
      locations = uiState.availableLocations,
      selectedLocation = uiState.selectedLocation,
      onSelectLocation = onSelectLocation,
      onDismiss = { showLocationSheet = false },
    )
  }

  Crossfade(
    targetState = showInitialSkeleton,
    animationSpec = tween(durationMillis = 360),
    label = "home_skeleton_crossfade",
    modifier = modifier.fillMaxSize(),
  ) { isLoading ->
    if (isLoading) {
      HomeSkeletonContent(modifier = Modifier.fillMaxSize())
    } else {
      val allProducts =
        remember(uiState) {
          (uiState.trendingProducts +
              uiState.bestSellers +
              uiState.specialDiscounts +
              uiState.recommendedProducts)
            .distinctBy { it.id }
        }
      val flashDealProduct =
        remember(allProducts) {
          allProducts.firstOrNull { it.id == "elec_02" } ?: allProducts.firstOrNull()
        }
      val bentoProducts =
        remember(allProducts) {
          val preferredIds = listOf("elec_03", "elec_04", "beau_03", "acc_01")
          val preferred = preferredIds.mapNotNull { id -> allProducts.firstOrNull { it.id == id } }
          if (preferred.size == 4) preferred else allProducts.take(4)
        }

      LazyColumn(
        modifier = Modifier.fillMaxSize().background(storefrontAmbientBrush()),
        contentPadding = PaddingValues(bottom = 28.dp),
      ) {
        // Amazon/Flipkart-inspired Deep Navy Glass Header + Search + Delivery Bar
        item {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                .background(
                  Brush.verticalGradient(
                    colors = listOf(DeepNavy, Color(0xFF102A5E), Color(0xFF143C8F)),
                  )
                ),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                ShopSphereLogo(lightText = true)

                // Frosted Glass Cart Action (48.dp touch target)
                IconButton(
                  onClick = onOpenCart,
                  modifier = Modifier.testTag("home_cart_button"),
                ) {
                  Box(
                    modifier =
                      Modifier.size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape),
                    contentAlignment = Alignment.Center,
                  ) {
                    BadgedBox(
                      badge = {
                        if (uiState.cartItemCount > 0) {
                          Badge(
                            containerColor = DiscountCoral,
                            contentColor = Color.White,
                          ) {
                            Text(uiState.cartItemCount.toString())
                          }
                        }
                      }
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.ShoppingCart,
                        contentDescription = "Open cart",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                      )
                    }
                  }
                }
              }

              // Floating Glass Search Bar
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .height(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.94f))
                    .border(1.dp, Color.White, RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenSearch)
                    .padding(horizontal = 14.dp)
                    .testTag("home_search_bar"),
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
                    tint = ElectricBlue,
                    modifier = Modifier.size(21.dp),
                  )
                  Text(
                    text = "Search watches, keyboards, sneakers…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF475569),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Box(
                  modifier =
                    Modifier.size(34.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(ElectricBlue.copy(alpha = 0.12f)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Search filters",
                    tint = ElectricBlue,
                    modifier = Modifier.size(17.dp),
                  )
                }
              }

              // Compact Delivery Address Strip (like Amazon/Flipkart)
              Row(
                modifier =
                  Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.11f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                    .clickable { showLocationSheet = true }
                    .padding(horizontal = 12.dp, vertical = 9.dp)
                    .testTag("location_selector"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Delivery location",
                    tint = ElectricBlueDark,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text =
                      "Deliver to ${uiState.selectedLocation.ifBlank { "Bengaluru 560001" }}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "Express",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF93C5FD),
                    fontWeight = FontWeight.SemiBold,
                  )
                  Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(16.dp),
                  )
                }
              }
            }
          }
        }

        // Quick-Access Department Glass Pill Strip
        item {
          Spacer(modifier = Modifier.height(14.dp))
          QuickAccessStrip(
            onDealsClick = { onOpenSection(ProductSectionTag.SPECIAL_DISCOUNT) },
            onCategoryClick = onOpenCategory,
            onTrendingClick = { onOpenSection(ProductSectionTag.TRENDING) },
          )
        }

        // Promotional Hero Banner Carousel
        item {
          Spacer(modifier = Modifier.height(14.dp))
          PromoBannerCarousel(
            banners = uiState.promoBanners,
            onBannerClick = { banner -> onOpenCategory(banner.targetCategory) },
          )
        }

        // Glass Shop by Category Studio Tiles
        item {
          Spacer(modifier = Modifier.height(20.dp))
          SectionHeader(
            title = "Shop by Category",
            subtitle = "Curated across 8 signature departments",
            actionLabel = "All",
            onAction = { onOpenSection(ProductSectionTag.TRENDING) },
          )
          Spacer(modifier = Modifier.height(10.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(uiState.categories, key = { it.name }) { category ->
              CategoryGlassTile(category = category, onClick = { onOpenCategory(category) })
            }
          }
        }

        // Live Deal of the Day (Lightning Flash Sale Card with ticking countdown)
        if (flashDealProduct != null) {
          item {
            Spacer(modifier = Modifier.height(22.dp))
            DealOfTheDayCard(
              product = flashDealProduct,
              onOpenProduct = { onOpenProduct(flashDealProduct.id) },
              onGrabDeal = { onAddToCart(flashDealProduct) },
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }

        // Signature Amazon/Flipkart 2x2 Bento Glass Card
        if (bentoProducts.size == 4) {
          item {
            Spacer(modifier = Modifier.height(20.dp))
            CuratedBentoDealsCard(
              title = "Top Picks For You",
              subtitle = "Handpicked bestsellers with extra savings",
              products = bentoProducts,
              onOpenProduct = onOpenProduct,
              onExploreAll = { onOpenSection(ProductSectionTag.SPECIAL_DISCOUNT) },
              modifier = Modifier.padding(horizontal = 16.dp),
            )
          }
        }

        // Glass Value Assurance Strip
        item {
          Spacer(modifier = Modifier.height(18.dp))
          AssuranceGlassStrip(modifier = Modifier.padding(horizontal = 16.dp))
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
  }
}

@Composable
private fun QuickAccessStrip(
  onDealsClick: () -> Unit,
  onCategoryClick: (ProductCategory) -> Unit,
  onTrendingClick: () -> Unit,
) {
  val items =
    listOf(
      Triple("Flash Deals", Icons.Rounded.Bolt, onDealsClick),
      Triple("Tech", Icons.Rounded.WorkspacePremium) { onCategoryClick(ProductCategory.ELECTRONICS) },
      Triple("Fashion", Icons.Rounded.LocalOffer) { onCategoryClick(ProductCategory.FASHION) },
      Triple("Trending", Icons.Rounded.VerifiedUser, onTrendingClick),
      Triple("Sneakers", Icons.Rounded.LocalShipping) { onCategoryClick(ProductCategory.SHOES) },
    )
  LazyRow(
    contentPadding = PaddingValues(horizontal = 16.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items(items) { (label, icon, onClick) ->
      Row(
        modifier =
          Modifier.glassPanel(shape = CircleShape, alphaBoost = 1.05f)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (label == "Flash Deals") DiscountCoral else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(15.dp),
        )
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }
  }
}

@Composable
private fun DealOfTheDayCard(
  product: Product,
  onOpenProduct: () -> Unit,
  onGrabDeal: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var secondsLeft by rememberSaveable { mutableIntStateOf(3 * 3600 + 42 * 60 + 18) }
  LaunchedEffect(Unit) {
    while (secondsLeft > 0) {
      delay(1000)
      secondsLeft--
    }
  }
  val hours = secondsLeft / 3600
  val mins = (secondsLeft % 3600) / 60
  val secs = secondsLeft % 60
  val savings = (product.originalPrice - product.currentPrice).coerceAtLeast(0)

  Box(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(24.dp))
        .background(
          Brush.linearGradient(
            colors = listOf(DeepNavy, Color(0xFF13367A), Color(0xFF1D4ED8)),
          )
        )
        .border(
          width = 1.2.dp,
          brush =
            Brush.linearGradient(
              colors = listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.12f))
            ),
          shape = RoundedCornerShape(24.dp),
        )
        .clickable(onClick = onOpenProduct)
        .padding(16.dp)
        .testTag("deal_of_day_card"),
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
      // Top Lightning Header + Live Countdown Timer
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.size(26.dp).clip(CircleShape).background(Color(0xFFF59E0B)),
            contentAlignment = Alignment.Center,
          ) {
            Icon(
              imageVector = Icons.Rounded.Bolt,
              contentDescription = null,
              tint = DeepNavy,
              modifier = Modifier.size(16.dp),
            )
          }
          Text(
            text = "DEAL OF THE DAY",
            style = MaterialTheme.typography.labelLarge,
            letterSpacing = 0.9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
          )
        }

        Row(
          modifier =
            Modifier.clip(RoundedCornerShape(10.dp))
              .background(Color.White.copy(alpha = 0.16f))
              .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
              .padding(horizontal = 8.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(3.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFFFDE68A),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = product.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = PricingCalculator.formatCurrency(product.currentPrice),
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
            )
            Text(
              text = PricingCalculator.formatCurrency(product.originalPrice),
              style = MaterialTheme.typography.bodySmall,
              color = Color.White.copy(alpha = 0.65f),
              textDecoration = TextDecoration.LineThrough,
            )
          }
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xFF10B981).copy(alpha = 0.24f),
          ) {
            Text(
              text = "${product.discountPercent}% OFF • Save ${PricingCalculator.formatCurrency(savings)}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFA7F3D0),
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            )
          }

          // Claimed bar
          Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Box(
              modifier =
                Modifier.fillMaxWidth()
                  .height(5.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.18f)),
            ) {
              Box(
                modifier =
                  Modifier.fillMaxWidth(0.78f)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(
                      Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFFFB7185)))
                    ),
              )
            }
            Text(
              text = "78% claimed • Selling fast",
              style = MaterialTheme.typography.labelSmall,
              fontSize = 10.sp,
              color = Color.White.copy(alpha = 0.78f),
            )
          }

          Spacer(modifier = Modifier.height(2.dp))

          Button(
            onClick = onGrabDeal,
            shape = RoundedCornerShape(11.dp),
            colors =
              ButtonDefaults.buttonColors(
                containerColor = Color.White,
                contentColor = DeepNavy,
              ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 7.dp),
            modifier = Modifier.height(38.dp),
          ) {
            Text("Grab Deal", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              modifier = Modifier.size(14.dp),
            )
          }
        }

        Box(
          modifier =
            Modifier.size(118.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(Color.White.copy(alpha = 0.18f))
              .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
              .padding(6.dp),
        ) {
          ProductImage(
            imageUrl = product.imageUrl,
            contentDescription = product.name,
            category = product.category,
            brand = product.brand,
            productId = product.id,
            shape = RoundedCornerShape(13.dp),
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }
  }
}

@Composable
private fun CuratedBentoDealsCard(
  title: String,
  subtitle: String,
  products: List<Product>,
  onOpenProduct: (String) -> Unit,
  onExploreAll: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier =
      modifier.fillMaxWidth().glassPanel(shape = RoundedCornerShape(24.dp), tinted = true).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Surface(
        onClick = onExploreAll,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = "Explore all deals",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    val rows = products.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      rows.forEach { pair ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          pair.forEach { item ->
            Column(
              modifier =
                Modifier.weight(1f)
                  .clip(RoundedCornerShape(16.dp))
                  .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                  .border(
                    0.8.dp,
                    Color.White.copy(alpha = 0.8f),
                    RoundedCornerShape(16.dp),
                  )
                  .clickable { onOpenProduct(item.id) }
                  .padding(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Box(modifier = Modifier.fillMaxWidth().aspectRatio(1.22f)) {
                ProductImage(
                  imageUrl = item.imageUrl,
                  contentDescription = item.name,
                  category = item.category,
                  brand = item.brand,
                  productId = item.id,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier.fillMaxSize(),
                )
              }
              Text(
                text = item.brand,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Up to ${item.discountPercent}% Off",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = EmeraldSuccess,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AssuranceGlassStrip(modifier: Modifier = Modifier) {
  Row(
    modifier =
      modifier.fillMaxWidth().glassPanel(shape = RoundedCornerShape(18.dp)).padding(
        horizontal = 12.dp,
        vertical = 12.dp,
      ),
    horizontalArrangement = Arrangement.SpaceEvenly,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    AssuranceItem(icon = Icons.Rounded.LocalShipping, label = "Free Delivery")
    Box(
      modifier =
        Modifier.width(1.dp)
          .height(22.dp)
          .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    )
    AssuranceItem(icon = Icons.Rounded.WorkspacePremium, label = "Sphere Assured")
    Box(
      modifier =
        Modifier.width(1.dp)
          .height(22.dp)
          .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    )
    AssuranceItem(icon = Icons.Rounded.VerifiedUser, label = "Easy Returns")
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
      Box(
        modifier =
          Modifier.fillMaxWidth()
            .aspectRatio(16f / 8.8f)
            .clip(RoundedCornerShape(24.dp))
            .border(
              1.dp,
              Color.White.copy(alpha = 0.48f),
              RoundedCornerShape(24.dp),
            )
            .clickable { onBannerClick(banner) }
            .testTag("promo_banner_${banner.id}"),
      ) {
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
                      Color(0xEA07142F),
                      Color(0xB30B1B3B),
                      Color(0x140B1B3B),
                    )
                )
              )
        )
        Column(
          modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth(0.76f).padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Box(
            modifier =
              Modifier.clip(RoundedCornerShape(8.dp))
                .background(ElectricBlue.copy(alpha = 0.92f))
                .border(0.7.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 3.dp),
          ) {
            Text(
              text = banner.badge,
              style = MaterialTheme.typography.labelSmall,
              letterSpacing = 0.8.sp,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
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
          Row(
            modifier =
              Modifier.clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.24f))
                .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = "Shop Collection",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(13.dp),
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
        val dotWidth by
          animateDpAsState(targetValue = if (selected) 24.dp else 6.dp, label = "dot_width")
        Box(
          modifier =
            Modifier.height(6.dp).width(dotWidth).clip(CircleShape).background(color)
        )
      }
    }
  }
}

@Composable
private fun CategoryGlassTile(
  category: ProductCategory,
  onClick: () -> Unit,
) {
  Column(
    modifier =
      Modifier.width(86.dp)
        .clip(RoundedCornerShape(20.dp))
        .clickable(onClick = onClick)
        .padding(vertical = 4.dp)
        .testTag("category_tile_${category.name}"),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      modifier =
        Modifier.size(74.dp)
          .glassPanel(shape = RoundedCornerShape(20.dp), alphaBoost = 1.05f)
          .padding(4.dp),
    ) {
      Image(
        painter = painterResource(id = categoryImageRes(category)),
        contentDescription = category.displayName,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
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
          fontWeight = FontWeight.Bold,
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
          modifier = Modifier.width(188.dp),
        )
      }
    }
  }
}
