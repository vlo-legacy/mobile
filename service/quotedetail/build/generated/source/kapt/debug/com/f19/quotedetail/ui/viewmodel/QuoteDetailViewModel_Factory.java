package com.f19.quotedetail.ui.viewmodel;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
    "cast"
})
public final class QuoteDetailViewModel_Factory implements Factory<QuoteDetailViewModel> {
  @Override
  public QuoteDetailViewModel get() {
    return newInstance();
  }

  public static QuoteDetailViewModel_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static QuoteDetailViewModel newInstance() {
    return new QuoteDetailViewModel();
  }

  private static final class InstanceHolder {
    private static final QuoteDetailViewModel_Factory INSTANCE = new QuoteDetailViewModel_Factory();
  }
}
