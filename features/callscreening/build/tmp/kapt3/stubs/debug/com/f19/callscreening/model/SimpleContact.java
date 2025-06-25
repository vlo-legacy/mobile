package com.f19.callscreening.model;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0010\u000f\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b \n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0000\n\u0002\b\u0004\b\u0087\b\u0018\u0000 32\b\u0012\u0004\u0012\u00020\u00000\u0001:\u00013Bm\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0016\u0010\b\u001a\u0012\u0012\u0004\u0012\u00020\n0\tj\b\u0012\u0004\u0012\u00020\n`\u000b\u0012\u0016\u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000b\u0012\u0016\u0010\r\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000b\u00a2\u0006\u0002\u0010\u000eJ\u0010\u0010 \u001a\u00020\u00032\u0006\u0010!\u001a\u00020\u0000H\u0002J\u0011\u0010\"\u001a\u00020\u00032\u0006\u0010!\u001a\u00020\u0000H\u0096\u0002J\t\u0010#\u001a\u00020\u0003H\u00c6\u0003J\t\u0010$\u001a\u00020\u0003H\u00c6\u0003J\t\u0010%\u001a\u00020\u0006H\u00c6\u0003J\t\u0010&\u001a\u00020\u0006H\u00c6\u0003J\u0019\u0010\'\u001a\u0012\u0012\u0004\u0012\u00020\n0\tj\b\u0012\u0004\u0012\u00020\n`\u000bH\u00c6\u0003J\u0019\u0010(\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000bH\u00c6\u0003J\u0019\u0010)\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000bH\u00c6\u0003J\u007f\u0010*\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\u0018\b\u0002\u0010\b\u001a\u0012\u0012\u0004\u0012\u00020\n0\tj\b\u0012\u0004\u0012\u00020\n`\u000b2\u0018\b\u0002\u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000b2\u0018\b\u0002\u0010\r\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000bH\u00c6\u0001J\u000e\u0010+\u001a\u00020,2\u0006\u0010-\u001a\u00020\u0006J\u000e\u0010.\u001a\u00020,2\u0006\u0010-\u001a\u00020\u0006J\u0013\u0010/\u001a\u00020,2\b\u0010!\u001a\u0004\u0018\u000100H\u00d6\u0003J\t\u00101\u001a\u00020\u0003H\u00d6\u0001J\t\u00102\u001a\u00020\u0006H\u00d6\u0001R*\u0010\r\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000bX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R*\u0010\f\u001a\u0012\u0012\u0004\u0012\u00020\u00060\tj\b\u0012\u0004\u0012\u00020\u0006`\u000bX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0013\u0010\u0010\"\u0004\b\u0014\u0010\u0012R\u0011\u0010\u0004\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u001a\u0010\u0005\u001a\u00020\u0006X\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0017\u0010\u0018\"\u0004\b\u0019\u0010\u001aR*\u0010\b\u001a\u0012\u0012\u0004\u0012\u00020\n0\tj\b\u0012\u0004\u0012\u00020\n`\u000bX\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u001b\u0010\u0010\"\u0004\b\u001c\u0010\u0012R\u001a\u0010\u0007\u001a\u00020\u0006X\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u001d\u0010\u0018\"\u0004\b\u001e\u0010\u001aR\u0011\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010\u0016\u00a8\u00064"}, d2 = {"Lcom/f19/callscreening/model/SimpleContact;", "", "rawId", "", "contactId", "name", "", "photoUri", "phoneNumbers", "Ljava/util/ArrayList;", "Lcom/f19/callscreening/model/PhoneNumber;", "Lkotlin/collections/ArrayList;", "birthdays", "anniversaries", "(IILjava/lang/String;Ljava/lang/String;Ljava/util/ArrayList;Ljava/util/ArrayList;Ljava/util/ArrayList;)V", "getAnniversaries", "()Ljava/util/ArrayList;", "setAnniversaries", "(Ljava/util/ArrayList;)V", "getBirthdays", "setBirthdays", "getContactId", "()I", "getName", "()Ljava/lang/String;", "setName", "(Ljava/lang/String;)V", "getPhoneNumbers", "setPhoneNumbers", "getPhotoUri", "setPhotoUri", "getRawId", "compareByFullName", "other", "compareTo", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "copy", "doesContainPhoneNumber", "", "text", "doesHavePhoneNumber", "equals", "", "hashCode", "toString", "Companion", "callscreening_debug"})
public final class SimpleContact implements java.lang.Comparable<com.f19.callscreening.model.SimpleContact> {
    private final int rawId = 0;
    private final int contactId = 0;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String name;
    @org.jetbrains.annotations.NotNull()
    private java.lang.String photoUri;
    @org.jetbrains.annotations.NotNull()
    private java.util.ArrayList<com.f19.callscreening.model.PhoneNumber> phoneNumbers;
    @org.jetbrains.annotations.NotNull()
    private java.util.ArrayList<java.lang.String> birthdays;
    @org.jetbrains.annotations.NotNull()
    private java.util.ArrayList<java.lang.String> anniversaries;
    private static int sorting = -1;
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.model.SimpleContact.Companion Companion = null;
    
