package com.example.ui.screens.cart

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.PricingCalculator
import com.example.model.CartItem
import com.example.model.CartSummary
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductImage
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
      title = { Text("Shopping Cart (${uiState.summary.totalItemCount})") },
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
        // Free delivery banner
        item {
          FreeDeliveryBanner(summary = uiState.summary)
        }

        items(uiState.items, key = { it.cartKey }) { item ->
          CartItemCard(
            item = item,
            onOpenProduct = { onOpenProduct(item.product.id) },
            onIncrement = { onIncrementItem(item) },
            onDecrement = { onDecrementItem(item) },
            onRemove = { onRemoveItem(item.cartKey) },
          )
        }

        // Order Summary Card
        item {
          CartSummaryCard(summary = uiState.summary)
        }

        item {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = onProceedToCheckout,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(52.dp).testTag("proceed_checkout_btn"),
            ) {
              Text(
                text =
                  "Proceed to Checkout • ${PricingCalculator.formatCurrency(uiState.summary.finalTotal)}",
                fontWeight = FontWeight.SemiBold,
              )
            }
            OutlinedButton(
              onClick = onContinueShopping,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.fillMaxWidth().height(48.dp).testTag("continue_shopping_btn"),
            ) {
              Text("Continue Shopping")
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
  val progress =
    (summary.subtotalAfterDiscount.toFloat() / summary.freeDeliveryThreshold.toFloat()).coerceIn(
      0f,
      1f,
    )

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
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
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
      LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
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
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    modifier = Modifier.fillMaxWidth().testTag("cart_item_${item.product.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      ProductImage(
        imageUrl = item.product.imageUrl,
        contentDescription = item.product.name,
        category = item.product.category,
        brand = item.product.brand,
        shape = RoundedCornerShape(14.dp),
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
              text = item.product.brand,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = item.product.name,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            onClick = onRemove,
            modifier = Modifier.size(32.dp).testTag("cart_remove_${item.product.id}"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Remove item",
              tint = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.size(18.dp),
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

        Spacer(modifier = Modifier.height(10.dp))

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = PricingCalculator.formatCurrency(item.product.currentPrice * item.quantity),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )

          Surface(
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            color = MaterialTheme.colorScheme.background,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = onDecrement,
                modifier = Modifier.size(34.dp).testTag("cart_dec_${item.product.id}"),
              ) {
                Icon(
                  Icons.Rounded.Remove,
                  contentDescription = "Decrease quantity",
                  modifier = Modifier.size(16.dp),
                )
              }
              Text(
                text = item.quantity.toString(),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 8.dp),
              )
              IconButton(
                onClick = onIncrement,
                modifier = Modifier.size(34.dp).testTag("cart_inc_${item.product.id}"),
              ) {
                Icon(
                  Icons.Rounded.Add,
                  contentDescription = "Increase quantity",
                  modifier = Modifier.size(16.dp),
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
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(text = "Cart Summary", style = MaterialTheme.typography.titleMedium)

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
          fontWeight = FontWeight.Bold,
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
