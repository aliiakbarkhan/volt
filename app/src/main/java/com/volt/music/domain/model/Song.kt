package com.volt.music.domain.model

data class Song(
    val id: Long,
    val uri: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumArtist: String,
    val durationMs: Long,
    val artworkPath: String?,
    val folderPath: String,
    val fileName: String,
    val mimeType: String,
    val formatLabel: String,
    val bitrateKbps: Int,
    val sampleRateHz: Int,
    val sizeBytes: Long,
    val dateAddedMs: Long,
    val lastModifiedMs: Long,
    val trackNumber: Int,
    val isLiked: Boolean
) {
    val audioSpecLabel: String
        get() = buildString {
            if (sampleRateHz > 0) {
                val khz = if (sampleRateHz % 1000 == 0) {
                    "${sampleRateHz / 1000} kHz"
                } else {
                    String.format(java.util.Locale.US, "%.1f kHz", sampleRateHz / 1000.0)
                }
                append(khz)
            }
            if (bitrateKbps > 0 && formatLabel != "FLAC" && formatLabel != "WAV") {
                if (isNotEmpty()) append(" · ")
                append("$bitrateKbps kbps")
            }
            if (isNotEmpty()) append(" ")
            append(formatLabel)
        }
}
