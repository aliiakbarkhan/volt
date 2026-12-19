package com.volt.music.di

import android.content.Context
import androidx.room.Room
import com.volt.music.data.local.VoltDatabase
import com.volt.music.data.local.dao.MusicFolderDao
import com.volt.music.data.local.dao.PlaylistDao
import com.volt.music.data.local.dao.RecentPlayDao
import com.volt.music.data.local.dao.SongDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): VoltDatabase =
        Room.databaseBuilder(
            context,
            VoltDatabase::class.java,
            "volt_music.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideSongDao(db: VoltDatabase): SongDao = db.songDao()

    @Provides
    fun providePlaylistDao(db: VoltDatabase): PlaylistDao = db.playlistDao()

    @Provides
    fun provideRecentPlayDao(db: VoltDatabase): RecentPlayDao = db.recentPlayDao()

    @Provides
    fun provideMusicFolderDao(db: VoltDatabase): MusicFolderDao = db.musicFolderDao()
}
