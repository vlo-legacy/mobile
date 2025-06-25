package com.f19.callscreening.helpers;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\b\n\u0002\b\u000f\b\u0017\u0018\u0000 52\u00020\u0001:\u00015B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0006R$\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0007\u001a\u00020\b8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b\t\u0010\n\"\u0004\b\u000b\u0010\fRD\u0010\u0011\u001a\u0012\u0012\u0004\u0012\u00020\u000f0\u000ej\b\u0012\u0004\u0012\u00020\u000f`\u00102\u0016\u0010\r\u001a\u0012\u0012\u0004\u0012\u00020\u000f0\u000ej\b\u0012\u0004\u0012\u00020\u000f`\u00108F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R$\u0010\u0016\u001a\u00020\u000f2\u0006\u0010\u0016\u001a\u00020\u000f8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b\u0017\u0010\u0018\"\u0004\b\u0019\u0010\u001aR$\u0010\u001b\u001a\u00020\b2\u0006\u0010\u001b\u001a\u00020\b8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b\u001c\u0010\n\"\u0004\b\u001d\u0010\fR\u001c\u0010\u001e\u001a\n  *\u0004\u0018\u00010\u001f0\u001fX\u0084\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b!\u0010\"R$\u0010#\u001a\u00020\b2\u0006\u0010#\u001a\u00020\b8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b$\u0010\n\"\u0004\b%\u0010\fR$\u0010&\u001a\u00020\'2\u0006\u0010&\u001a\u00020\'8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b(\u0010)\"\u0004\b*\u0010+R$\u0010,\u001a\u00020\u000f2\u0006\u0010,\u001a\u00020\u000f8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b-\u0010\u0018\"\u0004\b.\u0010\u001aR$\u0010/\u001a\u00020\b2\u0006\u0010/\u001a\u00020\b8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b0\u0010\n\"\u0004\b1\u0010\fR$\u00102\u001a\u00020\b2\u0006\u00102\u001a\u00020\b8F@FX\u0086\u000e\u00a2\u0006\f\u001a\u0004\b3\u0010\n\"\u0004\b4\u0010\f\u00a8\u00066"}, d2 = {"Lcom/f19/callscreening/helpers/BaseConfig;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "getContext", "()Landroid/content/Context;", "formatPhoneNumbers", "", "getFormatPhoneNumbers", "()Z", "setFormatPhoneNumbers", "(Z)V", "ignoreContactSources", "Ljava/util/HashSet;", "", "Lkotlin/collections/HashSet;", "ignoredContactSources", "getIgnoredContactSources", "()Ljava/util/HashSet;", "setIgnoredContactSources", "(Ljava/util/HashSet;)V", "lastUsedContactSource", "getLastUsedContactSource", "()Ljava/lang/String;", "setLastUsedContactSource", "(Ljava/lang/String;)V", "mergeDuplicateContacts", "getMergeDuplicateContacts", "setMergeDuplicateContacts", "prefs", "Landroid/content/SharedPreferences;", "kotlin.jvm.PlatformType", "getPrefs", "()Landroid/content/SharedPreferences;", "showOnlyContactsWithNumbers", "getShowOnlyContactsWithNumbers", "setShowOnlyContactsWithNumbers", "sorting", "", "getSorting", "()I", "setSorting", "(I)V", "speedDial", "getSpeedDial", "setSpeedDial", "startNameWithSurname", "getStartNameWithSurname", "setStartNameWithSurname", "wasLocalAccountInitialized", "getWasLocalAccountInitialized", "setWasLocalAccountInitialized", "Companion", "callscreening_debug"})
public class BaseConfig {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    private final android.content.SharedPreferences prefs = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.helpers.BaseConfig.Companion Companion = null;
    
    public BaseConfig(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final android.content.Context getContext() {
        return null;
    }
    
    protected final android.content.SharedPreferences getPrefs() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getSpeedDial() {
        return null;
    }
    
    public final void setSpeedDial(@org.jetbrains.annotations.NotNull()
    java.lang.String speedDial) {
    }
    
    public final boolean getFormatPhoneNumbers() {
        return false;
    }
    
    public final void setFormatPhoneNumbers(boolean formatPhoneNumbers) {
    }
    
    public final boolean getShowOnlyContactsWithNumbers() {
        return false;
    }
    
    public final void setShowOnlyContactsWithNumbers(boolean showOnlyContactsWithNumbers) {
    }
    
    public final boolean getWasLocalAccountInitialized() {
        return false;
    }
    
    public final void setWasLocalAccountInitialized(boolean wasLocalAccountInitialized) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.HashSet<java.lang.String> getIgnoredContactSources() {
        return null;
    }
    
    public final void setIgnoredContactSources(@org.jetbrains.annotations.NotNull()
    java.util.HashSet<java.lang.String> ignoreContactSources) {
    }
    
    public final boolean getMergeDuplicateContacts() {
        return false;
    }
    
    public final void setMergeDuplicateContacts(boolean mergeDuplicateContacts) {
    }
    
    public final int getSorting() {
        return 0;
    }
    
    public final void setSorting(int sorting) {
    }
    
    public final boolean getStartNameWithSurname() {
        return false;
    }
    
    public final void setStartNameWithSurname(boolean startNameWithSurname) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getLastUsedContactSource() {
        return null;
    }
    
    public final void setLastUsedContactSource(@org.jetbrains.annotations.NotNull()
    java.lang.String lastUsedContactSource) {
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0018\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u000e\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006\u00a8\u0006\u0007"}, d2 = {"Lcom/f19/callscreening/helpers/BaseConfig$Companion;", "", "()V", "newInstance", "Lcom/f19/callscreening/helpers/BaseConfig;", "context", "Landroid/content/Context;", "callscreening_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.f19.callscreening.helpers.BaseConfig newInstance(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
    }
}