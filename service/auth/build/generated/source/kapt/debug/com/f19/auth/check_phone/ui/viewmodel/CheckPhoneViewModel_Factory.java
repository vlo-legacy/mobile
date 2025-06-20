package com.f19.auth.check_phone.ui.viewmodel;

import com.f19.domain.usecase.user.CheckPhoneUseCase;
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
public final class CheckPhoneViewModel_Factory implements Factory<CheckPhoneViewModel> {
  private final Provider<CheckPhoneUseCase> checkPhoneUseCaseProvider;

  public CheckPhoneViewModel_Factory(Provider<CheckPhoneUseCase> checkPhoneUseCaseProvider) {
    this.checkPhoneUseCaseProvider = checkPhoneUseCaseProvider;
  }

  @Override
  public CheckPhoneViewModel get() {
    return newInstance(checkPhoneUseCaseProvider.get());
  }

  public static CheckPhoneViewModel_Factory create(
      Provider<CheckPhoneUseCase> checkPhoneUseCaseProvider) {
    return new CheckPhoneViewModel_Factory(checkPhoneUseCaseProvider);
  }

  public static CheckPhoneViewModel newInstance(CheckPhoneUseCase checkPhoneUseCase) {
    return new CheckPhoneViewModel(checkPhoneUseCase);
  }
}
