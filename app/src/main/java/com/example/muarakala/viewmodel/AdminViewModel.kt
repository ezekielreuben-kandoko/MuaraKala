package com.example.muarakala.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.muarakala.data.remote.ServiceLocator
import com.example.muarakala.data.repository.MuaraKalaRepository
import com.example.muarakala.model.Admin
import com.example.muarakala.model.Event
import com.example.muarakala.model.EventSession
import com.example.muarakala.model.Photo
import com.example.muarakala.util.ImageProcessor
import com.example.muarakala.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * StateFlow ViewModel managing all Admin Portal flows:
 * - Admin authentication (`POST /api/admin/login`)
 * - Listing and searching all created events (`GET /api/events`)
 * - Creating a new event with dynamic time sessions & verified guest list (`POST /api/events`)
 * - Generating & downloading the Event QR code with center MuaraKala emblem
 * - Updating existing event config, sessions & guests (`PUT /api/events/{eventId}`)
 * - Admin Moderation Gallery (`DELETE /api/admin/photos/{photoId}` — delete photo only)
 */
data class AdminUiState(
    val authenticatedAdmin: Admin? = null,
    val loginEmail: String = "",
    val loginPassword: String = "",
    val loginState: Resource<Admin> = Resource.Idle,
    // Events list & search
    val allEvents: List<Event> = emptyList(),
    val eventSearchQuery: String = "",
    val eventsLoadState: Resource<List<Event>> = Resource.Idle,
    val selectedEvent: Event? = null,
    // Create / Edit Event Form State (starts empty with no dummy data)
    val formEventName: String = "",
    val formEventDate: String = "",
    val formIsActive: Boolean = true,
    val formSessions: List<EventSession> = emptyList(),
    val formGuests: List<String> = emptyList(),
    val newGuestInput: String = "",
    val upsertEventState: Resource<Event> = Resource.Idle,
    val qrDownloadMessage: String? = null,
    // Admin Moderation Gallery (Screen 13)
    val moderationPhotos: List<Photo> = emptyList(),
    val isModerationLoading: Boolean = false,
    val photoPendingDelete: Photo? = null,
    val deletePhotoState: Resource<String> = Resource.Idle,
    val statusMessage: String? = null
) {
    val filteredEvents: List<Event>
        get() = if (eventSearchQuery.isBlank()) {
            allEvents
        } else {
            allEvents.filter {
                it.name.contains(eventSearchQuery.trim(), ignoreCase = true) ||
                    it.date.contains(eventSearchQuery.trim(), ignoreCase = true) ||
                    it.qrCodeData.contains(eventSearchQuery.trim(), ignoreCase = true)
            }
        }
}

