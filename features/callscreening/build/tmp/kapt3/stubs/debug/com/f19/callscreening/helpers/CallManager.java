package com.f19.callscreening.helpers;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0007\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0004"}, d2 = {"Lcom/f19/callscreening/helpers/CallManager;", "", "()V", "Companion", "callscreening_debug"})
public final class CallManager {
    @android.annotation.SuppressLint(value = {"StaticFieldLeak"})
    @org.jetbrains.annotations.Nullable()
    private static android.telecom.InCallService inCallService;
    @org.jetbrains.annotations.Nullable()
    private static android.telecom.Call call;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.List<android.telecom.Call> calls = null;
    @org.jetbrains.annotations.NotNull()
    private static final java.util.concurrent.CopyOnWriteArraySet<com.f19.callscreening.helpers.CallManagerListener> listeners = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.helpers.CallManager.Companion Companion = null;
    
    public CallManager() {
        super();
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\u0010\u001a\u00020\u0011J\u000e\u0010\u0012\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u000fJ\n\u0010\u0014\u001a\u0004\u0018\u00010\u0015H\u0002J\f\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00040\u0017J\u0006\u0010\u0018\u001a\u00020\u0019J\b\u0010\u001a\u001a\u0004\u0018\u00010\u0004J\r\u0010\u001b\u001a\u0004\u0018\u00010\u001c\u00a2\u0006\u0002\u0010\u001dJ\u0006\u0010\u001e\u001a\u00020\u0011J\u000e\u0010\u001f\u001a\u00020\u00112\u0006\u0010\u0003\u001a\u00020\u0004J\u000e\u0010 \u001a\u00020\u00112\u0006\u0010\u0003\u001a\u00020\u0004J\u0006\u0010!\u001a\u00020\u0011J\u000e\u0010\"\u001a\u00020\u00112\u0006\u0010\u0013\u001a\u00020\u000fJ\u000e\u0010#\u001a\u00020\u00112\u0006\u0010$\u001a\u00020\u001cJ\u0006\u0010%\u001a\u00020\u0011J\u0006\u0010&\u001a\u00020\'J\b\u0010(\u001a\u00020\u0011H\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00040\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R \u0010\u0007\u001a\u0004\u0018\u00010\b8\u0006@\u0006X\u0087\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\fR\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006)"}, d2 = {"Lcom/f19/callscreening/helpers/CallManager$Companion;", "", "()V", "call", "Landroid/telecom/Call;", "calls", "", "inCallService", "Landroid/telecom/InCallService;", "getInCallService", "()Landroid/telecom/InCallService;", "setInCallService", "(Landroid/telecom/InCallService;)V", "listeners", "Ljava/util/concurrent/CopyOnWriteArraySet;", "Lcom/f19/callscreening/helpers/CallManagerListener;", "accept", "", "addListener", "listener", "getCallAudioState", "Landroid/telecom/CallAudioState;", "getConferenceCalls", "", "getPhoneState", "Lcom/f19/callscreening/helpers/PhoneState;", "getPrimaryCall", "getState", "", "()Ljava/lang/Integer;", "merge", "onCallAdded", "onCallRemoved", "reject", "removeListener", "setAudioRoute", "newRoute", "swap", "toggleHold", "", "updateState", "callscreening_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.Nullable()
        public final android.telecom.InCallService getInCallService() {
            return null;
        }
        
        public final void setInCallService(@org.jetbrains.annotations.Nullable()
        android.telecom.InCallService p0) {
        }
        
        public final void onCallAdded(@org.jetbrains.annotations.NotNull()
        android.telecom.Call call) {
        }
        
        public final void onCallRemoved(@org.jetbrains.annotations.NotNull()
        android.telecom.Call call) {
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.f19.callscreening.helpers.PhoneState getPhoneState() {
            return null;
        }
        
        private final android.telecom.CallAudioState getCallAudioState() {
            return null;
        }
        
        public final void setAudioRoute(int newRoute) {
        }
        
        private final void updateState() {
        }
        
        @org.jetbrains.annotations.Nullable()
        public final android.telecom.Call getPrimaryCall() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.util.List<android.telecom.Call> getConferenceCalls() {
            return null;
        }
        
        public final void accept() {
        }
        
        public final void reject() {
        }
        
        public final boolean toggleHold() {
            return false;
        }
        
        public final void swap() {
        }
        
        public final void merge() {
        }
        
        public final void addListener(@org.jetbrains.annotations.NotNull()
        com.f19.callscreening.helpers.CallManagerListener listener) {
        }
        
        public final void removeListener(@org.jetbrains.annotations.NotNull()
        com.f19.callscreening.helpers.CallManagerListener listener) {
        }
        
        @org.jetbrains.annotations.Nullable()
        public final java.lang.Integer getState() {
            return null;
        }
    }
}