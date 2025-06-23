package com.f19.callscreening.handler;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0006\u0010\r\u001a\u00020\u000eJ\u0012\u0010\u000f\u001a\u00020\u000e2\b\b\u0002\u0010\u0010\u001a\u00020\u0011H\u0007R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082D\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0012"}, d2 = {"Lcom/f19/callscreening/handler/CallNotificationManager;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "ACCEPT_CALL_CODE", "", "CALL_NOTIFICATION_ID", "DECLINE_CALL_CODE", "callContactAvatarHelper", "Lcom/f19/callscreening/helpers/CallContactAvatarHelper;", "notificationManager", "Landroid/app/NotificationManager;", "cancelNotification", "", "setupNotification", "forceLowPriority", "", "callscreening_debug"})
public final class CallNotificationManager {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    private final int CALL_NOTIFICATION_ID = 42;
    private final int ACCEPT_CALL_CODE = 0;
    private final int DECLINE_CALL_CODE = 1;
    @org.jetbrains.annotations.NotNull()
    private final android.app.NotificationManager notificationManager = null;
    @org.jetbrains.annotations.NotNull()
    private final com.f19.callscreening.helpers.CallContactAvatarHelper callContactAvatarHelper = null;
    
    public CallNotificationManager(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    @android.annotation.SuppressLint(value = {"NewApi"})
    public final void setupNotification(boolean forceLowPriority) {
    }
    
    public final void cancelNotification() {
    }
}