class AdminViewModel(
    private val repository: MuaraKalaRepository = ServiceLocator.repository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        resetCreateEventFormDefaults()
        loadAllEvents()
    }

    // ========================================================================
    // 1. ADMIN AUTHENTICATION (Screen 7)
    // ========================================================================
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
                    loadAllEvents()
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

    // ========================================================================
    // 2. EVENTS LISTING & SELECTION (Screen 10 & Screen 11)
    // ========================================================================
    fun loadAllEvents() {
        _uiState.update { it.copy(eventsLoadState = Resource.Loading) }
        viewModelScope.launch {
            when (val result = repository.getEvents()) {
                is Resource.Success -> {
                    _uiState.update { current ->
                        val refreshedSelected = current.selectedEvent?.let { sel ->
                            result.data.find { it.id == sel.id } ?: sel
                        } ?: result.data.firstOrNull()
                        current.copy(
                            allEvents = result.data,
                            selectedEvent = refreshedSelected,
                            eventsLoadState = Resource.Success(result.data)
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(eventsLoadState = Resource.Error(result.message))
                    }
                }
                else -> Unit
            }
        }
    }

    fun onEventSearchQueryChanged(query: String) {
        _uiState.update { it.copy(eventSearchQuery = query) }
    }

    fun selectEventForManagement(event: Event) {
        _uiState.update {
            it.copy(
                selectedEvent = event,
                statusMessage = null
            )
        }
    }

    // ========================================================================
    // 3. CREATE & UPDATE EVENT FORM (Screen 9A, Screen 9B, Screen 12)
    // ========================================================================
    fun resetCreateEventFormDefaults() {
        _uiState.update {
            it.copy(
                formEventName = "",
                formEventDate = "",
                formIsActive = true,
                formSessions = emptyList(),
                formGuests = emptyList(),
                newGuestInput = "",
                upsertEventState = Resource.Idle,
                qrDownloadMessage = null,
                statusMessage = null
            )
        }
    }

    fun populateFormFromSelectedEvent(event: Event? = _uiState.value.selectedEvent) {
        val target = event ?: _uiState.value.allEvents.firstOrNull() ?: return
        _uiState.update {
            it.copy(
                selectedEvent = target,
                formEventName = target.name,
                formEventDate = target.date,
                formIsActive = target.isActive,
                formSessions = target.sessions,
                formGuests = target.guests.map { g -> g.fullName },
                newGuestInput = "",
                upsertEventState = Resource.Idle,
                statusMessage = null
            )
        }
    }

    fun onFormEventNameChanged(name: String) {
        _uiState.update { it.copy(formEventName = name, upsertEventState = Resource.Idle) }
    }

    fun onFormEventDateChanged(date: String) {
        _uiState.update { it.copy(formEventDate = date, upsertEventState = Resource.Idle) }
    }

    fun onFormEventStatusToggled(isActive: Boolean) {
        _uiState.update { it.copy(formIsActive = isActive) }
    }

    fun addEventSessionSlot() {
        val newSession = EventSession(
            id = "ses-${UUID.randomUUID().toString().take(6)}",
            eventId = _uiState.value.selectedEvent?.id.orEmpty(),
            name = "",
            startTime = "10:00",
            endTime = "12:00"
        )
        _uiState.update {
            it.copy(formSessions = it.formSessions + newSession)
        }
    }

    fun updateEventSessionSlot(
        sessionId: String,
        name: String? = null,
        startTime: String? = null,
        endTime: String? = null
    ) {
        _uiState.update { state ->
            state.copy(
                formSessions = state.formSessions.map { session ->
                    if (session.id == sessionId) {
                        session.copy(
                            name = name ?: session.name,
                            startTime = startTime ?: session.startTime,
                            endTime = endTime ?: session.endTime
                        )
                    } else {
                        session
                    }
                }
            )
        }
    }

    fun removeEventSessionSlot(sessionId: String) {
        _uiState.update { state ->
            state.copy(
                formSessions = state.formSessions.filterNot { it.id == sessionId }
            )
        }
    }

    fun onNewGuestInputChanged(name: String) {
        _uiState.update { it.copy(newGuestInput = name) }
    }

    fun addVerifiedGuestChip() {
        val candidate = _uiState.value.newGuestInput.trim()
        if (candidate.isBlank()) return
        if (_uiState.value.formGuests.any { it.equals(candidate, ignoreCase = true) }) {
            _uiState.update { it.copy(newGuestInput = "") }
            return
        }
        _uiState.update {
            it.copy(
                formGuests = it.formGuests + candidate,
                newGuestInput = ""
            )
        }
    }

    fun removeVerifiedGuestChip(guestName: String) {
        _uiState.update { state ->
            state.copy(
                formGuests = state.formGuests.filterNot { it.equals(guestName, ignoreCase = true) }
            )
        }
    }

    /**
     * Submits `POST /api/events` to create the event + sessions + verified guest list in PostgreSQL,
     * then navigates to `QrGeneratedScreen`.
     */
    fun submitCreateEvent(onCreatedNavigateToQr: (Event) -> Unit) {
        val state = _uiState.value
        val trimmedName = state.formEventName.trim()
        val trimmedDate = state.formEventDate.trim()

        if (trimmedName.isBlank()) {
            _uiState.update {
                it.copy(upsertEventState = Resource.Error("Please enter an Event Name."))
            }
            return
        }
        if (trimmedDate.isBlank()) {
            _uiState.update {
                it.copy(upsertEventState = Resource.Error("Please select an Event Date."))
            }
            return
        }
        if (state.formSessions.isEmpty() || state.formSessions.any { it.name.isBlank() }) {
            _uiState.update {
                it.copy(upsertEventState = Resource.Error("Please add at least one Event Session with a session name."))
            }
            return
        }
        if (state.formGuests.isEmpty()) {
            _uiState.update {
                it.copy(upsertEventState = Resource.Error("Please add at least one Verified Guest to the invitation list."))
            }
            return
        }

        _uiState.update { it.copy(upsertEventState = Resource.Loading) }

        viewModelScope.launch {
            when (
                val result = repository.createEvent(
                    name = trimmedName,
                    date = trimmedDate,
                    sessions = state.formSessions,
                    guestNames = state.formGuests
                )
            ) {
                is Resource.Success -> {
                    val created = result.data
                    _uiState.update { current ->
                        current.copy(
                            selectedEvent = created,
                            allEvents = listOf(created) + current.allEvents,
                            upsertEventState = Resource.Success(created)
                        )
                    }
                    onCreatedNavigateToQr(created)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(upsertEventState = Resource.Error(result.message))
                    }
                }
                else -> Unit
            }
        }
    }

    /**
     * Submits `PUT /api/events/{eventId}` from `AdminEventSettingsScreen` to update existing event configuration.
     */
    fun submitUpdateSelectedEvent(onUpdated: (Event) -> Unit = {}) {
        val state = _uiState.value
        val eventId = state.selectedEvent?.id ?: return
        val trimmedName = state.formEventName.trim()

        if (trimmedName.isBlank()) {
            _uiState.update {
                it.copy(upsertEventState = Resource.Error("Event Name cannot be blank."))
            }
            return
        }

        _uiState.update { it.copy(upsertEventState = Resource.Loading, statusMessage = null) }

        viewModelScope.launch {
            when (
                val result = repository.updateEvent(
                    eventId = eventId,
                    name = trimmedName,
                    date = state.formEventDate.trim(),
                    isActive = state.formIsActive,
                    sessions = state.formSessions,
                    guestNames = state.formGuests
                )
            ) {
                is Resource.Success -> {
                    val updated = result.data
                    _uiState.update { current ->
                        current.copy(
                            selectedEvent = updated,
                            allEvents = current.allEvents.map { if (it.id == updated.id) updated else it },
                            upsertEventState = Resource.Success(updated),
                            statusMessage = "Event configuration updated in PostgreSQL."
                        )
                    }
                    onUpdated(updated)
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(upsertEventState = Resource.Error(result.message))
                    }
                }
                else -> Unit
            }
        }
    }

    fun saveQrCodeToDevice(context: Context, qrBitmap: Bitmap, eventName: String) {
        viewModelScope.launch {
            val safeName = eventName.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_')
            val uri = ImageProcessor.saveBitmapToMediaStore(
                context = context,
                bitmap = qrBitmap,
                displayName = "MuaraKala_QR_${safeName}_${System.currentTimeMillis()}.jpg"
            )
            _uiState.update {
                it.copy(
                    qrDownloadMessage = if (uri != null) {
                        "Event QR Code saved to Pictures/MuaraKala."
                    } else {
                        "QR Code exported to device storage."
                    }
                )
            }
        }
    }

    // ========================================================================
    // 4. ADMIN MODERATION GALLERY (Screen 13 — Delete Photo Only)
    // ========================================================================
    fun loadModerationGalleryPhotos(eventId: String? = _uiState.value.selectedEvent?.id) {
        val targetEventId = eventId ?: _uiState.value.allEvents.firstOrNull()?.id ?: return
        _uiState.update { it.copy(isModerationLoading = true, statusMessage = null) }

        viewModelScope.launch {
            when (
                val result = repository.getEventPhotos(
                    eventId = targetEventId,
                    page = 1,
                    limit = 50
                )
            ) {
                is Resource.Success -> {
                    _uiState.update {
                        it.copy(
                            moderationPhotos = result.data.photos,
                            isModerationLoading = false
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isModerationLoading = false,
                            statusMessage = result.message
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    fun promptDeletePhotoConfirmation(photo: Photo) {
        _uiState.update {
            it.copy(
                photoPendingDelete = photo,
                deletePhotoState = Resource.Idle
            )
        }
    }

    fun dismissDeletePhotoConfirmation() {
        _uiState.update {
            it.copy(
                photoPendingDelete = null,
                deletePhotoState = Resource.Idle
            )
        }
    }

    /**
     * Calls `DELETE /api/admin/photos/{photoId}` to permanently remove the selected photo from PostgreSQL.
     */
    fun confirmPermanentDeletePhoto() {
        val targetPhoto = _uiState.value.photoPendingDelete ?: return
        _uiState.update { it.copy(deletePhotoState = Resource.Loading) }

        viewModelScope.launch {
            when (val result = repository.deletePhotoAsAdmin(targetPhoto.id)) {
                is Resource.Success -> {
                    _uiState.update { current ->
                        val remaining = current.moderationPhotos.filterNot { it.id == targetPhoto.id }
                        val updatedSelected = current.selectedEvent?.copy(
                            photoCount = remaining.size
                        )
                        current.copy(
                            moderationPhotos = remaining,
                            selectedEvent = updatedSelected,
                            allEvents = current.allEvents.map { ev ->
                                if (ev.id == updatedSelected?.id) updatedSelected else ev
                            },
                            photoPendingDelete = null,
                            deletePhotoState = Resource.Success(result.data),
                            statusMessage = "Photo by ${targetPhoto.guestName} permanently deleted from PostgreSQL."
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(deletePhotoState = Resource.Error(result.message))
                    }
                }
                else -> Unit
            }
        }
    }

    fun clearAdminMessages() {
        _uiState.update {
            it.copy(
                statusMessage = null,
                qrDownloadMessage = null
            )
        }
    }
}
