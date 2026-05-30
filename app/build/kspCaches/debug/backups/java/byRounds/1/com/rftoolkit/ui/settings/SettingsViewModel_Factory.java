package com.rftoolkit.ui.settings;

import android.content.SharedPreferences;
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
public final class SettingsViewModel_Factory implements Factory<SettingsViewModel> {
  private final Provider<SharedPreferences> prefsProvider;

  private final Provider<RfRepository> repositoryProvider;

  public SettingsViewModel_Factory(Provider<SharedPreferences> prefsProvider,
      Provider<RfRepository> repositoryProvider) {
    this.prefsProvider = prefsProvider;
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public SettingsViewModel get() {
    return newInstance(prefsProvider.get(), repositoryProvider.get());
  }

  public static SettingsViewModel_Factory create(Provider<SharedPreferences> prefsProvider,
      Provider<RfRepository> repositoryProvider) {
    return new SettingsViewModel_Factory(prefsProvider, repositoryProvider);
  }

  public static SettingsViewModel newInstance(SharedPreferences prefs, RfRepository repository) {
    return new SettingsViewModel(prefs, repository);
  }
}
