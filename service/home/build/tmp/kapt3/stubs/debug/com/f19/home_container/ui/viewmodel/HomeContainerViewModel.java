package com.f19.home_container.ui.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0007\u0018\u00002\u00020\u00012\u00020\u0002B\u0017\b\u0007\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u00a2\u0006\u0002\u0010\u0007J\u0006\u0010\u0016\u001a\u00020\u0017J\u0006\u0010\u0018\u001a\u00020\u0017J\u0016\u0010\u0019\u001a\u00020\u00172\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u001bR\u0016\u0010\b\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\r0\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u000e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\n0\u000f\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\r0\u0013\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015\u00a8\u0006\u001d"}, d2 = {"Lcom/f19/home_container/ui/viewmodel/HomeContainerViewModel;", "Landroidx/lifecycle/ViewModel;", "Landroidx/lifecycle/DefaultLifecycleObserver;", "getConfigUseCase", "Lcom/f19/domain/usecase/settings/GetConfigUseCase;", "setConfigUseCase", "Lcom/f19/domain/usecase/settings/SetConfigUseCase;", "(Lcom/f19/domain/usecase/settings/GetConfigUseCase;Lcom/f19/domain/usecase/settings/SetConfigUseCase;)V", "_appConfig", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/model/AppConfig;", "_uiEvent", "Lkotlinx/coroutines/channels/Channel;", "Lcom/f19/home_container/ui/event/UIEvent;", "appConfig", "Lkotlinx/coroutines/flow/StateFlow;", "getAppConfig", "()Lkotlinx/coroutines/flow/StateFlow;", "uiEvent", "Lkotlinx/coroutines/flow/Flow;", "getUiEvent", "()Lkotlinx/coroutines/flow/Flow;", "onAcceptClicked", "Lkotlinx/coroutines/Job;", "onManageClicked", "onPermissionsResult", "allGranted", "", "permanentlyDenied", "home_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class HomeContainerViewModel extends androidx.lifecycle.ViewModel implements androidx.lifecycle.DefaultLifecycleObserver {
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.settings.GetConfigUseCase getConfigUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.settings.SetConfigUseCase setConfigUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.model.AppConfig> _appConfig = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.model.AppConfig> appConfig = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.channels.Channel<com.f19.home_container.ui.event.UIEvent> _uiEvent = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.Flow<com.f19.home_container.ui.event.UIEvent> uiEvent = null;
    
    @javax.inject.Inject()
    public HomeContainerViewModel(@org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.settings.GetConfigUseCase getConfigUseCase, @org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.settings.SetConfigUseCase setConfigUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.model.AppConfig> getAppConfig() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<com.f19.home_container.ui.event.UIEvent> getUiEvent() {
        return null;
    }
    
    /**
     * User bấm "Chấp nhận"
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.Job onAcceptClicked() {
        return null;
    }
    
    /**
     * Sau khi Composable report về kết quả cấp permission:
     * @param allGranted true nếu 3 quyền bắt buộc đã được cấp
     * @param permanentlyDenied true nếu user đã đánh dấu "Never ask again"
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.Job onPermissionsResult(boolean allGranted, boolean permanentlyDenied) {
        return null;
    }
    
    /**
     * User bấm "Quản lí cấp quyền"
     */
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.Job onManageClicked() {
        return null;
    }
}