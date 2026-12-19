package com.volt.music.ui.screens.library;

import androidx.lifecycle.SavedStateHandle;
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
public final class PlaylistDetailViewModel_Factory implements Factory<PlaylistDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<MusicRepository> repositoryProvider;

  private final Provider<PlaybackController> playbackControllerProvider;

  private final Provider<UserPreferencesRepository> preferencesRepositoryProvider;

  public PlaylistDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.repositoryProvider = repositoryProvider;
    this.playbackControllerProvider = playbackControllerProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  @Override
  public PlaylistDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), repositoryProvider.get(), playbackControllerProvider.get(), preferencesRepositoryProvider.get());
  }

  public static PlaylistDetailViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<MusicRepository> repositoryProvider,
      javax.inject.Provider<PlaybackController> playbackControllerProvider,
      javax.inject.Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new PlaylistDetailViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(playbackControllerProvider), Providers.asDaggerProvider(preferencesRepositoryProvider));
  }

  public static PlaylistDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new PlaylistDetailViewModel_Factory(savedStateHandleProvider, repositoryProvider, playbackControllerProvider, preferencesRepositoryProvider);
  }

  public static PlaylistDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      MusicRepository repository, PlaybackController playbackController,
      UserPreferencesRepository preferencesRepository) {
    return new PlaylistDetailViewModel(savedStateHandle, repository, playbackController, preferencesRepository);
  }
}
