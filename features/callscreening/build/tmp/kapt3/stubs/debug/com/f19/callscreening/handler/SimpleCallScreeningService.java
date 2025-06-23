package com.f19.callscreening.handler;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0018\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\tH\u0002\u00a8\u0006\n"}, d2 = {"Lcom/f19/callscreening/handler/SimpleCallScreeningService;", "Landroid/telecom/CallScreeningService;", "()V", "onScreenCall", "", "callDetails", "Landroid/telecom/Call$Details;", "respondToCall", "isBlocked", "", "callscreening_debug"})
@androidx.annotation.RequiresApi(value = android.os.Build.VERSION_CODES.N)
public final class SimpleCallScreeningService extends android.telecom.CallScreeningService {
    
    public SimpleCallScreeningService() {
        super();
    }
    
    @java.lang.Override()
    public void onScreenCall(@org.jetbrains.annotations.NotNull()
    android.telecom.Call.Details callDetails) {
    }
    
    private final void respondToCall(android.telecom.Call.Details callDetails, boolean isBlocked) {
    }
}