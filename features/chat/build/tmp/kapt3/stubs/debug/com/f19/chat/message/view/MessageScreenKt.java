package com.f19.chat.message.view;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000*\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\u001a\u0010\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\u0007\u001a\"\u0010\u0004\u001a\u00020\u00012\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\nH\u0007\u001a\u000e\u0010\u000b\u001a\u00020\b2\u0006\u0010\f\u001a\u00020\r\u00a8\u0006\u000e"}, d2 = {"MessageItem", "", "message", "Lcom/f19/chat/message/viewmodel/Message;", "MessageScreen", "navController", "Landroidx/navigation/NavController;", "threadId", "", "viewModel", "Lcom/f19/chat/message/viewmodel/MessageViewModel;", "formatTimestamp", "timestamp", "", "chat_debug"})
public final class MessageScreenKt {
    
    @androidx.compose.runtime.Composable()
    public static final void MessageScreen(@org.jetbrains.annotations.NotNull()
    androidx.navigation.NavController navController, @org.jetbrains.annotations.NotNull()
    java.lang.String threadId, @org.jetbrains.annotations.NotNull()
    com.f19.chat.message.viewmodel.MessageViewModel viewModel) {
    }
    
    @androidx.compose.runtime.Composable()
    public static final void MessageItem(@org.jetbrains.annotations.NotNull()
    com.f19.chat.message.viewmodel.Message message) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String formatTimestamp(long timestamp) {
        return null;
    }
}