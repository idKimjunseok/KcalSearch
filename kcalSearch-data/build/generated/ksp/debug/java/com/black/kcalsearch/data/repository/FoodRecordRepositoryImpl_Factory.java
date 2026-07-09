package com.black.kcalsearch.data.repository;

import android.content.Context;
import com.black.kcalsearch.database.dao.FoodRecordDao;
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
public final class FoodRecordRepositoryImpl_Factory implements Factory<FoodRecordRepositoryImpl> {
  private final Provider<FoodRecordDao> daoProvider;

  private final Provider<Context> contextProvider;

  private FoodRecordRepositoryImpl_Factory(Provider<FoodRecordDao> daoProvider,
      Provider<Context> contextProvider) {
    this.daoProvider = daoProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public FoodRecordRepositoryImpl get() {
    return newInstance(daoProvider.get(), contextProvider.get());
  }

  public static FoodRecordRepositoryImpl_Factory create(Provider<FoodRecordDao> daoProvider,
      Provider<Context> contextProvider) {
    return new FoodRecordRepositoryImpl_Factory(daoProvider, contextProvider);
  }

  public static FoodRecordRepositoryImpl newInstance(FoodRecordDao dao, Context context) {
    return new FoodRecordRepositoryImpl(dao, context);
  }
}
