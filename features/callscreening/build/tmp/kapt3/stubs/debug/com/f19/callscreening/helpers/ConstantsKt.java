package com.f19.callscreening.helpers;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b/\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\t\u001a\u0014\u00107\u001a\u0002082\f\u00109\u001a\b\u0012\u0004\u0012\u0002080:\u001a\u0006\u0010;\u001a\u00020<\u001a\b\u0010=\u001a\u00020>H\u0007\u001a\b\u0010?\u001a\u00020>H\u0007\u001a\u0006\u0010@\u001a\u00020>\u001a\b\u0010A\u001a\u00020>H\u0007\u001a\b\u0010B\u001a\u00020>H\u0007\u001a\b\u0010C\u001a\u00020>H\u0007\u001a\b\u0010D\u001a\u00020>H\u0007\u001a\b\u0010E\u001a\u00020>H\u0007\u001a\b\u0010F\u001a\u00020>H\u0007\"\u000e\u0010\u0000\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0002\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0003\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0004\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0005\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0007\u001a\u00020\bX\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\t\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\n\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u000b\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\f\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\r\u001a\u00020\u0001X\u0082T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u000e\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u000f\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0010\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0011\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0012\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0013\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0014\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0015\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0016\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0017\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0018\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0019\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u001a\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u001b\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u001c\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u001d\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u001e\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u001f\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010 \u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010!\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\"\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010#\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010$\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010%\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010&\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\'\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010(\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010)\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010*\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010+\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010,\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010-\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010.\u001a\u00020\u0006X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010/\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u00100\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u00101\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u00102\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u00103\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u00104\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u00105\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\"\u000e\u00106\u001a\u00020\u0001X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006G"}, d2 = {"ACCEPT_CALL", "", "ALWAYS_SHOW_FULLSCREEN", "DECLINE_CALL", "DEFAULT_MIMETYPE", "FIRST_CONTACT_ID", "", "FIRST_GROUP_ID", "", "FORMAT_PHONE_NUMBERS", "IGNORED_CONTACT_SOURCES", "LAST_USED_CONTACT_SOURCE", "MERGE_DUPLICATE_CONTACTS", "PATH", "PERMISSION_ACCESS_COARSE_LOCATION", "PERMISSION_ACCESS_FINE_LOCATION", "PERMISSION_CALL_PHONE", "PERMISSION_CAMERA", "PERMISSION_GET_ACCOUNTS", "PERMISSION_MEDIA_LOCATION", "PERMISSION_POST_NOTIFICATIONS", "PERMISSION_READ_CALENDAR", "PERMISSION_READ_CALL_LOG", "PERMISSION_READ_CONTACTS", "PERMISSION_READ_MEDIA_AUDIO", "PERMISSION_READ_MEDIA_IMAGES", "PERMISSION_READ_MEDIA_VIDEO", "PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED", "PERMISSION_READ_PHONE_STATE", "PERMISSION_READ_SMS", "PERMISSION_READ_STORAGE", "PERMISSION_READ_SYNC_SETTINGS", "PERMISSION_RECORD_AUDIO", "PERMISSION_SEND_SMS", "PERMISSION_WRITE_CALENDAR", "PERMISSION_WRITE_CALL_LOG", "PERMISSION_WRITE_CONTACTS", "PERMISSION_WRITE_STORAGE", "PREFS_KEY", "SHOW_ONLY_CONTACTS_WITH_NUMBERS", "SIGNAL_PACKAGE", "SMT_PRIVATE", "SORT_BY_FIRST_NAME", "SORT_BY_FULL_NAME", "SORT_BY_MIDDLE_NAME", "SORT_BY_SURNAME", "SORT_DESCENDING", "SORT_ORDER", "SPEED_DIAL", "START_NAME_WITH_SURNAME", "TELEGRAM_PACKAGE", "THREEMA_PACKAGE", "VIBER_PACKAGE", "WAS_LOCAL_ACCOUNT_INITIALIZED", "WHATSAPP_PACKAGE", "ensureBackgroundThread", "", "callback", "Lkotlin/Function0;", "getEmptyLocalContact", "Lcom/f19/callscreening/model/contacts/LocalContact;", "isNougatMR1Plus", "", "isNougatPlus", "isOnMainThread", "isOreoMr1Plus", "isOreoPlus", "isPiePlus", "isQPlus", "isRPlus", "isSPlus", "callscreening_debug"})
public final class ConstantsKt {
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String DEFAULT_MIMETYPE = "vnd.android.cursor.item/name";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String PREFS_KEY = "Prefs";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String SPEED_DIAL = "speed_dial";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String FORMAT_PHONE_NUMBERS = "format_phone_numbers";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String WAS_LOCAL_ACCOUNT_INITIALIZED = "was_local_account_initialized";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String IGNORED_CONTACT_SOURCES = "ignored_contact_sources_2";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String MERGE_DUPLICATE_CONTACTS = "merge_duplicate_contacts";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String START_NAME_WITH_SURNAME = "start_name_with_surname";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String LAST_USED_CONTACT_SOURCE = "last_used_contact_source";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ALWAYS_SHOW_FULLSCREEN = "always_show_fullscreen";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String TELEGRAM_PACKAGE = "org.telegram.messenger";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String SIGNAL_PACKAGE = "org.thoughtcrime.securesms";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String WHATSAPP_PACKAGE = "com.whatsapp";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String VIBER_PACKAGE = "com.viber.voip";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String THREEMA_PACKAGE = "ch.threema.app";
    public static final int PERMISSION_READ_STORAGE = 1;
    public static final int PERMISSION_WRITE_STORAGE = 2;
    public static final int PERMISSION_CAMERA = 3;
    public static final int PERMISSION_RECORD_AUDIO = 4;
    public static final int PERMISSION_READ_CONTACTS = 5;
    public static final int PERMISSION_WRITE_CONTACTS = 6;
    public static final int PERMISSION_READ_CALENDAR = 7;
    public static final int PERMISSION_WRITE_CALENDAR = 8;
    public static final int PERMISSION_CALL_PHONE = 9;
    public static final int PERMISSION_READ_CALL_LOG = 10;
    public static final int PERMISSION_WRITE_CALL_LOG = 11;
    public static final int PERMISSION_GET_ACCOUNTS = 12;
    public static final int PERMISSION_READ_SMS = 13;
    public static final int PERMISSION_SEND_SMS = 14;
    public static final int PERMISSION_READ_PHONE_STATE = 15;
    public static final int PERMISSION_MEDIA_LOCATION = 16;
    public static final int PERMISSION_POST_NOTIFICATIONS = 17;
    public static final int PERMISSION_READ_MEDIA_IMAGES = 18;
    public static final int PERMISSION_READ_MEDIA_VIDEO = 19;
    public static final int PERMISSION_READ_MEDIA_AUDIO = 20;
    public static final int PERMISSION_ACCESS_COARSE_LOCATION = 21;
    public static final int PERMISSION_ACCESS_FINE_LOCATION = 22;
    public static final int PERMISSION_READ_MEDIA_VISUAL_USER_SELECTED = 23;
    public static final int PERMISSION_READ_SYNC_SETTINGS = 24;
    public static final int SORT_BY_FIRST_NAME = 128;
    public static final int SORT_BY_MIDDLE_NAME = 256;
    public static final int SORT_BY_SURNAME = 512;
    public static final int SORT_DESCENDING = 1024;
    public static final int SORT_BY_FULL_NAME = 65536;
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String SMT_PRIVATE = "smt_private";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String SHOW_ONLY_CONTACTS_WITH_NUMBERS = "show_only_contacts_with_numbers";
    public static final int FIRST_CONTACT_ID = 1000000;
    public static final long FIRST_GROUP_ID = 10000L;
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String SORT_ORDER = "sort_order";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String PATH = "com.f19.truecaller.action.";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String ACCEPT_CALL = "com.f19.truecaller.action.accept_call";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String DECLINE_CALL = "com.f19.truecaller.action.decline_call";
    
    public static final boolean isOnMainThread() {
        return false;
    }
    
    public static final void ensureBackgroundThread(@org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> callback) {
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.N)
    public static final boolean isNougatPlus() {
        return false;
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.N_MR1)
    public static final boolean isNougatMR1Plus() {
        return false;
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.O)
    public static final boolean isOreoPlus() {
        return false;
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.O_MR1)
    public static final boolean isOreoMr1Plus() {
        return false;
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.P)
    public static final boolean isPiePlus() {
        return false;
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.Q)
    public static final boolean isQPlus() {
        return false;
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.R)
    public static final boolean isRPlus() {
        return false;
    }
    
    @androidx.annotation.ChecksSdkIntAtLeast(api = android.os.Build.VERSION_CODES.S)
    public static final boolean isSPlus() {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.model.contacts.LocalContact getEmptyLocalContact() {
        return null;
    }
}