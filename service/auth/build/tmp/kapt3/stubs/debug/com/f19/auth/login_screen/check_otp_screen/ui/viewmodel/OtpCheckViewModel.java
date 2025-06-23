package com.f19.auth.login_screen.check_otp_screen.ui.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000j\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u001f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\u0002\u0010\bJ\u0006\u0010\u0010\u001a\u00020\u0011J\u001f\u0010\u0012\u001a\u00020\u00112\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0014H\u0002\u00a2\u0006\u0002\u0010\u0016J \u0010\u0017\u001a\u00020\u00142\u000e\u0010\u0018\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00140\u00192\u0006\u0010\u001a\u001a\u00020\u0014H\u0002J)\u0010\u001b\u001a\u0004\u0018\u00010\u00142\u000e\u0010\u001c\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00140\u00192\b\u0010\u001a\u001a\u0004\u0018\u00010\u0014H\u0002\u00a2\u0006\u0002\u0010\u001dJ\u0019\u0010\u001e\u001a\u0004\u0018\u00010\u00142\b\u0010\u001f\u001a\u0004\u0018\u00010\u0014H\u0002\u00a2\u0006\u0002\u0010 J\u000e\u0010!\u001a\u00020\u00112\u0006\u0010\"\u001a\u00020#J,\u0010$\u001a\u00020\u00112\u0006\u0010%\u001a\u00020&2\b\u0010\'\u001a\u0004\u0018\u00010&2\u0012\u0010(\u001a\u000e\u0012\u0004\u0012\u00020*\u0012\u0004\u0012\u00020\u00110)J.\u0010+\u001a\u00020\u00112\u0006\u0010%\u001a\u00020&2\u0006\u0010,\u001a\u00020&2\b\u0010\'\u001a\u0004\u0018\u00010&2\f\u0010(\u001a\b\u0012\u0004\u0012\u00020\u00110-R\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\f\u001a\b\u0012\u0004\u0012\u00020\u000b0\r\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006."}, d2 = {"Lcom/f19/auth/login_screen/check_otp_screen/ui/viewmodel/OtpCheckViewModel;", "Landroidx/lifecycle/ViewModel;", "verifyOtpUseCase", "Lcom/f19/domain/usecase/user/VerifyOtpUseCase;", "registerUseCase", "Lcom/f19/domain/usecase/user/RegisterUseCase;", "resendOtpUseCase", "Lcom/f19/domain/usecase/user/ResendOtpUseCase;", "(Lcom/f19/domain/usecase/user/VerifyOtpUseCase;Lcom/f19/domain/usecase/user/RegisterUseCase;Lcom/f19/domain/usecase/user/ResendOtpUseCase;)V", "_state", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/auth/login_screen/check_otp_screen/ui/state/OtpCheckScreenState;", "state", "Lkotlinx/coroutines/flow/StateFlow;", "getState", "()Lkotlinx/coroutines/flow/StateFlow;", "clearMessage", "", "enterNumber", "number", "", "index", "(Ljava/lang/Integer;I)V", "getFirstEmptyFieldIndexAfterFocusedIndex", "code", "", "currentFocusedIndex", "getNextFocusedTextFieldIndex", "currentCode", "(Ljava/util/List;Ljava/lang/Integer;)Ljava/lang/Integer;", "getPreviousFocusedIndex", "currentIndex", "(Ljava/lang/Integer;)Ljava/lang/Integer;", "onAction", "action", "Lcom/f19/designsystem/components/otpview/OtpAction;", "resendOtp", "phoneNumber", "", "transactionId", "onSuccess", "Lkotlin/Function1;", "", "verifyOtp", "step", "Lkotlin/Function0;", "auth_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class OtpCheckViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.user.VerifyOtpUseCase verifyOtpUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.user.RegisterUseCase registerUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.domain.usecase.user.ResendOtpUseCase resendOtpUseCase = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.auth.login_screen.check_otp_screen.ui.state.OtpCheckScreenState> _state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.auth.login_screen.check_otp_screen.ui.state.OtpCheckScreenState> state = null;
    
    @javax.inject.Inject()
    public OtpCheckViewModel(@org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.user.VerifyOtpUseCase verifyOtpUseCase, @org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.user.RegisterUseCase registerUseCase, @org.jetbrains.annotations.NotNull()
    com.f19.domain.usecase.user.ResendOtpUseCase resendOtpUseCase) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.auth.login_screen.check_otp_screen.ui.state.OtpCheckScreenState> getState() {
        return null;
    }
    
    public final void clearMessage() {
    }
    
    public final void onAction(@org.jetbrains.annotations.NotNull()
    com.f19.designsystem.components.otpview.OtpAction action) {
    }
    
    public final void resendOtp(@org.jetbrains.annotations.NotNull()
    java.lang.String phoneNumber, @org.jetbrains.annotations.Nullable()
    java.lang.String transactionId, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.lang.Boolean, kotlin.Unit> onSuccess) {
    }
    
    public final void verifyOtp(@org.jetbrains.annotations.NotNull()
    java.lang.String phoneNumber, @org.jetbrains.annotations.NotNull()
    java.lang.String step, @org.jetbrains.annotations.Nullable()
    java.lang.String transactionId, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onSuccess) {
    }
    
    private final void enterNumber(java.lang.Integer number, int index) {
    }
    
    private final java.lang.Integer getPreviousFocusedIndex(java.lang.Integer currentIndex) {
        return null;
    }
    
    private final java.lang.Integer getNextFocusedTextFieldIndex(java.util.List<java.lang.Integer> currentCode, java.lang.Integer currentFocusedIndex) {
        return null;
    }
    
    private final int getFirstEmptyFieldIndexAfterFocusedIndex(java.util.List<java.lang.Integer> code, int currentFocusedIndex) {
        return 0;
    }
}