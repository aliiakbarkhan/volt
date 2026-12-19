package com.volt.music.di;

import com.volt.music.data.local.VoltDatabase;
import com.volt.music.data.local.dao.RecentPlayDao;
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
public final class DatabaseModule_ProvideRecentPlayDaoFactory implements Factory<RecentPlayDao> {
  private final Provider<VoltDatabase> dbProvider;

  public DatabaseModule_ProvideRecentPlayDaoFactory(Provider<VoltDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public RecentPlayDao get() {
    return provideRecentPlayDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideRecentPlayDaoFactory create(
      javax.inject.Provider<VoltDatabase> dbProvider) {
    return new DatabaseModule_ProvideRecentPlayDaoFactory(Providers.asDaggerProvider(dbProvider));
  }

  public static DatabaseModule_ProvideRecentPlayDaoFactory create(
      Provider<VoltDatabase> dbProvider) {
    return new DatabaseModule_ProvideRecentPlayDaoFactory(dbProvider);
  }

  public static RecentPlayDao provideRecentPlayDao(VoltDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideRecentPlayDao(db));
  }
}
