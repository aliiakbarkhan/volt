package com.volt.music.domain.model

enum class SortOrder(val label: String) {
    RECENTLY_ADDED("Recently added"),
    NAME("Name"),
    ARTIST("Artist"),
    ALBUM("Album"),
    DURATION("Duration")
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE;

    fun next(): RepeatMode = when (this) {
        OFF -> ALL
        ALL -> ONE
        ONE -> OFF
    }
}

data class ScanState(
    val isScanning: Boolean = false,
    val scannedCount: Int = 0,
    val addedCount: Int = 0,
    val currentFile: String = "",
    val errorMessage: String? = null
)
