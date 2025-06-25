package com.f19.callscreening.interfaces;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\bg\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\'J\u000e\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\b0\u0007H\'J\u0010\u0010\t\u001a\u00020\u00052\u0006\u0010\n\u001a\u00020\bH\'\u00a8\u0006\u000b"}, d2 = {"Lcom/f19/callscreening/interfaces/GroupsDao;", "", "deleteGroupId", "", "id", "", "getGroups", "", "Lcom/f19/callscreening/model/contacts/Group;", "insertOrUpdate", "group", "callscreening_debug"})
@androidx.room.Dao()
public abstract interface GroupsDao {
    
    @androidx.room.Query(value = "SELECT * FROM groups")
    @org.jetbrains.annotations.NotNull()
    public abstract java.util.List<com.f19.callscreening.model.contacts.Group> getGroups();
    
    @androidx.room.Insert(onConflict = 1)
    public abstract long insertOrUpdate(@org.jetbrains.annotations.NotNull()
    com.f19.callscreening.model.contacts.Group group);
    
    @androidx.room.Query(value = "DELETE FROM groups WHERE id = :id")
    public abstract void deleteGroupId(long id);
}