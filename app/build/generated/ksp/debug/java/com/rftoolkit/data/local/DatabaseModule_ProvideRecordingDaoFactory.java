package com.rftoolkit.data.local;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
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
    "KotlinInternalInJava"
})
public final class DatabaseModule_ProvideRecordingDaoFactory implements Factory<RecordingDao> {
  private final Provider<RfDatabase> dbProvider;

  public DatabaseModule_ProvideRecordingDaoFactory(Provider<RfDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public RecordingDao get() {
    return provideRecordingDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideRecordingDaoFactory create(Provider<RfDatabase> dbProvider) {
    return new DatabaseModule_ProvideRecordingDaoFactory(dbProvider);
  }

  public static RecordingDao provideRecordingDao(RfDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideRecordingDao(db));
  }
}
