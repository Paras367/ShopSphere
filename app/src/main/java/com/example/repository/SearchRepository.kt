package com.example.repository

import com.example.data.local.RecentSearchEntity
import com.example.data.local.SearchDao
import com.example.data.sample.SampleCatalogData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SearchRepository(private val searchDao: SearchDao) {

  fun observeRecentSearches(): Flow<List<String>> =
    searchDao.observeRecentSearches().map { list -> list.map { it.query } }

  suspend fun saveSearchQuery(query: String) {
    val trimmed = query.trim()
    if (trimmed.isNotEmpty()) {
      searchDao.insertSearch(
        RecentSearchEntity(query = trimmed, searchedAtMillis = System.currentTimeMillis())
      )
    }
  }

  suspend fun removeSearchQuery(query: String) {
    searchDao.deleteSearch(query)
  }

  suspend fun clearRecentSearches() {
    searchDao.clearSearches()
  }

  fun getSuggestions(query: String): List<String> {
    val normalized = query.trim().lowercase()
    if (normalized.isEmpty()) {
      return listOf(
        "Headphones",
        "Running Sneakers",
        "Vitamin C Serum",
        "Backpack",
        "Smartwatch",
        "Merino Sweater",
      )
    }
    val productNames =
      SampleCatalogData.products
        .filter {
          it.name.lowercase().contains(normalized) ||
            it.brand.lowercase().contains(normalized) ||
            it.category.displayName.lowercase().contains(normalized)
        }
        .map { it.name }
    val brands =
      SampleCatalogData.allBrands.filter { it.lowercase().contains(normalized) }
    return (brands + productNames).distinct().take(7)
  }
}
