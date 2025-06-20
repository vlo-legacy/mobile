package com.f19.auth.login_screen.create_name_screen.ui.viewmodel;

import com.f19.domain.usecase.user.CreateNameUseCase;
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
public final class CreateNameViewModel_Factory implements Factory<CreateNameViewModel> {
  private final Provider<CreateNameUseCase> createNameUseCaseProvider;

  public CreateNameViewModel_Factory(Provider<CreateNameUseCase> createNameUseCaseProvider) {
    this.createNameUseCaseProvider = createNameUseCaseProvider;
  }

  @Override
  public CreateNameViewModel get() {
    return newInstance(createNameUseCaseProvider.get());
  }

  public static CreateNameViewModel_Factory create(
      Provider<CreateNameUseCase> createNameUseCaseProvider) {
    return new CreateNameViewModel_Factory(createNameUseCaseProvider);
  }

  public static CreateNameViewModel newInstance(CreateNameUseCase createNameUseCase) {
    return new CreateNameViewModel(createNameUseCase);
  }
}
