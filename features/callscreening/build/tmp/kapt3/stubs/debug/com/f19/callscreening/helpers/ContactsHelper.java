package com.f19.callscreening.helpers;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u00a0\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\r\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J(\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0016\u0010\u0010\u001a\u0012\u0012\u0004\u0012\u00020\u00120\u0011j\b\u0012\u0004\u0012\u00020\u0012`\u0013H\u0002J/\u0010\u0014\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020\u00160\nj\b\u0012\u0004\u0012\u00020\u0016`\u00170\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019JG\u0010\u001a\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020\u001b0\nj\b\u0012\u0004\u0012\u00020\u001b`\u00170\u00152\u0016\u0010\u001c\u001a\u0012\u0012\u0004\u0012\u00020\u001b0\nj\b\u0012\u0004\u0012\u00020\u001b`\u00172\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u001dJ\u0013\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u000b0\u001fH\u0002\u00a2\u0006\u0002\u0010 Jb\u0010!\u001a\u00020\r2\b\b\u0002\u0010\"\u001a\u00020#2\b\b\u0002\u0010$\u001a\u00020#2\u0018\b\u0002\u0010%\u001a\u0012\u0012\u0004\u0012\u00020\u000b0\u0011j\b\u0012\u0004\u0012\u00020\u000b`\u00132\b\b\u0002\u0010&\u001a\u00020#2\"\u0010\'\u001a\u001e\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020)0\nj\b\u0012\u0004\u0012\u00020)`\u0017\u0012\u0004\u0012\u00020\r0(J\u0018\u0010*\u001a\u0012\u0012\u0004\u0012\u00020\u00120\u0011j\b\u0012\u0004\u0012\u00020\u0012`\u0013H\u0002J\u0016\u0010+\u001a\u0012\u0012\u0004\u0012\u00020\u00120,j\b\u0012\u0004\u0012\u00020\u0012`-J:\u0010.\u001a\u00020\r2\f\u0010/\u001a\b\u0012\u0004\u0012\u00020)0\u00152\u001a\u0010%\u001a\u0016\u0012\u0004\u0012\u00020\u000b\u0018\u00010\u0011j\n\u0012\u0004\u0012\u00020\u000b\u0018\u0001`\u00132\u0006\u0010$\u001a\u00020#H\u0002J\u0018\u00100\u001a\u0012\u0012\u0004\u0012\u00020\u001b0\nj\b\u0012\u0004\u0012\u00020\u001b`\u0017H\u0002J/\u00101\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u0002020\nj\b\u0012\u0004\u0012\u000202`\u00170\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J/\u00103\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u0002040\nj\b\u0012\u0004\u0012\u000204`\u00170\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J/\u00105\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u0002060\nj\b\u0012\u0004\u0012\u000206`\u00170\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J\u001f\u00107\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J\u001f\u00108\u001a\b\u0012\u0004\u0012\u00020\u000b0\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J\u001f\u00109\u001a\b\u0012\u0004\u0012\u00020:0\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J/\u0010;\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020<0\nj\b\u0012\u0004\u0012\u00020<`\u00170\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J\b\u0010=\u001a\u00020\u000bH\u0002J\b\u0010>\u001a\u00020\u000bH\u0002J&\u0010?\u001a\u00020\u000b2\b\b\u0002\u0010@\u001a\u00020#2\b\b\u0002\u0010A\u001a\u00020#2\b\b\u0002\u0010B\u001a\u00020#H\u0002J+\u0010C\u001a\b\u0012\u0004\u0012\u00020\u000b0\u001f2\n\b\u0002\u0010D\u001a\u0004\u0018\u00010\u000b2\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010EJ\u0016\u0010F\u001a\u0012\u0012\u0004\u0012\u00020\u001b0\nj\b\u0012\u0004\u0012\u00020\u001b`\u0017J/\u0010G\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0004\u0012\u00020\u000b0\nj\b\u0012\u0004\u0012\u00020\u000b`\u00170\u00152\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0006H\u0002\u00a2\u0006\u0002\u0010\u0019J\b\u0010H\u001a\u00020\rH\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082D\u00a2\u0006\u0002\n\u0000R\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0014\u0010\t\u001a\b\u0012\u0004\u0012\u00020\u000b0\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006I"}, d2 = {"Lcom/f19/callscreening/helpers/ContactsHelper;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "BATCH_SIZE", "", "getContext", "()Landroid/content/Context;", "displayContactSources", "Ljava/util/ArrayList;", "", "fillSourcesFromUri", "", "uri", "Landroid/net/Uri;", "sources", "Ljava/util/HashSet;", "Lcom/f19/callscreening/model/contacts/ContactSource;", "Lkotlin/collections/HashSet;", "getAddresses", "Landroid/util/SparseArray;", "Lcom/f19/callscreening/model/contacts/Address;", "Lkotlin/collections/ArrayList;", "contactId", "(Ljava/lang/Integer;)Landroid/util/SparseArray;", "getContactGroups", "Lcom/f19/callscreening/model/contacts/Group;", "storedGroups", "(Ljava/util/ArrayList;Ljava/lang/Integer;)Landroid/util/SparseArray;", "getContactProjection", "", "()[Ljava/lang/String;", "getContacts", "getAll", "", "gettingDuplicates", "ignoredContactSources", "showOnlyContactsWithNumbers", "callback", "Lkotlin/Function1;", "Lcom/f19/callscreening/model/contacts/Contact;", "getContentResolverAccounts", "getDeviceContactSources", "Ljava/util/LinkedHashSet;", "Lkotlin/collections/LinkedHashSet;", "getDeviceContacts", "contacts", "getDeviceStoredGroups", "getEmails", "Lcom/f19/callscreening/model/contacts/Email;", "getEvents", "Lcom/f19/callscreening/model/contacts/Event;", "getIMs", "Lcom/f19/callscreening/model/contacts/IM;", "getNicknames", "getNotes", "getOrganizations", "Lcom/f19/callscreening/model/contacts/Organization;", "getPhoneNumbers", "Lcom/f19/callscreening/model/PhoneNumber;", "getQuestionMarks", "getSortString", "getSourcesSelection", "addMimeType", "addContactId", "useRawContactId", "getSourcesSelectionArgs", "mimetype", "(Ljava/lang/String;Ljava/lang/Integer;)[Ljava/lang/String;", "getStoredGroupsSync", "getWebsites", "initializeLocalPhoneAccount", "callscreening_debug"})
public final class ContactsHelper {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    private final int BATCH_SIZE = 50;
    @org.jetbrains.annotations.NotNull()
    private java.util.ArrayList<java.lang.String> displayContactSources;
    
    public ContactsHelper(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final android.content.Context getContext() {
        return null;
    }
    
    public final void getContacts(boolean getAll, boolean gettingDuplicates, @org.jetbrains.annotations.NotNull()
    java.util.HashSet<java.lang.String> ignoredContactSources, boolean showOnlyContactsWithNumbers, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function1<? super java.util.ArrayList<com.f19.callscreening.model.contacts.Contact>, kotlin.Unit> callback) {
    }
    
    private final android.util.SparseArray<java.util.ArrayList<com.f19.callscreening.model.contacts.Group>> getContactGroups(java.util.ArrayList<com.f19.callscreening.model.contacts.Group> storedGroups, java.lang.Integer contactId) {
        return null;
    }
    
    private final java.lang.String[] getSourcesSelectionArgs(java.lang.String mimetype, java.lang.Integer contactId) {
        return null;
    }
    
    private final java.lang.String getQuestionMarks() {
        return null;
    }
    
    private final java.lang.String getSourcesSelection(boolean addMimeType, boolean addContactId, boolean useRawContactId) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.LinkedHashSet<com.f19.callscreening.model.contacts.ContactSource> getDeviceContactSources() {
        return null;
    }
    
    private final java.util.HashSet<com.f19.callscreening.model.contacts.ContactSource> getContentResolverAccounts() {
        return null;
    }
    
    private final void fillSourcesFromUri(android.net.Uri uri, java.util.HashSet<com.f19.callscreening.model.contacts.ContactSource> sources) {
    }
    
    private final void initializeLocalPhoneAccount() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.ArrayList<com.f19.callscreening.model.contacts.Group> getStoredGroupsSync() {
        return null;
    }
    
    private final java.util.ArrayList<com.f19.callscreening.model.contacts.Group> getDeviceStoredGroups() {
        return null;
    }
    
    private final java.lang.String[] getContactProjection() {
        return null;
    }
    
    private final java.lang.String getSortString() {
        return null;
    }
    
    private final android.util.SparseArray<java.util.ArrayList<com.f19.callscreening.model.contacts.Email>> getEmails(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<com.f19.callscreening.model.contacts.Organization> getOrganizations(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<java.util.ArrayList<com.f19.callscreening.model.PhoneNumber>> getPhoneNumbers(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<java.util.ArrayList<com.f19.callscreening.model.contacts.Address>> getAddresses(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<java.util.ArrayList<com.f19.callscreening.model.contacts.IM>> getIMs(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<java.util.ArrayList<com.f19.callscreening.model.contacts.Event>> getEvents(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<java.lang.String> getNotes(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<java.util.ArrayList<java.lang.String>> getWebsites(java.lang.Integer contactId) {
        return null;
    }
    
    private final android.util.SparseArray<java.lang.String> getNicknames(java.lang.Integer contactId) {
        return null;
    }
    
    private final void getDeviceContacts(android.util.SparseArray<com.f19.callscreening.model.contacts.Contact> contacts, java.util.HashSet<java.lang.String> ignoredContactSources, boolean gettingDuplicates) {
    }
}