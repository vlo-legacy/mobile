package com.f19.quotes.ui.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000^\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\b\u0007\u0018\u00002\u00020\u00012\u00020\u0002B\u001f\b\u0007\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u00a2\u0006\u0002\u0010\tJ\u0010\u0010\u001b\u001a\u00020\u001c2\b\b\u0002\u0010\u001d\u001a\u00020\u001eJ\b\u0010\u001f\u001a\u00020\u001cH\u0002J\u0010\u0010 \u001a\u00020\u001c2\u0006\u0010!\u001a\u00020\"H\u0016J\u0010\u0010#\u001a\u00020\u001c2\b\b\u0002\u0010$\u001a\u00020\u001eJ\u0006\u0010%\u001a\u00020\u001cR\u0016\u0010\n\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\f0\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000e0\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u00100\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0011\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\f0\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0017\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u000e0\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0014R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\u00100\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0014\u00a8\u0006&"}, d2 = {"Lcom/f19/quotes/ui/viewmodel/QuotesViewModel;", "Landroidx/lifecycle/ViewModel;", "Landroidx/lifecycle/DefaultLifecycleObserver;", "getQuotesUseCase", "Lcom/f19/domain/usecase/quote/GetQuotesUseCase;", "getConfigUseCase", "Lcom/f19/domain/usecase/settings/GetConfigUseCase;", "setConfigUseCase", "Lcom/f19/domain/usecase/settings/SetConfigUseCase;", "(Lcom/f19/domain/usecase/quote/GetQuotesUseCase;Lcom/f19/domain/usecase/settings/GetConfigUseCase;Lcom/f19/domain/usecase/settings/SetConfigUseCase;)V", "_appConfig", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/model/AppConfig;", "_currentCardIndex", "", "_uiState", "Lcom/f19/quotes/ui/state/QuoteListState;", "appConfig", "Lkotlinx/coroutines/flow/StateFlow;", "getAppConfig", "()Lkotlinx/coroutines/flow/StateFlow;", "currentCardIndex", "getCurrentCardIndex", "getQuotesJob", "Lkotlinx/coroutines/Job;", "uiState", "getUiState", "getQuotes", "", "isForceRefresh", "", "loadAppConfig", "onPause", "owner", "Landroidx/lifecycle/LifecycleOwner;", "onSwipeCard", "isRight", "toggleUI", "quotes_release"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class QuotesViewModel extends androidx.lifecycle.ViewModel implements androidx.lifecycle.DefaultLifecycleObserver {
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.quote.GetQuotesUseCase getQuotesUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.settings.GetConfigUseCase getConfigUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.settings.SetConfigUseCase setConfigUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.quotes.ui.state.QuoteListState> _uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.quotes.ui.state.QuoteListState> uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Integer> _currentCardIndex = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Integer> currentCardIndex = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.model.AppConfig> _appConfig = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.model.AppConfig> appConfig = null;
    @org.jetbrains.annotations.Nullable()
    private kotlinx.coroutines.Job getQuotesJob;
    
    @javax.inject.Inject()
    public QuotesViewModel(@org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.quote.GetQuotesUseCase getQuotesUseCase, @org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.settings.GetConfigUseCase getConfigUseCase, @org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.settings.SetConfigUseCase setConfigUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.quotes.ui.state.QuoteListState> getUiState() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Integer> getCurrentCardIndex() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.model.AppConfig> getAppConfig() {
        return null;
    }
    
    private final void loadAppConfig() {
    }
    
    public final void getQuotes(boolean isForceRefresh) {
    }
    
    public final void onSwipeCard(boolean isRight) {
    }
    
    public final void toggleUI() {
    }
    
    @java.lang.Override()
    public void onPause(@org.jetbrains.annotations.NotNull()
    androidx.lifecycle.LifecycleOwner owner) {
    }
}