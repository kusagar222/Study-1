package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdminRoleEntry
import com.example.data.AppConfig
import com.example.data.AppConfigInput
import com.example.data.BrowserMode
import com.example.data.ModuleBookmark
import com.example.data.StudyModule
import com.example.data.StudyModuleInput
import com.example.data.StudyRepository
import com.example.data.UserAccessTier
import com.example.data.UserProfile
import com.example.data.unwrapFirestoreError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudyViewModel(
    private val repository: StudyRepository,
    val currentUserId: String,
    val currentUserEmail: String?,
) : ViewModel() {

    private val _statusMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val statusMessages = _statusMessages.asSharedFlow()

    private val _busyAction = MutableStateFlow(false)
    val busyAction: StateFlow<Boolean> = _busyAction.asStateFlow()

    val accessTier: StateFlow<UserAccessTier> = repository
        .observeUserAccessTier(currentUserEmail)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            if (root === error && error is CancellationException) throw error
            Log.w(TAG, "Error observing user role", root)
            emit(UserAccessTier.STUDENT)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UserAccessTier.STUDENT,
        )

    val publishedModulesState: StateFlow<UiState<List<StudyModule>>> = repository
        .observePublishedModules()
        .map<List<StudyModule>, UiState<List<StudyModule>>> { UiState.Success(it) }
        .catch { error ->
            val root = error.unwrapFirestoreError()
            if (root === error && error is CancellationException) throw error
            Log.w(TAG, "Error observing published modules", root)
            emit(UiState.Error(root.message ?: "Unable to sync study modules."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val adminModulesState: StateFlow<UiState<List<StudyModule>>> = accessTier
        .flatMapLatest { tier ->
            if (!tier.canManageModules) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeAllModulesForAdmin()
                    .map<List<StudyModule>, UiState<List<StudyModule>>> { UiState.Success(it) }
                    .catch { error ->
                        val root = error.unwrapFirestoreError()
                        if (root === error && error is CancellationException) throw error
                        Log.w(TAG, "Error observing admin modules", root)
                        emit(UiState.Error(root.message ?: "Unable to load admin catalog."))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val adminRolesState: StateFlow<UiState<List<AdminRoleEntry>>> = accessTier
        .flatMapLatest { tier ->
            if (!tier.canManageModules) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeAdminRoles()
                    .map<List<AdminRoleEntry>, UiState<List<AdminRoleEntry>>> { UiState.Success(it) }
                    .catch { error ->
                        val root = error.unwrapFirestoreError()
                        if (root === error && error is CancellationException) throw error
                        Log.w(TAG, "Error observing admin roles", root)
                        emit(UiState.Error(root.message ?: "Unable to load admin emails."))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val appConfig: StateFlow<AppConfig> = repository
        .observeAppConfig()
        .catch { error ->
            val root = error.unwrapFirestoreError()
            if (root === error && error is CancellationException) throw error
            Log.w(TAG, "Error observing global app config", root)
            emit(AppConfig())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = AppConfig(),
        )

    val userProfile: StateFlow<UserProfile?> = repository
        .observeUserProfile(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            if (root === error && error is CancellationException) throw error
            Log.w(TAG, "Error observing user profile", root)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = null,
        )

    val bookmarks: StateFlow<Map<String, ModuleBookmark>> = repository
        .observeUserBookmarks(currentUserId)
        .catch { error ->
            val root = error.unwrapFirestoreError()
            if (root === error && error is CancellationException) throw error
            Log.w(TAG, "Error observing bookmarks", root)
            emit(emptyMap())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = emptyMap(),
        )

    init {
        viewModelScope.launch {
            repository.ensureUserProfileSynced()
        }
    }

    fun recordModuleLaunch(moduleId: String) {
        if (moduleId.isBlank()) return
        viewModelScope.launch {
            repository.recordModuleOpen(moduleId)
        }
    }

    fun toggleBookmark(moduleId: String) {
        if (moduleId.isBlank()) return
        val current = bookmarks.value[moduleId]
        viewModelScope.launch {
            val result = repository.toggleBookmark(moduleId, current)
            if (result.isFailure) {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Could not update bookmark.")
            }
        }
    }

    fun toggleCompleted(moduleId: String) {
        if (moduleId.isBlank()) return
        val current = bookmarks.value[moduleId]
        viewModelScope.launch {
            val result = repository.toggleCompleted(moduleId, current)
            if (result.isFailure) {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Could not update completion.")
            }
        }
    }

    fun updatePreferredBrowser(mode: BrowserMode) {
        viewModelScope.launch {
            val result = repository.updatePreferredBrowser(mode)
            if (result.isSuccess) {
                emitMessage(
                    if (mode == BrowserMode.CHROME_TAB) {
                        "Switched to Original Phone Chrome (Custom Tabs)"
                    } else {
                        "Switched to In-App Liquid Web Viewer"
                    },
                )
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Could not update preference.")
            }
        }
    }

    // --- Admin & Owner Actions ---

    fun saveStudyModule(input: StudyModuleInput, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _busyAction.value = true
            val result = repository.saveStudyModule(input)
            _busyAction.value = false
            if (result.isSuccess) {
                emitMessage(
                    if (input.existingId.isNullOrBlank()) {
                        "Study module published live to all users"
                    } else {
                        "Study module updated for all users"
                    },
                )
                onComplete()
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to save study module.")
            }
        }
    }

    fun toggleModulePublished(moduleId: String, published: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleModulePublished(moduleId, published)
            if (result.isSuccess) {
                emitMessage(if (published) "Module is now live for all users" else "Module moved to drafts")
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to update visibility.")
            }
        }
    }

    fun toggleModuleFeatured(moduleId: String, featured: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleModuleFeatured(moduleId, featured)
            if (result.isSuccess) {
                emitMessage(if (featured) "Pinned to hero spotlight" else "Removed from spotlight")
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to update spotlight.")
            }
        }
    }

    fun deleteStudyModule(moduleId: String) {
        viewModelScope.launch {
            _busyAction.value = true
            val result = repository.deleteStudyModule(moduleId)
            _busyAction.value = false
            if (result.isSuccess) {
                emitMessage("Study module deleted for all users")
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to delete module.")
            }
        }
    }

    fun seedStarterModules() {
        viewModelScope.launch {
            _busyAction.value = true
            val result = repository.seedStarterModules()
            _busyAction.value = false
            result.onSuccess { count ->
                emitMessage("Published $count starter study modules to Firebase!")
            }.onFailure { err ->
                emitMessage(err.localizedMessage ?: "Could not publish starter modules.")
            }
        }
    }

    fun saveAppConfig(input: AppConfigInput, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            _busyAction.value = true
            val result = repository.saveAppConfig(input)
            _busyAction.value = false
            if (result.isSuccess) {
                emitMessage("Global app settings synced live to all users")
                onComplete()
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to save global settings.")
            }
        }
    }

    fun upsertAdminEmail(
        email: String,
        role: UserAccessTier,
        label: String,
        onComplete: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _busyAction.value = true
            val result = repository.upsertAdminEmail(email, role, label)
            _busyAction.value = false
            if (result.isSuccess) {
                emitMessage("${role.name} access granted to ${email.trim().lowercase()}")
                onComplete()
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to save admin role.")
            }
        }
    }

    fun removeAdminEmail(email: String) {
        viewModelScope.launch {
            _busyAction.value = true
            val result = repository.removeAdminEmail(email)
            _busyAction.value = false
            if (result.isSuccess) {
                emitMessage("Access revoked for $email")
            } else {
                emitMessage(result.exceptionOrNull()?.localizedMessage ?: "Failed to remove role.")
            }
        }
    }

    private fun emitMessage(message: String) {
        _statusMessages.tryEmit(message)
    }

    private companion object {
        const val TAG = "StudyViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
