package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.SoftIceBlue

/**
 * Reusable frosted-glass surface modifier that adapts cleanly across light and dark modes without
 * adding heavy shadowElevation over gradients (keeps frame sync ultra-fast).
 */
@Composable
fun Modifier.glassPanel(
  shape: Shape = RoundedCornerShape(20.dp),
  alphaBoost: Float = 1f,
  borderWidth: Dp = 1.dp,
  tinted: Boolean = false,
): Modifier {
  val dark = isSystemInDarkTheme()
  val fillColors =
    when {
      dark && tinted ->
        listOf(
          ElectricBlue.copy(alpha = (0.24f * alphaBoost).coerceAtMost(0.45f)),
          Color(0xFF152445).copy(alpha = (0.72f * alphaBoost).coerceAtMost(0.92f)),
        )
      dark ->
        listOf(
          Color(0xFF1B2B4B).copy(alpha = (0.72f * alphaBoost).coerceAtMost(0.92f)),
          Color(0xFF111C34).copy(alpha = (0.62f * alphaBoost).coerceAtMost(0.88f)),
        )
      tinted ->
        listOf(
          Color.White.copy(alpha = (0.82f * alphaBoost).coerceAtMost(0.95f)),
          SoftIceBlue.copy(alpha = (0.68f * alphaBoost).coerceAtMost(0.90f)),
        )
      else ->
        listOf(
          Color.White.copy(alpha = (0.84f * alphaBoost).coerceAtMost(0.96f)),
          Color(0xFFF5F8FF).copy(alpha = (0.66f * alphaBoost).coerceAtMost(0.88f)),
        )
    }

  val borderBrush =
    if (dark) {
      Brush.linearGradient(
        colors =
          listOf(
            Color.White.copy(alpha = 0.24f),
            Color.White.copy(alpha = 0.06f),
            ElectricBlue.copy(alpha = 0.26f),
          )
      )
    } else {
      Brush.linearGradient(
        colors =
          listOf(
            Color.White.copy(alpha = 0.96f),
            Color(0xFFDCE6FA).copy(alpha = 0.72f),
            Color(0xFFC9D9F8).copy(alpha = 0.65f),
          )
      )
    }

  return this.clip(shape)
    .background(brush = Brush.linearGradient(fillColors))
    .border(width = borderWidth, brush = borderBrush, shape = shape)
}

/**
 * Ambient layered backdrop brush placed behind scrollable storefronts so glassmorphic cards,
 * chips, and bottom docks visibly frost over soft color depth.
 */
@Composable
fun storefrontAmbientBrush(): Brush {
  val dark = isSystemInDarkTheme()
  return if (dark) {
    Brush.verticalGradient(
      colors =
        listOf(
          Color(0xFF0A1429),
          Color(0xFF0C1730),
          Color(0xFF0A1020),
          Color(0xFF0C1833),
        )
    )
  } else {
    Brush.verticalGradient(
      colors =
        listOf(
          Color(0xFFE7EFFD),
          Color(0xFFF1F5FD),
          Color(0xFFF7F9FD),
          Color(0xFFEDF3FC),
        )
    )
  }
}

/** Diagonal sweeping shimmer brush for realistic skeleton placeholders. */
@Composable
fun rememberSkeletonShimmerBrush(): Brush {
  val dark = isSystemInDarkTheme()
  val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
  val translateAnim by
    transition.animateFloat(
      initialValue = -320f,
      targetValue = 1120f,
      animationSpec =
        infiniteRepeatable(
          animation = tween(durationMillis = 1200, easing = LinearEasing),
          repeatMode = RepeatMode.Restart,
        ),
      label = "shimmer_translate",
    )

  val colors =
    if (dark) {
      listOf(
        Color(0xFF1A2844),
        Color(0xFF283C63),
        Color(0xFF1A2844),
      )
    } else {
      listOf(
        Color(0xFFE2E9F6),
        Color(0xFFF7FAFF),
        Color(0xFFE2E9F6),
      )
    }

  return Brush.linearGradient(
    colors = colors,
    start = Offset(translateAnim, translateAnim * 0.25f),
    end = Offset(translateAnim + 360f, translateAnim * 0.25f + 160f),
  )
}

@Composable
fun SkeletonBox(
  brush: Brush,
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(10.dp),
) {
  Box(modifier = modifier.clip(shape).background(brush))
}

@Composable
fun ProductGridCardSkeleton(
  brush: Brush,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().glassPanel(shape = RoundedCornerShape(22.dp)),
    color = Color.Transparent,
    shape = RoundedCornerShape(22.dp),
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      SkeletonBox(
        brush = brush,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().aspectRatio(1f),
      )
      SkeletonBox(brush = brush, modifier = Modifier.width(68.dp).height(11.dp))
      SkeletonBox(brush = brush, modifier = Modifier.fillMaxWidth(0.92f).height(14.dp))
      SkeletonBox(brush = brush, modifier = Modifier.fillMaxWidth(0.65f).height(14.dp))
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        SkeletonBox(brush = brush, modifier = Modifier.width(56.dp).height(18.dp))
        SkeletonBox(brush = brush, modifier = Modifier.width(42.dp).height(12.dp))
      }
      SkeletonBox(brush = brush, modifier = Modifier.fillMaxWidth(0.7f).height(12.dp))
      SkeletonBox(
        brush = brush,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().height(40.dp),
      )
    }
  }
}

