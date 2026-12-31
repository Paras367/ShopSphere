package com.example.ui.screens.cart

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.PricingCalculator
import com.example.model.CartItem
import com.example.model.CartSummary
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductImage
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.viewmodel.CartUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
  uiState: CartUiState,
  showBackButton: Boolean,
  onBack: () -> Unit,
  onContinueShopping: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onIncrementItem: (CartItem) -> Unit,
  onDecrementItem: (CartItem) -> Unit,
  onRemoveItem: (String) -> Unit,
  onClearCart: () -> Unit,
  onProceedToCheckout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = {
        Text(
          "Shopping Cart (${uiState.summary.totalItemCount})",
          fontWeight = FontWeight.Bold,
        )
      },
      navigationIcon = {
        if (showBackButton) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("cart_back_btn")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        }
      },
      actions = {
        if (uiState.items.isNotEmpty()) {
          TextButton(onClick = onClearCart) { Text("Clear") }
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    if (uiState.items.isEmpty()) {
      EmptyStateView(
        icon = Icons.Rounded.ShoppingCart,
        title = "Your cart is empty",
        subtitle = "Explore curated electronics, fashion, footwear, and home essentials to get started.",
        actionLabel = "Continue Shopping",
        onAction = onContinueShopping,
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        modifier = Modifier.weight(1f),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item { FreeDeliveryBanner(summary = uiState.summary) }

        items(uiState.items, key = { it.cartKey }) { item ->
          CartItemCard(
            item = item,
            onOpenProduct = { onOpenProduct(item.product.id) },
            onIncrement = { onIncrementItem(item) },
            onDecrement = { onDecrementItem(item) },
            onRemove = { onRemoveItem(item.cartKey) },
          )
        }

        item { CartSummaryCard(summary = uiState.summary) }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = onProceedToCheckout,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(54.dp).testTag("proceed_checkout_btn"),
            ) {
              Text(
                text =
                  "Proceed to Checkout • ${PricingCalculator.formatCurrency(uiState.summary.finalTotal)}",
                fontWeight = FontWeight.Bold,
              )
            }
            OutlinedButton(
              onClick = onContinueShopping,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("continue_shopping_btn"),
            ) {
              Text("Continue Shopping", fontWeight = FontWeight.SemiBold)
            }
          }
        }
      }
    }
  }
}

@Composable
private fun FreeDeliveryBanner(summary: CartSummary) {
  val remaining = (summary.freeDeliveryThreshold - summary.subtotalAfterDiscount).coerceAtLeast(0)
  val rawProgress =
    (summary.subtotalAfterDiscount.toFloat() / summary.freeDeliveryThreshold.toFloat()).coerceIn(
      0f,
      1f,
    )
  val animatedProgress by animateFloatAsState(targetValue = rawProgress, label = "delivery_prog")

  Surface(
    shape = RoundedCornerShape(18.dp),
    color =
      if (remaining == 0) EmeraldContainer.copy(alpha = 0.65f)
      else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    border =
      BorderStroke(
        1.dp,
        if (remaining == 0) EmeraldSuccess.copy(alpha = 0.35f)
        else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
      ),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.LocalShipping,
          contentDescription = null,
          tint = if (remaining == 0) EmeraldSuccess else MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(
          text =
            if (remaining == 0) "You unlocked FREE standard delivery!"
            else "Add ${PricingCalculator.formatCurrency(remaining)} more for FREE delivery",
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Bold,
          color =
            if (remaining == 0) EmeraldSuccess else MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
      LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50)),
        color = if (remaining == 0) EmeraldSuccess else MaterialTheme.colorScheme.primary,
      )
    }
  }
}

@Composable
private fun CartItemCard(
  item: CartItem,
  onOpenProduct: () -> Unit,
  onIncrement: () -> Unit,
  onDecrement: () -> Unit,
  onRemove: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    modifier = Modifier.fillMaxWidth().testTag("cart_item_${item.product.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ProductImage(
        imageUrl = item.product.imageUrl,
        contentDescription = item.product.name,
        category = item.product.category,
        brand = item.product.brand,
        productId = item.product.id,
        shape = RoundedCornerShape(15.dp),
        modifier = Modifier.size(96.dp).clickable(onClick = onOpenProduct),
      )

      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.Top,
        ) {
          Column(modifier = Modifier.weight(1f).clickable(onClick = onOpenProduct)) {
            Text(
              text = item.product.brand.uppercase(),
              style = MaterialTheme.typography.labelSmall,
              letterSpacing = 0.5.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = item.product.name,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.SemiBold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
          // Full 48.dp touch target for remove
          IconButton(
            onClick = onRemove,
            modifier = Modifier.testTag("cart_remove_${item.product.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Remove item",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(20.dp),
            )
          }
        }

        val variantParts =
          listOfNotNull(
            item.selectedColor.takeIf { it.isNotBlank() },
            item.selectedSize.takeIf { it.isNotBlank() },
          )
        if (variantParts.isNotEmpty()) {
          Spacer(modifier = Modifier.height(2.dp))
          Text(
            text = variantParts.joinToString(" • "),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = PricingCalculator.formatCurrency(item.product.currentPrice * item.quantity),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
          )

          Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.8f)),
            color = MaterialTheme.colorScheme.background,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onDecrement,
                modifier = Modifier.testTag("cart_dec_${item.product.id}"),
              ) {
                Icon(
                  Icons.Rounded.Remove,
                  contentDescription = "Decrease quantity",
                  modifier = Modifier.size(18.dp),
                )
              }
              Text(
                text = item.quantity.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp),
              )
              IconButton(
                onClick = onIncrement,
                modifier = Modifier.testTag("cart_inc_${item.product.id}"),
              ) {
                Icon(
                  Icons.Rounded.Add,
                  contentDescription = "Increase quantity",
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun CartSummaryCard(summary: CartSummary, modifier: Modifier = Modifier) {
  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Cart Summary",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        if (summary.discountSavings > 0) {
          Surface(shape = RoundedCornerShape(8.dp), color = EmeraldContainer) {
            Text(
              text = "Saving ${PricingCalculator.formatCurrency(summary.discountSavings)}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = EmeraldSuccess,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      SummaryLineRow(
        label = "Subtotal (${summary.totalItemCount} items)",
        value = PricingCalculator.formatCurrency(summary.subtotalOriginal),
      )
      SummaryLineRow(
        label = "Product Discounts",
        value = "-${PricingCalculator.formatCurrency(summary.discountSavings)}",
        valueColor = EmeraldSuccess,
      )
      SummaryLineRow(
        label = "Delivery Charges",
        value =
          if (summary.deliveryCharge == 0) "FREE"
          else PricingCalculator.formatCurrency(summary.deliveryCharge),
        valueColor =
          if (summary.deliveryCharge == 0) EmeraldSuccess
          else MaterialTheme.colorScheme.onSurface,
      )

      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Final Amount",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = PricingCalculator.formatCurrency(summary.finalTotal),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.testTag("cart_final_total"),
        )
      }
    }
  }
}

@Composable
private fun SummaryLineRow(
  label: String,
  value: String,
  valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
) {
  Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Text(
      text = label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Text(
      text = value,
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      color = valueColor,
    )
  }
}
