package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.extractFirestoreRootError
import com.example.data.remote.isPureCancellation
import com.example.domain.AuthValidator
import com.example.model.User
import com.example.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthFormState(
  val isLoading: Boolean = false,
  val errorMessage: String? = null,
  val infoMessage: String? = null,
  val nameError: String? = null,
)

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

  private val _formState = MutableStateFlow(AuthFormState())
  val formState: StateFlow<AuthFormState> = _formState.asStateFlow()

  val currentUser: StateFlow<User?> =
    authRepository
      .observeCurrentUser()
      .catch { error ->
        if (isPureCancellation(error)) throw error
        val root = extractFirestoreRootError(error)
        _formState.value =
          _formState.value.copy(
            errorMessage = root.localizedMessage ?: "Failed to load user profile"
          )
        emit(null)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null,
      )

  fun clearMessages() {
    _formState.value = AuthFormState()
  }

  fun syncUserProfile() {
    viewModelScope.launch {
      authRepository.ensureUserProfileExists().onFailure { err ->
        _formState.value =
          _formState.value.copy(
            errorMessage = err.localizedMessage ?: "Unable to sync profile"
          )
      }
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
      authRepository
        .updateProfile(name, phone)
        .fold(
          onSuccess = {
            _formState.value = AuthFormState(infoMessage = "Profile updated")
            onSuccess()
          },
          onFailure = { err ->
            _formState.value =
              AuthFormState(errorMessage = err.localizedMessage ?: "Profile update failed")
          },
        )
    }
  }
}
