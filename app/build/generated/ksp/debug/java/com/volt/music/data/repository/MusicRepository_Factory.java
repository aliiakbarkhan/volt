package com.volt.music.data.repository;

import com.volt.music.data.local.dao.MusicFolderDao;
import com.volt.music.data.local.dao.PlaylistDao;
import com.volt.music.data.local.dao.RecentPlayDao;
import com.volt.music.data.local.dao.SongDao;
import com.volt.music.data.scanner.MusicScanner;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class MusicRepository_Factory implements Factory<MusicRepository> {
  private final Provider<SongDao> songDaoProvider;

  private final Provider<PlaylistDao> playlistDaoProvider;

  private final Provider<RecentPlayDao> recentPlayDaoProvider;

  private final Provider<MusicFolderDao> musicFolderDaoProvider;

  private final Provider<MusicScanner> scannerProvider;

  public MusicRepository_Factory(Provider<SongDao> songDaoProvider,
      Provider<PlaylistDao> playlistDaoProvider, Provider<RecentPlayDao> recentPlayDaoProvider,
      Provider<MusicFolderDao> musicFolderDaoProvider, Provider<MusicScanner> scannerProvider) {
    this.songDaoProvider = songDaoProvider;
    this.playlistDaoProvider = playlistDaoProvider;
    this.recentPlayDaoProvider = recentPlayDaoProvider;
    this.musicFolderDaoProvider = musicFolderDaoProvider;
    this.scannerProvider = scannerProvider;
  }

  @Override
  public MusicRepository get() {
    return newInstance(songDaoProvider.get(), playlistDaoProvider.get(), recentPlayDaoProvider.get(), musicFolderDaoProvider.get(), scannerProvider.get());
  }

  public static MusicRepository_Factory create(javax.inject.Provider<SongDao> songDaoProvider,
      javax.inject.Provider<PlaylistDao> playlistDaoProvider,
      javax.inject.Provider<RecentPlayDao> recentPlayDaoProvider,
      javax.inject.Provider<MusicFolderDao> musicFolderDaoProvider,
      javax.inject.Provider<MusicScanner> scannerProvider) {
    return new MusicRepository_Factory(Providers.asDaggerProvider(songDaoProvider), Providers.asDaggerProvider(playlistDaoProvider), Providers.asDaggerProvider(recentPlayDaoProvider), Providers.asDaggerProvider(musicFolderDaoProvider), Providers.asDaggerProvider(scannerProvider));
  }

  public static MusicRepository_Factory create(Provider<SongDao> songDaoProvider,
      Provider<PlaylistDao> playlistDaoProvider, Provider<RecentPlayDao> recentPlayDaoProvider,
      Provider<MusicFolderDao> musicFolderDaoProvider, Provider<MusicScanner> scannerProvider) {
    return new MusicRepository_Factory(songDaoProvider, playlistDaoProvider, recentPlayDaoProvider, musicFolderDaoProvider, scannerProvider);
  }

  public static MusicRepository newInstance(SongDao songDao, PlaylistDao playlistDao,
      RecentPlayDao recentPlayDao, MusicFolderDao musicFolderDao, MusicScanner scanner) {
    return new MusicRepository(songDao, playlistDao, recentPlayDao, musicFolderDao, scanner);
  }
}
