package com.volt.music.data.scanner;

import android.content.Context;
import com.volt.music.data.local.dao.MusicFolderDao;
import com.volt.music.data.local.dao.SongDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class MusicScanner_Factory implements Factory<MusicScanner> {
  private final Provider<Context> contextProvider;

  private final Provider<SongDao> songDaoProvider;

  private final Provider<MusicFolderDao> musicFolderDaoProvider;

  public MusicScanner_Factory(Provider<Context> contextProvider, Provider<SongDao> songDaoProvider,
      Provider<MusicFolderDao> musicFolderDaoProvider) {
    this.contextProvider = contextProvider;
    this.songDaoProvider = songDaoProvider;
    this.musicFolderDaoProvider = musicFolderDaoProvider;
  }

  @Override
  public MusicScanner get() {
    return newInstance(contextProvider.get(), songDaoProvider.get(), musicFolderDaoProvider.get());
  }

  public static MusicScanner_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<SongDao> songDaoProvider,
      javax.inject.Provider<MusicFolderDao> musicFolderDaoProvider) {
    return new MusicScanner_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(songDaoProvider), Providers.asDaggerProvider(musicFolderDaoProvider));
  }

  public static MusicScanner_Factory create(Provider<Context> contextProvider,
      Provider<SongDao> songDaoProvider, Provider<MusicFolderDao> musicFolderDaoProvider) {
    return new MusicScanner_Factory(contextProvider, songDaoProvider, musicFolderDaoProvider);
  }

  public static MusicScanner newInstance(Context context, SongDao songDao,
      MusicFolderDao musicFolderDao) {
    return new MusicScanner(context, songDao, musicFolderDao);
  }
}
