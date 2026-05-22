package com.black.kcalsearch.data.di;

import com.black.kcalsearch.data.api.KcalSearchApi;
import com.black.retrofit.retrofit.RetrofitFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class NetworkModule_ProvideKcalSearchApiFactory implements Factory<KcalSearchApi> {
  private final Provider<RetrofitFactory> retrofitFactoryProvider;

  private NetworkModule_ProvideKcalSearchApiFactory(
      Provider<RetrofitFactory> retrofitFactoryProvider) {
    this.retrofitFactoryProvider = retrofitFactoryProvider;
  }

  @Override
  public KcalSearchApi get() {
    return provideKcalSearchApi(retrofitFactoryProvider.get());
  }

  public static NetworkModule_ProvideKcalSearchApiFactory create(
      Provider<RetrofitFactory> retrofitFactoryProvider) {
    return new NetworkModule_ProvideKcalSearchApiFactory(retrofitFactoryProvider);
  }

  public static KcalSearchApi provideKcalSearchApi(RetrofitFactory retrofitFactory) {
    return Preconditions.checkNotNullFromProvides(NetworkModule.INSTANCE.provideKcalSearchApi(retrofitFactory));
  }
}
