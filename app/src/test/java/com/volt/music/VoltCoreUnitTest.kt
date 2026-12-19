package com.volt.music

import com.volt.music.data.scanner.MusicScanner
import com.volt.music.domain.model.RepeatMode
import com.volt.music.domain.model.Song
import com.volt.music.playback.EqualizerPresets
import com.volt.music.playback.PlaybackState
import com.volt.music.ui.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoltCoreUnitTest {

    @Test
    fun supportedAudioDetection_acceptsExpectedFormatsAndRejectsOthers() {
        assertTrue(MusicScanner.isSupportedAudio("track.mp3", "audio/mpeg"))
        assertTrue(MusicScanner.isSupportedAudio("lossless.FLAC", ""))
        assertTrue(MusicScanner.isSupportedAudio("master.wav", "audio/wav"))
        assertTrue(MusicScanner.isSupportedAudio("stream.aac", "audio/aac"))
        assertTrue(MusicScanner.isSupportedAudio("apple.m4a", "audio/mp4"))
        assertTrue(MusicScanner.isSupportedAudio("vorbis.ogg", "application/ogg"))
        assertTrue(MusicScanner.isSupportedAudio("voice.opus", "audio/opus"))

        assertFalse(MusicScanner.isSupportedAudio("cover.jpg", "image/jpeg"))
        assertFalse(MusicScanner.isSupportedAudio("playlist.m3u", "audio/x-mpegurl"))
        assertFalse(MusicScanner.isSupportedAudio("notes.txt", "text/plain"))
    }

    @Test
    fun formatLabelResolution_mapsExtensionsAndMimes() {
        assertEquals("FLAC", MusicScanner.resolveFormatLabel("song.flac", "audio/flac"))
        assertEquals("MP3", MusicScanner.resolveFormatLabel("song.mp3", "audio/mpeg"))
        assertEquals("WAV", MusicScanner.resolveFormatLabel("song.wav", "audio/wav"))
        assertEquals("OGG", MusicScanner.resolveFormatLabel("unknown", "audio/ogg"))
        assertEquals("AAC", MusicScanner.resolveFormatLabel("unknown", "audio/mp4"))
    }

    @Test
    fun formatUtils_formatsDurationsCountsAndStorageCorrectly() {
        assertEquals("0:00", FormatUtils.formatDuration(0L))
        assertEquals("3:42", FormatUtils.formatDuration(222_000L))
        assertEquals("1:02:05", FormatUtils.formatDuration(3_725_000L))

        assertEquals("1 track", FormatUtils.formatTrackCount(1))
        assertEquals("1,248 tracks", FormatUtils.formatTrackCount(1248))

        assertEquals("512 MB", FormatUtils.formatStorageSize(512L * 1024L * 1024L))
        assertEquals("2.0 GB", FormatUtils.formatStorageSize(2L * 1024L * 1024L * 1024L))

        assertEquals("Good morning", FormatUtils.timeOfDayGreeting(8))
        assertEquals("Good afternoon", FormatUtils.timeOfDayGreeting(14))
        assertEquals("Good evening", FormatUtils.timeOfDayGreeting(21))
    }

    @Test
    fun repeatModeAndPlaybackState_behaveCorrectly() {
        assertEquals(RepeatMode.ALL, RepeatMode.OFF.next())
        assertEquals(RepeatMode.ONE, RepeatMode.ALL.next())
        assertEquals(RepeatMode.OFF, RepeatMode.ONE.next())

        val state = PlaybackState(positionMs = 50_000L, durationMs = 200_000L)
        assertEquals(0.25f, state.progressFraction, 0.001f)

        val clamped = PlaybackState(positionMs = 300_000L, durationMs = 200_000L)
        assertEquals(1.0f, clamped.progressFraction, 0.001f)
    }

    @Test
    fun songAudioSpecLabel_andEqualizerPresets_areWellFormed() {
        val flacSong = Song(
            id = 1L,
            uri = "content://song/1",
            title = "Solaris Drift",
            artist = "Marek Vance",
            album = "Solaris",
            albumArtist = "Marek Vance",
            durationMs = 222_000L,
            artworkPath = null,
            folderPath = "Music",
            fileName = "solaris.flac",
            mimeType = "audio/flac",
            formatLabel = "FLAC",
            bitrateKbps = 1024,
            sampleRateHz = 48000,
            sizeBytes = 32_000_000L,
            dateAddedMs = 1L,
            lastModifiedMs = 1L,
            trackNumber = 1,
            isLiked = false
        )
        assertEquals("48 kHz FLAC", flacSong.audioSpecLabel)

        val offsets = EqualizerPresets.presetOffsetsMb(1, 5)
        assertEquals(5, offsets.size)
        assertTrue(offsets[0] > 0)
    }
}
