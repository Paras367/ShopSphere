package com.example.repository

import com.example.data.local.RecentlyViewedDao
import com.example.data.local.RecentlyViewedEntity
import com.example.data.sample.SampleCatalogData
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductFilter
import com.example.model.ProductSectionTag
import com.example.model.PromoBanner
import com.example.model.SortOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepository(private val recentlyViewedDao: RecentlyViewedDao) {

  fun getAllProducts(): List<Product> = SampleCatalogData.products

  fun getProductById(productId: String): Product? =
    SampleCatalogData.products.firstOrNull { it.id == productId }

  fun getPromoBanners(): List<PromoBanner> = SampleCatalogData.promoBanners

  fun getDeliveryLocations(): List<String> = SampleCatalogData.deliveryLocations

  fun getAllBrands(): List<String> = SampleCatalogData.allBrands

  fun getProductsByTag(tag: ProductSectionTag): List<Product> =
    SampleCatalogData.products.filter { tag in it.tags }

  fun getSimilarProducts(product: Product, limit: Int = 6): List<Product> =
    SampleCatalogData.products
      .filter { it.id != product.id }
      .sortedByDescending { candidate ->
        (if (candidate.category == product.category) 100 else 0) +
          (if (candidate.brand == product.brand) 25 else 0) +
          candidate.popularityScore
      }
      .take(limit)

  fun filterAndSortProducts(
    query: String,
    filter: ProductFilter,
    sortOption: SortOption,
  ): List<Product> {
    val normalizedQuery = query.trim().lowercase()
    val filtered =
      SampleCatalogData.products.filter { product ->
        val matchesQuery =
          normalizedQuery.isEmpty() ||
            product.name.lowercase().contains(normalizedQuery) ||
            product.brand.lowercase().contains(normalizedQuery) ||
            product.category.displayName.lowercase().contains(normalizedQuery) ||
            product.description.lowercase().contains(normalizedQuery)

        val matchesCategory = filter.category == null || product.category == filter.category
        val matchesPrice = product.currentPrice in filter.minPrice..filter.maxPrice
        val matchesRating = product.rating >= filter.minRating
        val matchesBrand =
          filter.selectedBrands.isEmpty() || product.brand in filter.selectedBrands
        val matchesStock = !filter.onlyInStock || product.inStock
        val matchesSection = filter.sectionTag == null || filter.sectionTag in product.tags

        matchesQuery &&
          matchesCategory &&
          matchesPrice &&
          matchesRating &&
          matchesBrand &&
          matchesStock &&
          matchesSection
      }

    return when (sortOption) {
      SortOption.POPULARITY -> filtered.sortedByDescending { it.popularityScore }
      SortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.currentPrice }
      SortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.currentPrice }
      SortOption.RATING -> filtered.sortedByDescending { it.rating }
      SortOption.DISCOUNT -> filtered.sortedByDescending { it.discountPercent }
    }
  }

  fun observeRecentlyViewed(): Flow<List<Product>> =
    recentlyViewedDao.observeRecentlyViewed().map { entries ->
      entries.mapNotNull { entity -> getProductById(entity.productId) }
    }

  suspend fun recordProductView(productId: String) {
    if (getProductById(productId) != null) {
      recentlyViewedDao.recordView(
        RecentlyViewedEntity(productId = productId, viewedAtMillis = System.currentTimeMillis())
      )
    }
  }

  fun getProductsCountByCategory(category: ProductCategory): Int =
    SampleCatalogData.products.count { it.category == category }
}
