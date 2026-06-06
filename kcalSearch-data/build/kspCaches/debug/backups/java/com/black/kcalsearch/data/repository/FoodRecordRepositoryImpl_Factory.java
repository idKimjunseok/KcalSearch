package com.black.kcalsearch.data.repository;

import com.black.kcalsearch.database.dao.FoodRecordDao;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Provider;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class FoodRecordRepositoryImpl_Factory implements Factory<FoodRecordRepositoryImpl> {
  private final Provider<FoodRecordDao> daoProvider;

  private FoodRecordRepositoryImpl_Factory(Provider<FoodRecordDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public FoodRecordRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static FoodRecordRepositoryImpl_Factory create(Provider<FoodRecordDao> daoProvider) {
    return new FoodRecordRepositoryImpl_Factory(daoProvider);
  }

  public static FoodRecordRepositoryImpl newInstance(FoodRecordDao dao) {
    return new FoodRecordRepositoryImpl(dao);
  }
}
