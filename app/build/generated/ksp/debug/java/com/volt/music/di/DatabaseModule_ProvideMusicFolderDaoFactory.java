package com.volt.music.di;

import com.volt.music.data.local.VoltDatabase;
import com.volt.music.data.local.dao.MusicFolderDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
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
public final class DatabaseModule_ProvideMusicFolderDaoFactory implements Factory<MusicFolderDao> {
  private final Provider<VoltDatabase> dbProvider;

  public DatabaseModule_ProvideMusicFolderDaoFactory(Provider<VoltDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public MusicFolderDao get() {
    return provideMusicFolderDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideMusicFolderDaoFactory create(
      javax.inject.Provider<VoltDatabase> dbProvider) {
    return new DatabaseModule_ProvideMusicFolderDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DatabaseModule_ProvideMusicFolderDaoFactory create(
      Provider<VoltDatabase> dbProvider) {
    return new DatabaseModule_ProvideMusicFolderDaoFactory(dbProvider);
  }

  public static MusicFolderDao provideMusicFolderDao(VoltDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideMusicFolderDao(db));
  }
}
