package com.example.ui.screens.splash

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueDark
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSkyContainer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ShopSphereSplashScreen(
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val logoScale = remember { Animatable(0.68f) }
  val logoAlpha = remember { Animatable(0f) }
  val textAlpha = remember { Animatable(0f) }
  val textOffsetY = remember { Animatable(22f) }
  val chipsAlpha = remember { Animatable(0f) }
  val progress = remember { Animatable(0f) }

  val statusMessages = remember {
    listOf(
      "Initializing glass storefront…",
      "Curating lightning deals & brands…",
      "Ready to shop",
    )
  }
  var statusIndex by remember { mutableIntStateOf(0) }

  val infiniteTransition = rememberInfiniteTransition(label = "splash_motion")
  val outerRotation by
    infiniteTransition.animateFloat(
      initialValue = 0f,
      targetValue = 360f,
      animationSpec = infiniteRepeatable(tween(7800, easing = LinearEasing), RepeatMode.Restart),
      label = "outer_rotation",
    )
  val innerRotation by
    infiniteTransition.animateFloat(
      initialValue = 360f,
      targetValue = 0f,
      animationSpec = infiniteRepeatable(tween(5200, easing = LinearEasing), RepeatMode.Restart),
      label = "inner_rotation",
    )
  val glowPulse by
    infiniteTransition.animateFloat(
      initialValue = 0.88f,
      targetValue = 1.12f,
      animationSpec =
        infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "glow_pulse",
    )
  val sheenOffset by
    infiniteTransition.animateFloat(
      initialValue = -160f,
      targetValue = 320f,
      animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
      label = "sheen_offset",
    )

  LaunchedEffect(Unit) {
    launch { logoAlpha.animateTo(1f, tween(420, easing = FastOutSlowInEasing)) }
    launch { logoScale.animateTo(1f, spring(dampingRatio = 0.66f, stiffness = 240f)) }
    launch {
      delay(180)
      launch { textAlpha.animateTo(1f, tween(460, easing = FastOutSlowInEasing)) }
      launch { textOffsetY.animateTo(0f, tween(480, easing = FastOutSlowInEasing)) }
    }
    launch {
      delay(340)
      chipsAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
    }
    launch { progress.animateTo(1f, tween(1850, easing = FastOutSlowInEasing)) }

    delay(650)
    statusIndex = 1
    delay(720)
    statusIndex = 2
    delay(650)
    onFinished()
  }

  val backgroundBrush = remember {
    Brush.verticalGradient(
      colors = listOf(Color(0xFF061024), DeepNavy, Color(0xFF10306D), Color(0xFF081736)),
    )
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(backgroundBrush)
        .statusBarsPadding()
        .navigationBarsPadding()
        .testTag("shopsphere_splash_screen"),
  ) {
    // Rich ambient bokeh mesh behind frosted glass cards
    Canvas(modifier = Modifier.fillMaxSize()) {
      val minDim = size.minDimension
      val center = Offset(size.width * 0.5f, size.height * 0.42f)

      drawCircle(
        brush =
          Brush.radialGradient(
            colors =
              listOf(
                ElectricBlue.copy(alpha = 0.40f),
                ElectricBlue.copy(alpha = 0.12f),
                Color.Transparent,
              ),
            center = center,
            radius = minDim * 0.68f * glowPulse,
          ),
        radius = minDim * 0.68f * glowPulse,
        center = center,
      )

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent),
            center = Offset(size.width * 0.86f, size.height * 0.16f),
            radius = minDim * 0.46f,
          ),
        radius = minDim * 0.46f,
        center = Offset(size.width * 0.86f, size.height * 0.16f),
      )

      drawCircle(
        brush =
          Brush.radialGradient(
            colors = listOf(EmeraldSuccess.copy(alpha = 0.20f), Color.Transparent),
            center = Offset(size.width * 0.12f, size.height * 0.78f),
            radius = minDim * 0.50f,
          ),
        radius = minDim * 0.50f,
        center = Offset(size.width * 0.12f, size.height * 0.78f),
      )
    }

    // Center Frosted Glass Logo Medallion + Brand Wordmark + Glass Loading Bar
    Column(
      modifier = Modifier.align(Alignment.Center).offset(y = (-22).dp).padding(horizontal = 24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(
        modifier =
          Modifier.size(192.dp).graphicsLayer {
            scaleX = logoScale.value
            scaleY = logoScale.value
            alpha = logoAlpha.value
          },
        contentAlignment = Alignment.Center,
      ) {
        // Rotating orbital glass arcs
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val outerRadius = size.minDimension * 0.48f
          val innerRadius = size.minDimension * 0.39f

          drawCircle(
            color = PureWhite.copy(alpha = 0.10f),
            radius = outerRadius,
            style = Stroke(width = 1.2.dp.toPx()),
          )
          drawCircle(
            color = SoftSkyContainer.copy(alpha = 0.18f),
            radius = innerRadius,
            style = Stroke(width = 1.1.dp.toPx()),
          )

          rotate(degrees = outerRotation, pivot = Offset(cx, cy)) {
            drawArc(
              color = ElectricBlueDark.copy(alpha = 0.92f),
              startAngle = 0f,
              sweepAngle = 92f,
              useCenter = false,
              topLeft = Offset(cx - outerRadius, cy - outerRadius),
              size = Size(outerRadius * 2f, outerRadius * 2f),
              style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
              color = PureWhite.copy(alpha = 0.55f),
              startAngle = 180f,
              sweepAngle = 52f,
              useCenter = false,
              topLeft = Offset(cx - outerRadius, cy - outerRadius),
              size = Size(outerRadius * 2f, outerRadius * 2f),
              style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
            )
          }

          rotate(degrees = innerRotation, pivot = Offset(cx, cy)) {
            drawArc(
              color = Color(0xFF38BDF8).copy(alpha = 0.78f),
              startAngle = 30f,
              sweepAngle = 104f,
              useCenter = false,
              topLeft = Offset(cx - innerRadius, cy - innerRadius),
              size = Size(innerRadius * 2f, innerRadius * 2f),
              style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
            )
          }
        }

        // Frosted Glass Container holding the REAL ShopSphere Logo
        Box(
          modifier =
            Modifier.size(112.dp)
              .clip(RoundedCornerShape(32.dp))
              .background(
                Brush.linearGradient(
                  colors = listOf(PureWhite.copy(alpha = 0.24f), PureWhite.copy(alpha = 0.08f))
                )
              )
              .border(
                width = 1.4.dp,
                brush =
                  Brush.linearGradient(
                    colors =
                      listOf(
                        PureWhite.copy(alpha = 0.65f),
                        PureWhite.copy(alpha = 0.14f),
                        ElectricBlueDark.copy(alpha = 0.55f),
                      )
                  ),
                shape = RoundedCornerShape(32.dp),
              )
              .padding(10.dp),
          contentAlignment = Alignment.Center,
        ) {
          Box(modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(22.dp))) {
            Image(
              painter = painterResource(id = R.drawable.shopsphere_icon_fg_1795888051296),
              contentDescription = "ShopSphere logo",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            // Specular diagonal glass gloss sweep
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.linearGradient(
                      colors =
                        listOf(
                          Color.Transparent,
                          PureWhite.copy(alpha = 0.34f),
                          Color.Transparent,
                        ),
                      start = Offset(sheenOffset, 0f),
                      end = Offset(sheenOffset + 90f, 180f),
                    )
                  )
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      // Wordmark & Glass Progress Capsule
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
          Modifier.graphicsLayer {
            alpha = textAlpha.value
            translationY = textOffsetY.value * density
          },
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = "Shop",
            style =
              MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.9).sp,
                color = PureWhite,
              ),
          )
          Text(
            text = "Sphere",
            style =
              MaterialTheme.typography.displaySmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.9).sp,
                color = ElectricBlueDark,
              ),
          )
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
          text = "CURATED LIVING  •  INDIA'S DEMO MALL",
          style =
            MaterialTheme.typography.labelSmall.copy(
              letterSpacing = 2.0.sp,
              fontWeight = FontWeight.SemiBold,
              color = PureWhite.copy(alpha = 0.72f),
            ),
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Floating glass feature pills
        Row(
          modifier = Modifier.alpha(chipsAlpha.value),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          SplashGlassBadge(icon = Icons.Rounded.LocalShipping, label = "Express")
          SplashGlassBadge(icon = Icons.Rounded.Verified, label = "Assured")
          SplashGlassBadge(icon = Icons.Rounded.WorkspacePremium, label = "Top Deals")
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Frosted glass progress capsule
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier =
            Modifier.width(248.dp)
              .clip(RoundedCornerShape(18.dp))
              .background(PureWhite.copy(alpha = 0.09f))
              .border(
                width = 1.dp,
                color = PureWhite.copy(alpha = 0.18f),
                shape = RoundedCornerShape(18.dp),
              )
              .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(PureWhite.copy(alpha = 0.16f)),
          ) {
            Box(
              modifier =
                Modifier.fillMaxWidth(progress.value.coerceIn(0.05f, 1f))
                  .height(6.dp)
                  .clip(CircleShape)
                  .background(
                    Brush.horizontalGradient(
                      colors = listOf(ElectricBlue, ElectricBlueDark, Color(0xFF7DD3FC)),
                    )
                  ),
            )
          }

          Spacer(modifier = Modifier.height(10.dp))

          AnimatedContent(
            targetState = statusMessages[statusIndex],
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(180)) },
            label = "splash_status",
          ) { message ->
            Text(
              text = message,
              style = MaterialTheme.typography.labelMedium,
              color = PureWhite.copy(alpha = 0.84f),
            )
          }
        }
      }
    }

    // Bottom attribution
    Column(
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .padding(bottom = 26.dp)
          .alpha(textAlpha.value),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(999.dp),
        color = PureWhite.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.20f)),
      ) {
        Text(
          text = "Version 1.1.2  •  Kotlin Demo Storefront",
          style = MaterialTheme.typography.labelSmall,
          color = PureWhite.copy(alpha = 0.86f),
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
        )
      }
      Text(
        text = "Made by Paras Dhiman",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
        color = PureWhite.copy(alpha = 0.68f),
      )
    }
  }
}

@Composable
private fun SplashGlassBadge(icon: ImageVector, label: String) {
  Row(
    modifier =
      Modifier.clip(RoundedCornerShape(999.dp))
        .background(PureWhite.copy(alpha = 0.10f))
        .border(1.dp, PureWhite.copy(alpha = 0.18f), RoundedCornerShape(999.dp))
        .padding(horizontal = 10.dp, vertical = 6.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = null,
      tint = SoftSkyContainer,
      modifier = Modifier.size(13.dp),
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = PureWhite.copy(alpha = 0.90f),
    )
  }
}
