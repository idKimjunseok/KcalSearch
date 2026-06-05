package com.black.kcalsearch.database.di;

import com.black.kcalsearch.database.KcalDatabase;
import com.black.kcalsearch.database.dao.FoodRecordDao;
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
public final class DatabaseModule_ProvideFoodRecordDaoFactory implements Factory<FoodRecordDao> {
  private final Provider<KcalDatabase> dbProvider;

  private DatabaseModule_ProvideFoodRecordDaoFactory(Provider<KcalDatabase> dbProvider) {
    this.dbProvider = dbProvider;
  }

  @Override
  public FoodRecordDao get() {
    return provideFoodRecordDao(dbProvider.get());
  }

  public static DatabaseModule_ProvideFoodRecordDaoFactory create(
      Provider<KcalDatabase> dbProvider) {
    return new DatabaseModule_ProvideFoodRecordDaoFactory(dbProvider);
  }

  public static FoodRecordDao provideFoodRecordDao(KcalDatabase db) {
    return Preconditions.checkNotNullFromProvides(DatabaseModule.INSTANCE.provideFoodRecordDao(db));
  }
}
