package com.volt.music.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.volt.music.data.local.dao.MusicFolderDao
import com.volt.music.data.local.dao.PlaylistDao
import com.volt.music.data.local.dao.RecentPlayDao
import com.volt.music.data.local.dao.SongDao
import com.volt.music.data.local.entity.MusicFolderEntity
import com.volt.music.data.local.entity.PlaylistEntity
import com.volt.music.data.local.entity.PlaylistSongCrossRef
import com.volt.music.data.local.entity.RecentPlayEntity
import com.volt.music.data.local.entity.SongEntity

@Database(
    entities = [
        SongEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        RecentPlayEntity::class,
        MusicFolderEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class VoltDatabase : RoomDatabase() {
    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun recentPlayDao(): RecentPlayDao
    abstract fun musicFolderDao(): MusicFolderDao
}
