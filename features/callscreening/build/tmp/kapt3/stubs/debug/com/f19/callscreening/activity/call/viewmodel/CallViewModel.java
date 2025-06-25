package com.f19.callscreening.activity.call.viewmodel;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000D\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\f\n\u0002\b\u000b\b\u0007\u0018\u00002\u00020\u0001B\u0007\b\u0007\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\u0010\u001a\u00020\u0011J\u0006\u0010\u0012\u001a\u00020\u0011J\u0006\u0010\u0013\u001a\u00020\u0011J\u0006\u0010\u0014\u001a\u00020\u0011J\u0010\u0010\u0015\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\u0006\u0010\u0018\u001a\u00020\u0011J\u000e\u0010\u0019\u001a\u00020\u00112\u0006\u0010\u001a\u001a\u00020\u001bJ\u0006\u0010\u001c\u001a\u00020\u0011J\u0006\u0010\u001d\u001a\u00020\u0011J\u0006\u0010\u001e\u001a\u00020\u0011J\u0006\u0010\u001f\u001a\u00020\u0011J\u0006\u0010 \u001a\u00020\u0011J\u0006\u0010!\u001a\u00020\u0011J\u0010\u0010\"\u001a\u00020\u00112\u0006\u0010\u0016\u001a\u00020\u0017H\u0002J\u0012\u0010#\u001a\u00020\u00112\b\u0010$\u001a\u0004\u0018\u00010\u0017H\u0002J\u0006\u0010%\u001a\u00020\u0011R\u0014\u0010\u0003\u001a\b\u0012\u0004\u0012\u00020\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0011\u0010\u0006\u001a\u00020\u0007\u00a2\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0017\u0010\n\u001a\b\u0012\u0004\u0012\u00020\u00050\u000b\u00a2\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006&"}, d2 = {"Lcom/f19/callscreening/activity/call/viewmodel/CallViewModel;", "Landroidx/lifecycle/ViewModel;", "()V", "_state", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/f19/callscreening/activity/call/state/CallUiState;", "callCallback", "Lcom/f19/callscreening/helpers/CallManagerListener;", "getCallCallback", "()Lcom/f19/callscreening/helpers/CallManagerListener;", "state", "Lkotlinx/coroutines/flow/StateFlow;", "getState", "()Lkotlinx/coroutines/flow/StateFlow;", "timerJob", "Lkotlinx/coroutines/Job;", "acceptCall", "", "addCall", "declineCall", "endCall", "maybeShowMergeToast", "call", "Landroid/telecom/Call;", "mergeCall", "pressDialKey", "c", "", "startDurationTimer", "swapCall", "toggleDialpad", "toggleHold", "toggleMicrophone", "toggleSpeaker", "updateCallState", "updateHoldState", "onHoldCall", "updateState", "callscreening_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class CallViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.f19.callscreening.activity.call.state.CallUiState> _state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.f19.callscreening.activity.call.state.CallUiState> state = null;
    @org.jetbrains.annotations.NotNull()
    private kotlinx.coroutines.Job timerJob;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.callscreening.helpers.CallManagerListener callCallback = null;
    
    @javax.inject.Inject()
    public CallViewModel() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.f19.callscreening.activity.call.state.CallUiState> getState() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.f19.callscreening.helpers.CallManagerListener getCallCallback() {
        return null;
    }
    
    public final void updateState() {
    }
    
    private final void updateCallState(android.telecom.Call call) {
    }
    
    private final void updateHoldState(android.telecom.Call onHoldCall) {
    }
    
    private final void maybeShowMergeToast(android.telecom.Call call) {
    }
    
    public final void startDurationTimer() {
    }
    
    public final void acceptCall() {
    }
    
    public final void declineCall() {
    }
    
    public final void endCall() {
    }
    
    public final void toggleMicrophone() {
    }
    
    public final void toggleSpeaker() {
    }
    
    public final void toggleHold() {
    }
    
    public final void mergeCall() {
    }
    
    public final void swapCall() {
    }
    
    public final void addCall() {
    }
    
    public final void pressDialKey(char c) {
    }
    
    public final void toggleDialpad() {
    }
}