    public SimpleContact(int rawId, int contactId, @org.jetbrains.annotations.NotNull()
    java.lang.String name, @org.jetbrains.annotations.NotNull()
    java.lang.String photoUri, @org.jetbrains.annotations.NotNull()
    java.util.ArrayList<com.f19.callscreening.model.PhoneNumber> phoneNumbers, @org.jetbrains.annotations.NotNull()
    java.util.ArrayList<java.lang.String> birthdays, @org.jetbrains.annotations.NotNull()
    java.util.ArrayList<java.lang.String> anniversaries) {
        super();
    }
    
    public final int getRawId() {
        return 0;
    }
    
    public final int getContactId() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getName() {
        return null;
    }
    
    public final void setName(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String getPhotoUri() {
        return null;
    }
    
    public final void setPhotoUri(@org.jetbrains.annotations.NotNull()
    java.lang.String p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.ArrayList<com.f19.callscreening.model.PhoneNumber> getPhoneNumbers() {
        return null;
    }
    
    public final void setPhoneNumbers(@org.jetbrains.annotations.NotNull()
    java.util.ArrayList<com.f19.callscreening.model.PhoneNumber> p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.ArrayList<java.lang.String> getBirthdays() {
        return null;
    }
    
    public final void setBirthdays(@org.jetbrains.annotations.NotNull()
    java.util.ArrayList<java.lang.String> p0) {
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.ArrayList<java.lang.String> getAnniversaries() {
        return null;
    }
    
    public final void setAnniversaries(@org.jetbrains.annotations.NotNull()
    java.util.ArrayList<java.lang.String> p0) {
    }
    
    @java.lang.Override()
    public int compareTo(@org.jetbrains.annotations.NotNull()
    com.f19.callscreening.model.SimpleContact other) {
        return 0;
    }
    
    private final int compareByFullName(com.f19.callscreening.model.SimpleContact other) {
        return 0;
    }
    
    public final boolean doesContainPhoneNumber(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
        return false;
    }
    
    public final boolean doesHavePhoneNumber(@org.jetbrains.annotations.NotNull()
    java.lang.String text) {
        return false;
    }
    
    public final int component1() {
        return 0;
    }
    
    public final int component2() {
        return 0;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component3() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.lang.String component4() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.ArrayList<com.f19.callscreening.model.PhoneNumber> component5() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.ArrayList<java.lang.String> component6() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final java.util.ArrayList<java.lang.String> component7() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final com.f19.callscreening.model.SimpleContact copy(int rawId, int contactId, @org.jetbrains.annotations.NotNull()
    java.lang.String name, @org.jetbrains.annotations.NotNull()
    java.lang.String photoUri, @org.jetbrains.annotations.NotNull()
    java.util.ArrayList<com.f19.callscreening.model.PhoneNumber> phoneNumbers, @org.jetbrains.annotations.NotNull()
    java.util.ArrayList<java.lang.String> birthdays, @org.jetbrains.annotations.NotNull()
    java.util.ArrayList<java.lang.String> anniversaries) {
        return null;
    }
    
    @java.lang.Override()
    public boolean equals(@org.jetbrains.annotations.Nullable()
    java.lang.Object other) {
        return false;
    }
    
    @java.lang.Override()
    public int hashCode() {
        return 0;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public java.lang.String toString() {
        return null;
    }
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0005\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u001a\u0010\u0003\u001a\u00020\u0004X\u0086\u000e\u00a2\u0006\u000e\n\u0000\u001a\u0004\b\u0005\u0010\u0006\"\u0004\b\u0007\u0010\b\u00a8\u0006\t"}, d2 = {"Lcom/f19/callscreening/model/SimpleContact$Companion;", "", "()V", "sorting", "", "getSorting", "()I", "setSorting", "(I)V", "callscreening_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        public final int getSorting() {
            return 0;
        }
        
        public final void setSorting(int p0) {
        }
    }
}