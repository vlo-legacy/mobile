package com.f19.callscreening.database;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u001a\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\'\u0018\u0000 \u00072\u00020\u0001:\u0001\u0007B\u0005\u00a2\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H&J\b\u0010\u0005\u001a\u00020\u0006H&\u00a8\u0006\b"}, d2 = {"Lcom/f19/callscreening/database/ContactsDatabase;", "Landroidx/room/RoomDatabase;", "()V", "ContactsDao", "Lcom/f19/callscreening/interfaces/ContactsDao;", "GroupsDao", "Lcom/f19/callscreening/interfaces/GroupsDao;", "Companion", "callscreening_debug"})
@androidx.room.Database(entities = {com.f19.callscreening.model.contacts.LocalContact.class, com.f19.callscreening.model.contacts.Group.class}, version = 3, exportSchema = true)
@androidx.room.TypeConverters(value = {com.f19.callscreening.helpers.Converters.class})
public abstract class ContactsDatabase extends androidx.room.RoomDatabase {
    @org.jetbrains.annotations.Nullable()
    private static com.f19.callscreening.database.ContactsDatabase db;
    @org.jetbrains.annotations.NotNull()
    private static final androidx.room.migration.Migration MIGRATION_1_2 = null;
    @org.jetbrains.annotations.NotNull()
    private static final androidx.room.migration.Migration MIGRATION_2_3 = null;
    @org.jetbrains.annotations.NotNull()
    public static final com.f19.callscreening.database.ContactsDatabase.Companion Companion = null;
    
    public ContactsDatabase() {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.f19.callscreening.interfaces.ContactsDao ContactsDao();
    
    @org.jetbrains.annotations.NotNull()
    public abstract com.f19.callscreening.interfaces.GroupsDao GroupsDao();
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0006\u0010\b\u001a\u00020\tJ\u000e\u0010\n\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\fJ\b\u0010\r\u001a\u00020\tH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0006\u001a\u0004\u0018\u00010\u0007X\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/f19/callscreening/database/ContactsDatabase$Companion;", "", "()V", "MIGRATION_1_2", "Landroidx/room/migration/Migration;", "MIGRATION_2_3", "db", "Lcom/f19/callscreening/database/ContactsDatabase;", "destroyInstance", "", "getInstance", "context", "Landroid/content/Context;", "increaseAutoIncrementIds", "callscreening_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
        
        @org.jetbrains.annotations.NotNull()
        public final com.f19.callscreening.database.ContactsDatabase getInstance(@org.jetbrains.annotations.NotNull()
        android.content.Context context) {
            return null;
        }
        
        public final void destroyInstance() {
        }
        
        private final void increaseAutoIncrementIds() {
        }
    }
}