package com.f19.general_setting.setting.ui.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\f\u001a\u00020\rJ\u001a\u0010\u000e\u001a\u00020\r2\u0006\u0010\u000f\u001a\u00020\u00102\n\b\u0002\u0010\u0011\u001a\u0004\u0018\u00010\u0012R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00070\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lcom/f19/general_setting/setting/ui/viewmodel/GeneralSettingViewModel;", "Landroidx/lifecycle/ViewModel;", "userSettingRepository", "Lcom/f19/local/repository/UserSettingLocalRepository;", "(Lcom/f19/local/repository/UserSettingLocalRepository;)V", "_state", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/general_setting/setting/ui/state/GeneralSettingState;", "state", "Lkotlinx/coroutines/flow/StateFlow;", "getState", "()Lkotlinx/coroutines/flow/StateFlow;", "clearMessage", "", "onEvent", "event", "Lcom/f19/general_setting/setting/ui/event/GeneralSettingEvent;", "navController", "Landroidx/navigation/NavController;", "general_setting_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class GeneralSettingViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.f19.local.repository.UserSettingLocalRepository userSettingRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.general_setting.setting.ui.state.GeneralSettingState> _state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.general_setting.setting.ui.state.GeneralSettingState> state = null;
    
    @javax.inject.Inject()
    public GeneralSettingViewModel(@org.jetbrains.annotations.NotNull()
    com.f19.local.repository.UserSettingLocalRepository userSettingRepository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.general_setting.setting.ui.state.GeneralSettingState> getState() {
        return null;
    }
    
    public final void clearMessage() {
    }
    
    public final void onEvent(@org.jetbrains.annotations.NotNull()
    com.f19.general_setting.setting.ui.event.GeneralSettingEvent event, @org.jetbrains.annotations.Nullable()
    androidx.navigation.NavController navController) {
    }
}