package com.rftoolkit.ui.capture_auto;

import com.rftoolkit.data.repository.RfRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
    "KotlinInternalInJava"
})
public final class CaptureAutoViewModel_Factory implements Factory<CaptureAutoViewModel> {
  private final Provider<RfRepository> repositoryProvider;

  public CaptureAutoViewModel_Factory(Provider<RfRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public CaptureAutoViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static CaptureAutoViewModel_Factory create(Provider<RfRepository> repositoryProvider) {
    return new CaptureAutoViewModel_Factory(repositoryProvider);
  }

  public static CaptureAutoViewModel newInstance(RfRepository repository) {
    return new CaptureAutoViewModel(repository);
  }
}
