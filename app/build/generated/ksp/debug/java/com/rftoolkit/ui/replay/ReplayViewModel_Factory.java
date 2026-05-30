package com.rftoolkit.ui.replay;

import androidx.lifecycle.SavedStateHandle;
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
public final class ReplayViewModel_Factory implements Factory<ReplayViewModel> {
  private final Provider<RfRepository> repositoryProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public ReplayViewModel_Factory(Provider<RfRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.repositoryProvider = repositoryProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public ReplayViewModel get() {
    return newInstance(repositoryProvider.get(), savedStateHandleProvider.get());
  }

  public static ReplayViewModel_Factory create(Provider<RfRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new ReplayViewModel_Factory(repositoryProvider, savedStateHandleProvider);
  }

  public static ReplayViewModel newInstance(RfRepository repository,
      SavedStateHandle savedStateHandle) {
    return new ReplayViewModel(repository, savedStateHandle);
  }
}
