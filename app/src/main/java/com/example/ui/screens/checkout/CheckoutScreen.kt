package com.example.ui.screens.checkout

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.PricingCalculator
import com.example.model.Address
import com.example.model.Order
import com.example.model.PaymentMethod
import com.example.ui.components.ProductImage
import com.example.ui.screens.cart.CartSummaryCard
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.viewmodel.CheckoutStep
import com.example.viewmodel.CheckoutUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
  uiState: CheckoutUiState,
  onBack: () -> Unit,
  onSelectAddress: (String) -> Unit,
  onAddAddress: (String, String, String, String, String, String, String) -> Unit,
  onSelectPayment: (PaymentMethod) -> Unit,
  onUpdateUpiDemo: (String) -> Unit,
  onGoToStep: (CheckoutStep) -> Unit,
  onPlaceOrder: () -> Unit,
  onTrackOrder: (String) -> Unit,
  onContinueShopping: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showAddAddressDialog by remember { mutableStateOf(false) }

  if (showAddAddressDialog) {
    AddAddressDialog(
      onSave = { name, phone, street, city, state, pin, label ->
        onAddAddress(name, phone, street, city, state, pin, label)
        showAddAddressDialog = false
      },
      onDismiss = { showAddAddressDialog = false },
    )
  }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Checkout") },
      navigationIcon = {
        if (uiState.currentStep != CheckoutStep.CONFIRMATION) {
          IconButton(
            onClick = {
              when (uiState.currentStep) {
                CheckoutStep.DELIVERY_ADDRESS -> onBack()
                CheckoutStep.ORDER_SUMMARY -> onGoToStep(CheckoutStep.DELIVERY_ADDRESS)
                CheckoutStep.PAYMENT_METHOD -> onGoToStep(CheckoutStep.ORDER_SUMMARY)
                CheckoutStep.CONFIRMATION -> onContinueShopping()
              }
            }
          ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
          }
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    CheckoutStepper(currentStep = uiState.currentStep)

    AnimatedContent(
      targetState = uiState.currentStep,
      label = "checkout_step_transition",
      modifier = Modifier.weight(1f),
    ) { step ->
      when (step) {
        CheckoutStep.DELIVERY_ADDRESS ->
          AddressStepContent(
            addresses = uiState.addresses,
            selectedAddress = uiState.selectedAddress,
            onSelectAddress = onSelectAddress,
            onOpenAddDialog = { showAddAddressDialog = true },
            onContinue = { onGoToStep(CheckoutStep.ORDER_SUMMARY) },
          )

        CheckoutStep.ORDER_SUMMARY ->
          SummaryStepContent(
            uiState = uiState,
            onContinue = { onGoToStep(CheckoutStep.PAYMENT_METHOD) },
          )

        CheckoutStep.PAYMENT_METHOD ->
          PaymentStepContent(
            uiState = uiState,
            onSelectPayment = onSelectPayment,
            onUpdateUpiDemo = onUpdateUpiDemo,
            onPlaceOrder = onPlaceOrder,
          )

        CheckoutStep.CONFIRMATION ->
          OrderConfirmationContent(
            order = uiState.placedOrder,
            onTrackOrder = onTrackOrder,
            onContinueShopping = onContinueShopping,
          )
      }
    }
  }
}

