package com.volt.music.ui.screens.nowplaying;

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
public final class NowPlayingViewModel_Factory implements Factory<NowPlayingViewModel> {
  private final Provider<MusicRepository> repositoryProvider;

  private final Provider<PlaybackController> playbackControllerProvider;

  public NowPlayingViewModel_Factory(Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider) {
    this.repositoryProvider = repositoryProvider;
    this.playbackControllerProvider = playbackControllerProvider;
  }

  @Override
  public NowPlayingViewModel get() {
    return newInstance(repositoryProvider.get(), playbackControllerProvider.get());
  }

  public static NowPlayingViewModel_Factory create(
      javax.inject.Provider<MusicRepository> repositoryProvider,
      javax.inject.Provider<PlaybackController> playbackControllerProvider) {
    return new NowPlayingViewModel_Factory(Providers.asDaggerProvider(repositoryProvider), Providers.asDaggerProvider(playbackControllerProvider));
  }

  public static NowPlayingViewModel_Factory create(Provider<MusicRepository> repositoryProvider,
      Provider<PlaybackController> playbackControllerProvider) {
    return new NowPlayingViewModel_Factory(repositoryProvider, playbackControllerProvider);
  }

  public static NowPlayingViewModel newInstance(MusicRepository repository,
      PlaybackController playbackController) {
    return new NowPlayingViewModel(repository, playbackController);
  }
}
