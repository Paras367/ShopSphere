package com.example.ui.screens.catalog

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.PricingCalculator
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductFilter
import com.example.model.SortOption
import com.example.ui.components.CatalogSkeletonView
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ProductGridCard
import com.example.ui.components.ProductListCard
import com.example.ui.components.storefrontAmbientBrush
import com.example.viewmodel.CatalogUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListingScreen(
  uiState: CatalogUiState,
  showBackButton: Boolean,
  onBack: () -> Unit,
  onOpenSearch: () -> Unit,
  onSelectCategory: (ProductCategory?) -> Unit,
  onSelectSort: (SortOption) -> Unit,
  onToggleLayout: () -> Unit,
  onApplyFilter: (ProductFilter) -> Unit,
  onClearFilters: () -> Unit,
  onOpenProduct: (String) -> Unit,
  onToggleWishlist: (String) -> Unit,
  onAddToCart: (Product) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showSortMenu by remember { mutableStateOf(false) }
  var showFilterSheet by remember { mutableStateOf(false) }
  var isTransitionLoading by remember { mutableStateOf(false) }

  LaunchedEffect(uiState.filter.category, uiState.sortOption) {
    isTransitionLoading = true
    delay(320)
    isTransitionLoading = false
  }

  if (showFilterSheet) {
    ProductFilterSheet(
      currentFilter = uiState.filter,
      allBrands = uiState.allBrands,
      onApply = { updated ->
        onApplyFilter(updated)
        showFilterSheet = false
      },
      onReset = {
        onClearFilters()
        showFilterSheet = false
      },
      onDismiss = { showFilterSheet = false },
    )
  }

  Column(modifier = modifier.fillMaxSize().background(storefrontAmbientBrush())) {
    TopAppBar(
      title = {
        Text(
          text = uiState.filter.category?.displayName ?: "Shop Catalog",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
        )
      },
      navigationIcon = {
        if (showBackButton) {
          IconButton(onClick = onBack, modifier = Modifier.testTag("catalog_back_btn")) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back",
            )
          }
        }
      },
      actions = {
        IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("catalog_search_btn")) {
          Icon(imageVector = Icons.Rounded.Search, contentDescription = "Search catalog")
        }
        IconButton(onClick = onToggleLayout, modifier = Modifier.testTag("catalog_layout_toggle")) {
          Icon(
            imageVector =
              if (uiState.isGridView) Icons.AutoMirrored.Rounded.ViewList
              else Icons.Rounded.GridView,
            contentDescription = if (uiState.isGridView) "Switch to list" else "Switch to grid",
          )
        }
      },
      colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )

    // Category filter bar
    Surface(color = MaterialTheme.colorScheme.surface) {
      Column {
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FilterChip(
            selected = uiState.filter.category == null,
            onClick = { onSelectCategory(null) },
            label = { Text("All") },
          )
          ProductCategory.entries.forEach { category ->
            FilterChip(
              selected = uiState.filter.category == category,
              onClick = { onSelectCategory(category) },
              label = { Text(category.displayName) },
            )
          }
        }

        // Sort & Filter Action Bar
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "${uiState.products.size} products",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box {
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier =
                  Modifier.clickable { showSortMenu = true }.testTag("catalog_sort_btn"),
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Sort,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                  Text(
                    text = uiState.sortOption.label,
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
              }

              DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false },
              ) {
                SortOption.entries.forEach { option ->
                  DropdownMenuItem(
                    text = { Text(option.label) },
                    leadingIcon = {
                      if (uiState.sortOption == option) {
                        Icon(Icons.Rounded.Check, contentDescription = null)
                      }
                    },
                    onClick = {
                      onSelectSort(option)
                      showSortMenu = false
                    },
                  )
                }
              }
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color =
                if (uiState.activeFilterCount > 0) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
              modifier =
                Modifier.clickable { showFilterSheet = true }.testTag("catalog_filter_btn"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                BadgedBox(
                  badge = {
                    if (uiState.activeFilterCount > 0) {
                      Badge { Text(uiState.activeFilterCount.toString()) }
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Rounded.FilterList,
                    contentDescription = "Filters",
                    modifier = Modifier.size(16.dp),
                  )
                }
                Text(text = "Filter", style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
      }
    }

    Crossfade(
      targetState = isTransitionLoading,
      animationSpec = tween(220),
      label = "catalog_skeleton_fade",
      modifier = Modifier.weight(1f),
    ) { loading ->
      if (loading) {
        CatalogSkeletonView(
          isGrid = uiState.isGridView,
          modifier = Modifier.fillMaxSize(),
        )
      } else if (uiState.products.isEmpty()) {
        EmptyStateView(
          icon = Icons.Rounded.SearchOff,
          title = "No matching products",
          subtitle = "Try adjusting your price range, brand, or rating filters.",
          actionLabel = "Reset Filters",
          onAction = onClearFilters,
          modifier = Modifier.fillMaxSize(),
        )
      } else if (uiState.isGridView) {
        LazyVerticalGrid(
          columns = GridCells.Adaptive(minSize = 168.dp),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize().testTag("catalog_grid"),
        ) {
          items(uiState.products, key = { it.id }) { product ->
            ProductGridCard(
              product = product,
              isWishlisted = product.id in uiState.wishlistIds,
              onClick = { onOpenProduct(product.id) },
              onToggleWishlist = { onToggleWishlist(product.id) },
              onAddToCart = { onAddToCart(product) },
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxSize().testTag("catalog_list"),
        ) {
          items(uiState.products, key = { it.id }) { product ->
            ProductListCard(
              product = product,
              isWishlisted = product.id in uiState.wishlistIds,
              onClick = { onOpenProduct(product.id) },
              onToggleWishlist = { onToggleWishlist(product.id) },
              onAddToCart = { onAddToCart(product) },
            )
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductFilterSheet(
  currentFilter: ProductFilter,
  allBrands: List<String>,
  onApply: (ProductFilter) -> Unit,
  onReset: () -> Unit,
  onDismiss: () -> Unit,
) {
  var workingFilter by remember { mutableStateOf(currentFilter) }
  var priceRange by remember {
    mutableStateOf(currentFilter.minPrice.toFloat()..currentFilter.maxPrice.toFloat())
  }

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(text = "Filter Products", style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onReset) { Text("Reset All") }
      }

      // Price Range
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Price Range",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
          ) {
            Text(
              text =
                "${PricingCalculator.formatCurrency(priceRange.start.toInt())} – ${PricingCalculator.formatCurrency(priceRange.endInclusive.toInt())}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
        RangeSlider(
          value = priceRange,
          onValueChange = { range ->
            priceRange = range
            workingFilter =
              workingFilter.copy(
                minPrice = range.start.toInt(),
                maxPrice = range.endInclusive.toInt(),
              )
          },
          valueRange = 0f..25000f,
          steps = 24,
        )
      }

      // Rating Filter
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "Minimum Rating", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(0.0 to "Any", 4.0 to "4.0★ & up", 4.5 to "4.5★ & up").forEach { (rating, label) ->
            FilterChip(
              selected = workingFilter.minRating == rating,
              onClick = { workingFilter = workingFilter.copy(minRating = rating) },
              label = { Text(label) },
            )
          }
        }
      }

      // Brand Filter
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "Brands", style = MaterialTheme.typography.titleSmall)
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          allBrands.forEach { brand ->
            val selected = brand in workingFilter.selectedBrands
            FilterChip(
              selected = selected,
              onClick = {
                val updatedBrands =
                  if (selected) workingFilter.selectedBrands - brand
                  else workingFilter.selectedBrands + brand
                workingFilter = workingFilter.copy(selectedBrands = updatedBrands)
              },
              label = { Text(brand) },
            )
          }
        }
      }

      // In Stock Only
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(text = "Show In-Stock Only", style = MaterialTheme.typography.titleSmall)
        Switch(
          checked = workingFilter.onlyInStock,
          onCheckedChange = { workingFilter = workingFilter.copy(onlyInStock = it) },
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Text("Cancel")
        }
        Button(
          onClick = { onApply(workingFilter) },
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier.weight(1f).height(48.dp),
        ) {
          Text("Apply Filters")
        }
      }
    }
  }
}
