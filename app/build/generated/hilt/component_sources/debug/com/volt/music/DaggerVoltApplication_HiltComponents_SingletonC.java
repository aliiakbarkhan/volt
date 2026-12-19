package com.volt.music;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.errorprone.annotations.CanIgnoreReturnValue;
import com.volt.music.data.local.VoltDatabase;
import com.volt.music.data.local.dao.MusicFolderDao;
import com.volt.music.data.local.dao.PlaylistDao;
import com.volt.music.data.local.dao.RecentPlayDao;
import com.volt.music.data.local.dao.SongDao;
import com.volt.music.data.preferences.UserPreferencesRepository;
import com.volt.music.data.repository.MusicRepository;
import com.volt.music.data.scanner.MusicScanner;
import com.volt.music.di.DatabaseModule_ProvideDatabaseFactory;
import com.volt.music.di.DatabaseModule_ProvideMusicFolderDaoFactory;
import com.volt.music.di.DatabaseModule_ProvidePlaylistDaoFactory;
import com.volt.music.di.DatabaseModule_ProvideRecentPlayDaoFactory;
import com.volt.music.di.DatabaseModule_ProvideSongDaoFactory;
import com.volt.music.playback.PlaybackController;
import com.volt.music.playback.VoltPlaybackService;
import com.volt.music.playback.VoltPlaybackService_MembersInjector;
import com.volt.music.ui.MainRootViewModel;
import com.volt.music.ui.MainRootViewModel_HiltModules;
import com.volt.music.ui.MainRootViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.MainRootViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.home.HomeViewModel;
import com.volt.music.ui.screens.home.HomeViewModel_HiltModules;
import com.volt.music.ui.screens.home.HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.home.HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.library.AlbumDetailViewModel;
import com.volt.music.ui.screens.library.AlbumDetailViewModel_HiltModules;
import com.volt.music.ui.screens.library.AlbumDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.library.AlbumDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.library.ArtistDetailViewModel;
import com.volt.music.ui.screens.library.ArtistDetailViewModel_HiltModules;
import com.volt.music.ui.screens.library.ArtistDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.library.ArtistDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.library.LikedSongsViewModel;
import com.volt.music.ui.screens.library.LikedSongsViewModel_HiltModules;
import com.volt.music.ui.screens.library.LikedSongsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.library.LikedSongsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.library.PlaylistDetailViewModel;
import com.volt.music.ui.screens.library.PlaylistDetailViewModel_HiltModules;
import com.volt.music.ui.screens.library.PlaylistDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.library.PlaylistDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.library.YourLibraryViewModel;
import com.volt.music.ui.screens.library.YourLibraryViewModel_HiltModules;
import com.volt.music.ui.screens.library.YourLibraryViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.library.YourLibraryViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.nowplaying.NowPlayingViewModel;
import com.volt.music.ui.screens.nowplaying.NowPlayingViewModel_HiltModules;
import com.volt.music.ui.screens.nowplaying.NowPlayingViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.nowplaying.NowPlayingViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.profile.ProfileSettingsViewModel;
import com.volt.music.ui.screens.profile.ProfileSettingsViewModel_HiltModules;
import com.volt.music.ui.screens.profile.ProfileSettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.profile.ProfileSettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.volt.music.ui.screens.search.SearchViewModel;
import com.volt.music.ui.screens.search.SearchViewModel_HiltModules;
import com.volt.music.ui.screens.search.SearchViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.volt.music.ui.screens.search.SearchViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerVoltApplication_HiltComponents_SingletonC {
  private DaggerVoltApplication_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public VoltApplication_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements VoltApplication_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public VoltApplication_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements VoltApplication_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public VoltApplication_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements VoltApplication_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public VoltApplication_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements VoltApplication_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public VoltApplication_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements VoltApplication_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public VoltApplication_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements VoltApplication_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public VoltApplication_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements VoltApplication_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public VoltApplication_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends VoltApplication_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends VoltApplication_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends VoltApplication_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends VoltApplication_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity mainActivity) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(ImmutableMap.<String, Boolean>builderWithExpectedSize(10).put(AlbumDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AlbumDetailViewModel_HiltModules.KeyModule.provide()).put(ArtistDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ArtistDetailViewModel_HiltModules.KeyModule.provide()).put(HomeViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, HomeViewModel_HiltModules.KeyModule.provide()).put(LikedSongsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, LikedSongsViewModel_HiltModules.KeyModule.provide()).put(MainRootViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MainRootViewModel_HiltModules.KeyModule.provide()).put(NowPlayingViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, NowPlayingViewModel_HiltModules.KeyModule.provide()).put(PlaylistDetailViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, PlaylistDetailViewModel_HiltModules.KeyModule.provide()).put(ProfileSettingsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ProfileSettingsViewModel_HiltModules.KeyModule.provide()).put(SearchViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, SearchViewModel_HiltModules.KeyModule.provide()).put(YourLibraryViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, YourLibraryViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends VoltApplication_HiltComponents.ViewModelC {
    private final SavedStateHandle savedStateHandle;

    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<AlbumDetailViewModel> albumDetailViewModelProvider;

    private Provider<ArtistDetailViewModel> artistDetailViewModelProvider;

    private Provider<HomeViewModel> homeViewModelProvider;

    private Provider<LikedSongsViewModel> likedSongsViewModelProvider;

    private Provider<MainRootViewModel> mainRootViewModelProvider;

    private Provider<NowPlayingViewModel> nowPlayingViewModelProvider;

    private Provider<PlaylistDetailViewModel> playlistDetailViewModelProvider;

    private Provider<ProfileSettingsViewModel> profileSettingsViewModelProvider;

    private Provider<SearchViewModel> searchViewModelProvider;

    private Provider<YourLibraryViewModel> yourLibraryViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.savedStateHandle = savedStateHandleParam;
      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.albumDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.artistDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.homeViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.likedSongsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.mainRootViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.nowPlayingViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.playlistDetailViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.profileSettingsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.searchViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.yourLibraryViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(ImmutableMap.<String, javax.inject.Provider<ViewModel>>builderWithExpectedSize(10).put(AlbumDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) albumDetailViewModelProvider)).put(ArtistDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) artistDetailViewModelProvider)).put(HomeViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) homeViewModelProvider)).put(LikedSongsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) likedSongsViewModelProvider)).put(MainRootViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) mainRootViewModelProvider)).put(NowPlayingViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) nowPlayingViewModelProvider)).put(PlaylistDetailViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) playlistDetailViewModelProvider)).put(ProfileSettingsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) profileSettingsViewModelProvider)).put(SearchViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) searchViewModelProvider)).put(YourLibraryViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) yourLibraryViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return ImmutableMap.<Class<?>, Object>of();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.volt.music.ui.screens.library.AlbumDetailViewModel 
          return (T) new AlbumDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 1: // com.volt.music.ui.screens.library.ArtistDetailViewModel 
          return (T) new ArtistDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 2: // com.volt.music.ui.screens.home.HomeViewModel 
          return (T) new HomeViewModel(singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 3: // com.volt.music.ui.screens.library.LikedSongsViewModel 
          return (T) new LikedSongsViewModel(singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 4: // com.volt.music.ui.MainRootViewModel 
          return (T) new MainRootViewModel(singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 5: // com.volt.music.ui.screens.nowplaying.NowPlayingViewModel 
          return (T) new NowPlayingViewModel(singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get());

          case 6: // com.volt.music.ui.screens.library.PlaylistDetailViewModel 
          return (T) new PlaylistDetailViewModel(viewModelCImpl.savedStateHandle, singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 7: // com.volt.music.ui.screens.profile.ProfileSettingsViewModel 
          return (T) new ProfileSettingsViewModel(singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get());

          case 8: // com.volt.music.ui.screens.search.SearchViewModel 
          return (T) new SearchViewModel(singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 9: // com.volt.music.ui.screens.library.YourLibraryViewModel 
          return (T) new YourLibraryViewModel(singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.playbackControllerProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends VoltApplication_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends VoltApplication_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }

    @Override
    public void injectVoltPlaybackService(VoltPlaybackService voltPlaybackService) {
      injectVoltPlaybackService2(voltPlaybackService);
    }

    @CanIgnoreReturnValue
    private VoltPlaybackService injectVoltPlaybackService2(VoltPlaybackService instance) {
      VoltPlaybackService_MembersInjector.injectPreferencesRepository(instance, singletonCImpl.userPreferencesRepositoryProvider.get());
      return instance;
    }
  }

  private static final class SingletonCImpl extends VoltApplication_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<VoltDatabase> provideDatabaseProvider;

    private Provider<MusicScanner> musicScannerProvider;

    private Provider<MusicRepository> musicRepositoryProvider;

    private Provider<UserPreferencesRepository> userPreferencesRepositoryProvider;

    private Provider<PlaybackController> playbackControllerProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    private SongDao songDao() {
      return DatabaseModule_ProvideSongDaoFactory.provideSongDao(provideDatabaseProvider.get());
    }

    private PlaylistDao playlistDao() {
      return DatabaseModule_ProvidePlaylistDaoFactory.providePlaylistDao(provideDatabaseProvider.get());
    }

    private RecentPlayDao recentPlayDao() {
      return DatabaseModule_ProvideRecentPlayDaoFactory.provideRecentPlayDao(provideDatabaseProvider.get());
    }

    private MusicFolderDao musicFolderDao() {
      return DatabaseModule_ProvideMusicFolderDaoFactory.provideMusicFolderDao(provideDatabaseProvider.get());
    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideDatabaseProvider = DoubleCheck.provider(new SwitchingProvider<VoltDatabase>(singletonCImpl, 1));
      this.musicScannerProvider = DoubleCheck.provider(new SwitchingProvider<MusicScanner>(singletonCImpl, 2));
      this.musicRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<MusicRepository>(singletonCImpl, 0));
      this.userPreferencesRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<UserPreferencesRepository>(singletonCImpl, 4));
      this.playbackControllerProvider = DoubleCheck.provider(new SwitchingProvider<PlaybackController>(singletonCImpl, 3));
    }

    @Override
    public void injectVoltApplication(VoltApplication voltApplication) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return ImmutableSet.<Boolean>of();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.volt.music.data.repository.MusicRepository 
          return (T) new MusicRepository(singletonCImpl.songDao(), singletonCImpl.playlistDao(), singletonCImpl.recentPlayDao(), singletonCImpl.musicFolderDao(), singletonCImpl.musicScannerProvider.get());

          case 1: // com.volt.music.data.local.VoltDatabase 
          return (T) DatabaseModule_ProvideDatabaseFactory.provideDatabase(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          case 2: // com.volt.music.data.scanner.MusicScanner 
          return (T) new MusicScanner(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.songDao(), singletonCImpl.musicFolderDao());

          case 3: // com.volt.music.playback.PlaybackController 
          return (T) new PlaybackController(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule), singletonCImpl.musicRepositoryProvider.get(), singletonCImpl.userPreferencesRepositoryProvider.get());

          case 4: // com.volt.music.data.preferences.UserPreferencesRepository 
          return (T) new UserPreferencesRepository(ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
