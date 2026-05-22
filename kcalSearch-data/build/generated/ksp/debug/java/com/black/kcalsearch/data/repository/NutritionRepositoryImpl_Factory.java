package com.black.kcalsearch.data.repository;

import android.content.Context;
import com.black.kcalsearch.data.api.KcalSearchApi;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class NutritionRepositoryImpl_Factory implements Factory<NutritionRepositoryImpl> {
  private final Provider<Context> contextProvider;

  private final Provider<KcalSearchApi> apiProvider;

  private NutritionRepositoryImpl_Factory(Provider<Context> contextProvider,
      Provider<KcalSearchApi> apiProvider) {
    this.contextProvider = contextProvider;
    this.apiProvider = apiProvider;
  }

  @Override
  public NutritionRepositoryImpl get() {
    return newInstance(contextProvider.get(), apiProvider.get());
  }

  public static NutritionRepositoryImpl_Factory create(Provider<Context> contextProvider,
      Provider<KcalSearchApi> apiProvider) {
    return new NutritionRepositoryImpl_Factory(contextProvider, apiProvider);
  }

  public static NutritionRepositoryImpl newInstance(Context context, KcalSearchApi api) {
    return new NutritionRepositoryImpl(context, api);
  }
}
