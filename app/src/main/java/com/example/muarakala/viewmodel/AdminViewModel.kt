package com.example.muarakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.muarakala.data.remote.ServiceLocator
import com.example.muarakala.data.repository.MuaraKalaRepository
import com.example.muarakala.model.Admin
import com.example.muarakala.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * StateFlow ViewModel managing the Admin authentication flow (25% milestone):
 * - Admin login against the `admins` table (`POST /api/admin/login`)
 * - Logout clearing the admin bearer token
 */
data class AdminUiState(
    val authenticatedAdmin: Admin? = null,
    val loginEmail: String = "",
    val loginPassword: String = "",
    val loginState: Resource<Admin> = Resource.Idle
)

class AdminViewModel(
    private val repository: MuaraKalaRepository = ServiceLocator.repository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun onLoginEmailChanged(email: String) {
        _uiState.update { it.copy(loginEmail = email, loginState = Resource.Idle) }
    }

    fun onLoginPasswordChanged(password: String) {
        _uiState.update { it.copy(loginPassword = password, loginState = Resource.Idle) }
    }

    fun signInAsAdmin(onSuccessNavigate: () -> Unit) {
        val email = _uiState.value.loginEmail.trim()
        val password = _uiState.value.loginPassword.trim()

        if (email.isBlank() || password.isBlank()) {
            _uiState.update {
                it.copy(loginState = Resource.Error("Please enter both Admin Email/ID and Password."))
            }
            return
        }

        _uiState.update { it.copy(loginState = Resource.Loading) }

        viewModelScope.launch {
            when (val result = repository.loginAdmin(email, password)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            authenticatedAdmin = result.data,
                            loginState = Resource.Success(result.data)
                        )
                    }
                    onSuccessNavigate()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(loginState = Resource.Error(result.message))
                    }
                }
                else -> Unit
            }
        }
    }

    fun logOutAdmin(onLoggedOut: () -> Unit) {
        repository.logoutAdmin()
        _uiState.update {
            it.copy(
                authenticatedAdmin = null,
                loginEmail = "",
                loginPassword = "",
                loginState = Resource.Idle
            )
        }
        onLoggedOut()
    }
}
