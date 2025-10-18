package com.example.teste2.teste2.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.teste2.teste2.model.Musica;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;

@SuppressWarnings({"unchecked", "deprecation"})
public final class SongDao_Impl implements SongDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Musica> __insertionAdapterOfMusica;

  private final EntityDeletionOrUpdateAdapter<Musica> __deletionAdapterOfMusica;

  private final EntityDeletionOrUpdateAdapter<Musica> __updateAdapterOfMusica;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public SongDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMusica = new EntityInsertionAdapter<Musica>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `musica` (`id`,`title`,`artist`,`album`,`album_id`,`duration`,`path`,`date_added`,`year`,`track_number`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Musica entity) {
        statement.bindLong(1, entity.id);
        if (entity.getTitle() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getTitle());
        }
        if (entity.getArtist() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getArtist());
        }
        if (entity.getAlbum() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getAlbum());
        }
        if (entity.getAlbumId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getAlbumId());
        }
        if (entity.getDuration() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getDuration());
        }
        if (entity.getPath() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getPath());
        }
        if (entity.getDateAdded() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getDateAdded());
        }
        if (entity.getYear() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getYear());
        }
        if (entity.getTrackNumber() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getTrackNumber());
        }
      }
    };
    this.__deletionAdapterOfMusica = new EntityDeletionOrUpdateAdapter<Musica>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `musica` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Musica entity) {
        statement.bindLong(1, entity.id);
      }
    };
    this.__updateAdapterOfMusica = new EntityDeletionOrUpdateAdapter<Musica>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `musica` SET `id` = ?,`title` = ?,`artist` = ?,`album` = ?,`album_id` = ?,`duration` = ?,`path` = ?,`date_added` = ?,`year` = ?,`track_number` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Musica entity) {
        statement.bindLong(1, entity.id);
        if (entity.getTitle() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getTitle());
        }
        if (entity.getArtist() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getArtist());
        }
        if (entity.getAlbum() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getAlbum());
        }
        if (entity.getAlbumId() == null) {
          statement.bindNull(5);
        } else {
          statement.bindLong(5, entity.getAlbumId());
        }
        if (entity.getDuration() == null) {
          statement.bindNull(6);
        } else {
          statement.bindLong(6, entity.getDuration());
        }
        if (entity.getPath() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getPath());
        }
        if (entity.getDateAdded() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getDateAdded());
        }
        if (entity.getYear() == null) {
          statement.bindNull(9);
        } else {
          statement.bindLong(9, entity.getYear());
        }
        if (entity.getTrackNumber() == null) {
          statement.bindNull(10);
        } else {
          statement.bindLong(10, entity.getTrackNumber());
        }
        statement.bindLong(11, entity.id);
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM Musica";
        return _query;
      }
    };
  }

  @Override
  public void insert(final Musica musica) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfMusica.insert(musica);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertAll(final List<Musica> musicas) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfMusica.insert(musicas);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Musica musica) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfMusica.handle(musica);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Musica musica) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfMusica.handle(musica);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteAll() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteAll.release(_stmt);
    }
  }

  @Override
  public LiveData<List<Musica>> getAllMusicas() {
    final String _sql = "SELECT * FROM Musica ORDER BY title ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"Musica"}, false, new Callable<List<Musica>>() {
      @Override
      @Nullable
      public List<Musica> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfAlbumId = CursorUtil.getColumnIndexOrThrow(_cursor, "album_id");
          final int _cursorIndexOfDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "duration");
          final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
          final int _cursorIndexOfDateAdded = CursorUtil.getColumnIndexOrThrow(_cursor, "date_added");
          final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
          final int _cursorIndexOfTrackNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "track_number");
          final List<Musica> _result = new ArrayList<Musica>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Musica _item;
            _item = new Musica();
            _item.id = _cursor.getLong(_cursorIndexOfId);
            final String _tmpTitle;
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _tmpTitle = null;
            } else {
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            }
            _item.setTitle(_tmpTitle);
            final String _tmpArtist;
            if (_cursor.isNull(_cursorIndexOfArtist)) {
              _tmpArtist = null;
            } else {
              _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            }
            _item.setArtist(_tmpArtist);
            final String _tmpAlbum;
            if (_cursor.isNull(_cursorIndexOfAlbum)) {
              _tmpAlbum = null;
            } else {
              _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            }
            _item.setAlbum(_tmpAlbum);
            final Long _tmpAlbumId;
            if (_cursor.isNull(_cursorIndexOfAlbumId)) {
              _tmpAlbumId = null;
            } else {
              _tmpAlbumId = _cursor.getLong(_cursorIndexOfAlbumId);
            }
            _item.setAlbumId(_tmpAlbumId);
            final Long _tmpDuration;
            if (_cursor.isNull(_cursorIndexOfDuration)) {
              _tmpDuration = null;
            } else {
              _tmpDuration = _cursor.getLong(_cursorIndexOfDuration);
            }
            _item.setDuration(_tmpDuration);
            final String _tmpPath;
            if (_cursor.isNull(_cursorIndexOfPath)) {
              _tmpPath = null;
            } else {
              _tmpPath = _cursor.getString(_cursorIndexOfPath);
            }
            _item.setPath(_tmpPath);
            final Long _tmpDateAdded;
            if (_cursor.isNull(_cursorIndexOfDateAdded)) {
              _tmpDateAdded = null;
            } else {
              _tmpDateAdded = _cursor.getLong(_cursorIndexOfDateAdded);
            }
            _item.setDateAdded(_tmpDateAdded);
            final Integer _tmpYear;
            if (_cursor.isNull(_cursorIndexOfYear)) {
              _tmpYear = null;
            } else {
              _tmpYear = _cursor.getInt(_cursorIndexOfYear);
            }
            _item.setYear(_tmpYear);
            final Integer _tmpTrackNumber;
            if (_cursor.isNull(_cursorIndexOfTrackNumber)) {
              _tmpTrackNumber = null;
            } else {
              _tmpTrackNumber = _cursor.getInt(_cursorIndexOfTrackNumber);
            }
            _item.setTrackNumber(_tmpTrackNumber);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Musica getMusicaById(final long id) {
    final String _sql = "SELECT * FROM Musica WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
      final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
      final int _cursorIndexOfAlbumId = CursorUtil.getColumnIndexOrThrow(_cursor, "album_id");
      final int _cursorIndexOfDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "duration");
      final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
      final int _cursorIndexOfDateAdded = CursorUtil.getColumnIndexOrThrow(_cursor, "date_added");
      final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
      final int _cursorIndexOfTrackNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "track_number");
      final Musica _result;
      if (_cursor.moveToFirst()) {
        _result = new Musica();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        final String _tmpTitle;
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _tmpTitle = null;
        } else {
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
        }
        _result.setTitle(_tmpTitle);
        final String _tmpArtist;
        if (_cursor.isNull(_cursorIndexOfArtist)) {
          _tmpArtist = null;
        } else {
          _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
        }
        _result.setArtist(_tmpArtist);
        final String _tmpAlbum;
        if (_cursor.isNull(_cursorIndexOfAlbum)) {
          _tmpAlbum = null;
        } else {
          _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
        }
        _result.setAlbum(_tmpAlbum);
        final Long _tmpAlbumId;
        if (_cursor.isNull(_cursorIndexOfAlbumId)) {
          _tmpAlbumId = null;
        } else {
          _tmpAlbumId = _cursor.getLong(_cursorIndexOfAlbumId);
        }
        _result.setAlbumId(_tmpAlbumId);
        final Long _tmpDuration;
        if (_cursor.isNull(_cursorIndexOfDuration)) {
          _tmpDuration = null;
        } else {
          _tmpDuration = _cursor.getLong(_cursorIndexOfDuration);
        }
        _result.setDuration(_tmpDuration);
        final String _tmpPath;
        if (_cursor.isNull(_cursorIndexOfPath)) {
          _tmpPath = null;
        } else {
          _tmpPath = _cursor.getString(_cursorIndexOfPath);
        }
        _result.setPath(_tmpPath);
        final Long _tmpDateAdded;
        if (_cursor.isNull(_cursorIndexOfDateAdded)) {
          _tmpDateAdded = null;
        } else {
          _tmpDateAdded = _cursor.getLong(_cursorIndexOfDateAdded);
        }
        _result.setDateAdded(_tmpDateAdded);
        final Integer _tmpYear;
        if (_cursor.isNull(_cursorIndexOfYear)) {
          _tmpYear = null;
        } else {
          _tmpYear = _cursor.getInt(_cursorIndexOfYear);
        }
        _result.setYear(_tmpYear);
        final Integer _tmpTrackNumber;
        if (_cursor.isNull(_cursorIndexOfTrackNumber)) {
          _tmpTrackNumber = null;
        } else {
          _tmpTrackNumber = _cursor.getInt(_cursorIndexOfTrackNumber);
        }
        _result.setTrackNumber(_tmpTrackNumber);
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
  public List<Musica> getMusicasByIds(final List<Long> songIds) {
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT * FROM Musica WHERE id IN (");
    final int _inputSize = songIds == null ? 1 : songIds.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    if (songIds == null) {
      _statement.bindNull(_argIndex);
    } else {
      for (Long _item : songIds) {
        if (_item == null) {
          _statement.bindNull(_argIndex);
        } else {
          _statement.bindLong(_argIndex, _item);
        }
        _argIndex++;
      }
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
      final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
      final int _cursorIndexOfAlbumId = CursorUtil.getColumnIndexOrThrow(_cursor, "album_id");
      final int _cursorIndexOfDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "duration");
      final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
      final int _cursorIndexOfDateAdded = CursorUtil.getColumnIndexOrThrow(_cursor, "date_added");
      final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
      final int _cursorIndexOfTrackNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "track_number");
      final List<Musica> _result = new ArrayList<Musica>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Musica _item_1;
        _item_1 = new Musica();
        _item_1.id = _cursor.getLong(_cursorIndexOfId);
        final String _tmpTitle;
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _tmpTitle = null;
        } else {
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
        }
        _item_1.setTitle(_tmpTitle);
        final String _tmpArtist;
        if (_cursor.isNull(_cursorIndexOfArtist)) {
          _tmpArtist = null;
        } else {
          _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
        }
        _item_1.setArtist(_tmpArtist);
        final String _tmpAlbum;
        if (_cursor.isNull(_cursorIndexOfAlbum)) {
          _tmpAlbum = null;
        } else {
          _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
        }
        _item_1.setAlbum(_tmpAlbum);
        final Long _tmpAlbumId;
        if (_cursor.isNull(_cursorIndexOfAlbumId)) {
          _tmpAlbumId = null;
        } else {
          _tmpAlbumId = _cursor.getLong(_cursorIndexOfAlbumId);
        }
        _item_1.setAlbumId(_tmpAlbumId);
        final Long _tmpDuration;
        if (_cursor.isNull(_cursorIndexOfDuration)) {
          _tmpDuration = null;
        } else {
          _tmpDuration = _cursor.getLong(_cursorIndexOfDuration);
        }
        _item_1.setDuration(_tmpDuration);
        final String _tmpPath;
        if (_cursor.isNull(_cursorIndexOfPath)) {
          _tmpPath = null;
        } else {
          _tmpPath = _cursor.getString(_cursorIndexOfPath);
        }
        _item_1.setPath(_tmpPath);
        final Long _tmpDateAdded;
        if (_cursor.isNull(_cursorIndexOfDateAdded)) {
          _tmpDateAdded = null;
        } else {
          _tmpDateAdded = _cursor.getLong(_cursorIndexOfDateAdded);
        }
        _item_1.setDateAdded(_tmpDateAdded);
        final Integer _tmpYear;
        if (_cursor.isNull(_cursorIndexOfYear)) {
          _tmpYear = null;
        } else {
          _tmpYear = _cursor.getInt(_cursorIndexOfYear);
        }
        _item_1.setYear(_tmpYear);
        final Integer _tmpTrackNumber;
        if (_cursor.isNull(_cursorIndexOfTrackNumber)) {
          _tmpTrackNumber = null;
        } else {
          _tmpTrackNumber = _cursor.getInt(_cursorIndexOfTrackNumber);
        }
        _item_1.setTrackNumber(_tmpTrackNumber);
        _result.add(_item_1);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Musica> searchMusicas(final String query) {
    final String _sql = "SELECT * FROM Musica WHERE title LIKE ? OR artist LIKE ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    _argIndex = 2;
    if (query == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, query);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
      final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
      final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
      final int _cursorIndexOfAlbumId = CursorUtil.getColumnIndexOrThrow(_cursor, "album_id");
      final int _cursorIndexOfDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "duration");
      final int _cursorIndexOfPath = CursorUtil.getColumnIndexOrThrow(_cursor, "path");
      final int _cursorIndexOfDateAdded = CursorUtil.getColumnIndexOrThrow(_cursor, "date_added");
      final int _cursorIndexOfYear = CursorUtil.getColumnIndexOrThrow(_cursor, "year");
      final int _cursorIndexOfTrackNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "track_number");
      final List<Musica> _result = new ArrayList<Musica>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Musica _item;
        _item = new Musica();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        final String _tmpTitle;
        if (_cursor.isNull(_cursorIndexOfTitle)) {
          _tmpTitle = null;
        } else {
          _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
        }
        _item.setTitle(_tmpTitle);
        final String _tmpArtist;
        if (_cursor.isNull(_cursorIndexOfArtist)) {
          _tmpArtist = null;
        } else {
          _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
        }
        _item.setArtist(_tmpArtist);
        final String _tmpAlbum;
        if (_cursor.isNull(_cursorIndexOfAlbum)) {
          _tmpAlbum = null;
        } else {
          _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
        }
        _item.setAlbum(_tmpAlbum);
        final Long _tmpAlbumId;
        if (_cursor.isNull(_cursorIndexOfAlbumId)) {
          _tmpAlbumId = null;
        } else {
          _tmpAlbumId = _cursor.getLong(_cursorIndexOfAlbumId);
        }
        _item.setAlbumId(_tmpAlbumId);
        final Long _tmpDuration;
        if (_cursor.isNull(_cursorIndexOfDuration)) {
          _tmpDuration = null;
        } else {
          _tmpDuration = _cursor.getLong(_cursorIndexOfDuration);
        }
        _item.setDuration(_tmpDuration);
        final String _tmpPath;
        if (_cursor.isNull(_cursorIndexOfPath)) {
          _tmpPath = null;
        } else {
          _tmpPath = _cursor.getString(_cursorIndexOfPath);
        }
        _item.setPath(_tmpPath);
        final Long _tmpDateAdded;
        if (_cursor.isNull(_cursorIndexOfDateAdded)) {
          _tmpDateAdded = null;
        } else {
          _tmpDateAdded = _cursor.getLong(_cursorIndexOfDateAdded);
        }
        _item.setDateAdded(_tmpDateAdded);
        final Integer _tmpYear;
        if (_cursor.isNull(_cursorIndexOfYear)) {
          _tmpYear = null;
        } else {
          _tmpYear = _cursor.getInt(_cursorIndexOfYear);
        }
        _item.setYear(_tmpYear);
        final Integer _tmpTrackNumber;
        if (_cursor.isNull(_cursorIndexOfTrackNumber)) {
          _tmpTrackNumber = null;
        } else {
          _tmpTrackNumber = _cursor.getInt(_cursorIndexOfTrackNumber);
        }
        _item.setTrackNumber(_tmpTrackNumber);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public Long findMusicaIdByPath(final String path) {
    final String _sql = "SELECT id FROM Musica WHERE path = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (path == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, path);
    }
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final Long _result;
      if (_cursor.moveToFirst()) {
        if (_cursor.isNull(0)) {
          _result = null;
        } else {
          _result = _cursor.getLong(0);
        }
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
  public int getCount() {
    final String _sql = "SELECT COUNT(id) FROM Musica";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
