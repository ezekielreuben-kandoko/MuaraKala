package com.example.muarakala.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.muarakala.data.remote.ServiceLocator
import com.example.muarakala.data.repository.MuaraKalaRepository
import com.example.muarakala.model.Event
import com.example.muarakala.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * StateFlow ViewModel managing Guest flows:
 * - QR scan resolution against PostgreSQL `events` table
 * - Invitation guest verification against PostgreSQL `guests` table
 * - Locked guest session (`lockedGuestName` & `isSessionLocked = true`)
 */
data class GuestUiState(
    val activeEvent: Event? = null,
    val qrScanState: Resource<Event> = Resource.Idle,
    val guestVerificationInput: String = "",
    val verificationState: Resource<String> = Resource.Idle,
    val lockedGuestName: String = "",
    val isSessionLocked: Boolean = false
)

class GuestViewModel(
    private val repository: MuaraKalaRepository = ServiceLocator.repository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GuestUiState())
    val uiState: StateFlow<GuestUiState> = _uiState.asStateFlow()

    /**
     * Resolves a scanned QR Code token against PostgreSQL `GET /api/events/{qrToken}`.
     */
    fun onQrTokenScanned(qrToken: String, onSuccessNavigate: (Event) -> Unit) {
        val tokenToLookup = qrToken.trim().ifBlank { "ACTIVE" }
        _uiState.update { it.copy(qrScanState = Resource.Loading) }

        viewModelScope.launch {
            when (val result = repository.getEventByQrToken(tokenToLookup)) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            activeEvent = result.data,
                            qrScanState = Resource.Success(result.data),
                            guestVerificationInput = "",
                            verificationState = Resource.Idle
                        )
                    }
                    onSuccessNavigate(result.data)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(qrScanState = Resource.Error(result.message))
                    }
                }
                else -> Unit
            }
        }
    }

    fun updateGuestNameInput(name: String) {
        _uiState.update {
            it.copy(
                guestVerificationInput = name,
                verificationState = if (it.verificationState is Resource.Error) Resource.Idle else it.verificationState
            )
        }
    }

    /**
     * Calls `POST /api/events/{eventId}/verify-guest` to validate if the entered name exists
     * in the PostgreSQL `guests` table for the active event.
     * Once verified, locks the guest session (`isSessionLocked = true`).
     */
    fun verifyInvitationAndLockSession(onVerifiedNavigate: () -> Unit) {
        val currentState = _uiState.value
        val eventId = currentState.activeEvent?.id.orEmpty()
        val candidateName = currentState.guestVerificationInput.trim()

        if (eventId.isBlank()) {
            _uiState.update {
                it.copy(verificationState = Resource.Error("No active event scanned."))
            }
            return
        }

        if (candidateName.isBlank()) {
            _uiState.update {
                it.copy(verificationState = Resource.Error("Please enter your full invitation name."))
            }
            return
        }

        _uiState.update { it.copy(verificationState = Resource.Loading) }

        viewModelScope.launch {
            when (val result = repository.verifyGuestName(eventId, candidateName)) {
                is Resource.Success -> {
                    val canonicalName = result.data
                    _uiState.update {
                        it.copy(
                            lockedGuestName = canonicalName,
                            isSessionLocked = true,
                            verificationState = Resource.Success(canonicalName)
                        )
                    }
                    onVerifiedNavigate()
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(verificationState = Resource.Error(result.message))
                    }
                }
                else -> Unit
            }
        }
    }

    fun resetQrScanState() {
        _uiState.update { it.copy(qrScanState = Resource.Idle) }
    }
}
