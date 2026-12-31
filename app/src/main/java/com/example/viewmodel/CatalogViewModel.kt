package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductFilter
import com.example.model.ProductSectionTag
import com.example.model.SortOption
import com.example.repository.CartRepository
import com.example.repository.ProductRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CatalogUiState(
  val products: List<Product> = emptyList(),
  val allBrands: List<String> = emptyList(),
  val filter: ProductFilter = ProductFilter(),
  val sortOption: SortOption = SortOption.POPULARITY,
  val isGridView: Boolean = true,
  val searchQuery: String = "",
  val wishlistIds: Set<String> = emptySet(),
  val activeFilterCount: Int = 0,
)

class CatalogViewModel(
  private val productRepository: ProductRepository,
  private val cartRepository: CartRepository,
  private val wishlistRepository: WishlistRepository,
) : ViewModel() {

  private val filterState = MutableStateFlow(ProductFilter())
  private val sortState = MutableStateFlow(SortOption.POPULARITY)
  private val gridViewState = MutableStateFlow(true)
  private val queryState = MutableStateFlow("")

  val uiState: StateFlow<CatalogUiState> =
    combine(
        filterState,
        sortState,
        gridViewState,
        queryState,
        wishlistRepository.observeWishlistIds().catch { error ->
          if (com.example.data.remote.isPureCancellation(error)) throw error
          emit(emptySet())
        },
      ) { filter, sort, isGrid, query, wishlistIds ->
        val items = productRepository.filterAndSortProducts(query, filter, sort)
        val filterCount =
          listOfNotNull(
              filter.category,
              if (filter.minPrice > 0 || filter.maxPrice < 50000) true else null,
              if (filter.minRating > 0.0) true else null,
              if (filter.selectedBrands.isNotEmpty()) true else null,
              if (filter.onlyInStock) true else null,
            )
            .size

        CatalogUiState(
          products = items,
          allBrands = productRepository.getAllBrands(),
          filter = filter,
          sortOption = sort,
          isGridView = isGrid,
          searchQuery = query,
          wishlistIds = wishlistIds,
          activeFilterCount = filterCount,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CatalogUiState(allBrands = productRepository.getAllBrands()),
      )

  fun applyInitialContext(categoryName: String?, sectionName: String?) {
    val category = ProductCategory.fromName(categoryName)
    val section =
      sectionName?.let { name -> ProductSectionTag.entries.firstOrNull { it.name == name } }
    filterState.value = ProductFilter(category = category, sectionTag = section)
  }

  fun setCategory(category: ProductCategory?) {
    filterState.value = filterState.value.copy(category = category, sectionTag = null)
  }

  fun setSortOption(option: SortOption) {
    sortState.value = option
  }

  fun toggleLayoutMode() {
    gridViewState.value = !gridViewState.value
  }

  fun updateFilter(updated: ProductFilter) {
    filterState.value = updated
  }

  fun clearFilters() {
    filterState.value = ProductFilter()
    queryState.value = ""
  }

  fun updateSearchQuery(query: String) {
    queryState.value = query
  }

  fun toggleWishlist(productId: String) {
    viewModelScope.launch { wishlistRepository.toggleWishlist(productId) }
  }

  fun addToCart(product: Product) {
    viewModelScope.launch { cartRepository.addToCart(product) }
  }
}
