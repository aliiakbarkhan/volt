package com.volt.music.playback

import android.app.PendingIntent
import android.content.Intent
import android.media.audiofx.Equalizer
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.volt.music.MainActivity
import com.volt.music.data.preferences.UserPreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class VoltPlaybackService : MediaSessionService() {

    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    private var player: ExoPlayer? = null
    private var mediaSession: MediaSession? = null
    private var equalizer: Equalizer? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        exoPlayer.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                applyEqualizerFromPrefs(audioSessionId)
            }
        })

        player = exoPlayer

        val launchIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_NOW_PLAYING, true)
        }
        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(sessionActivityPendingIntent)
            .build()

        observePlaybackPreferences(exoPlayer)
    }

    @OptIn(UnstableApi::class)
    private fun observePlaybackPreferences(exoPlayer: ExoPlayer) {
        serviceScope.launch {
            preferencesRepository.settingsFlow
                .map { it.gaplessPlayback }
                .distinctUntilChanged()
                .collect { gapless ->
                    exoPlayer.pauseAtEndOfMediaItems = !gapless
                }
        }

        serviceScope.launch {
            preferencesRepository.settingsFlow
                .map { it.resumeAfterInterruption }
                .distinctUntilChanged()
                .collect { handleFocus ->
                    val attrs = AudioAttributes.Builder()
                        .setUsage(C.USAGE_MEDIA)
                        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                        .build()
                    exoPlayer.setAudioAttributes(attrs, handleFocus)
                }
        }

        serviceScope.launch {
            preferencesRepository.settingsFlow
                .map { it.equalizerEnabled to it.equalizerPresetIndex }
                .distinctUntilChanged()
                .collect { (enabled, presetIdx) ->
                    updateEqualizer(exoPlayer.audioSessionId, enabled, presetIdx)
                }
        }
    }

    @OptIn(UnstableApi::class)
    private fun applyEqualizerFromPrefs(audioSessionId: Int) {
        serviceScope.launch {
            preferencesRepository.settingsFlow.collect { settings ->
                updateEqualizer(audioSessionId, settings.equalizerEnabled, settings.equalizerPresetIndex)
                return@collect
            }
        }
    }

    private fun updateEqualizer(audioSessionId: Int, enabled: Boolean, presetIndex: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        runCatching {
            equalizer?.release()
            equalizer = Equalizer(0, audioSessionId).apply {
                this.enabled = enabled
                val bandCount = numberOfBands.toInt()
                val levelRange = bandLevelRange
                val minLevel = levelRange[0].toInt()
                val maxLevel = levelRange[1].toInt()

                if (enabled && bandCount > 0) {
                    val offsets = EqualizerPresets.presetOffsetsMb(presetIndex, bandCount)
                    for (band in 0 until bandCount) {
                        val clamped = offsets[band].coerceIn(minLevel, maxLevel).toShort()
                        setBandLevel(band.toShort(), clamped)
                    }
                }
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val currentPlayer = mediaSession?.player
        if (currentPlayer == null || !currentPlayer.playWhenReady || currentPlayer.mediaItemCount == 0) {
            stopSelf()
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        runCatching { equalizer?.release() }
        equalizer = null
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        player = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_OPEN_NOW_PLAYING = "extra_open_now_playing"
    }
}

object EqualizerPresets {
    val presetNames = listOf("Flat", "Bass Boost", "Vocal", "Electronic", "Rock")

    fun presetOffsetsMb(presetIndex: Int, bandCount: Int): IntArray {
        val template = when (presetIndex) {
            1 -> intArrayOf(500, 350, 100, 0, 50)     // Bass Boost
            2 -> intArrayOf(-150, 100, 400, 350, 100) // Vocal
            3 -> intArrayOf(400, 200, 0, 250, 450)    // Electronic
            4 -> intArrayOf(350, 200, -100, 200, 350) // Rock
            else -> intArrayOf(0, 0, 0, 0, 0)         // Flat
        }
        return IntArray(bandCount) { i ->
            val mappedIdx = (i * template.size) / bandCount
            template[mappedIdx.coerceIn(0, template.lastIndex)]
        }
    }
}
