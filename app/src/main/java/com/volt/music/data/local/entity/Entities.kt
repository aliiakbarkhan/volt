package com.volt.music.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.volt.music.domain.model.MusicFolder
import com.volt.music.domain.model.Song

@Entity(
    tableName = "songs",
    indices = [
        Index(value = ["uri"], unique = true),
        Index(value = ["artist"]),
        Index(value = ["album"]),
        Index(value = ["isLiked"])
    ]
)
data class SongEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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
    val isLiked: Boolean = false
) {
    fun toDomain(): Song = Song(
        id = id,
        uri = uri,
        title = title,
        artist = artist,
        album = album,
        albumArtist = albumArtist,
        durationMs = durationMs,
        artworkPath = artworkPath,
        folderPath = folderPath,
        fileName = fileName,
        mimeType = mimeType,
        formatLabel = formatLabel,
        bitrateKbps = bitrateKbps,
        sampleRateHz = sampleRateHz,
        sizeBytes = sizeBytes,
        dateAddedMs = dateAddedMs,
        lastModifiedMs = lastModifiedMs,
        trackNumber = trackNumber,
        isLiked = isLiked
    )
}

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val createdAtMs: Long
)

@Entity(
    tableName = "playlist_songs",
    primaryKeys = ["playlistId", "songId"],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class,
            parentColumns = ["id"],
            childColumns = ["playlistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SongEntity::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["songId"]),
        Index(value = ["playlistId", "position"])
    ]
)
data class PlaylistSongCrossRef(
    val playlistId: Long,
    val songId: Long,
    val position: Int
)

@Entity(tableName = "recent_plays")
data class RecentPlayEntity(
    @PrimaryKey val idKey: String,
    val itemType: String,
    val itemKey: String,
    val title: String,
    val subtitle: String,
    val artworkPath: String?,
    val playedAtMs: Long
)

@Entity(tableName = "music_folders")
data class MusicFolderEntity(
    @PrimaryKey val treeUri: String,
    val displayName: String,
    val lastScannedAtMs: Long? = null,
    val trackCount: Int = 0
) {
    fun toDomain(): MusicFolder = MusicFolder(
        treeUri = treeUri,
        displayName = displayName,
        lastScannedAtMs = lastScannedAtMs,
        trackCount = trackCount
    )
}
