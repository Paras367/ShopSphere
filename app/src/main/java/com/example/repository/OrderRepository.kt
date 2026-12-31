package com.example.repository

import com.example.data.remote.AddressDoc
import com.example.data.remote.OperationType
import com.example.data.remote.OrderDoc
import com.example.data.remote.handleFirestoreError
import com.example.data.remote.isPureCancellation
import com.example.data.sample.SampleCatalogData
import com.example.model.Address
import com.example.model.CartItem
import com.example.model.CartSummary
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.PaymentMethod
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class OrderRepository(
  private val db: FirebaseFirestore,
) {

  private val auth = Firebase.auth

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing orders.")

  private fun ordersCollection(uid: String) =
    db.collection("users").document(uid).collection("orders")

  private fun addressesCollection(uid: String) =
    db.collection("users").document(uid).collection("addresses")

  fun observeOrders(): Flow<List<Order>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$uid/orders"
    emitAll(
      ordersCollection(uid)
        .orderBy("createdAt", Query.Direction.DESCENDING)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              OrderDoc::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .map { it.toDomain() }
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

  suspend fun getOrderById(orderId: String): Result<Order?> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders/$orderId"
    return try {
      val uid = requireUserId()
      val docRef = ordersCollection(uid).document(orderId)
      docPath = docRef.path
      val snapshot = docRef.get().await()
      val doc =
        snapshot.toObject(
          OrderDoc::class.java,
          DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
        )
      Result.success(doc?.toDomain())
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.GET, docPath)
      Result.failure(e)
    }
  }

  suspend fun placeOrder(
    cartItems: List<CartItem>,
    summary: CartSummary,
    address: Address,
    paymentMethod: PaymentMethod,
  ): Result<Order> {
    if (cartItems.isEmpty()) {
      return Result.failure(IllegalArgumentException("Cart is empty"))
    }
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/orders"
    return try {
      val uid = requireUserId()
      val now = System.currentTimeMillis()
      val orderNumber = "SS-${now.toString().takeLast(5)}-${Random.nextInt(100, 999)}"
      val formattedDate =
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(now)).take(60)
      val addressSummary =
        "${address.fullName} • ${address.street}, ${address.city}, ${address.state} - ${address.postalCode} (${address.phone})"
          .take(400)

      val itemMaps =
        cartItems.take(50).map { cart ->
          mapOf(
            "productId" to cart.product.id.take(80),
            "productName" to cart.product.name.take(120),
            "brand" to cart.product.brand.take(60),
            "imageUrl" to cart.product.imageUrl.take(500),
            "unitPrice" to cart.product.currentPrice.coerceAtLeast(0),
            "quantity" to cart.quantity.coerceIn(1, 99),
            "selectedColor" to cart.selectedColor.take(60),
            "selectedSize" to cart.selectedSize.take(40),
          )
        }

      val docRef = ordersCollection(uid).document(orderNumber)
      docPath = docRef.path
      val payload =
        mapOf(
          "userId" to uid,
          "formattedDate" to formattedDate,
          "items" to itemMaps,
          "addressSummary" to addressSummary,
          "paymentMethod" to paymentMethod.name,
          "subtotal" to summary.subtotalOriginal.coerceIn(0, 10_000_000),
          "discount" to summary.discountSavings.coerceIn(0, 10_000_000),
          "deliveryCharge" to summary.deliveryCharge.coerceIn(0, 10_000),
          "totalAmount" to summary.finalTotal.coerceIn(0, 10_000_000),
          "status" to OrderStatus.CONFIRMED.name,
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
      docRef.set(payload).await()

      val created =
        docRef
          .get()
          .await()
          .toObject(
            OrderDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
          ?.toDomain()
          ?: return Result.failure(IllegalStateException("Order saved but could not be reloaded"))
      Result.success(created)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  fun observeAddresses(): Flow<List<Address>> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      emit(emptyList())
      return@flow
    }
    val path = "users/$uid/addresses"
    emitAll(
      addressesCollection(uid)
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(
              AddressDoc::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
            .sortedWith(
              compareByDescending<AddressDoc> { it.defaultAddress }
                .thenByDescending { it.createdAt?.toDate()?.time ?: 0L }
            )
            .map { it.toDomain() }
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

  suspend fun ensureDefaultAddressesSeeded(): Result<Unit> {
    val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/addresses"
    return try {
      val uid = requireUserId()
      val existing = addressesCollection(uid).limit(1).get().await()
      if (existing.isEmpty) {
        val batch = db.batch()
        SampleCatalogData.defaultAddresses.forEach { address ->
          val docRef = addressesCollection(uid).document(sanitizeId(address.id))
          batch.set(
            docRef,
            mapOf(
              "userId" to uid,
              "fullName" to address.fullName.take(100),
              "phone" to address.phone.take(30),
              "street" to address.street.take(200),
              "city" to address.city.take(80),
              "state" to address.state.take(80),
              "postalCode" to address.postalCode.take(20),
              "label" to address.label.take(40),
              "defaultAddress" to address.isDefault,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
        batch.commit().await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, path)
      Result.failure(e)
    }
  }

  suspend fun saveAddress(address: Address): Result<Unit> {
    val safeId = sanitizeId(address.id)
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/addresses/$safeId"
    return try {
      val uid = requireUserId()
      val docRef = addressesCollection(uid).document(safeId)
      docPath = docRef.path

      val fullName = address.fullName.trim().take(100)
      val phone = address.phone.trim().take(30)
      val street = address.street.trim().take(200)
      val city = address.city.trim().take(80)
      val state = address.state.trim().take(80).ifBlank { "Karnataka" }
      val postalCode = address.postalCode.trim().take(20)
      val label = address.label.trim().take(40).ifBlank { "Home" }

      require(
        fullName.isNotEmpty() &&
          phone.isNotEmpty() &&
          street.isNotEmpty() &&
          city.isNotEmpty() &&
          postalCode.isNotEmpty()
      ) {
        "All required address fields must be filled"
      }

      val batch = db.batch()
      if (address.isDefault) {
        val currentAddresses = addressesCollection(uid).get().await()
        currentAddresses.documents.forEach { doc ->
          if (doc.id != safeId && doc.getBoolean("defaultAddress") == true) {
            batch.update(
              doc.reference,
              mapOf("defaultAddress" to false, "updatedAt" to FieldValue.serverTimestamp()),
            )
          }
        }
      }

      val existing = docRef.get().await()
      if (existing.exists()) {
        batch.update(
          docRef,
          mapOf(
            "fullName" to fullName,
            "phone" to phone,
            "street" to street,
            "city" to city,
            "state" to state,
            "postalCode" to postalCode,
            "label" to label,
            "defaultAddress" to address.isDefault,
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      } else {
        batch.set(
          docRef,
          mapOf(
            "userId" to uid,
            "fullName" to fullName,
            "phone" to phone,
            "street" to street,
            "city" to city,
            "state" to state,
            "postalCode" to postalCode,
            "label" to label,
            "defaultAddress" to address.isDefault,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          ),
        )
      }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun setDefaultAddress(addressId: String): Result<Unit> {
    val path = "users/${auth.currentUser?.uid ?: "unauthenticated"}/addresses"
    return try {
      val uid = requireUserId()
      val docs = addressesCollection(uid).get().await()
      val batch = db.batch()
      docs.documents.forEach { doc ->
        val shouldBeDefault = doc.id == addressId
        if (doc.getBoolean("defaultAddress") != shouldBeDefault) {
          batch.update(
            doc.reference,
            mapOf(
              "defaultAddress" to shouldBeDefault,
              "updatedAt" to FieldValue.serverTimestamp(),
            ),
          )
        }
      }
      batch.commit().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, path)
      Result.failure(e)
    }
  }

  suspend fun deleteAddress(addressId: String): Result<Unit> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/addresses/$addressId"
    return try {
      val uid = requireUserId()
      val docRef = addressesCollection(uid).document(addressId)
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

  private fun sanitizeId(raw: String): String =
    raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").ifBlank { "addr_${System.currentTimeMillis()}" }.take(128)
}
