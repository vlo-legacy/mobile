package com.f19.callscreening.helpers;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H&J\u0010\u0010\u0006\u001a\u00020\u00032\u0006\u0010\u0007\u001a\u00020\bH&J\b\u0010\t\u001a\u00020\u0003H&\u00a8\u0006\n"}, d2 = {"Lcom/f19/callscreening/helpers/CallManagerListener;", "", "onAudioStateChanged", "", "audioState", "Lcom/f19/callscreening/model/AudioRoute;", "onPrimaryCallChanged", "call", "Landroid/telecom/Call;", "onStateChanged", "callscreening_debug"})
public abstract interface CallManagerListener {
    
    public abstract void onStateChanged();
    
    public abstract void onAudioStateChanged(@org.jetbrains.annotations.NotNull()
    com.f19.callscreening.model.AudioRoute audioState);
    
    public abstract void onPrimaryCallChanged(@org.jetbrains.annotations.NotNull()
    android.telecom.Call call);
}