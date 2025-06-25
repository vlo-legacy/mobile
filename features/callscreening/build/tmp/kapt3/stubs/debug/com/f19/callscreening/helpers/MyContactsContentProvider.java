package com.f19.callscreening.helpers;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\b\u0007\u0018\u0000 \u00032\u00020\u0001:\u0001\u0003B\u0005\u00a2\u0006\u0002\u0010\u0002\u00a8\u0006\u0004"}, d2 = {"Lcom/f19/callscreening/helpers/MyContactsContentProvider;", "", "()V", "Companion", "callscreening_debug"})
public final class MyContactsContentProvider {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String AUTHORITY = "com.f19.callscreening.contactsprovider";
    private static final android.net.Uri CONTACTS_CONTENT_URI = null;
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String FAVORITES_ONLY = "favorites_only";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COL_RAW_ID = "raw_id";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COL_CONTACT_ID = "contact_id";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COL_NAME = "name";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COL_PHOTO_URI = "photo_uri";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COL_PHONE_NUMBERS = "phone_numbers";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COL_BIRTHDAYS = "birthdays";
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String COL_ANNIVERSARIES = "anniversaries";
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.helpers.MyContactsContentProvider.Companion Companion = null;
    
    public MyContactsContentProvider() {
        super();
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J(\u0010\u0012\u001a\u0012\u0012\u0004\u0012\u00020\u00140\u0013j\b\u0012\u0004\u0012\u00020\u0014`\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019J(\u0010\u001a\u001a\u0012\u0012\u0004\u0012\u00020\u001b0\u0013j\b\u0012\u0004\u0012\u00020\u001b`\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000R\u0019\u0010\f\u001a\n \u000e*\u0004\u0018\u00010\r0\r\u00a2\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u000e\u0010\u0011\u001a\u00020\u0004X\u0086T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u001c"}, d2 = {"Lcom/f19/callscreening/helpers/MyContactsContentProvider$Companion;", "", "()V", "AUTHORITY", "", "COL_ANNIVERSARIES", "COL_BIRTHDAYS", "COL_CONTACT_ID", "COL_NAME", "COL_PHONE_NUMBERS", "COL_PHOTO_URI", "COL_RAW_ID", "CONTACTS_CONTENT_URI", "Landroid/net/Uri;", "kotlin.jvm.PlatformType", "getCONTACTS_CONTENT_URI", "()Landroid/net/Uri;", "FAVORITES_ONLY", "getContacts", "Ljava/util/ArrayList;", "Lcom/f19/callscreening/model/contacts/Contact;", "Lkotlin/collections/ArrayList;", "context", "Landroid/content/Context;", "cursor", "Landroid/database/Cursor;", "getSimpleContacts", "Lcom/f19/callscreening/model/SimpleContact;", "callscreening_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        public final android.net.Uri getCONTACTS_CONTENT_URI() {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.util.ArrayList<com.f19.callscreening.model.SimpleContact> getSimpleContacts(@org.jetbrains.annotations.NotNull()
        android.content.Context context, @org.jetbrains.annotations.Nullable()
        android.database.Cursor cursor) {
            return null;
        }
        
        @org.jetbrains.annotations.NotNull()
        public final java.util.ArrayList<com.f19.callscreening.model.contacts.Contact> getContacts(@org.jetbrains.annotations.NotNull()
        android.content.Context context, @org.jetbrains.annotations.Nullable()
        android.database.Cursor cursor) {
            return null;
        }
    }
}