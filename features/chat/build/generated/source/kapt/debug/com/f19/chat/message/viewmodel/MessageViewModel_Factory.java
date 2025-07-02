package com.f19.chat.message.viewmodel;

import android.content.Context;
import androidx.lifecycle.SavedStateHandle;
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
public final class MessageViewModel_Factory implements Factory<MessageViewModel> {
  private final Provider<Context> contextProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public MessageViewModel_Factory(Provider<Context> contextProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.contextProvider = contextProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public MessageViewModel get() {
    return newInstance(contextProvider.get(), savedStateHandleProvider.get());
  }

  public static MessageViewModel_Factory create(Provider<Context> contextProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new MessageViewModel_Factory(contextProvider, savedStateHandleProvider);
  }

  public static MessageViewModel newInstance(Context context, SavedStateHandle savedStateHandle) {
    return new MessageViewModel(context, savedStateHandle);
  }
}
