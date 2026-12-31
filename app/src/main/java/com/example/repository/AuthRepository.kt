package com.example.repository

import com.example.data.remote.OperationType
import com.example.data.remote.UserProfileDoc
import com.example.data.remote.handleFirestoreError
import com.example.data.remote.isPureCancellation
import com.example.model.User
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.util.Calendar
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

interface AuthRepository {
  fun observeCurrentUser(): Flow<User?>

  suspend fun ensureUserProfileExists(): Result<User>

  suspend fun updateProfile(name: String, phone: String): Result<User>
}

class FirebaseUserRepository(
  private val db: FirebaseFirestore,
) : AuthRepository {

  private val auth = Firebase.auth

  private fun requireUserId(): String =
    auth.currentUser?.uid
      ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

  override fun observeCurrentUser(): Flow<User?> = flow {
    val uid = auth.currentUser?.uid
    if (uid.isNullOrBlank()) {
      emit(null)
      return@flow
    }
    val path = "users/$uid"
    emitAll(
      db.collection("users")
        .document(uid)
        .snapshots()
        .map { snapshot ->
          val doc =
            snapshot.toObject(
              UserProfileDoc::class.java,
              DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
            )
          doc?.toDomain()
            ?: auth.currentUser?.let { firebaseUser ->
              User(
                id = firebaseUser.uid,
                name = firebaseUser.displayName?.ifBlank { null } ?: "ShopSphere Member",
                email = firebaseUser.email.orEmpty(),
                phone = firebaseUser.phoneNumber.orEmpty(),
                memberSince = "Member since ${currentYear()}",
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
            handleFirestoreError(exceptionToLog, OperationType.GET, path)
          }
          throw error
        }
    )
  }

  override suspend fun ensureUserProfileExists(): Result<User> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val firebaseUser =
        auth.currentUser
          ?: return Result.failure(IllegalStateException("Not signed in"))
      val uid = firebaseUser.uid
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (existing.exists()) {
        val doc =
          existing.toObject(
            UserProfileDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
        Result.success(
          doc?.toDomain()
            ?: User(
              id = uid,
              name = firebaseUser.displayName?.ifBlank { null } ?: "ShopSphere Member",
              email = firebaseUser.email.orEmpty(),
              phone = firebaseUser.phoneNumber.orEmpty(),
              memberSince = "Member since ${currentYear()}",
            )
        )
      } else {
        val displayName =
          firebaseUser.displayName?.trim()?.take(100)?.ifBlank { null } ?: "ShopSphere Member"
        val email =
          firebaseUser.email?.trim()?.take(150)?.ifBlank { null } ?: "$uid@shopsphere.user"
        val phone = firebaseUser.phoneNumber?.trim()?.take(30).orEmpty()
        val photoUrl = firebaseUser.photoUrl?.toString()?.take(500)
        val memberSince = "Member since ${currentYear()}"

        val payload =
          mapOf(
              "userId" to uid,
              "name" to displayName,
              "email" to email,
              "phone" to phone,
              "photoUrl" to photoUrl,
              "memberSince" to memberSince,
              "createdAt" to FieldValue.serverTimestamp(),
              "updatedAt" to FieldValue.serverTimestamp(),
            )
            .filterValues { it != null }

        docRef.set(payload).await()
        Result.success(
          User(
            id = uid,
            name = displayName,
            email = email,
            phone = phone,
            memberSince = memberSince,
          )
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  override suspend fun updateProfile(name: String, phone: String): Result<User> {
    var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
    return try {
      val uid = requireUserId()
      val trimmedName = name.trim().take(100)
      val trimmedPhone = phone.trim().take(30)
      if (trimmedName.isEmpty()) {
        return Result.failure(IllegalArgumentException("Name cannot be empty"))
      }
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (!existing.exists()) {
        ensureUserProfileExists().getOrElse { return Result.failure(it) }
      }
      docRef
        .update(
          mapOf(
            "name" to trimmedName,
            "phone" to trimmedPhone,
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        )
        .await()
      val refreshed =
        docRef
          .get()
          .await()
          .toObject(
            UserProfileDoc::class.java,
            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
          )
      Result.success(
        refreshed?.toDomain()
          ?: User(
            id = uid,
            name = trimmedName,
            email = auth.currentUser?.email.orEmpty(),
            phone = trimmedPhone,
            memberSince = "Member since ${currentYear()}",
          )
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  private fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)
}
