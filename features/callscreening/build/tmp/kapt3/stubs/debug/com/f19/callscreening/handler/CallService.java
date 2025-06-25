package com.f19.callscreening.handler;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u0012\u0010\u000f\u001a\u00020\f2\b\u0010\u0010\u001a\u0004\u0018\u00010\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u0013\u001a\u00020\fH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0005\u001a\u00020\u00068BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\t\u0010\n\u001a\u0004\b\u0007\u0010\b\u00a8\u0006\u0014"}, d2 = {"Lcom/f19/callscreening/handler/CallService;", "Landroid/telecom/InCallService;", "()V", "callListener", "Landroid/telecom/Call$Callback;", "callNotificationManager", "Lcom/f19/callscreening/handler/CallNotificationManager;", "getCallNotificationManager", "()Lcom/f19/callscreening/handler/CallNotificationManager;", "callNotificationManager$delegate", "Lkotlin/Lazy;", "onCallAdded", "", "call", "Landroid/telecom/Call;", "onCallAudioStateChanged", "audioState", "Landroid/telecom/CallAudioState;", "onCallRemoved", "onDestroy", "callscreening_debug"})
public final class CallService extends android.telecom.InCallService {
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy callNotificationManager$delegate = null;
    @org.jetbrains.annotations.NotNull()
    private final android.telecom.Call.Callback callListener = null;
    
    public CallService() {
        super();
    }
    
    private final com.f19.callscreening.handler.CallNotificationManager getCallNotificationManager() {
        return null;
    }
    
    @java.lang.Override()
    public void onCallAdded(@org.jetbrains.annotations.NotNull()
    android.telecom.Call call) {
    }
    
    @java.lang.Override()
    public void onCallRemoved(@org.jetbrains.annotations.NotNull()
    android.telecom.Call call) {
    }
    
    @java.lang.Override()
    public void onCallAudioStateChanged(@org.jetbrains.annotations.Nullable()
    android.telecom.CallAudioState audioState) {
    }
    
    @java.lang.Override()
    public void onDestroy() {
    }
}