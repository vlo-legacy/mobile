package com.f19.auth.check_phone.ui.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\u000f\u001a\u00020\u0010J\u0006\u0010\u0011\u001a\u00020\u0010J\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\n0\tJ\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\n0\tJ\u000e\u0010\u0014\u001a\u00020\u00102\u0006\u0010\u0015\u001a\u00020\u0016R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\u00070\f\u00a2\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000e\u00a8\u0006\u0017"}, d2 = {"Lcom/f19/auth/check_phone/ui/viewmodel/CheckPhoneViewModel;", "Landroidx/lifecycle/ViewModel;", "checkPhoneUseCase", "Lcom/f19/domain/usecase/user/CheckPhoneUseCase;", "(Lcom/f19/domain/usecase/user/CheckPhoneUseCase;)V", "_uiState", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/auth/check_phone/ui/state/CheckPhoneScreenState;", "allCountries", "", "Lcom/f19/auth/check_phone/ui/view/CountryData;", "state", "Lkotlinx/coroutines/flow/StateFlow;", "getState", "()Lkotlinx/coroutines/flow/StateFlow;", "clearCheckPhoneData", "", "clearMessage", "getFilteredCountries", "getSuggestedCountries", "onEvent", "event", "Lcom/f19/auth/check_phone/ui/event/CheckPhoneScreenEvent;", "auth_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class CheckPhoneViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.user.CheckPhoneUseCase checkPhoneUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.auth.check_phone.ui.state.CheckPhoneScreenState> _uiState = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.auth.check_phone.ui.state.CheckPhoneScreenState> state = null;
    @org.jetbrains.annotations.NotNull()
    private final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> allCountries = null;
    
    @javax.inject.Inject()
    public CheckPhoneViewModel(@org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.user.CheckPhoneUseCase checkPhoneUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.auth.check_phone.ui.state.CheckPhoneScreenState> getState() {
        return null;
    }
    
    public final void clearCheckPhoneData() {
    }
    
    public final void clearMessage() {
    }
    
    public final void onEvent(@org.jetbrains.annotations.NotNull()
    com.f19.auth.check_phone.ui.event.CheckPhoneScreenEvent event) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> getFilteredCountries() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.List<com.f19.auth.check_phone.ui.view.CountryData> getSuggestedCountries() {
        return null;
    }
}