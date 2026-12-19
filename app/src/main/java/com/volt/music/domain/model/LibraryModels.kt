package com.volt.music.domain.model

data class Album(
    val name: String,
    val artist: String,
    val trackCount: Int,
    val totalDurationMs: Long,
    val artworkPath: String?
)

data class Artist(
    val name: String,
    val albumCount: Int,
    val trackCount: Int,
    val artworkPath: String?
)

data class Playlist(
    val id: Long,
    val name: String,
    val createdAtMs: Long,
    val trackCount: Int,
    val artworkPath: String?
)

data class LibraryStats(
    val totalSongs: Int = 0,
    val totalAlbums: Int = 0,
    val totalArtists: Int = 0,
    val totalSizeBytes: Long = 0L,
    val totalDurationMs: Long = 0L
)

data class MusicFolder(
    val treeUri: String,
    val displayName: String,
    val lastScannedAtMs: Long?,
    val trackCount: Int
)
