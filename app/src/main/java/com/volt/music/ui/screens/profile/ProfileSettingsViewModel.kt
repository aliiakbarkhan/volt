package com.volt.music.ui.screens.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volt.music.data.preferences.UserPreferencesRepository
import com.volt.music.data.preferences.UserSettings
import com.volt.music.data.repository.MusicRepository
import com.volt.music.domain.model.LibraryStats
import com.volt.music.domain.model.MusicFolder
import com.volt.music.domain.model.ScanState
import com.volt.music.playback.PlaybackController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileSettingsUiState(
    val settings: UserSettings = UserSettings(),
    val stats: LibraryStats = LibraryStats(),
    val selectedFolder: MusicFolder? = null,
    val scanState: ScanState = ScanState()
)

@HiltViewModel
class ProfileSettingsViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val playbackController: PlaybackController
) : ViewModel() {

    val uiState: StateFlow<ProfileSettingsUiState> = combine(
        preferencesRepository.settingsFlow,
        repository.observeLibraryStats(),
        repository.observeSelectedFolder(),
        repository.scanState
    ) { settings, stats, folder, scanState ->
        ProfileSettingsUiState(
            settings = settings,
            stats = stats,
            selectedFolder = folder,
            scanState = scanState
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileSettingsUiState())

    fun setProfileName(name: String) {
        viewModelScope.launch { preferencesRepository.setProfileName(name) }
    }

    fun setOledDeepBlack(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setOledDeepBlack(enabled) }
    }

    fun setGaplessPlayback(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setGaplessPlayback(enabled) }
    }

    fun setResumeAfterInterruption(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setResumeAfterInterruption(enabled) }
    }

    fun setShowFormatBadges(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowFormatBadges(enabled) }
    }

    fun setEqualizer(enabled: Boolean, presetIndex: Int) {
        viewModelScope.launch { preferencesRepository.setEqualizer(enabled, presetIndex) }
    }

    fun selectFolder(uri: Uri) {
        viewModelScope.launch { repository.scanFolder(uri) }
    }

    fun rescanFolder() {
        viewModelScope.launch { repository.rescanSelectedFolder() }
    }

    fun removeFolder() {
        viewModelScope.launch {
            playbackController.clearPlayback()
            repository.removeSelectedFolder()
        }
    }

    fun clearAllLibraryData() {
        viewModelScope.launch {
            playbackController.clearPlayback()
            repository.clearAllLibraryData()
        }
    }
}