@Composable
private fun CheckoutStepper(currentStep: CheckoutStep) {
  Surface(
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      val steps = CheckoutStep.entries
      steps.forEachIndexed { index, step ->
        val completed = step.stepNumber < currentStep.stepNumber
        val active = step == currentStep
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.width(68.dp),
        ) {
          Box(
            modifier =
              Modifier.size(30.dp)
                .clip(CircleShape)
                .background(
                  when {
                    completed -> EmeraldSuccess
                    active -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceVariant
                  }
                ),
            contentAlignment = Alignment.Center,
          ) {
            if (completed) {
              Icon(
                Icons.Rounded.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(16.dp),
              )
            } else {
              Text(
                text = step.stepNumber.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color =
                  if (active) MaterialTheme.colorScheme.onPrimary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          Spacer(modifier = Modifier.height(5.dp))
          Text(
            text = step.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (active || completed) FontWeight.Bold else FontWeight.Medium,
            color =
              when {
                completed -> EmeraldSuccess
                active -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
              },
            maxLines = 1,
          )
        }
        if (index < steps.lastIndex) {
          Box(
            modifier =
              Modifier.weight(1f)
                .padding(bottom = 18.dp)
                .height(2.5.dp)
                .clip(CircleShape)
                .background(
                  if (step.stepNumber < currentStep.stepNumber) EmeraldSuccess
                  else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                )
          )
        }
      }
    }
  }
}

@Composable
private fun AddressStepContent(
  addresses: List<Address>,
  selectedAddress: Address?,
  onSelectAddress: (String) -> Unit,
  onOpenAddDialog: () -> Unit,
  onContinue: () -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text("Select Delivery Address", style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onOpenAddDialog, modifier = Modifier.testTag("checkout_add_address")) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Add New")
        }
      }
    }

    items(addresses, key = { it.id }) { address ->
      val isSelected = selectedAddress?.id == address.id
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border =
          BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color =
              if (isSelected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
          ),
        modifier = Modifier.fillMaxWidth().clickable { onSelectAddress(address.id) },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          RadioButton(selected = isSelected, onClick = { onSelectAddress(address.id) })
          Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text(address.fullName, style = MaterialTheme.typography.titleSmall)
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
              ) {
                Text(
                  text = address.label,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            Text(
              text = "${address.street}, ${address.city}, ${address.state} - ${address.postalCode}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = address.phone,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Spacer(modifier = Modifier.height(8.dp))
      Button(
        onClick = onContinue,
        enabled = selectedAddress != null,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("checkout_next_summary"),
      ) {
        Text("Continue to Order Summary", fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@Composable
private fun SummaryStepContent(
  uiState: CheckoutUiState,
  onContinue: () -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    uiState.selectedAddress?.let { addr ->
      item {
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                Icons.Rounded.LocalShipping,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Text("Delivering to ${addr.fullName}", style = MaterialTheme.typography.titleSmall)
            }
            Text(
              text = "${addr.street}, ${addr.city}, ${addr.state} - ${addr.postalCode}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    item {
      Text("Items (${uiState.summary.totalItemCount})", style = MaterialTheme.typography.titleMedium)
    }

    items(uiState.cartItems, key = { it.cartKey }) { item ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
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
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(64.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(item.product.name, style = MaterialTheme.typography.titleSmall, maxLines = 2)
            Text(
              text = "Qty: ${item.quantity}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Text(
            text = PricingCalculator.formatCurrency(item.product.currentPrice * item.quantity),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }

    item { CartSummaryCard(summary = uiState.summary) }

    item {
      Button(
        onClick = onContinue,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("checkout_next_payment"),
      ) {
        Text("Continue to Payment", fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@Composable
private fun PaymentStepContent(
  uiState: CheckoutUiState,
  onSelectPayment: (PaymentMethod) -> Unit,
  onUpdateUpiDemo: (String) -> Unit,
  onPlaceOrder: () -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    item {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Rounded.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
          )
          Text(
            text =
              "Demo Payment Interface: No real charges are made and real payment credentials are not collected.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }
    }

    item { Text("Choose Payment Method", style = MaterialTheme.typography.titleLarge) }

    items(PaymentMethod.entries) { method ->
      val selected = uiState.selectedPaymentMethod == method
      val icon =
        when (method) {
          PaymentMethod.CASH_ON_DELIVERY -> Icons.Rounded.Payments
          PaymentMethod.UPI_DEMO -> Icons.Rounded.AccountBalanceWallet
          PaymentMethod.CARD_DEMO -> Icons.Rounded.CreditCard
        }

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border =
          BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
          ),
        modifier =
          Modifier.fillMaxWidth()
            .clickable { onSelectPayment(method) }
            .testTag("payment_option_${method.name}"),
      ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            RadioButton(selected = selected, onClick = { onSelectPayment(method) })
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
              Text(method.title, style = MaterialTheme.typography.titleSmall)
              Text(
                method.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          if (selected && method == PaymentMethod.UPI_DEMO) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
              value = uiState.upiHandleDemo,
              onValueChange = onUpdateUpiDemo,
              label = { Text("Demo UPI Handle") },
              singleLine = true,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth(),
            )
          }

          if (selected && method == PaymentMethod.CARD_DEMO) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = MaterialTheme.colorScheme.background,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "Demo Visa •••• ${uiState.cardLastFourDemo}",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  text = "Simulated",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }

    item {
      HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
      Spacer(modifier = Modifier.height(10.dp))
      Button(
        onClick = onPlaceOrder,
        enabled = !uiState.isPlacingOrder,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("place_order_btn"),
      ) {
        if (uiState.isPlacingOrder) {
          CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
        } else {
          Text(
            text = "Place Demo Order • ${PricingCalculator.formatCurrency(uiState.summary.finalTotal)}",
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun OrderConfirmationContent(
  order: Order?,
  onTrackOrder: (String) -> Unit,
  onContinueShopping: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(24.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    Surface(
      shape = CircleShape,
      color = EmeraldContainer,
      modifier = Modifier.size(92.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Rounded.CheckCircle,
          contentDescription = "Order Confirmed",
          tint = EmeraldSuccess,
          modifier = Modifier.size(54.dp),
        )
      }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
      text = "Order Placed Successfully!",
      style = MaterialTheme.typography.headlineMedium,
      textAlign = TextAlign.Center,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
      text = "Your demo order is confirmed and saved in your Order History.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
    )

    if (order != null) {
      Spacer(modifier = Modifier.height(20.dp))
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Order ID", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              order.orderId,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.testTag("confirmed_order_id"),
            )
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Payment", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(order.paymentMethod.title, fontWeight = FontWeight.Medium)
          }
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Total Paid", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              PricingCalculator.formatCurrency(order.totalAmount),
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = { onTrackOrder(order.orderId) },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("track_order_btn"),
      ) {
        Text("View Order & Tracking", fontWeight = FontWeight.SemiBold)
      }
      Spacer(modifier = Modifier.height(10.dp))
    }

    OutlinedButton(
      onClick = onContinueShopping,
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth().height(48.dp).testTag("order_continue_shopping_btn"),
    ) {
      Text("Continue Shopping")
    }
  }
}

@Composable
fun AddAddressDialog(
  onSave: (String, String, String, String, String, String, String) -> Unit,
  onDismiss: () -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var phone by remember { mutableStateOf("") }
  var street by remember { mutableStateOf("") }
  var city by remember { mutableStateOf("") }
  var state by remember { mutableStateOf("") }
  var postal by remember { mutableStateOf("") }
  var label by remember { mutableStateOf("Home") }

  val isValid =
    name.isNotBlank() &&
      phone.isNotBlank() &&
      street.isNotBlank() &&
      city.isNotBlank() &&
      postal.isNotBlank()

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Add Delivery Address") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Full Name") },
          singleLine = true,
        )
        OutlinedTextField(
          value = phone,
          onValueChange = { phone = it },
          label = { Text("Phone Number") },
          singleLine = true,
        )
        OutlinedTextField(
          value = street,
          onValueChange = { street = it },
          label = { Text("Street / Apartment") },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("City") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = postal,
            onValueChange = { postal = it },
            label = { Text("Pincode") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = state,
            onValueChange = { state = it },
            label = { Text("State") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = label,
            onValueChange = { label = it },
            label = { Text("Tag (Home/Work)") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onSave(name, phone, street, city, state.ifBlank { "Karnataka" }, postal, label) },
        enabled = isValid,
      ) {
        Text("Save")
      }
    },
    dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
  )
}
