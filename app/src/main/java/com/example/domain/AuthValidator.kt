package com.example.domain

object AuthValidator {

  private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

  fun validateName(name: String): String? {
    val trimmed = name.trim()
    return when {
      trimmed.isEmpty() -> "Full name is required"
      trimmed.length < 2 -> "Name must be at least 2 characters"
      else -> null
    }
  }

  fun validateEmail(email: String): String? {
    val trimmed = email.trim()
    return when {
      trimmed.isEmpty() -> "Email address is required"
      !emailRegex.matches(trimmed) -> "Enter a valid email address"
      else -> null
    }
  }

  fun validatePassword(password: String): String? {
    return when {
      password.isEmpty() -> "Password is required"
      password.length < 6 -> "Password must be at least 6 characters"
      else -> null
    }
  }

  fun validateConfirmPassword(password: String, confirmPassword: String): String? {
    return when {
      confirmPassword.isEmpty() -> "Please confirm your password"
      password != confirmPassword -> "Passwords do not match"
      else -> null
    }
  }
}
