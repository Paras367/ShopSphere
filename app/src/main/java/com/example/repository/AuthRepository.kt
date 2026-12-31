package com.example.repository

import com.example.data.local.ShopSpherePreferences
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.model.User
import java.security.MessageDigest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

sealed interface AuthResult {
  data class Success(val user: User) : AuthResult

  data class Error(val message: String) : AuthResult
}

/**
 * Contract for authentication operations.
 * Designed so the demo implementation can be replaced with Firebase Authentication cleanly.
 */
interface AuthRepository {
  fun observeCurrentUser(): Flow<User?>

  fun observeHasCompletedWelcome(): Flow<Boolean>

  suspend fun ensureDemoAccountSeeded()

  suspend fun login(email: String, password: String): AuthResult

  suspend fun signUp(name: String, email: String, password: String): AuthResult

  suspend fun requestPasswordReset(email: String): Result<String>

  suspend fun updateProfile(name: String, phone: String): Result<User>

  suspend fun continueAsGuest()

  suspend fun logout()
}

class DemoAuthRepository(
  private val userDao: UserDao,
  private val preferences: ShopSpherePreferences,
) : AuthRepository {

  @OptIn(ExperimentalCoroutinesApi::class)
  override fun observeCurrentUser(): Flow<User?> =
    preferences.loggedInEmail.flatMapLatest { email ->
      if (email.isNullOrBlank()) {
        flowOf(null)
      } else {
        userDao.observeByEmail(email).map { entity -> entity?.toDomain() }
      }
    }

  override fun observeHasCompletedWelcome(): Flow<Boolean> = preferences.hasCompletedWelcome

  override suspend fun ensureDemoAccountSeeded() {
    val demoEmail = "demo@shopsphere.app"
    if (userDao.findByEmail(demoEmail) == null) {
      userDao.upsertUser(
        UserEntity(
          email = demoEmail,
          id = "user_demo_1",
          name = "Aarav Sharma",
          passwordHash = hashPassword("Shop@123"),
          phone = "+91 98765 43210",
          memberSince = "Member since 2025",
        )
      )
    }
  }

  override suspend fun login(email: String, password: String): AuthResult {
    ensureDemoAccountSeeded()
    val normalizedEmail = email.trim().lowercase()
    val entity =
      userDao.findByEmail(normalizedEmail)
        ?: return AuthResult.Error("No demo account found for $normalizedEmail")
    if (entity.passwordHash != hashPassword(password)) {
      return AuthResult.Error("Incorrect password. Tip: Demo password is Shop@123")
    }
    preferences.setLoggedInEmail(entity.email)
    return AuthResult.Success(entity.toDomain())
  }

  override suspend fun signUp(name: String, email: String, password: String): AuthResult {
    val normalizedEmail = email.trim().lowercase()
    if (userDao.findByEmail(normalizedEmail) != null) {
      return AuthResult.Error("An account with this email already exists")
    }
    val entity =
      UserEntity(
        email = normalizedEmail,
        id = "user_${System.currentTimeMillis()}",
        name = name.trim(),
        passwordHash = hashPassword(password),
        phone = "+91 98765 43210",
        memberSince = "Member since 2026",
      )
    userDao.upsertUser(entity)
    preferences.setLoggedInEmail(entity.email)
    return AuthResult.Success(entity.toDomain())
  }

  override suspend fun requestPasswordReset(email: String): Result<String> {
    ensureDemoAccountSeeded()
    val normalizedEmail = email.trim().lowercase()
    val existing = userDao.findByEmail(normalizedEmail)
    return if (existing != null) {
      Result.success(
        "Demo mode: A password reset confirmation has been simulated for $normalizedEmail."
      )
    } else {
      Result.failure(IllegalArgumentException("No account found with $normalizedEmail"))
    }
  }

  override suspend fun updateProfile(name: String, phone: String): Result<User> {
    val activeEmail =
      preferences.loggedInEmail.firstOrNull()
        ?: return Result.failure(IllegalStateException("Please sign in to edit your profile"))
    val existing =
      userDao.findByEmail(activeEmail)
        ?: return Result.failure(IllegalStateException("Account not found"))
    val updated = existing.copy(name = name.trim(), phone = phone.trim())
    userDao.upsertUser(updated)
    return Result.success(updated.toDomain())
  }

  override suspend fun continueAsGuest() {
    preferences.setHasCompletedWelcome(true)
  }

  override suspend fun logout() {
    preferences.setLoggedInEmail(null)
  }

  private fun UserEntity.toDomain(): User =
    User(id = id, name = name, email = email, phone = phone, memberSince = memberSince)

  private fun hashPassword(raw: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray())
    return digest.joinToString("") { "%02x".format(it) }
  }
}
