package com.f19.callscreening.activity.call;

@dagger.hilt.android.AndroidEntryPoint()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000.\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\b\u0007\u0018\u0000 \u00122\u00020\u0001:\u0001\u0012B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\f\u001a\u00020\rH\u0003J\u0012\u0010\u000e\u001a\u00020\r2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0010H\u0014J\b\u0010\u0011\u001a\u00020\rH\u0014R\u001b\u0010\u0003\u001a\u00020\u00048BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u0007\u0010\b\u001a\u0004\b\u0005\u0010\u0006R\u0014\u0010\t\u001a\b\u0018\u00010\nR\u00020\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0013"}, d2 = {"Lcom/f19/callscreening/activity/call/CallActivity;", "Landroidx/activity/ComponentActivity;", "()V", "callViewModel", "Lcom/f19/callscreening/activity/call/viewmodel/CallViewModel;", "getCallViewModel", "()Lcom/f19/callscreening/activity/call/viewmodel/CallViewModel;", "callViewModel$delegate", "Lkotlin/Lazy;", "screenOnWakeLock", "Landroid/os/PowerManager$WakeLock;", "Landroid/os/PowerManager;", "addLockScreenFlags", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onResume", "Companion", "callscreening_debug"})
public final class CallActivity extends androidx.activity.ComponentActivity {
    @org.jetbrains.annotations.Nullable()
    private android.os.PowerManager.WakeLock screenOnWakeLock;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy callViewModel$delegate = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.activity.call.CallActivity.Companion Companion = null;
    
    public CallActivity() {
        super(0);
    }
    
    private final com.f19.callscreening.activity.call.viewmodel.CallViewModel getCallViewModel() {
        return null;
    }
    
    @java.lang.Override()
    protected void onCreate(@org.jetbrains.annotations.Nullable()
    android.os.Bundle savedInstanceState) {
    }
    
    @java.lang.Override()
    protected void onResume() {
    }
    
    @android.annotation.SuppressLint(value = {"NewApi"})
    private final void addLockScreenFlags() {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/f19/callscreening/activity/call/CallActivity$Companion;", "", "()V", "getStartIntent", "Landroid/content/Intent;", "context", "Landroid/content/Context;", "callscreening_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final android.content.Intent getStartIntent(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
    }
}