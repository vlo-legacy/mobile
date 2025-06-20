package com.f19.auth.login_screen.create_name_screen.ui.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0007\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\f\u001a\u00020\rJ4\u0010\u000e\u001a\u00020\r2\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00102\u0006\u0010\u0012\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00020\u00102\f\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\r0\u0015J\u000e\u0010\u0016\u001a\u00020\r2\u0006\u0010\u0017\u001a\u00020\u0010R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00070\t\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b\u00a8\u0006\u0018"}, d2 = {"Lcom/f19/auth/login_screen/create_name_screen/ui/viewmodel/CreateNameViewModel;", "Landroidx/lifecycle/ViewModel;", "createNameUseCase", "Lcom/f19/domain/usecase/user/CreateNameUseCase;", "(Lcom/f19/domain/usecase/user/CreateNameUseCase;)V", "_state", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/auth/login_screen/create_name_screen/ui/viewmodel/CreateNameScreenState;", "state", "Lkotlinx/coroutines/flow/StateFlow;", "getState", "()Lkotlinx/coroutines/flow/StateFlow;", "clearMessage", "", "createName", "phoneNumber", "", "sessionToken", "transactionId", "fullName", "onSuccess", "Lkotlin/Function0;", "onNameChanged", "newName", "auth_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class CreateNameViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.user.CreateNameUseCase createNameUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.auth.login_screen.create_name_screen.ui.viewmodel.CreateNameScreenState> _state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.auth.login_screen.create_name_screen.ui.viewmodel.CreateNameScreenState> state = null;
    
    @javax.inject.Inject()
    public CreateNameViewModel(@org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.user.CreateNameUseCase createNameUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.auth.login_screen.create_name_screen.ui.viewmodel.CreateNameScreenState> getState() {
        return null;
    }
    
    public final void onNameChanged(@org.jetbrains.annotations.NotNull()
    java.lang.String newName) {
    }
    
    public final void clearMessage() {
    }
    
    public final void createName(@org.jetbrains.annotations.NotNull()
    java.lang.String phoneNumber, @org.jetbrains.annotations.NotNull()
    java.lang.String sessionToken, @org.jetbrains.annotations.NotNull()
    java.lang.String transactionId, @org.jetbrains.annotations.NotNull()
    java.lang.String fullName, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onSuccess) {
    }
}