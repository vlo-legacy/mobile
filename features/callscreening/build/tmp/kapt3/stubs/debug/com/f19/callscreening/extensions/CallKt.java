package com.f19.callscreening.extensions;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000\u001e\n\u0000\n\u0002\u0010\u0011\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0004\u001a\f\u0010\u0004\u001a\u00020\u0002*\u0004\u0018\u00010\u0005\u001a\f\u0010\u0006\u001a\u00020\u0002*\u0004\u0018\u00010\u0005\u001a\u0012\u0010\u0007\u001a\u00020\b*\u00020\u00052\u0006\u0010\t\u001a\u00020\u0002\u001a\f\u0010\n\u001a\u00020\b*\u0004\u0018\u00010\u0005\u001a\n\u0010\u000b\u001a\u00020\b*\u00020\u0005\"\u0016\u0010\u0000\u001a\b\u0012\u0004\u0012\u00020\u00020\u0001X\u0082\u0004\u00a2\u0006\u0004\n\u0002\u0010\u0003\u00a8\u0006\f"}, d2 = {"OUTGOING_CALL_STATES", "", "", "[Ljava/lang/Integer;", "getCallDuration", "Landroid/telecom/Call;", "getStateCompat", "hasCapability", "", "capability", "isConference", "isOutgoing", "callscreening_debug"})
public final class CallKt {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.Integer[] OUTGOING_CALL_STATES = {android.telecom.Call.STATE_CONNECTING, android.telecom.Call.STATE_DIALING, android.telecom.Call.STATE_SELECT_PHONE_ACCOUNT};
    
    @kotlin.Suppress(names = {"DEPRECATION"})
    public static final int getStateCompat(@org.jetbrains.annotations.Nullable()
    android.telecom.Call $this$getStateCompat) {
        return 0;
    }
    
    public static final int getCallDuration(@org.jetbrains.annotations.Nullable()
    android.telecom.Call $this$getCallDuration) {
        return 0;
    }
    
    public static final boolean isOutgoing(@org.jetbrains.annotations.NotNull()
    android.telecom.Call $this$isOutgoing) {
        return false;
    }
    
    public static final boolean hasCapability(@org.jetbrains.annotations.NotNull()
    android.telecom.Call $this$hasCapability, int capability) {
        return false;
    }
    
    public static final boolean isConference(@org.jetbrains.annotations.Nullable()
    android.telecom.Call $this$isConference) {
        return false;
    }
}