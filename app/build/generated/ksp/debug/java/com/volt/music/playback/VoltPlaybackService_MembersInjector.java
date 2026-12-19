package com.volt.music.playback;

import com.volt.music.data.preferences.UserPreferencesRepository;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.Provider;
import dagger.internal.Providers;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;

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
public final class VoltPlaybackService_MembersInjector implements MembersInjector<VoltPlaybackService> {
  private final Provider<UserPreferencesRepository> preferencesRepositoryProvider;

  public VoltPlaybackService_MembersInjector(
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    this.preferencesRepositoryProvider = preferencesRepositoryProvider;
  }

  public static MembersInjector<VoltPlaybackService> create(
      Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new VoltPlaybackService_MembersInjector(preferencesRepositoryProvider);
  }

  public static MembersInjector<VoltPlaybackService> create(
      javax.inject.Provider<UserPreferencesRepository> preferencesRepositoryProvider) {
    return new VoltPlaybackService_MembersInjector(Providers.asDaggerProvider(preferencesRepositoryProvider));
  }

  @Override
  public void injectMembers(VoltPlaybackService instance) {
    injectPreferencesRepository(instance, preferencesRepositoryProvider.get());
  }

  @InjectedFieldSignature("com.volt.music.playback.VoltPlaybackService.preferencesRepository")
  public static void injectPreferencesRepository(VoltPlaybackService instance,
      UserPreferencesRepository preferencesRepository) {
    instance.preferencesRepository = preferencesRepository;
  }
}
