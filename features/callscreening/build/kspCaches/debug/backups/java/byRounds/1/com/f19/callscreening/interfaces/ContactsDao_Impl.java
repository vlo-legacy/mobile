package com.f19.callscreening.interfaces;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.f19.callscreening.helpers.Converters;
import com.f19.callscreening.model.PhoneNumber;
import com.f19.callscreening.model.contacts.Address;
import com.f19.callscreening.model.contacts.Email;
import com.f19.callscreening.model.contacts.Event;
import com.f19.callscreening.model.contacts.IM;
import com.f19.callscreening.model.contacts.LocalContact;
import java.lang.Class;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class ContactsDao_Impl implements ContactsDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<LocalContact> __insertionAdapterOfLocalContact;

  private final Converters __converters = new Converters();

  private final SharedSQLiteStatement __preparedStmtOfUpdateStarred;

  private final SharedSQLiteStatement __preparedStmtOfUpdateRingtone;

  private final SharedSQLiteStatement __preparedStmtOfDeleteContactId;

  public ContactsDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfLocalContact = new EntityInsertionAdapter<LocalContact>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `contacts` (`id`,`prefix`,`first_name`,`middle_name`,`surname`,`suffix`,`nickname`,`photo`,`photo_uri`,`phone_numbers`,`emails`,`events`,`starred`,`addresses`,`notes`,`groups`,`company`,`job_position`,`websites`,`ims`,`ringtone`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final LocalContact entity) {
        if (entity.getId() == null) {
          statement.bindNull(1);
        } else {
          statement.bindLong(1, entity.getId());
        }
        statement.bindString(2, entity.getPrefix());
        statement.bindString(3, entity.getFirstName());
        statement.bindString(4, entity.getMiddleName());
        statement.bindString(5, entity.getSurname());
        statement.bindString(6, entity.getSuffix());
        statement.bindString(7, entity.getNickname());
        if (entity.getPhoto() == null) {
          statement.bindNull(8);
        } else {
          statement.bindBlob(8, entity.getPhoto());
        }
        statement.bindString(9, entity.getPhotoUri());
        final String _tmp = __converters.phoneNumberListToJson(entity.getPhoneNumbers());
        statement.bindString(10, _tmp);
        final String _tmp_1 = __converters.emailListToJson(entity.getEmails());
        statement.bindString(11, _tmp_1);
        final String _tmp_2 = __converters.eventListToJson(entity.getEvents());
        statement.bindString(12, _tmp_2);
        statement.bindLong(13, entity.getStarred());
        final String _tmp_3 = __converters.addressListToJson(entity.getAddresses());
        statement.bindString(14, _tmp_3);
        statement.bindString(15, entity.getNotes());
        final String _tmp_4 = __converters.longListToJson(entity.getGroups());
        statement.bindString(16, _tmp_4);
        statement.bindString(17, entity.getCompany());
        statement.bindString(18, entity.getJobPosition());
        final String _tmp_5 = __converters.stringListToJson(entity.getWebsites());
        statement.bindString(19, _tmp_5);
        final String _tmp_6 = __converters.iMsListToJson(entity.getIMs());
        statement.bindString(20, _tmp_6);
        if (entity.getRingtone() == null) {
          statement.bindNull(21);
        } else {
          statement.bindString(21, entity.getRingtone());
        }
      }
    };
    this.__preparedStmtOfUpdateStarred = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE contacts SET starred = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateRingtone = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE contacts SET ringtone = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteContactId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM contacts WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public long insertOrUpdate(final LocalContact contact) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfLocalContact.insertAndReturnId(contact);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void updateStarred(final int isStarred, final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateStarred.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, isStarred);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateStarred.release(_stmt);
    }
  }

  @Override
  public void updateRingtone(final String ringtone, final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateRingtone.acquire();
    int _argIndex = 1;
    _stmt.bindString(_argIndex, ringtone);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateRingtone.release(_stmt);
    }
  }

  @Override
  public void deleteContactId(final int id) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteContactId.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteContactId.release(_stmt);
    }
  }

  @Override
  public List<LocalContact> getContacts() {
    final String _sql = "SELECT * FROM contacts";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfPrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "prefix");
      final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "first_name");
      final int _cursorIndexOfMiddleName = CursorUtil.getColumnIndexOrThrow(_cursor, "middle_name");
      final int _cursorIndexOfSurname = CursorUtil.getColumnIndexOrThrow(_cursor, "surname");
      final int _cursorIndexOfSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "suffix");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhoto = CursorUtil.getColumnIndexOrThrow(_cursor, "photo");
      final int _cursorIndexOfPhotoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "photo_uri");
      final int _cursorIndexOfPhoneNumbers = CursorUtil.getColumnIndexOrThrow(_cursor, "phone_numbers");
      final int _cursorIndexOfEmails = CursorUtil.getColumnIndexOrThrow(_cursor, "emails");
      final int _cursorIndexOfEvents = CursorUtil.getColumnIndexOrThrow(_cursor, "events");
      final int _cursorIndexOfStarred = CursorUtil.getColumnIndexOrThrow(_cursor, "starred");
      final int _cursorIndexOfAddresses = CursorUtil.getColumnIndexOrThrow(_cursor, "addresses");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfGroups = CursorUtil.getColumnIndexOrThrow(_cursor, "groups");
      final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
      final int _cursorIndexOfJobPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "job_position");
      final int _cursorIndexOfWebsites = CursorUtil.getColumnIndexOrThrow(_cursor, "websites");
      final int _cursorIndexOfIMs = CursorUtil.getColumnIndexOrThrow(_cursor, "ims");
      final int _cursorIndexOfRingtone = CursorUtil.getColumnIndexOrThrow(_cursor, "ringtone");
      final List<LocalContact> _result = new ArrayList<LocalContact>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final LocalContact _item;
        final Integer _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getInt(_cursorIndexOfId);
        }
        final String _tmpPrefix;
        _tmpPrefix = _cursor.getString(_cursorIndexOfPrefix);
        final String _tmpFirstName;
        _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
        final String _tmpMiddleName;
        _tmpMiddleName = _cursor.getString(_cursorIndexOfMiddleName);
        final String _tmpSurname;
        _tmpSurname = _cursor.getString(_cursorIndexOfSurname);
        final String _tmpSuffix;
        _tmpSuffix = _cursor.getString(_cursorIndexOfSuffix);
        final String _tmpNickname;
        _tmpNickname = _cursor.getString(_cursorIndexOfNickname);
        final byte[] _tmpPhoto;
        if (_cursor.isNull(_cursorIndexOfPhoto)) {
          _tmpPhoto = null;
        } else {
          _tmpPhoto = _cursor.getBlob(_cursorIndexOfPhoto);
        }
        final String _tmpPhotoUri;
        _tmpPhotoUri = _cursor.getString(_cursorIndexOfPhotoUri);
        final ArrayList<PhoneNumber> _tmpPhoneNumbers;
        final String _tmp;
        _tmp = _cursor.getString(_cursorIndexOfPhoneNumbers);
        _tmpPhoneNumbers = __converters.jsonToPhoneNumberList(_tmp);
        final ArrayList<Email> _tmpEmails;
        final String _tmp_1;
        _tmp_1 = _cursor.getString(_cursorIndexOfEmails);
        _tmpEmails = __converters.jsonToEmailList(_tmp_1);
        final ArrayList<Event> _tmpEvents;
        final String _tmp_2;
        _tmp_2 = _cursor.getString(_cursorIndexOfEvents);
        _tmpEvents = __converters.jsonToEventList(_tmp_2);
        final int _tmpStarred;
        _tmpStarred = _cursor.getInt(_cursorIndexOfStarred);
        final ArrayList<Address> _tmpAddresses;
        final String _tmp_3;
        _tmp_3 = _cursor.getString(_cursorIndexOfAddresses);
        _tmpAddresses = __converters.jsonToAddressList(_tmp_3);
        final String _tmpNotes;
        _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
        final ArrayList<Long> _tmpGroups;
        final String _tmp_4;
        _tmp_4 = _cursor.getString(_cursorIndexOfGroups);
        _tmpGroups = __converters.jsonToLongList(_tmp_4);
        final String _tmpCompany;
        _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
        final String _tmpJobPosition;
        _tmpJobPosition = _cursor.getString(_cursorIndexOfJobPosition);
        final ArrayList<String> _tmpWebsites;
        final String _tmp_5;
        _tmp_5 = _cursor.getString(_cursorIndexOfWebsites);
        _tmpWebsites = __converters.jsonToStringList(_tmp_5);
        final ArrayList<IM> _tmpIMs;
        final String _tmp_6;
        _tmp_6 = _cursor.getString(_cursorIndexOfIMs);
        _tmpIMs = __converters.jsonToIMsList(_tmp_6);
        final String _tmpRingtone;
        if (_cursor.isNull(_cursorIndexOfRingtone)) {
          _tmpRingtone = null;
        } else {
          _tmpRingtone = _cursor.getString(_cursorIndexOfRingtone);
        }
        _item = new LocalContact(_tmpId,_tmpPrefix,_tmpFirstName,_tmpMiddleName,_tmpSurname,_tmpSuffix,_tmpNickname,_tmpPhoto,_tmpPhotoUri,_tmpPhoneNumbers,_tmpEmails,_tmpEvents,_tmpStarred,_tmpAddresses,_tmpNotes,_tmpGroups,_tmpCompany,_tmpJobPosition,_tmpWebsites,_tmpIMs,_tmpRingtone);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<LocalContact> getFavoriteContacts() {
    final String _sql = "SELECT * FROM contacts WHERE starred = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfPrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "prefix");
      final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "first_name");
      final int _cursorIndexOfMiddleName = CursorUtil.getColumnIndexOrThrow(_cursor, "middle_name");
      final int _cursorIndexOfSurname = CursorUtil.getColumnIndexOrThrow(_cursor, "surname");
      final int _cursorIndexOfSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "suffix");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhoto = CursorUtil.getColumnIndexOrThrow(_cursor, "photo");
      final int _cursorIndexOfPhotoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "photo_uri");
      final int _cursorIndexOfPhoneNumbers = CursorUtil.getColumnIndexOrThrow(_cursor, "phone_numbers");
      final int _cursorIndexOfEmails = CursorUtil.getColumnIndexOrThrow(_cursor, "emails");
      final int _cursorIndexOfEvents = CursorUtil.getColumnIndexOrThrow(_cursor, "events");
      final int _cursorIndexOfStarred = CursorUtil.getColumnIndexOrThrow(_cursor, "starred");
      final int _cursorIndexOfAddresses = CursorUtil.getColumnIndexOrThrow(_cursor, "addresses");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfGroups = CursorUtil.getColumnIndexOrThrow(_cursor, "groups");
      final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
      final int _cursorIndexOfJobPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "job_position");
      final int _cursorIndexOfWebsites = CursorUtil.getColumnIndexOrThrow(_cursor, "websites");
      final int _cursorIndexOfIMs = CursorUtil.getColumnIndexOrThrow(_cursor, "ims");
      final int _cursorIndexOfRingtone = CursorUtil.getColumnIndexOrThrow(_cursor, "ringtone");
      final List<LocalContact> _result = new ArrayList<LocalContact>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final LocalContact _item;
        final Integer _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getInt(_cursorIndexOfId);
        }
        final String _tmpPrefix;
        _tmpPrefix = _cursor.getString(_cursorIndexOfPrefix);
        final String _tmpFirstName;
        _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
        final String _tmpMiddleName;
        _tmpMiddleName = _cursor.getString(_cursorIndexOfMiddleName);
        final String _tmpSurname;
        _tmpSurname = _cursor.getString(_cursorIndexOfSurname);
        final String _tmpSuffix;
        _tmpSuffix = _cursor.getString(_cursorIndexOfSuffix);
        final String _tmpNickname;
        _tmpNickname = _cursor.getString(_cursorIndexOfNickname);
        final byte[] _tmpPhoto;
        if (_cursor.isNull(_cursorIndexOfPhoto)) {
          _tmpPhoto = null;
        } else {
          _tmpPhoto = _cursor.getBlob(_cursorIndexOfPhoto);
        }
        final String _tmpPhotoUri;
        _tmpPhotoUri = _cursor.getString(_cursorIndexOfPhotoUri);
        final ArrayList<PhoneNumber> _tmpPhoneNumbers;
        final String _tmp;
        _tmp = _cursor.getString(_cursorIndexOfPhoneNumbers);
        _tmpPhoneNumbers = __converters.jsonToPhoneNumberList(_tmp);
        final ArrayList<Email> _tmpEmails;
        final String _tmp_1;
        _tmp_1 = _cursor.getString(_cursorIndexOfEmails);
        _tmpEmails = __converters.jsonToEmailList(_tmp_1);
        final ArrayList<Event> _tmpEvents;
        final String _tmp_2;
        _tmp_2 = _cursor.getString(_cursorIndexOfEvents);
        _tmpEvents = __converters.jsonToEventList(_tmp_2);
        final int _tmpStarred;
        _tmpStarred = _cursor.getInt(_cursorIndexOfStarred);
        final ArrayList<Address> _tmpAddresses;
        final String _tmp_3;
        _tmp_3 = _cursor.getString(_cursorIndexOfAddresses);
        _tmpAddresses = __converters.jsonToAddressList(_tmp_3);
        final String _tmpNotes;
        _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
        final ArrayList<Long> _tmpGroups;
        final String _tmp_4;
        _tmp_4 = _cursor.getString(_cursorIndexOfGroups);
        _tmpGroups = __converters.jsonToLongList(_tmp_4);
        final String _tmpCompany;
        _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
        final String _tmpJobPosition;
        _tmpJobPosition = _cursor.getString(_cursorIndexOfJobPosition);
        final ArrayList<String> _tmpWebsites;
        final String _tmp_5;
        _tmp_5 = _cursor.getString(_cursorIndexOfWebsites);
        _tmpWebsites = __converters.jsonToStringList(_tmp_5);
        final ArrayList<IM> _tmpIMs;
        final String _tmp_6;
        _tmp_6 = _cursor.getString(_cursorIndexOfIMs);
        _tmpIMs = __converters.jsonToIMsList(_tmp_6);
        final String _tmpRingtone;
        if (_cursor.isNull(_cursorIndexOfRingtone)) {
          _tmpRingtone = null;
        } else {
          _tmpRingtone = _cursor.getString(_cursorIndexOfRingtone);
        }
        _item = new LocalContact(_tmpId,_tmpPrefix,_tmpFirstName,_tmpMiddleName,_tmpSurname,_tmpSuffix,_tmpNickname,_tmpPhoto,_tmpPhotoUri,_tmpPhoneNumbers,_tmpEmails,_tmpEvents,_tmpStarred,_tmpAddresses,_tmpNotes,_tmpGroups,_tmpCompany,_tmpJobPosition,_tmpWebsites,_tmpIMs,_tmpRingtone);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LocalContact getContactWithId(final int id) {
    final String _sql = "SELECT * FROM contacts WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfPrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "prefix");
      final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "first_name");
      final int _cursorIndexOfMiddleName = CursorUtil.getColumnIndexOrThrow(_cursor, "middle_name");
      final int _cursorIndexOfSurname = CursorUtil.getColumnIndexOrThrow(_cursor, "surname");
      final int _cursorIndexOfSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "suffix");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhoto = CursorUtil.getColumnIndexOrThrow(_cursor, "photo");
      final int _cursorIndexOfPhotoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "photo_uri");
      final int _cursorIndexOfPhoneNumbers = CursorUtil.getColumnIndexOrThrow(_cursor, "phone_numbers");
      final int _cursorIndexOfEmails = CursorUtil.getColumnIndexOrThrow(_cursor, "emails");
      final int _cursorIndexOfEvents = CursorUtil.getColumnIndexOrThrow(_cursor, "events");
      final int _cursorIndexOfStarred = CursorUtil.getColumnIndexOrThrow(_cursor, "starred");
      final int _cursorIndexOfAddresses = CursorUtil.getColumnIndexOrThrow(_cursor, "addresses");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfGroups = CursorUtil.getColumnIndexOrThrow(_cursor, "groups");
      final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
      final int _cursorIndexOfJobPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "job_position");
      final int _cursorIndexOfWebsites = CursorUtil.getColumnIndexOrThrow(_cursor, "websites");
      final int _cursorIndexOfIMs = CursorUtil.getColumnIndexOrThrow(_cursor, "ims");
      final int _cursorIndexOfRingtone = CursorUtil.getColumnIndexOrThrow(_cursor, "ringtone");
      final LocalContact _result;
      if (_cursor.moveToFirst()) {
        final Integer _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getInt(_cursorIndexOfId);
        }
        final String _tmpPrefix;
        _tmpPrefix = _cursor.getString(_cursorIndexOfPrefix);
        final String _tmpFirstName;
        _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
        final String _tmpMiddleName;
        _tmpMiddleName = _cursor.getString(_cursorIndexOfMiddleName);
        final String _tmpSurname;
        _tmpSurname = _cursor.getString(_cursorIndexOfSurname);
        final String _tmpSuffix;
        _tmpSuffix = _cursor.getString(_cursorIndexOfSuffix);
        final String _tmpNickname;
        _tmpNickname = _cursor.getString(_cursorIndexOfNickname);
        final byte[] _tmpPhoto;
        if (_cursor.isNull(_cursorIndexOfPhoto)) {
          _tmpPhoto = null;
        } else {
          _tmpPhoto = _cursor.getBlob(_cursorIndexOfPhoto);
        }
        final String _tmpPhotoUri;
        _tmpPhotoUri = _cursor.getString(_cursorIndexOfPhotoUri);
        final ArrayList<PhoneNumber> _tmpPhoneNumbers;
        final String _tmp;
        _tmp = _cursor.getString(_cursorIndexOfPhoneNumbers);
        _tmpPhoneNumbers = __converters.jsonToPhoneNumberList(_tmp);
        final ArrayList<Email> _tmpEmails;
        final String _tmp_1;
        _tmp_1 = _cursor.getString(_cursorIndexOfEmails);
        _tmpEmails = __converters.jsonToEmailList(_tmp_1);
        final ArrayList<Event> _tmpEvents;
        final String _tmp_2;
        _tmp_2 = _cursor.getString(_cursorIndexOfEvents);
        _tmpEvents = __converters.jsonToEventList(_tmp_2);
        final int _tmpStarred;
        _tmpStarred = _cursor.getInt(_cursorIndexOfStarred);
        final ArrayList<Address> _tmpAddresses;
        final String _tmp_3;
        _tmp_3 = _cursor.getString(_cursorIndexOfAddresses);
        _tmpAddresses = __converters.jsonToAddressList(_tmp_3);
        final String _tmpNotes;
        _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
        final ArrayList<Long> _tmpGroups;
        final String _tmp_4;
        _tmp_4 = _cursor.getString(_cursorIndexOfGroups);
        _tmpGroups = __converters.jsonToLongList(_tmp_4);
        final String _tmpCompany;
        _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
        final String _tmpJobPosition;
        _tmpJobPosition = _cursor.getString(_cursorIndexOfJobPosition);
        final ArrayList<String> _tmpWebsites;
        final String _tmp_5;
        _tmp_5 = _cursor.getString(_cursorIndexOfWebsites);
        _tmpWebsites = __converters.jsonToStringList(_tmp_5);
        final ArrayList<IM> _tmpIMs;
        final String _tmp_6;
        _tmp_6 = _cursor.getString(_cursorIndexOfIMs);
        _tmpIMs = __converters.jsonToIMsList(_tmp_6);
        final String _tmpRingtone;
        if (_cursor.isNull(_cursorIndexOfRingtone)) {
          _tmpRingtone = null;
        } else {
          _tmpRingtone = _cursor.getString(_cursorIndexOfRingtone);
        }
        _result = new LocalContact(_tmpId,_tmpPrefix,_tmpFirstName,_tmpMiddleName,_tmpSurname,_tmpSuffix,_tmpNickname,_tmpPhoto,_tmpPhotoUri,_tmpPhoneNumbers,_tmpEmails,_tmpEvents,_tmpStarred,_tmpAddresses,_tmpNotes,_tmpGroups,_tmpCompany,_tmpJobPosition,_tmpWebsites,_tmpIMs,_tmpRingtone);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public LocalContact getContactWithNumber(final String number) {
    final String _sql = "SELECT * FROM contacts WHERE phone_numbers LIKE ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, number);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfPrefix = CursorUtil.getColumnIndexOrThrow(_cursor, "prefix");
      final int _cursorIndexOfFirstName = CursorUtil.getColumnIndexOrThrow(_cursor, "first_name");
      final int _cursorIndexOfMiddleName = CursorUtil.getColumnIndexOrThrow(_cursor, "middle_name");
      final int _cursorIndexOfSurname = CursorUtil.getColumnIndexOrThrow(_cursor, "surname");
      final int _cursorIndexOfSuffix = CursorUtil.getColumnIndexOrThrow(_cursor, "suffix");
      final int _cursorIndexOfNickname = CursorUtil.getColumnIndexOrThrow(_cursor, "nickname");
      final int _cursorIndexOfPhoto = CursorUtil.getColumnIndexOrThrow(_cursor, "photo");
      final int _cursorIndexOfPhotoUri = CursorUtil.getColumnIndexOrThrow(_cursor, "photo_uri");
      final int _cursorIndexOfPhoneNumbers = CursorUtil.getColumnIndexOrThrow(_cursor, "phone_numbers");
      final int _cursorIndexOfEmails = CursorUtil.getColumnIndexOrThrow(_cursor, "emails");
      final int _cursorIndexOfEvents = CursorUtil.getColumnIndexOrThrow(_cursor, "events");
      final int _cursorIndexOfStarred = CursorUtil.getColumnIndexOrThrow(_cursor, "starred");
      final int _cursorIndexOfAddresses = CursorUtil.getColumnIndexOrThrow(_cursor, "addresses");
      final int _cursorIndexOfNotes = CursorUtil.getColumnIndexOrThrow(_cursor, "notes");
      final int _cursorIndexOfGroups = CursorUtil.getColumnIndexOrThrow(_cursor, "groups");
      final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
      final int _cursorIndexOfJobPosition = CursorUtil.getColumnIndexOrThrow(_cursor, "job_position");
      final int _cursorIndexOfWebsites = CursorUtil.getColumnIndexOrThrow(_cursor, "websites");
      final int _cursorIndexOfIMs = CursorUtil.getColumnIndexOrThrow(_cursor, "ims");
      final int _cursorIndexOfRingtone = CursorUtil.getColumnIndexOrThrow(_cursor, "ringtone");
      final LocalContact _result;
      if (_cursor.moveToFirst()) {
        final Integer _tmpId;
        if (_cursor.isNull(_cursorIndexOfId)) {
          _tmpId = null;
        } else {
          _tmpId = _cursor.getInt(_cursorIndexOfId);
        }
        final String _tmpPrefix;
        _tmpPrefix = _cursor.getString(_cursorIndexOfPrefix);
        final String _tmpFirstName;
        _tmpFirstName = _cursor.getString(_cursorIndexOfFirstName);
        final String _tmpMiddleName;
        _tmpMiddleName = _cursor.getString(_cursorIndexOfMiddleName);
        final String _tmpSurname;
        _tmpSurname = _cursor.getString(_cursorIndexOfSurname);
        final String _tmpSuffix;
        _tmpSuffix = _cursor.getString(_cursorIndexOfSuffix);
        final String _tmpNickname;
        _tmpNickname = _cursor.getString(_cursorIndexOfNickname);
        final byte[] _tmpPhoto;
        if (_cursor.isNull(_cursorIndexOfPhoto)) {
          _tmpPhoto = null;
        } else {
          _tmpPhoto = _cursor.getBlob(_cursorIndexOfPhoto);
        }
        final String _tmpPhotoUri;
        _tmpPhotoUri = _cursor.getString(_cursorIndexOfPhotoUri);
        final ArrayList<PhoneNumber> _tmpPhoneNumbers;
        final String _tmp;
        _tmp = _cursor.getString(_cursorIndexOfPhoneNumbers);
        _tmpPhoneNumbers = __converters.jsonToPhoneNumberList(_tmp);
        final ArrayList<Email> _tmpEmails;
        final String _tmp_1;
        _tmp_1 = _cursor.getString(_cursorIndexOfEmails);
        _tmpEmails = __converters.jsonToEmailList(_tmp_1);
        final ArrayList<Event> _tmpEvents;
        final String _tmp_2;
        _tmp_2 = _cursor.getString(_cursorIndexOfEvents);
        _tmpEvents = __converters.jsonToEventList(_tmp_2);
        final int _tmpStarred;
        _tmpStarred = _cursor.getInt(_cursorIndexOfStarred);
        final ArrayList<Address> _tmpAddresses;
        final String _tmp_3;
        _tmp_3 = _cursor.getString(_cursorIndexOfAddresses);
        _tmpAddresses = __converters.jsonToAddressList(_tmp_3);
        final String _tmpNotes;
        _tmpNotes = _cursor.getString(_cursorIndexOfNotes);
        final ArrayList<Long> _tmpGroups;
        final String _tmp_4;
        _tmp_4 = _cursor.getString(_cursorIndexOfGroups);
        _tmpGroups = __converters.jsonToLongList(_tmp_4);
        final String _tmpCompany;
        _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
        final String _tmpJobPosition;
        _tmpJobPosition = _cursor.getString(_cursorIndexOfJobPosition);
        final ArrayList<String> _tmpWebsites;
        final String _tmp_5;
        _tmp_5 = _cursor.getString(_cursorIndexOfWebsites);
        _tmpWebsites = __converters.jsonToStringList(_tmp_5);
        final ArrayList<IM> _tmpIMs;
        final String _tmp_6;
        _tmp_6 = _cursor.getString(_cursorIndexOfIMs);
        _tmpIMs = __converters.jsonToIMsList(_tmp_6);
        final String _tmpRingtone;
        if (_cursor.isNull(_cursorIndexOfRingtone)) {
          _tmpRingtone = null;
        } else {
          _tmpRingtone = _cursor.getString(_cursorIndexOfRingtone);
        }
        _result = new LocalContact(_tmpId,_tmpPrefix,_tmpFirstName,_tmpMiddleName,_tmpSurname,_tmpSuffix,_tmpNickname,_tmpPhoto,_tmpPhotoUri,_tmpPhoneNumbers,_tmpEmails,_tmpEvents,_tmpStarred,_tmpAddresses,_tmpNotes,_tmpGroups,_tmpCompany,_tmpJobPosition,_tmpWebsites,_tmpIMs,_tmpRingtone);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public void deleteContactIds(final List<Long> ids) {
    __db.assertNotSuspendingTransaction();
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("DELETE FROM contacts WHERE id IN (");
    final int _inputSize = ids.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final SupportSQLiteStatement _stmt = __db.compileStatement(_sql);
    int _argIndex = 1;
    for (long _item : ids) {
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    __db.beginTransaction();
    try {
      _stmt.executeUpdateDelete();
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
