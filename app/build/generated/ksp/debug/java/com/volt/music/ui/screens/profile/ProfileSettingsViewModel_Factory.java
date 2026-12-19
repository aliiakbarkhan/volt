package com.volt.music.ui.screens.profile;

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
public final class ProfileSettingsViewModel_Factory implements Factory<ProfileSettingsViewModel> {
  private final Provider<MusicRepository> repositoryProvider;

  private final Provider<UserPreferencesRepository> preferencesRepositoryProvider;

  private final Provider<PlaybackController> playbackControllerProvider;

  public ProfileSettingsViewModel_Factory(Provider<MusicRepository> repositoryProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider,
      Provider<PlaybackController> playbackControllerProvider) {
    this.repositoryProvider = repositoryProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
    this.playbackControllerProvider = playbackControllerProvider;
  }

  @Override
  public ProfileSettingsViewModel get() {
    return newInstance(repositoryProvider.get(), preferencesRepositoryProvider.get(), playbackControllerProvider.get());
  }

  public static ProfileSettingsViewModel_Factory create(
      javax.inject.Provider<MusicRepository> repositoryProvider,
      javax.inject.Provider<UserPreferencesRepository> preferencesRepositoryProvider,
      javax.inject.Provider<PlaybackController> playbackControllerProvider) {
    return new ProfileSettingsViewModel_Factory(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(preferencesRepositoryProvider), Providers.asDaggerProvider(playbackControllerProvider));
  }

  public static ProfileSettingsViewModel_Factory create(
      Provider<MusicRepository> repositoryProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider,
      Provider<PlaybackController> playbackControllerProvider) {
    return new ProfileSettingsViewModel_Factory(repositoryProvider, preferencesRepositoryProvider, playbackControllerProvider);
  }

  public static ProfileSettingsViewModel newInstance(MusicRepository repository,
      UserPreferencesRepository preferencesRepository, PlaybackController playbackController) {
    return new ProfileSettingsViewModel(repository, preferencesRepository, playbackController);
  }
}
