package com.rftoolkit.ui.menu;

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
public final class MenuViewModel_Factory implements Factory<MenuViewModel> {
  private final Provider<RfRepository> repositoryProvider;

  public MenuViewModel_Factory(Provider<RfRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public MenuViewModel get() {
    return newInstance(repositoryProvider.get());
  }

  public static MenuViewModel_Factory create(Provider<RfRepository> repositoryProvider) {
    return new MenuViewModel_Factory(repositoryProvider);
  }

  public static MenuViewModel newInstance(RfRepository repository) {
    return new MenuViewModel(repository);
  }
}
