package com.volt.music.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.volt.music.data.preferences.UserPreferencesRepository
import com.volt.music.data.preferences.UserSettings
import com.volt.music.data.repository.MusicRepository
import com.volt.music.playback.PlaybackController
import com.volt.music.playback.PlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainRootViewModel @Inject constructor(
    private val repository: MusicRepository,
    private val playbackController: PlaybackController,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val playbackState: StateFlow<PlaybackState> = playbackController.playbackState

    val settings: StateFlow<UserSettings> = preferencesRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    fun onFolderSelected(treeUri: Uri) {
        viewModelScope.launch {
            repository.scanFolder(treeUri)
        }
    }

    fun togglePlayPause() = playbackController.togglePlayPause()
}
