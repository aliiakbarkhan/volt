package com.volt.music.ui.screens.library;

import com.volt.music.data.preferences.UserPreferencesRepository;
import com.volt.music.data.repository.MusicRepository;
import com.volt.music.playback.PlaybackController;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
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
public final class YourLibraryViewModel_Factory implements Factory<YourLibraryViewModel> {
  private final Provider<MusicRepository> repositoryProvider;

  private final Provider<PlaybackController> playbackControllerProvider;

  private final Provider<UserPreferencesRepository> preferencesRepositoryProvider;

  public YourLibraryViewModel_Factory(Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    this.repositoryProvider = repositoryProvider;
    this.playbackControllerProvider = playbackControllerProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  @Override
  public YourLibraryViewModel get() {
    return newInstance(repositoryProvider.get(), playbackControllerProvider.get(), preferencesRepositoryProvider.get());
  }

  public static YourLibraryViewModel_Factory create(
      javax.inject.Provider<MusicRepository> repositoryProvider,
      javax.inject.Provider<PlaybackController> playbackControllerProvider,
      javax.inject.Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new YourLibraryViewModel_Factory(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(playbackControllerProvider), Providers.asDaggerProvider(preferencesRepositoryProvider));
  }

  public static YourLibraryViewModel_Factory create(Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new YourLibraryViewModel_Factory(repositoryProvider, playbackControllerProvider, preferencesRepositoryProvider);
  }

  public static YourLibraryViewModel newInstance(MusicRepository repository,
      PlaybackController playbackController, UserPreferencesRepository preferencesRepository) {
    return new YourLibraryViewModel(repository, playbackController, preferencesRepository);
  }
}
