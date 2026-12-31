package com.example.repository

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.remote.CartItemDoc
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.example.data.remote.isPureCancellation
import com.example.model.CartItem
import com.example.model.Product
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CartRepository(
  private val db: FirebaseFirestore,
  private val productRepository: ProductRepository,
  private val cartDao: CartDao,
) {

  private val auth = Firebase.auth

  private fun cartCollection(uid: String) =
    db.collection("users").document(uid).collection("cartItems")

  fun observeCartItems(): Flow<List<CartItem>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      emitAll(
        cartDao.observeCartItems().map { entities ->
          entities.mapNotNull { entity ->
            val product = productRepository.getProductById(entity.productId) ?: return@mapNotNull null
            CartItem(
              cartKey = entity.cartKey,
              product = product,
              quantity = entity.quantity.coerceIn(1, 99),
              selectedColor = entity.selectedColor,
              selectedSize = entity.selectedSize,
            )
          }
        }
      )
      return@flow
    }
    val path = "users/$uid/cartItems"
    emitAll(
      cartCollection(uid)
        .snapshots()
        .map { snapshot ->
          val docs =
            snapshot.toObjects(
              CartItemDoc::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          docs
            .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            .mapNotNull { doc ->
              val product = productRepository.getProductById(doc.productId) ?: return@mapNotNull null
              CartItem(
                cartKey = doc.id,
                product = product,
                quantity = doc.quantity.toInt().coerceIn(1, 99),
                selectedColor = doc.selectedColor,
                selectedSize = doc.selectedSize,
              )
            }
        }
        .catch { error ->
          val firestoreError =
            generateSequence(error) { it.cause }
              .filterIsInstance<FirebaseFirestoreException>()
              .firstOrNull()
          if (isPureCancellation(error)) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  fun observeTotalItemCount(): Flow<Int> =
    observeCartItems().map { items -> items.sumOf { it.quantity } }

  suspend fun addToCart(
    product: Product,
    quantity: Int = 1,
    selectedColor: String = product.availableColors.firstOrNull().orEmpty(),
    selectedSize: String = product.availableSizes.firstOrNull().orEmpty(),
  ): Result<Unit> {
    if (!product.inStock) return Result.success(Unit)
    val safeColor = selectedColor.trim().take(60)
    val safeSize = selectedSize.trim().take(40)
    val key = buildCartKey(product.id, safeColor, safeSize)
    val maxQty = product.stockCount.coerceIn(1, 99)

    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      return try {
        val existing = cartDao.getCartItem(key)
        val updatedQty = ((existing?.quantity ?: 0) + quantity).coerceIn(1, maxQty)
        cartDao.upsertCartItem(
          CartItemEntity(
            cartKey = key,
            productId = product.id,
            quantity = updatedQty,
            selectedColor = safeColor,
            selectedSize = safeSize,
            addedAtMillis = existing?.addedAtMillis ?: System.currentTimeMillis(),
          )
        )
        Result.success(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

    var docPath = "users/$uid/cartItems/$key"
    return try {
      val docRef = cartCollection(uid).document(key)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (existing.exists()) {
        val currentQty = (existing.getLong("quantity") ?: 0L).toInt()
        val updatedQty = (currentQty + quantity).coerceIn(1, maxQty)
        docRef
          .update(
            mapOf(
              "quantity" to updatedQty,
              "updatedAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
      } else {
        val payload =
          mapOf(
            "userId" to uid,
            "productId" to product.id.take(80),
            "quantity" to quantity.coerceIn(1, maxQty),
            "selectedColor" to safeColor,
            "selectedSize" to safeSize,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateQuantity(cartKey: String, newQuantity: Int): Result<Unit> {
    if (newQuantity <= 0) {
      return removeFromCart(cartKey)
    }
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      return try {
        val existing = cartDao.getCartItem(cartKey) ?: return Result.success(Unit)
        val maxStock =
          (productRepository.getProductById(existing.productId)?.stockCount ?: 20).coerceIn(1, 99)
        cartDao.upsertCartItem(existing.copy(quantity = newQuantity.coerceIn(1, maxStock)))
        Result.success(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

    var docPath = "users/$uid/cartItems/$cartKey"
    return try {
      val docRef = cartCollection(uid).document(cartKey)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (!existing.exists()) return Result.success(Unit)
      val productId = existing.getString("productId").orEmpty()
      val maxStock = (productRepository.getProductById(productId)?.stockCount ?: 20).coerceIn(1, 99)
      docRef
        .update(
          mapOf(
            "quantity" to newQuantity.coerceIn(1, maxStock),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun removeFromCart(cartKey: String): Result<Unit> {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      return try {
        cartDao.deleteCartItem(cartKey)
        Result.success(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

    var docPath = "users/$uid/cartItems/$cartKey"
    return try {
      val docRef = cartCollection(uid).document(cartKey)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun clearCart(): Result<Unit> {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      return try {
        cartDao.clearCart()
        Result.success(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

    val path = "users/$uid/cartItems"
    return try {
      val snapshot = cartCollection(uid).get().await()
      if (!snapshot.isEmpty) {
        val batch = db.batch()
        snapshot.documents.forEach { batch.delete(it.reference) }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, path)
      Result.failure(e)
    }
  }

  private fun buildCartKey(productId: String, color: String, size: String): String {
    val sanitize = Regex("[^a-zA-Z0-9_\\-]")
    val cleanId = productId.replace(sanitize, "_").ifBlank { "item" }
    val cleanColor = color.ifBlank { "default" }.replace(sanitize, "_").take(30)
    val cleanSize = size.ifBlank { "default" }.replace(sanitize, "_").take(20)
    return "${cleanId}__${cleanColor}__${cleanSize}".take(128)
  }
}
