package com.f19.quotes.ui.viewmodel;

import com.f19.domain.usecase.quote.GetQuotesUseCase;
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
public final class QuotesViewModel_Factory implements Factory<QuotesViewModel> {
  private final Provider<GetQuotesUseCase> getQuotesUseCaseProvider;

  private final Provider<GetConfigUseCase> getConfigUseCaseProvider;

  private final Provider<SetConfigUseCase> setConfigUseCaseProvider;

  public QuotesViewModel_Factory(Provider<GetQuotesUseCase> getQuotesUseCaseProvider,
      Provider<GetConfigUseCase> getConfigUseCaseProvider,
      Provider<SetConfigUseCase> setConfigUseCaseProvider) {
    this.getQuotesUseCaseProvider = getQuotesUseCaseProvider;
    this.getConfigUseCaseProvider = getConfigUseCaseProvider;
    this.setConfigUseCaseProvider = setConfigUseCaseProvider;
  }

  @Override
  public QuotesViewModel get() {
    return newInstance(getQuotesUseCaseProvider.get(), getConfigUseCaseProvider.get(), setConfigUseCaseProvider.get());
  }

  public static QuotesViewModel_Factory create(Provider<GetQuotesUseCase> getQuotesUseCaseProvider,
      Provider<GetConfigUseCase> getConfigUseCaseProvider,
      Provider<SetConfigUseCase> setConfigUseCaseProvider) {
    return new QuotesViewModel_Factory(getQuotesUseCaseProvider, getConfigUseCaseProvider, setConfigUseCaseProvider);
  }

  public static QuotesViewModel newInstance(GetQuotesUseCase getQuotesUseCase,
      GetConfigUseCase getConfigUseCase, SetConfigUseCase setConfigUseCase) {
    return new QuotesViewModel(getQuotesUseCase, getConfigUseCase, setConfigUseCase);
  }
}
