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
public final class ArtistDetailViewModel_Factory implements Factory<ArtistDetailViewModel> {
  private final Provider<SavedStateHandle> savedStateHandleProvider;

  private final Provider<MusicRepository> repositoryProvider;

  private final Provider<PlaybackController> playbackControllerProvider;

  private final Provider<UserPreferencesRepository> preferencesRepositoryProvider;

  public ArtistDetailViewModel_Factory(Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    this.savedStateHandleProvider = savedStateHandleProvider;
    this.repositoryProvider = repositoryProvider;
    this.playbackControllerProvider = playbackControllerProvider;
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  @Override
  public ArtistDetailViewModel get() {
    return newInstance(savedStateHandleProvider.get(), repositoryProvider.get(), playbackControllerProvider.get(), preferencesRepositoryProvider.get());
  }

  public static ArtistDetailViewModel_Factory create(
      javax.inject.Provider<SavedStateHandle> savedStateHandleProvider,
      javax.inject.Provider<MusicRepository> repositoryProvider,
      javax.inject.Provider<PlaybackController> playbackControllerProvider,
      javax.inject.Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new ArtistDetailViewModel_Factory(Providers.asDaggerProvider(savedStateHandleProvider), Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(playbackControllerProvider), Providers.asDaggerProvider(preferencesRepositoryProvider));
  }

  public static ArtistDetailViewModel_Factory create(
      Provider<SavedStateHandle> savedStateHandleProvider,
      Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider,
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new ArtistDetailViewModel_Factory(savedStateHandleProvider, repositoryProvider, playbackControllerProvider, preferencesRepositoryProvider);
  }

  public static ArtistDetailViewModel newInstance(SavedStateHandle savedStateHandle,
      MusicRepository repository, PlaybackController playbackController,
      UserPreferencesRepository preferencesRepository) {
    return new ArtistDetailViewModel(savedStateHandle, repository, playbackController, preferencesRepository);
  }
}
