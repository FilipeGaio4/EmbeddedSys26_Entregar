package com.rftoolkit.ui.capture_manual;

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
public final class CaptureManualViewModel_Factory implements Factory<CaptureManualViewModel> {
  private final Provider<RfRepository> repositoryProvider;

  public CaptureManualViewModel_Factory(Provider<RfRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public CaptureManualViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static CaptureManualViewModel_Factory create(Provider<RfRepository> repositoryProvider) {
    return new CaptureManualViewModel_Factory(repositoryProvider);
  }

  public static CaptureManualViewModel newInstance(RfRepository repository) {
    return new CaptureManualViewModel(repository);
  }
}
