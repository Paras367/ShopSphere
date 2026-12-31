package com.example.repository

import com.example.data.local.WishlistDao
import com.example.data.local.WishlistEntity
import com.example.data.remote.OperationType
import com.example.data.remote.WishlistItemDoc
import com.example.data.remote.handleFirestoreError
import com.example.data.remote.isPureCancellation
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

class WishlistRepository(
  private val db: FirebaseFirestore,
  private val productRepository: ProductRepository,
  private val wishlistDao: WishlistDao,
) {

  private val auth = Firebase.auth

  private fun wishlistCollection(uid: String) =
    db.collection("users").document(uid).collection("wishlist")

  fun observeWishlistIds(): Flow<Set<String>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      emitAll(wishlistDao.observeWishlist().map { list -> list.map { it.productId }.toSet() })
      return@flow
    }
    val path = "users/$uid/wishlist"
    emitAll(
      wishlistCollection(uid)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              WishlistItemDoc::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .map { it.productId.ifBlank { it.id } }
            .toSet()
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

  fun observeWishlistProducts(): Flow<List<Product>> =
    observeWishlistIds().map { ids ->
      ids.mapNotNull { id -> productRepository.getProductById(id) }
    }

  suspend fun toggleWishlist(productId: String): Result<Boolean> {
    val safeId = productId.trim().take(80)
    require(safeId.isNotEmpty()) { "Product ID must not be blank" }

    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      return try {
        val exists = wishlistDao.isWishlisted(safeId)
        if (exists) {
          wishlistDao.removeFromWishlist(safeId)
          Result.success(false)
        } else {
          wishlistDao.addToWishlist(
            WishlistEntity(productId = safeId, addedAtMillis = System.currentTimeMillis())
          )
          Result.success(true)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

    var docPath = "users/$uid/wishlist/$safeId"
    return try {
      val docRef = wishlistCollection(uid).document(safeId)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (existing.exists()) {
        docRef.delete().await()
        Result.success(false)
      } else {
        docRef
          .set(
            mapOf(
              "userId" to uid,
              "productId" to safeId,
              "createdAt" to FieldValue.serverTimestamp(),
            )
          )
          .await()
        Result.success(true)
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun removeFromWishlist(productId: String): Result<Unit> {
    val safeId = productId.trim().take(80)
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      return try {
        wishlistDao.removeFromWishlist(safeId)
        Result.success(Unit)
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        Result.failure(e)
      }
    }

    var docPath = "users/$uid/wishlist/$safeId"
    return try {
      val docRef = wishlistCollection(uid).document(safeId)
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
}
