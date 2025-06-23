package com.f19.home_container.ui.event;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b7\u0018\u00002\u00020\u0001:\u0002\u0003\u0004B\u0007\b\u0004\u00a2\u0006\u0002\u0010\u0002\u0082\u0001\u0002\u0005\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/f19/home_container/ui/event/UIEvent;", "", "()V", "OpenSettings", "RequestPermissions", "Lcom/f19/home_container/ui/event/UIEvent$OpenSettings;", "Lcom/f19/home_container/ui/event/UIEvent$RequestPermissions;", "home_debug"})
public abstract class UIEvent {
    
    private UIEvent() {
        super();
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/f19/home_container/ui/event/UIEvent$OpenSettings;", "Lcom/f19/home_container/ui/event/UIEvent;", "()V", "home_debug"})
    public static final class OpenSettings extends com.f19.home_container.ui.event.UIEvent {
        @org.jetbrains.annotations.NotNull()
        public static final com.f19.home_container.ui.event.UIEvent.OpenSettings INSTANCE = null;
        
        private OpenSettings() {
        }
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c7\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0003"}, d2 = {"Lcom/f19/home_container/ui/event/UIEvent$RequestPermissions;", "Lcom/f19/home_container/ui/event/UIEvent;", "()V", "home_debug"})
    public static final class RequestPermissions extends com.f19.home_container.ui.event.UIEvent {
        @org.jetbrains.annotations.NotNull()
        public static final com.f19.home_container.ui.event.UIEvent.RequestPermissions INSTANCE = null;
        
        private RequestPermissions() {
        }
    }
}