package com.f19.profile.ui.viewmodel;

import com.f19.domain.usecase.settings.GetConfigUseCase;
import com.f19.domain.usecase.settings.SetConfigUseCase;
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
public final class ProfileViewModel_Factory implements Factory<ProfileViewModel> {
  private final Provider<GetConfigUseCase> getConfigUseCaseProvider;

  private final Provider<SetConfigUseCase> setConfigUseCaseProvider;

  public ProfileViewModel_Factory(Provider<GetConfigUseCase> getConfigUseCaseProvider,
      Provider<SetConfigUseCase> setConfigUseCaseProvider) {
    this.getConfigUseCaseProvider = getConfigUseCaseProvider;
    this.setConfigUseCaseProvider = setConfigUseCaseProvider;
  }

  @Override
  public ProfileViewModel get() {
    return newInstance(getConfigUseCaseProvider.get(), setConfigUseCaseProvider.get());
  }

  public static ProfileViewModel_Factory create(Provider<GetConfigUseCase> getConfigUseCaseProvider,
      Provider<SetConfigUseCase> setConfigUseCaseProvider) {
    return new ProfileViewModel_Factory(getConfigUseCaseProvider, setConfigUseCaseProvider);
  }

  public static ProfileViewModel newInstance(GetConfigUseCase getConfigUseCase,
      SetConfigUseCase setConfigUseCase) {
    return new ProfileViewModel(getConfigUseCase, setConfigUseCase);
  }
}
