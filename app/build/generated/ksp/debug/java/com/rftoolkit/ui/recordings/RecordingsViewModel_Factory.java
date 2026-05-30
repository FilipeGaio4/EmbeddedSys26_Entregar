package com.rftoolkit.ui.recordings;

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
public final class RecordingsViewModel_Factory implements Factory<RecordingsViewModel> {
  private final Provider<RfRepository> repositoryProvider;

  public RecordingsViewModel_Factory(Provider<RfRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public RecordingsViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static RecordingsViewModel_Factory create(Provider<RfRepository> repositoryProvider) {
    return new RecordingsViewModel_Factory(repositoryProvider);
  }

  public static RecordingsViewModel newInstance(RfRepository repository) {
    return new RecordingsViewModel(repository);
  }
}
