package com.f19.chat.conversation.viewmodel;

import android.content.Context;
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
public final class ConversationViewModel_Factory implements Factory<ConversationViewModel> {
  private final Provider<Context> contextProvider;

  public ConversationViewModel_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public ConversationViewModel get() {
    return newInstance(contextProvider.get());
  }

  public static ConversationViewModel_Factory create(Provider<Context> contextProvider) {
    return new ConversationViewModel_Factory(contextProvider);
  }

  public static ConversationViewModel newInstance(Context context) {
    return new ConversationViewModel(context);
  }
}
