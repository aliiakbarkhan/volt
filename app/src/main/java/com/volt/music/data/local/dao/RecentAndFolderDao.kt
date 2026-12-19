package com.volt.music.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.volt.music.data.local.entity.MusicFolderEntity
import com.volt.music.data.local.entity.RecentPlayEntity
import com.volt.music.data.local.entity.SongEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentPlayDao {

    @Query("SELECT * FROM recent_plays ORDER BY playedAtMs DESC LIMIT :limit")
    fun observeRecentItems(limit: Int = 20): Flow<List<RecentPlayEntity>>

    @Query(
        """
        SELECT s.* FROM songs s
        INNER JOIN recent_plays r ON CAST(s.id AS TEXT) = r.itemKey
        WHERE r.itemType = 'SONG'
        ORDER BY r.playedAtMs DESC
        LIMIT :limit
        """
    )
    fun observeRecentSongs(limit: Int = 15): Flow<List<SongEntity>>

    @Query("SELECT * FROM recent_plays WHERE itemType = :type ORDER BY playedAtMs DESC LIMIT :limit")
    fun observeRecentByType(type: String, limit: Int = 10): Flow<List<RecentPlayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRecent(entity: RecentPlayEntity)

    @Query("DELETE FROM recent_plays")
    suspend fun clearAll()
}

@Dao
interface MusicFolderDao {

    @Query("SELECT * FROM music_folders LIMIT 1")
    fun observeSelectedFolder(): Flow<MusicFolderEntity?>

    @Query("SELECT * FROM music_folders LIMIT 1")
    suspend fun getSelectedFolderOnce(): MusicFolderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolder(folder: MusicFolderEntity)

    @Query("UPDATE music_folders SET lastScannedAtMs = :timestampMs, trackCount = :trackCount WHERE treeUri = :treeUri")
    suspend fun updateScanInfo(treeUri: String, timestampMs: Long, trackCount: Int)

    @Query("DELETE FROM music_folders")
    suspend fun clearFolder()
}
