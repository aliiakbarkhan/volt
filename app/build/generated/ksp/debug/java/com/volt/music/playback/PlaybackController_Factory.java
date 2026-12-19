package com.volt.music.playback;

import android.content.Context;
import com.volt.music.data.preferences.UserPreferencesRepository;
import com.volt.music.data.repository.MusicRepository;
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
public final class PlaybackController_Factory implements Factory<PlaybackController> {
  private final Provider<Context> contextProvider;

  private final Provider<MusicRepository> musicRepositoryProvider;

  private final Provider<UserPreferencesRepository> preferencesRepositoryProvider;

  public PlaybackController_Factory(Provider<Context> contextProvider,
      Provider<MusicRepository> musicRepositoryProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    this.contextProvider = contextProvider;
    this.musicRepositoryProvider = musicRepositoryProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  @Override
  public PlaybackController get() {
    return newInstance(contextProvider.get(), musicRepositoryProvider.get(), preferencesRepositoryProvider.get());
  }

  public static PlaybackController_Factory create(javax.inject.Provider<Context> contextProvider,
      javax.inject.Provider<MusicRepository> musicRepositoryProvider,
      javax.inject.Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new PlaybackController_Factory(Providers.asDaggerProvider(contextProvider), Providers.asDaggerProvider(musicRepositoryProvider), Providers.asDaggerProvider(preferencesRepositoryProvider));
  }

  public static PlaybackController_Factory create(Provider<Context> contextProvider,
      Provider<MusicRepository> musicRepositoryProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new PlaybackController_Factory(contextProvider, musicRepositoryProvider, preferencesRepositoryProvider);
  }

  public static PlaybackController newInstance(Context context, MusicRepository musicRepository,
      UserPreferencesRepository preferencesRepository) {
    return new PlaybackController(context, musicRepository, preferencesRepository);
  }
}
