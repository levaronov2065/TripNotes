package ru.aronovla.tripnotes.ui.screens.profilesettings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import ru.aronovla.tripnotes.data.models.Profile
import ru.aronovla.tripnotes.data.reps.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ProfileViewModelFactory(
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(
                profileRepository = ProfileRepository(context)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

data class ProfileUiState(
    val isLoading: Boolean = true,
    val profile: Profile? = null,
    val draftName: String? = null,
    val draftDateOfBirth: String? = null,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val isSigningOut: Boolean = false,
    val error: String? = null
) {
    val effectiveName: String
        get() = draftName ?: profile?.name.orEmpty()

    val effectiveDateOfBirth: String?
        get() = draftDateOfBirth ?: profile?.dateOfBirth

    val hasChanges: Boolean
        get() {
            val p = profile ?: return false
            val nameChanged = draftName != null && draftName != p.name
            val dobChanged = draftDateOfBirth != null && draftDateOfBirth != p.dateOfBirth
            return nameChanged || dobChanged
        }
}

class ProfileViewModel(
    private val profileRepository: ProfileRepository,
) : ViewModel() {


    private val _state = MutableStateFlow(ProfileUiState())
    val state = _state.asStateFlow()

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = ProfileUiState(isLoading = true)
            try {
                val profile = profileRepository.getProfile()
                _state.update {
                    it.copy(
                        isLoading = false,
                        profile = profile,
                        error = if (profile == null) "Профиль не найден" else null
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Ошибка загрузки профиля"
                    )
                }
            }
        }
    }

    fun setName(value: String) {
        _state.update { it.copy(draftName = value) }
    }

    fun setDateOfBirth(isoDate: String) {
        _state.update { it.copy(draftDateOfBirth = isoDate) }
    }

    fun save(onSaved: () -> Unit = {}) {
        val snapshot = _state.value
        if (snapshot.isSaving) return
        if (!snapshot.hasChanges) { onSaved(); return }

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }
            try {
                val p = snapshot.profile ?: error("Профиль не загружен")

                if (snapshot.draftName != null && snapshot.draftName != p.name) {
                    profileRepository.updateName(snapshot.draftName.ifBlank { null })
                }
                if (snapshot.draftDateOfBirth != null &&
                    snapshot.draftDateOfBirth != p.dateOfBirth) {
                    profileRepository.updateDateOfBirth(snapshot.draftDateOfBirth)
                }

                val updated = profileRepository.getProfile()
                _state.update {
                    it.copy(
                        isSaving = false,
                        profile = updated,
                        draftName = null,
                        draftDateOfBirth = null
                    )
                }
                onSaved()
            } catch (e: Exception) {
                _state.update {
                    it.copy(isSaving = false, error = e.message ?: "Ошибка сохранения")
                }
            }
        }
    }

    fun signOut(onSignedOut: () -> Unit = {}) {
        if (_state.value.isSigningOut) return
        viewModelScope.launch {
            _state.update { it.copy(isSigningOut = true, error = null) }
            try {
                profileRepository.signOut()
                _state.update { it.copy(isSigningOut = false) }
                onSignedOut()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSigningOut = false,
                        error = e.message ?: "Ошибка выхода из аккаунта"
                    )
                }
            }
        }
    }

    fun deleteAccount(onDeleted: () -> Unit = {}) {
        if (_state.value.isDeleting) return
        viewModelScope.launch {
            _state.update { it.copy(isDeleting = true, error = null) }
            try {
                profileRepository.deleteAccount()
                profileRepository.signOut()
                _state.update { it.copy(isDeleting = false) }
                onDeleted()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isDeleting = false,
                        error = e.message ?: "Ошибка удаления аккаунта"
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
