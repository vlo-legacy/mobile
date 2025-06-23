package com.f19.callscreening.model;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0000\n\u0002\u0010\b\n\u0002\b\u000e\b\u0086\u0081\u0002\u0018\u0000 \u00102\b\u0012\u0004\u0012\u00020\u00000\u0001:\u0001\u0010B#\b\u0002\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0001\u0010\u0004\u001a\u00020\u0003\u0012\b\b\u0001\u0010\u0005\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0006R\u0011\u0010\u0005\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\t\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\n\u0010\bj\u0002\b\u000bj\u0002\b\fj\u0002\b\rj\u0002\b\u000ej\u0002\b\u000f\u00a8\u0006\u0011"}, d2 = {"Lcom/f19/callscreening/model/AudioRoute;", "", "route", "", "stringRes", "iconRes", "(Ljava/lang/String;IIII)V", "getIconRes", "()I", "getRoute", "getStringRes", "SPEAKER", "EARPIECE", "BLUETOOTH", "WIRED_HEADSET", "WIRED_OR_EARPIECE", "Companion", "callscreening_debug"})
public enum AudioRoute {
    /*public static final*/ SPEAKER /* = new SPEAKER(0, 0, 0) */,
    /*public static final*/ EARPIECE /* = new EARPIECE(0, 0, 0) */,
    /*public static final*/ BLUETOOTH /* = new BLUETOOTH(0, 0, 0) */,
    /*public static final*/ WIRED_HEADSET /* = new WIRED_HEADSET(0, 0, 0) */,
    /*public static final*/ WIRED_OR_EARPIECE /* = new WIRED_OR_EARPIECE(0, 0, 0) */;
    private final int route = 0;
    private final int stringRes = 0;
    private final int iconRes = 0;
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.model.AudioRoute.Companion Companion = null;
    
    AudioRoute(int route, @androidx.annotation.StringRes()
    int stringRes, @androidx.annotation.DrawableRes()
    int iconRes) {
    }
    
    public final int getRoute() {
        return 0;
    }
    
    public final int getStringRes() {
        return 0;
    }
    
    public final int getIconRes() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.f19.callscreening.model.AudioRoute> getEntries() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0017\u0010\u0003\u001a\u0004\u0018\u00010\u00042\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006\u00a2\u0006\u0002\u0010\u0007\u00a8\u0006\b"}, d2 = {"Lcom/f19/callscreening/model/AudioRoute$Companion;", "", "()V", "fromRoute", "Lcom/f19/callscreening/model/AudioRoute;", "route", "", "(Ljava/lang/Integer;)Lcom/f19/callscreening/model/AudioRoute;", "callscreening_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.Nullable()
        public final com.f19.callscreening.model.AudioRoute fromRoute(@org.jetbrains.annotations.Nullable()
        java.lang.Integer route) {
            return null;
        }
    }
}