package com.rftoolkit.data.repository;

import android.content.Context;
import com.rftoolkit.data.api.RfApiService;
import com.rftoolkit.data.local.RecordingDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class RfRepository_Factory implements Factory<RfRepository> {
  private final Provider<RfApiService> apiProvider;

  private final Provider<RecordingDao> recordingDaoProvider;

  private final Provider<Context> contextProvider;

  public RfRepository_Factory(Provider<RfApiService> apiProvider,
      Provider<RecordingDao> recordingDaoProvider, Provider<Context> contextProvider) {
    this.apiProvider = apiProvider;
    this.recordingDaoProvider = recordingDaoProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public RfRepository get() {
    return newInstance(apiProvider.get(), recordingDaoProvider.get(), contextProvider.get());
  }

  public static RfRepository_Factory create(Provider<RfApiService> apiProvider,
      Provider<RecordingDao> recordingDaoProvider, Provider<Context> contextProvider) {
    return new RfRepository_Factory(apiProvider, recordingDaoProvider, contextProvider);
  }

  public static RfRepository newInstance(RfApiService api, RecordingDao recordingDao,
      Context context) {
    return new RfRepository(api, recordingDao, context);
  }
}
