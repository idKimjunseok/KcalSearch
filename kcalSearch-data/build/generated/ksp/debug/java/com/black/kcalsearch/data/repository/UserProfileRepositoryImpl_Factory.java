package com.black.kcalsearch.data.repository;

import com.black.kcalsearch.data.api.KcalSearchApi;
import com.black.kcalsearch.database.dao.UserProfileDao;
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
public final class UserProfileRepositoryImpl_Factory implements Factory<UserProfileRepositoryImpl> {
  private final Provider<UserProfileDao> daoProvider;

  private final Provider<KcalSearchApi> apiProvider;

  private UserProfileRepositoryImpl_Factory(Provider<UserProfileDao> daoProvider,
      Provider<KcalSearchApi> apiProvider) {
    this.daoProvider = daoProvider;
    this.apiProvider = apiProvider;
  }

  @Override
  public UserProfileRepositoryImpl get() {
    return newInstance(daoProvider.get(), apiProvider.get());
  }

  public static UserProfileRepositoryImpl_Factory create(Provider<UserProfileDao> daoProvider,
      Provider<KcalSearchApi> apiProvider) {
    return new UserProfileRepositoryImpl_Factory(daoProvider, apiProvider);
  }

  public static UserProfileRepositoryImpl newInstance(UserProfileDao dao, KcalSearchApi api) {
    return new UserProfileRepositoryImpl(dao, api);
  }
}
