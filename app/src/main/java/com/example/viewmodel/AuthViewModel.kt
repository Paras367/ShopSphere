package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.AuthValidator
import com.example.model.User
import com.example.repository.AuthRepository
import com.example.repository.AuthResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthFormState(
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val infoMessage: String? = null,
  val nameError: String? = null,
  val emailError: String? = null,
  val passwordError: String? = null,
  val confirmPasswordError: String? = null,
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

  val currentUser: StateFlow<User?> =
    authRepository
      .observeCurrentUser()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null,
      )

  val hasCompletedWelcome: StateFlow<Boolean> =
    authRepository
      .observeHasCompletedWelcome()
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false,
      )

  private val _formState = MutableStateFlow(AuthFormState())
  val formState: StateFlow<AuthFormState> = _formState.asStateFlow()

  fun clearMessages() {
    _formState.value = AuthFormState()
  }

  fun login(email: String, password: String, onSuccess: () -> Unit) {
    val emailErr = AuthValidator.validateEmail(email)
    val passErr = AuthValidator.validatePassword(password)
    if (emailErr != null || passErr != null) {
      _formState.value = AuthFormState(emailError = emailErr, passwordError = passErr)
      return
    }

    viewModelScope.launch {
      _formState.value = AuthFormState(isLoading = true)
      when (val result = authRepository.login(email, password)) {
        is AuthResult.Success -> {
          _formState.value = AuthFormState()
          onSuccess()
        }
        is AuthResult.Error -> {
          _formState.value = AuthFormState(errorMessage = result.message)
        }
      }
    }
  }

  fun signUp(
    name: String,
    email: String,
    password: String,
    confirmPassword: String,
    onSuccess: () -> Unit,
  ) {
    val nameErr = AuthValidator.validateName(name)
    val emailErr = AuthValidator.validateEmail(email)
    val passErr = AuthValidator.validatePassword(password)
    val confirmErr = AuthValidator.validateConfirmPassword(password, confirmPassword)

    if (nameErr != null || emailErr != null || passErr != null || confirmErr != null) {
      _formState.value =
        AuthFormState(
          nameError = nameErr,
          emailError = emailErr,
          passwordError = passErr,
          confirmPasswordError = confirmErr,
        )
      return
    }

    viewModelScope.launch {
      _formState.value = AuthFormState(isLoading = true)
      when (val result = authRepository.signUp(name, email, password)) {
        is AuthResult.Success -> {
          _formState.value = AuthFormState()
          onSuccess()
        }
        is AuthResult.Error -> {
          _formState.value = AuthFormState(errorMessage = result.message)
        }
      }
    }
  }

  fun requestPasswordReset(email: String) {
    val emailErr = AuthValidator.validateEmail(email)
    if (emailErr != null) {
      _formState.value = AuthFormState(emailError = emailErr)
      return
    }
    viewModelScope.launch {
      _formState.value = AuthFormState(isLoading = true)
      val result = authRepository.requestPasswordReset(email)
      _formState.value =
        result.fold(
          onSuccess = { msg -> AuthFormState(infoMessage = msg) },
          onFailure = { err -> AuthFormState(errorMessage = err.message) },
        )
    }
  }

  fun updateProfile(name: String, phone: String, onSuccess: () -> Unit) {
    val nameErr = AuthValidator.validateName(name)
    if (nameErr != null) {
      _formState.value = AuthFormState(nameError = nameErr)
      return
    }
    viewModelScope.launch {
      _formState.value = AuthFormState(isLoading = true)
      val result = authRepository.updateProfile(name, phone)
      result.fold(
        onSuccess = {
          _formState.value = AuthFormState(infoMessage = "Profile updated")
          onSuccess()
        },
        onFailure = { err ->
          _formState.value = AuthFormState(errorMessage = err.message ?: "Update failed")
        },
      )
    }
  }

  fun continueAsGuest(onComplete: () -> Unit) {
    viewModelScope.launch {
      authRepository.continueAsGuest()
      onComplete()
    }
  }

  fun logout(onComplete: () -> Unit) {
    viewModelScope.launch {
      authRepository.logout()
      onComplete()
    }
  }
}