@Composable
fun ProductListCardSkeleton(
  brush: Brush,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier.fillMaxWidth().glassPanel(shape = RoundedCornerShape(22.dp)),
    color = Color.Transparent,
    shape = RoundedCornerShape(22.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SkeletonBox(
        brush = brush,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(116.dp),
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkeletonBox(brush = brush, modifier = Modifier.width(72.dp).height(11.dp))
        SkeletonBox(brush = brush, modifier = Modifier.fillMaxWidth(0.94f).height(15.dp))
        SkeletonBox(brush = brush, modifier = Modifier.fillMaxWidth(0.68f).height(14.dp))
        SkeletonBox(brush = brush, modifier = Modifier.width(88.dp).height(16.dp))
        SkeletonBox(
          brush = brush,
          shape = RoundedCornerShape(11.dp),
          modifier = Modifier.width(126.dp).height(38.dp),
        )
      }
    }
  }
}

@Composable
fun HomeSkeletonContent(modifier: Modifier = Modifier) {
  val brush = rememberSkeletonShimmerBrush()
  LazyColumn(
    modifier =
      modifier
        .fillMaxWidth()
        .background(storefrontAmbientBrush())
        .testTag("home_skeleton_loader"),
    contentPadding = PaddingValues(bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    userScrollEnabled = false,
  ) {
    // Glass header skeleton
    item {
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .glassPanel(shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            SkeletonBox(brush = brush, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(38.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
              SkeletonBox(brush = brush, modifier = Modifier.width(110.dp).height(16.dp))
              SkeletonBox(brush = brush, modifier = Modifier.width(74.dp).height(9.dp))
            }
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkeletonBox(brush = brush, shape = CircleShape, modifier = Modifier.width(88.dp).height(34.dp))
            SkeletonBox(brush = brush, shape = CircleShape, modifier = Modifier.size(38.dp))
          }
        }
        SkeletonBox(
          brush = brush,
          shape = RoundedCornerShape(18.dp),
          modifier = Modifier.fillMaxWidth().height(52.dp),
        )
      }
    }

    // Quick department chip strip skeleton
    item {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        userScrollEnabled = false,
      ) {
        items(5) {
          SkeletonBox(
            brush = brush,
            shape = CircleShape,
            modifier = Modifier.width(92.dp).height(36.dp),
          )
        }
      }
    }

    // Hero banner skeleton
    item {
      Box(modifier = Modifier.padding(horizontal = 16.dp)) {
        SkeletonBox(
          brush = brush,
          shape = RoundedCornerShape(26.dp),
          modifier = Modifier.fillMaxWidth().aspectRatio(16f / 8.8f),
        )
      }
    }

    // Category studio photo circles skeleton
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          SkeletonBox(brush = brush, modifier = Modifier.width(148.dp).height(20.dp))
          SkeletonBox(brush = brush, modifier = Modifier.width(68.dp).height(16.dp))
        }
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          userScrollEnabled = false,
        ) {
          items(5) {
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              SkeletonBox(
                brush = brush,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.size(72.dp),
              )
              SkeletonBox(brush = brush, modifier = Modifier.width(62.dp).height(11.dp))
            }
          }
        }
      }
    }

    // Deal of the day skeleton card
    item {
      Box(modifier = Modifier.padding(horizontal = 16.dp)) {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = Color.Transparent,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
          modifier = Modifier.fillMaxWidth().glassPanel(shape = RoundedCornerShape(24.dp), tinted = true),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              SkeletonBox(brush = brush, modifier = Modifier.width(110.dp).height(20.dp))
              SkeletonBox(brush = brush, modifier = Modifier.fillMaxWidth(0.9f).height(18.dp))
              SkeletonBox(brush = brush, modifier = Modifier.fillMaxWidth(0.65f).height(14.dp))
              SkeletonBox(brush = brush, modifier = Modifier.width(120.dp).height(34.dp))
            }
            SkeletonBox(
              brush = brush,
              shape = RoundedCornerShape(18.dp),
              modifier = Modifier.size(104.dp),
            )
          }
        }
      }
    }

    // Product carousel skeleton
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SkeletonBox(
          brush = brush,
          modifier = Modifier.padding(horizontal = 16.dp).width(156.dp).height(20.dp),
        )
        LazyRow(
          contentPadding = PaddingValues(horizontal = 16.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          userScrollEnabled = false,
        ) {
          items(3) {
            ProductGridCardSkeleton(brush = brush, modifier = Modifier.width(184.dp))
          }
        }
      }
    }
  }
}

@Composable
fun CatalogSkeletonView(
  isGrid: Boolean,
  modifier: Modifier = Modifier,
) {
  val brush = rememberSkeletonShimmerBrush()
  Column(
    modifier = modifier.fillMaxWidth().padding(16.dp).testTag("catalog_skeleton_loader"),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    if (isGrid) {
      repeat(3) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          ProductGridCardSkeleton(brush = brush, modifier = Modifier.weight(1f))
          ProductGridCardSkeleton(brush = brush, modifier = Modifier.weight(1f))
        }
      }
    } else {
      repeat(4) {
        ProductListCardSkeleton(brush = brush)
      }
    }
  }
}
