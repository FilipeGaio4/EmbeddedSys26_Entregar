package com.rftoolkit.data.api.interceptors;

import android.content.SharedPreferences;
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
public final class DynamicBaseUrlInterceptor_Factory implements Factory<DynamicBaseUrlInterceptor> {
  private final Provider<SharedPreferences> prefsProvider;

  public DynamicBaseUrlInterceptor_Factory(Provider<SharedPreferences> prefsProvider) {
    this.prefsProvider = prefsProvider;
  }

  @Override
  public DynamicBaseUrlInterceptor get() {
    return newInstance(prefsProvider.get());
  }

  public static DynamicBaseUrlInterceptor_Factory create(
      Provider<SharedPreferences> prefsProvider) {
    return new DynamicBaseUrlInterceptor_Factory(prefsProvider);
  }

  public static DynamicBaseUrlInterceptor newInstance(SharedPreferences prefs) {
    return new DynamicBaseUrlInterceptor(prefs);
  }
}
