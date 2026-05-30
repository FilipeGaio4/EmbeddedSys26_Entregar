package com.rftoolkit.ui.jam;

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
public final class JamViewModel_Factory implements Factory<JamViewModel> {
  private final Provider<RfRepository> repositoryProvider;

  public JamViewModel_Factory(Provider<RfRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public JamViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static JamViewModel_Factory create(Provider<RfRepository> repositoryProvider) {
    return new JamViewModel_Factory(repositoryProvider);
  }

  public static JamViewModel newInstance(RfRepository repository) {
    return new JamViewModel(repository);
  }
}
