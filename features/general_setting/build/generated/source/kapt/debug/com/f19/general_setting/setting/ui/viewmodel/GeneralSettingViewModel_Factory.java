package com.f19.general_setting.setting.ui.viewmodel;

import com.f19.local.repository.UserSettingLocalRepository;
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
    "KotlinInternalInJava",
    "cast"
})
public final class GeneralSettingViewModel_Factory implements Factory<GeneralSettingViewModel> {
  private final Provider<UserSettingLocalRepository> userSettingRepositoryProvider;

  public GeneralSettingViewModel_Factory(
      Provider<UserSettingLocalRepository> userSettingRepositoryProvider) {
    this.userSettingRepositoryProvider = userSettingRepositoryProvider;
  }

  @Override
  public GeneralSettingViewModel get() {
    return newInstance(userSettingRepositoryProvider.get());
  }

  public static GeneralSettingViewModel_Factory create(
      Provider<UserSettingLocalRepository> userSettingRepositoryProvider) {
    return new GeneralSettingViewModel_Factory(userSettingRepositoryProvider);
  }

  public static GeneralSettingViewModel newInstance(
      UserSettingLocalRepository userSettingRepository) {
    return new GeneralSettingViewModel(userSettingRepository);
  }
}
