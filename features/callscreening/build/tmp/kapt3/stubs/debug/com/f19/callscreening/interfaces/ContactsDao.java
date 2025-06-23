package com.f19.callscreening.interfaces;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\t\bg\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\'J\u0016\u0010\u0006\u001a\u00020\u00032\f\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bH\'J\u0012\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\u0004\u001a\u00020\u0005H\'J\u0012\u0010\f\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\r\u001a\u00020\u000eH\'J\u000e\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\u000b0\bH\'J\u000e\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u000b0\bH\'J\u0010\u0010\u0011\u001a\u00020\t2\u0006\u0010\u0012\u001a\u00020\u000bH\'J\u0018\u0010\u0013\u001a\u00020\u00032\u0006\u0010\u0014\u001a\u00020\u000e2\u0006\u0010\u0004\u001a\u00020\u0005H\'J\u0018\u0010\u0015\u001a\u00020\u00032\u0006\u0010\u0016\u001a\u00020\u00052\u0006\u0010\u0004\u001a\u00020\u0005H\'\u00a8\u0006\u0017"}, d2 = {"Lcom/f19/callscreening/interfaces/ContactsDao;", "", "deleteContactId", "", "id", "", "deleteContactIds", "ids", "", "", "getContactWithId", "Lcom/f19/callscreening/model/contacts/LocalContact;", "getContactWithNumber", "number", "", "getContacts", "getFavoriteContacts", "insertOrUpdate", "contact", "updateRingtone", "ringtone", "updateStarred", "isStarred", "callscreening_debug"})
@androidx.room.Dao()
public abstract interface ContactsDao {
    
    @androidx.room.Query(value = "SELECT * FROM contacts")
    @org.jetbrains.annotations.NotNull()
    public abstract java.util.List<com.f19.callscreening.model.contacts.LocalContact> getContacts();
    
    @androidx.room.Query(value = "SELECT * FROM contacts WHERE starred = 1")
    @org.jetbrains.annotations.NotNull()
    public abstract java.util.List<com.f19.callscreening.model.contacts.LocalContact> getFavoriteContacts();
    
    @androidx.room.Query(value = "SELECT * FROM contacts WHERE id = :id")
    @org.jetbrains.annotations.Nullable()
    public abstract com.f19.callscreening.model.contacts.LocalContact getContactWithId(int id);
    
    @androidx.room.Query(value = "SELECT * FROM contacts WHERE phone_numbers LIKE :number")
    @org.jetbrains.annotations.Nullable()
    public abstract com.f19.callscreening.model.contacts.LocalContact getContactWithNumber(@org.jetbrains.annotations.NotNull()
    java.lang.String number);
    
    @androidx.room.Query(value = "UPDATE contacts SET starred = :isStarred WHERE id = :id")
    public abstract void updateStarred(int isStarred, int id);
    
    @androidx.room.Query(value = "UPDATE contacts SET ringtone = :ringtone WHERE id = :id")
    public abstract void updateRingtone(@org.jetbrains.annotations.NotNull()
    java.lang.String ringtone, int id);
    
    @androidx.room.Insert(onConflict = 1)
    public abstract long insertOrUpdate(@org.jetbrains.annotations.NotNull()
    com.f19.callscreening.model.contacts.LocalContact contact);
    
    @androidx.room.Query(value = "DELETE FROM contacts WHERE id = :id")
    public abstract void deleteContactId(int id);
    
    @androidx.room.Query(value = "DELETE FROM contacts WHERE id IN (:ids)")
    public abstract void deleteContactIds(@org.jetbrains.annotations.NotNull()
    java.util.List<java.lang.Long> ids);
}