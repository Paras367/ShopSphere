package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.ProductCategory

/**
 * Resolves any local asset key (e.g. "local://img_cat_shoes" or "img_cat_shoes") — or legacy
 * remote URLs saved in older Firestore orders — directly to a bundled `R.drawable.*` resource so
 * zero network image requests are required.
 */
@DrawableRes
fun resolveProductDrawableRes(
  imageKey: String,
  category: ProductCategory,
  productId: String = "",
): Int {
  val normalizedKey = imageKey.removePrefix("local://").trim().lowercase()
  return when {
    normalizedKey == "img_banner_tech" || normalizedKey == "img_cat_electronics" ->
      R.drawable.img_banner_tech_1795888052081
    normalizedKey == "img_prod_smartwatch" -> R.drawable.img_prod_smartwatch
    normalizedKey == "img_prod_keyboard" -> R.drawable.img_prod_keyboard
    normalizedKey == "img_prod_speaker" -> R.drawable.img_prod_speaker
    normalizedKey == "img_prod_perfume" -> R.drawable.img_prod_perfume
    normalizedKey == "img_prod_backpack" -> R.drawable.img_prod_backpack
    normalizedKey == "img_banner_fashion" || normalizedKey == "img_cat_fashion" ->
      R.drawable.img_banner_fashion_1795888051733
    normalizedKey == "img_banner_home" || normalizedKey == "img_cat_home" ->
      R.drawable.img_banner_home_1795888053447
    normalizedKey == "img_cat_shoes" -> R.drawable.img_cat_shoes
    normalizedKey == "img_cat_beauty" -> R.drawable.img_cat_beauty
    normalizedKey == "img_cat_sports" -> R.drawable.img_cat_sports
    normalizedKey == "img_cat_accessories" -> R.drawable.img_cat_accessories
    normalizedKey == "img_cat_books" -> R.drawable.img_cat_books
    productId == "elec_02" -> R.drawable.img_prod_smartwatch
    productId == "elec_03" -> R.drawable.img_prod_keyboard
    productId == "elec_04" -> R.drawable.img_prod_speaker
    productId == "beau_03" -> R.drawable.img_prod_perfume
    productId == "acc_01" -> R.drawable.img_prod_backpack
    productId.startsWith("elec_") -> R.drawable.img_banner_tech_1795888052081
    productId.startsWith("fash_") -> R.drawable.img_banner_fashion_1795888051733
    productId.startsWith("shoe_") -> R.drawable.img_cat_shoes
    productId.startsWith("beau_") -> R.drawable.img_cat_beauty
    productId.startsWith("home_") -> R.drawable.img_banner_home_1795888053447
    productId.startsWith("sprt_") -> R.drawable.img_cat_sports
    productId.startsWith("acc_") -> R.drawable.img_cat_accessories
    productId.startsWith("book_") -> R.drawable.img_cat_books
    else -> categoryImageRes(category)
  }
}

@DrawableRes
fun categoryImageRes(category: ProductCategory): Int =
  when (category) {
    ProductCategory.ELECTRONICS -> R.drawable.img_banner_tech_1795888052081
    ProductCategory.FASHION -> R.drawable.img_banner_fashion_1795888051733
    ProductCategory.SHOES -> R.drawable.img_cat_shoes
    ProductCategory.BEAUTY -> R.drawable.img_cat_beauty
    ProductCategory.HOME_KITCHEN -> R.drawable.img_banner_home_1795888053447
    ProductCategory.SPORTS -> R.drawable.img_cat_sports
    ProductCategory.ACCESSORIES -> R.drawable.img_cat_accessories
    ProductCategory.BOOKS -> R.drawable.img_cat_books
  }

@Composable
fun ProductImage(
  imageUrl: String,
  contentDescription: String,
  category: ProductCategory,
  brand: String = "",
  productId: String = "",
  modifier: Modifier = Modifier,
  shape: Shape = MaterialTheme.shapes.medium,
  contentScale: ContentScale = ContentScale.Crop,
) {
  val context = LocalContext.current
  val isPreview = LocalInspectionMode.current
  val resId =
    remember(imageUrl, category, productId) {
      resolveProductDrawableRes(
        imageKey = imageUrl,
        category = category,
        productId = productId,
      )
    }

  val model =
    remember(context, resId) {
      ImageRequest.Builder(context)
        .data(resId)
        .crossfade(durationMillis = 220)
        .build()
    }

  AsyncImage(
    model = model,
    contentDescription = contentDescription,
    placeholder = if (isPreview) painterResource(resId) else painterResource(resId),
    error = painterResource(resId),
    contentScale = contentScale,
    modifier = modifier.clip(shape).background(MaterialTheme.colorScheme.surfaceVariant),
  )
}

@Composable
fun ShimmerPlaceholder(modifier: Modifier = Modifier) {
  val transition = rememberInfiniteTransition(label = "shimmer")
  val alpha by
    transition.animateFloat(
      initialValue = 0.35f,
      targetValue = 0.75f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 850),
          repeatMode = RepeatMode.Reverse,
        ),
      label = "shimmer_alpha",
    )
  Box(
    modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
  )
}

@Composable
fun CategoryFallbackArtwork(
  category: ProductCategory,
  brand: String,
  modifier: Modifier = Modifier,
) {
  val (tintColor, icon) = categoryVisuals(category)
  val gradient =
    Brush.linearGradient(
      colors = listOf(tintColor.copy(alpha = 0.14f), tintColor.copy(alpha = 0.05f))
    )

  Box(
    modifier = modifier.background(gradient).padding(12.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = tintColor.copy(alpha = 0.16f),
        modifier = Modifier.size(48.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tintColor,
            modifier = Modifier.size(26.dp),
          )
        }
      }
      if (brand.isNotBlank()) {
        Text(
          text = brand,
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = tintColor,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

fun categoryVisuals(category: ProductCategory): Pair<Color, ImageVector> =
  when (category) {
    ProductCategory.ELECTRONICS -> Color(0xFF1D5BFF) to Icons.Rounded.Headphones
    ProductCategory.FASHION -> Color(0xFF0B1B3B) to Icons.Rounded.Checkroom
    ProductCategory.SHOES -> Color(0xFF0D9488) to Icons.Rounded.DirectionsRun
    ProductCategory.BEAUTY -> Color(0xFFD946EF) to Icons.Rounded.Spa
    ProductCategory.HOME_KITCHEN -> Color(0xFFD97706) to Icons.Rounded.Home
    ProductCategory.SPORTS -> Color(0xFF16A34A) to Icons.Rounded.SportsBasketball
    ProductCategory.ACCESSORIES -> Color(0xFF4F46E5) to Icons.Rounded.Watch
    ProductCategory.BOOKS -> Color(0xFF9333EA) to Icons.AutoMirrored.Rounded.MenuBook
  }
