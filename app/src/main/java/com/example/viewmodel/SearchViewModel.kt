package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductFilter
import com.example.model.SortOption
import com.example.repository.CartRepository
import com.example.repository.ProductRepository
import com.example.repository.SearchRepository
import com.example.repository.WishlistRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SearchUiState(
  val query: String = "",
  val selectedCategory: ProductCategory? = null,
  val suggestions: List<String> = emptyList(),
  val recentSearches: List<String> = emptyList(),
  val results: List<Product> = emptyList(),
  val hasSubmittedSearch: Boolean = false,
  val wishlistIds: Set<String> = emptySet(),
)

class SearchViewModel(
  private val productRepository: ProductRepository,
  private val searchRepository: SearchRepository,
  private val cartRepository: CartRepository,
  private val wishlistRepository: WishlistRepository,
) : ViewModel() {

  private val queryState = MutableStateFlow("")
  private val categoryState = MutableStateFlow<ProductCategory?>(null)
  private val submittedState = MutableStateFlow(false)

  val uiState: StateFlow<SearchUiState> =
    combine(
        queryState,
        categoryState,
        submittedState,
        searchRepository.observeRecentSearches(),
        wishlistRepository.observeWishlistIds().catch { error ->
          if (com.example.data.remote.isPureCancellation(error)) throw error
          emit(emptySet())
        },
      ) { query, category, hasSubmitted, recents, wishlistIds ->
        val suggestions = searchRepository.getSuggestions(query)
        val showResults = hasSubmitted || query.isNotBlank() || category != null
        val results =
          if (showResults) {
            productRepository.filterAndSortProducts(
              query = query,
              filter = ProductFilter(category = category),
              sortOption = SortOption.POPULARITY,
            )
          } else {
            emptyList()
          }
        SearchUiState(
          query = query,
          selectedCategory = category,
          suggestions = suggestions,
          recentSearches = recents,
          results = results,
          hasSubmittedSearch = showResults,
          wishlistIds = wishlistIds,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SearchUiState(suggestions = searchRepository.getSuggestions("")),
      )

  fun onQueryChange(newQuery: String) {
    queryState.value = newQuery
    if (newQuery.isBlank() && categoryState.value == null) {
      submittedState.value = false
    }
  }

  fun onSelectCategory(category: ProductCategory?) {
    categoryState.value = category
    if (category != null) {
      submittedState.value = true
    }
  }

  fun submitSearch(queryOverride: String? = null) {
    val finalQuery = (queryOverride ?: queryState.value).trim()
    queryState.value = finalQuery
    submittedState.value = true
    if (finalQuery.isNotEmpty()) {
      viewModelScope.launch { searchRepository.saveSearchQuery(finalQuery) }
    }
  }

  fun removeRecentSearch(query: String) {
    viewModelScope.launch { searchRepository.removeSearchQuery(query) }
  }

  fun clearRecentSearches() {
    viewModelScope.launch { searchRepository.clearRecentSearches() }
  }

  fun toggleWishlist(productId: String) {
    viewModelScope.launch { wishlistRepository.toggleWishlist(productId) }
  }

  fun addToCart(product: Product) {
    viewModelScope.launch { cartRepository.addToCart(product) }
  }
}
