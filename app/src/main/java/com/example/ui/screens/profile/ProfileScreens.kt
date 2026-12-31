package com.example.ui.screens.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.PricingCalculator
import com.example.model.Address
import com.example.model.Order
import com.example.model.OrderTrackingStep
import com.example.model.PaymentMethod
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductImage
import com.example.ui.components.ShopSphereLogo
import com.example.ui.screens.checkout.AddAddressDialog
import com.example.ui.theme.DiscountCoral
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.viewmodel.AuthFormState
import com.example.viewmodel.ProfileOrdersUiState

private const val APP_VERSION = "1.1.2"
private const val CREATOR_NAME = "Paras Dhiman"
private const val GITHUB_PROFILE_URL = "https://github.com/Paras367"
private const val GITHUB_REPO_URL = "https://github.com/Paras367/ShopSphere"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  uiState: ProfileOrdersUiState,
  onOpenLogin: () -> Unit,
  onOpenEditProfile: () -> Unit,
  onOpenSavedAddresses: () -> Unit,
  onOpenOrders: () -> Unit,
  onOpenWishlist: () -> Unit,
  onToggleNotifications: (Boolean) -> Unit,
  onSelectPaymentPreference: (PaymentMethod) -> Unit,
  onOpenHelpSupport: () -> Unit,
  onOpenAbout: () -> Unit,
  onLogout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showPaymentSheet by remember { mutableStateOf(false) }
  val uriHandler = LocalUriHandler.current

  if (showPaymentSheet) {
    ModalBottomSheet(onDismissRequest = { showPaymentSheet = false }) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Text("Default Payment Preference", style = MaterialTheme.typography.titleLarge)
        Text(
          "Used as your pre-selected demo payment option at checkout.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        PaymentMethod.entries.forEach { method ->
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .clickable {
                  onSelectPaymentPreference(method)
                  showPaymentSheet = false
                }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            RadioButton(
              selected = uiState.preferredPaymentMethod == method,
              onClick = {
                onSelectPaymentPreference(method)
                showPaymentSheet = false
              },
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
              Text(method.title, style = MaterialTheme.typography.titleSmall)
              Text(
                method.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(20.dp))
      }
    }
  }

  Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Profile & Account") },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    LazyColumn(
      modifier = Modifier.weight(1f),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // User Header Card
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
              Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.size(62.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  if (uiState.user != null) {
                    Text(
                      text = uiState.user.name.take(1).uppercase(),
                      style = MaterialTheme.typography.headlineSmall,
                      fontWeight = FontWeight.ExtraBold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  } else {
                    Icon(
                      Icons.Rounded.Person,
                      contentDescription = null,
                      tint = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = uiState.user?.name ?: "Guest Shopper",
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.ExtraBold,
                )
                Text(
                  text = uiState.user?.email ?: "Sign in to save your profile & sync details",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }

              if (uiState.user != null) {
                IconButton(
                  onClick = onOpenEditProfile,
                  modifier = Modifier.testTag("profile_edit_btn"),
                ) {
                  Icon(Icons.Rounded.Edit, contentDescription = "Edit profile")
                }
              }
            }

              Spacer(modifier = Modifier.height(16.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                ProfileStatPill(
                  label = "Orders",
                  value = uiState.orders.size.toString(),
                  modifier = Modifier.weight(1f),
                )
                ProfileStatPill(
                  label = "Wishlist",
                  value = uiState.wishlistCount.toString(),
                  modifier = Modifier.weight(1f),
                )
                ProfileStatPill(
                  label = "In Cart",
                  value = uiState.cartCount.toString(),
                  modifier = Modifier.weight(1f),
                )
              }

            if (uiState.user == null) {
              Spacer(modifier = Modifier.height(14.dp))
              Button(
                onClick = onOpenLogin,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_signin_btn"),
              ) {
                Text("Sign In / Login (Optional Demo)", fontWeight = FontWeight.Bold)
              }
            }
          }
        }
      }

      // Shopping Menu
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column {
            ProfileMenuRow(
              icon = Icons.Rounded.ReceiptLong,
              title = "My Orders",
              subtitle = "${uiState.orders.size} order(s) placed",
              onClick = onOpenOrders,
              testTag = "profile_orders_row",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ProfileMenuRow(
              icon = Icons.Rounded.FavoriteBorder,
              title = "Wishlist",
              subtitle = "${uiState.wishlistCount} saved item(s)",
              onClick = onOpenWishlist,
              testTag = "profile_wishlist_row",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ProfileMenuRow(
              icon = Icons.Rounded.LocationOn,
              title = "Saved Addresses",
              subtitle = "${uiState.addresses.size} address(es)",
              onClick = onOpenSavedAddresses,
              testTag = "profile_addresses_row",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ProfileMenuRow(
              icon = Icons.Rounded.CreditCard,
              title = "Payment Preferences",
              subtitle = uiState.preferredPaymentMethod.title,
              onClick = { showPaymentSheet = true },
              testTag = "profile_payment_row",
            )
          }
        }
      }

      // Settings & Info
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  Icons.Rounded.Notifications,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                  Text("Notifications", style = MaterialTheme.typography.titleSmall)
                  Text(
                    "Order updates & price drop alerts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = uiState.notificationsEnabled,
                onCheckedChange = onToggleNotifications,
                modifier = Modifier.testTag("profile_notifications_switch"),
              )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ProfileMenuRow(
              icon = Icons.AutoMirrored.Rounded.HelpOutline,
              title = "Help & Support",
              subtitle = "FAQs and demo customer support",
              onClick = onOpenHelpSupport,
              testTag = "profile_help_row",
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ProfileMenuRow(
              icon = Icons.Rounded.Info,
              title = "About ShopSphere",
              subtitle = "Version $APP_VERSION • Made by $CREATOR_NAME",
              onClick = onOpenAbout,
              testTag = "profile_about_row",
            )
          }
        }
      }

      if (uiState.user != null) {
        item {
          OutlinedButton(
            onClick = onLogout,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DiscountCoral),
            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("profile_logout_btn"),
          ) {
            Icon(
              Icons.AutoMirrored.Rounded.Logout,
              contentDescription = null,
              tint = DiscountCoral,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out", color = DiscountCoral, fontWeight = FontWeight.SemiBold)
          }
        }
      }

      // Compact Creator Footer
      item {
        Column(
          modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "ShopSphere v$APP_VERSION  •  Made by $CREATOR_NAME",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Surface(
            onClick = {
              try {
                uriHandler.openUri(GITHUB_PROFILE_URL)
              } catch (_: Exception) {
                // Ignore if no browser is available
              }
            },
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            modifier = Modifier.testTag("profile_github_link"),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Code,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
              )
              Text(
                text = "GitHub • @Paras367",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
              )
              Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = "Open GitHub profile",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ProfileStatPill(label: String, value: String, modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.background,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.ExtraBold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ProfileMenuRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.weight(1f),
    ) {
      Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
      Column {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(
          subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
    Icon(
      Icons.AutoMirrored.Rounded.KeyboardArrowRight,
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
  currentName: String,
  currentPhone: String,
  currentEmail: String,
  formState: AuthFormState,
  onBack: () -> Unit,
  onSave: (String, String) -> Unit,
) {
  var name by remember(currentName) { mutableStateOf(currentName) }
  var phone by remember(currentPhone) { mutableStateOf(currentPhone) }

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Edit Profile") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    Column(
      modifier = Modifier.fillMaxWidth().padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      OutlinedTextField(
        value = currentEmail,
        onValueChange = {},
        enabled = false,
        label = { Text("Email") },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = name,
        onValueChange = { name = it },
        label = { Text("Full Name") },
        isError = formState.nameError != null,
        supportingText = formState.nameError?.let { msg -> { Text(msg) } },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      OutlinedTextField(
        value = phone,
        onValueChange = { phone = it },
        label = { Text("Phone Number") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
      if (formState.errorMessage != null) {
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.errorContainer,
        ) {
          Text(
            text = formState.errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.fillMaxWidth().padding(12.dp),
          )
        }
      }
      Button(
        onClick = { onSave(name, phone) },
        enabled = !formState.isLoading,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp),
      ) {
        Text("Save Changes", fontWeight = FontWeight.SemiBold)
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedAddressesScreen(
  addresses: List<Address>,
  onBack: () -> Unit,
  onAddAddress: (Address) -> Unit,
  onSetDefault: (String) -> Unit,
  onDeleteAddress: (String) -> Unit,
) {
  var showDialog by remember { mutableStateOf(false) }

  if (showDialog) {
    AddAddressDialog(
      onSave = { name, phone, street, city, state, pin, label ->
        onAddAddress(
          Address(
            id = "addr_${System.currentTimeMillis()}",
            fullName = name,
            phone = phone,
            street = street,
            city = city,
            state = state,
            postalCode = pin,
            label = label,
            isDefault = addresses.isEmpty(),
          )
        )
        showDialog = false
      },
      onDismiss = { showDialog = false },
    )
  }

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Saved Addresses") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      actions = {
        TextButton(onClick = { showDialog = true }) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Text("Add")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    if (addresses.isEmpty()) {
      EmptyStateView(
        icon = Icons.Rounded.LocationOn,
        title = "No saved addresses",
        subtitle = "Add a delivery address for faster checkout.",
        actionLabel = "Add Address",
        onAction = { showDialog = true },
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(addresses, key = { it.id }) { addr ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border =
              BorderStroke(
                1.dp,
                if (addr.isDefault) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
              ),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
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
                  Text(addr.fullName, style = MaterialTheme.typography.titleSmall)
                  Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                  ) {
                    Text(
                      addr.label,
                      style = MaterialTheme.typography.labelSmall,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                  }
                  if (addr.isDefault) {
                    Surface(shape = RoundedCornerShape(6.dp), color = EmeraldContainer) {
                      Text(
                        "Default",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldSuccess,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                      )
                    }
                  }
                }
                IconButton(onClick = { onDeleteAddress(addr.id) }) {
                  Icon(
                    Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete address",
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
              Text(
                "${addr.street}, ${addr.city}, ${addr.state} - ${addr.postalCode}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(addr.phone, style = MaterialTheme.typography.bodySmall)
              if (!addr.isDefault) {
                TextButton(
                  onClick = { onSetDefault(addr.id) },
                  contentPadding = PaddingValues(0.dp),
                ) {
                  Text("Set as Default")
                }
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
  orders: List<Order>,
  onBack: () -> Unit,
  onOpenOrder: (String) -> Unit,
  onStartShopping: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("My Orders (${orders.size})") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    if (orders.isEmpty()) {
      EmptyStateView(
        icon = Icons.Rounded.ReceiptLong,
        title = "No orders yet",
        subtitle = "When you place a demo order at checkout, it will appear here with tracking.",
        actionLabel = "Start Shopping",
        onAction = onStartShopping,
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(orders, key = { it.orderId }) { order ->
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
            modifier =
              Modifier.fillMaxWidth()
                .clickable { onOpenOrder(order.orderId) }
                .testTag("order_card_${order.orderId}"),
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
                Text(order.orderId, style = MaterialTheme.typography.titleSmall)
                Surface(shape = RoundedCornerShape(8.dp), color = EmeraldContainer) {
                  Text(
                    text = order.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                  )
                }
              }
              Text(
                text = order.formattedDate,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${order.items.sumOf { it.quantity }} item(s) • ${order.paymentMethod.title}",
                  style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                  text = PricingCalculator.formatCurrency(order.totalAmount),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
  order: Order?,
  onBack: () -> Unit,
) {
  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text(order?.orderId ?: "Order Details") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    if (order == null) {
      EmptyStateView(
        icon = Icons.Rounded.ReceiptLong,
        title = "Order not found",
        subtitle = "Unable to locate this order record.",
        actionLabel = "Go Back",
        onAction = onBack,
        modifier = Modifier.weight(1f),
      )
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        // Order Tracking Timeline
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text("Order Tracking Timeline", style = MaterialTheme.typography.titleMedium)
              order.trackingSteps.forEachIndexed { idx, step ->
                TrackingStepRow(step = step, isLast = idx == order.trackingSteps.lastIndex)
              }
            }
          }
        }

        // Items
        item { Text("Items in Order", style = MaterialTheme.typography.titleMedium) }
        items(order.items) { item ->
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
                imageUrl = item.imageUrl,
                contentDescription = item.productName,
                category = com.example.model.ProductCategory.ELECTRONICS,
                brand = item.brand,
                productId = item.productId,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(64.dp),
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(item.productName, style = MaterialTheme.typography.titleSmall, maxLines = 2)
                Text(
                  "Qty: ${item.quantity} • ${item.selectedColor}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Text(
                PricingCalculator.formatCurrency(item.unitPrice * item.quantity),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }
          }
        }

        // Delivery & Billing Details
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Text("Delivery & Billing", style = MaterialTheme.typography.titleMedium)
              Text(
                order.addressSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Payment Method", style = MaterialTheme.typography.bodyMedium)
                Text(order.paymentMethod.title, fontWeight = FontWeight.Medium)
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total Paid", style = MaterialTheme.typography.titleSmall)
                Text(
                  PricingCalculator.formatCurrency(order.totalAmount),
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.primary,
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
private fun TrackingStepRow(step: OrderTrackingStep, isLast: Boolean) {
  Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(
        imageVector =
          if (step.isCompleted) Icons.Rounded.CheckCircle
          else Icons.Rounded.RadioButtonUnchecked,
        contentDescription = null,
        tint =
          if (step.isCompleted) EmeraldSuccess
          else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
      if (!isLast) {
        Box(
          modifier =
            Modifier.width(2.dp)
              .height(28.dp)
              .background(
                if (step.isCompleted) EmeraldSuccess.copy(alpha = 0.6f)
                else MaterialTheme.colorScheme.outline
              )
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = step.title,
          style = MaterialTheme.typography.titleSmall,
          color =
            if (step.isCompleted) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = step.timestamp,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Text(
        text = step.description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(onBack: () -> Unit) {
  val faqs =
    listOf(
      "How do demo payments work?" to
        "All checkout options (COD, UPI Demo, Card Demo) simulate order placement locally without processing real payments.",
      "Do my cart and wishlist persist?" to
        "Yes! In guest demo mode, your cart, wishlist, saved addresses, and demo orders persist locally on your device. If you sign in with Google from Profile, they sync with Cloud Firestore.",
      "How is delivery fee calculated?" to
        "Orders of ₹999 or above qualify for free standard delivery; orders below ₹999 include a ₹79 delivery fee.",
    )

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("Help & Support") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      items(faqs) { (question, answer) ->
        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(question, style = MaterialTheme.typography.titleSmall)
            Text(
              answer,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
  val uriHandler = LocalUriHandler.current
  val openExternalLink: (String) -> Unit = { url ->
    try {
      uriHandler.openUri(url)
    } catch (_: Exception) {
      // Ignore if no browser is available on the device
    }
  }
  val techStack =
    remember {
      listOf(
        "Kotlin",
        "Jetpack Compose",
        "Material 3",
        "MVVM",
        "Navigation Compose",
        "Room Database",
        "DataStore",
        "Coil 2",
        "Firebase Auth",
        "Cloud Firestore",
      )
    }

  Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
    TopAppBar(
      title = { Text("About ShopSphere") },
      navigationIcon = {
        IconButton(onClick = onBack) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Brand & Version Hero Card
      Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          ShopSphereLogo()
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
          ) {
            Text(
              text = "Version $APP_VERSION",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
            )
          }
          Text(
            text = "Made by $CREATOR_NAME",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "A native Android e-commerce demo storefront crafted with Kotlin and Jetpack Compose.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
          )
        }
      }

      // Demo Storefront & Kotlin Learning Notice
      Card(
        shape = RoundedCornerShape(20.dp),
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
          ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              shape = CircleShape,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(36.dp),
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Rounded.School,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
            Text(
              text = "Demo Storefront & Learning Project",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
            )
          }

          Text(
            text =
              "This is just a Demo StoreFront built by $CREATOR_NAME and is created purely for Kotlin development learning.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )

          Text(
            text =
              "Checkout payments, order placement, and tracking are simulated in demo mode. No real transactions or payment credentials are processed.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // GitHub & Repository Links
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Text(
            text = "Creator & Source Code",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp),
          )
          AboutLinkRow(
            icon = Icons.Rounded.Person,
            title = "Made by $CREATOR_NAME",
            subtitle = GITHUB_PROFILE_URL,
            onClick = { openExternalLink(GITHUB_PROFILE_URL) },
            testTag = "about_github_profile_link",
          )
          HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
          AboutLinkRow(
            icon = Icons.Rounded.Storefront,
            title = "ShopSphere Repository",
            subtitle = GITHUB_REPO_URL,
            onClick = { openExternalLink(GITHUB_REPO_URL) },
            testTag = "about_github_repo_link",
          )
        }
      }

      // Tech Stack Chips
      Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Code,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(20.dp),
            )
            Text(
              text = "Built With",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            techStack.forEach { tech ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
              ) {
                Text(
                  text = tech,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
    }
  }
}

@Composable
private fun AboutLinkRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Row(
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onClick)
        .padding(horizontal = 16.dp, vertical = 14.dp)
        .testTag(testTag),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
      modifier = Modifier.size(40.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(20.dp),
        )
      }
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
      Text(
        subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Icon(
      imageVector = Icons.Rounded.OpenInNew,
      contentDescription = "Open link",
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.size(18.dp),
    )
  }
}

