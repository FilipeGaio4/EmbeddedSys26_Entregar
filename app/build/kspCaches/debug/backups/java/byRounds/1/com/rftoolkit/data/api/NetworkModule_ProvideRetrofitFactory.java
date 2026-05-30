package com.rftoolkit.data.api;

import android.content.SharedPreferences;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;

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
public final class NetworkModule_ProvideRetrofitFactory implements Factory<Retrofit> {
  private final Provider<SharedPreferences> prefsProvider;

  private final Provider<OkHttpClient> clientProvider;

  public NetworkModule_ProvideRetrofitFactory(Provider<SharedPreferences> prefsProvider,
      Provider<OkHttpClient> clientProvider) {
    this.prefsProvider = prefsProvider;
    this.clientProvider = clientProvider;
  }

  @Override
  public Retrofit get() {
    return provideRetrofit(prefsProvider.get(), clientProvider.get());
  }

  public static NetworkModule_ProvideRetrofitFactory create(
      Provider<SharedPreferences> prefsProvider, Provider<OkHttpClient> clientProvider) {
    return new NetworkModule_ProvideRetrofitFactory(prefsProvider, clientProvider);
  }

  public static Retrofit provideRetrofit(SharedPreferences prefs, OkHttpClient client) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideRetrofit(prefs, client));
  }
}
