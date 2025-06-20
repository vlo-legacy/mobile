package com.f19.profile.ui.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u00012\u00020\u0002B\u0017\b\u0007\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\u0002\u0010\u0007J\u0006\u0010\u0015\u001a\u00020\u0016J\u000e\u0010\u0012\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0018J\b\u0010\u0019\u001a\u00020\u0016H\u0002J\u0010\u0010\u001a\u001a\u00020\u00162\u0006\u0010\u001b\u001a\u00020\u001cH\u0016J\u0006\u0010\u001d\u001a\u00020\u0016J\u0006\u0010\u001e\u001a\u00020\u0016J\u0016\u0010\u001f\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010 \u001a\u00020!R\u0016\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\f0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\r\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\n0\u000e\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0017\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\f0\u000e\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0010R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\""}, d2 = {"Lcom/f19/profile/ui/viewmodel/ProfileViewModel;", "Landroidx/lifecycle/ViewModel;", "Landroidx/lifecycle/DefaultLifecycleObserver;", "getConfigUseCase", "Lcom/f19/domain/usecase/settings/GetConfigUseCase;", "setConfigUseCase", "Lcom/f19/domain/usecase/settings/SetConfigUseCase;", "(Lcom/f19/domain/usecase/settings/GetConfigUseCase;Lcom/f19/domain/usecase/settings/SetConfigUseCase;)V", "_appConfig", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/model/AppConfig;", "_buildVersion", "", "appConfig", "Lkotlinx/coroutines/flow/StateFlow;", "getAppConfig", "()Lkotlinx/coroutines/flow/StateFlow;", "buildVersion", "getBuildVersion", "clearCacheJob", "Lkotlinx/coroutines/Job;", "clearCache", "", "context", "Landroid/content/Context;", "loadAppConfig", "onPause", "owner", "Landroidx/lifecycle/LifecycleOwner;", "toggleCardStyle", "toggleThemeMode", "updateLanguage", "language", "Lcom/f19/model/Language;", "profile_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class ProfileViewModel extends androidx.lifecycle.ViewModel implements androidx.lifecycle.DefaultLifecycleObserver {
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.settings.GetConfigUseCase getConfigUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.settings.SetConfigUseCase setConfigUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.String> _buildVersion = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.String> buildVersion = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.model.AppConfig> _appConfig = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.model.AppConfig> appConfig = null;
    @org.jetbrains.annotations.Nullable()
    private kotlinx.coroutines.Job clearCacheJob;
    
    @javax.inject.Inject()
    public ProfileViewModel(@org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.settings.GetConfigUseCase getConfigUseCase, @org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.settings.SetConfigUseCase setConfigUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.String> getBuildVersion() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.model.AppConfig> getAppConfig() {
        return null;
    }
    
    public final void getBuildVersion(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
    }
    
    private final void loadAppConfig() {
    }
    
    public final void toggleThemeMode() {
    }
    
    public final void toggleCardStyle() {
    }
    
    public final void clearCache() {
    }
    
    public final void updateLanguage(@org.jetbrains.annotations.NotNull()
    android.content.Context context, @org.jetbrains.annotations.NotNull()
    com.f19.model.Language language) {
    }
    
    @java.lang.Override()
    public void onPause(@org.jetbrains.annotations.NotNull()
    androidx.lifecycle.LifecycleOwner owner) {
    }
}