
package com.example.expensetracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensetracker.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val message: String? = null,
    val isAuthenticated: Boolean = false
)

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(
            isAuthenticated = authRepository.currentUserId != null
        )
    )

    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)

            try {
                authRepository.signIn(email, password)

                _uiState.value = LoginUiState(
                    isAuthenticated = true
                )
            } catch (e: Exception) {
                _uiState.value = LoginUiState(
                    message = e.toUserMessage()
                )
            }
        }
    }

    fun signUp(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = LoginUiState(isLoading = true)

            try {
                authRepository.signUp(email, password)

                _uiState.value = LoginUiState(
                    isAuthenticated = true
                )
            } catch (e: Exception) {
                _uiState.value = LoginUiState(
                    message = e.toUserMessage()
                )
            }
        }
    }

    fun signOut() {
        authRepository.signOut()
        _uiState.value = LoginUiState(
            isAuthenticated = false
        )
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    private fun Throwable.toUserMessage(): String {
        return when (this) {
            is FirebaseAuthWeakPasswordException ->
                "Password must contain at least 6 characters."

            is FirebaseAuthUserCollisionException ->
                "This email already has an account."

            is FirebaseAuthInvalidCredentialsException ->
                "Wrong email or password."

            is FirebaseNetworkException ->
                "No internet connection. Try again."

            else ->
                "Something went wrong. Try again."
        }
    }
}
