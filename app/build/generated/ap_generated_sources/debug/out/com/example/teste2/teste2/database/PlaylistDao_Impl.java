package com.example.teste2.teste2.database;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.lifecycle.LiveData;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.teste2.teste2.model.Musica;
import com.example.teste2.teste2.model.Playlist;
import com.example.teste2.teste2.model.PlaylistMusicaCrossRef;
import com.example.teste2.teste2.model.PlaylistWithSongs;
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
import kotlin.Unit;

@SuppressWarnings({"unchecked", "deprecation"})
public final class PlaylistDao_Impl implements PlaylistDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Playlist> __insertionAdapterOfPlaylist;

  private final EntityInsertionAdapter<PlaylistMusicaCrossRef> __insertionAdapterOfPlaylistMusicaCrossRef;

  private final EntityDeletionOrUpdateAdapter<Playlist> __deletionAdapterOfPlaylist;

  private final SharedSQLiteStatement __preparedStmtOfRemoveSongFromPlaylist;

  private final SharedSQLiteStatement __preparedStmtOfRemoveAllSongsFromPlaylist;

  private final SharedSQLiteStatement __preparedStmtOfDeleteById;

  public PlaylistDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfPlaylist = new EntityInsertionAdapter<Playlist>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `playlists` (`playlistId`,`name`,`description`,`createdAt`,`updatedAt`,`songCount`,`isFavorite`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Playlist entity) {
        statement.bindLong(1, entity.getPlaylistId());
        if (entity.getName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getName());
        }
        if (entity.getDescription() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getDescription());
        }
        statement.bindLong(4, entity.getCreatedAt());
        statement.bindLong(5, entity.getUpdatedAt());
        statement.bindLong(6, entity.getSongCount());
        final int _tmp = entity.isFavorite() ? 1 : 0;
        statement.bindLong(7, _tmp);
      }
    };
    this.__insertionAdapterOfPlaylistMusicaCrossRef = new EntityInsertionAdapter<PlaylistMusicaCrossRef>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `playlist_musica_cross_ref` (`playlistId`,`musicaId`) VALUES (?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          final PlaylistMusicaCrossRef entity) {
        statement.bindLong(1, entity.playlistId);
        statement.bindLong(2, entity.musicaId);
      }
    };
    this.__deletionAdapterOfPlaylist = new EntityDeletionOrUpdateAdapter<Playlist>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `playlists` WHERE `playlistId` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Playlist entity) {
        statement.bindLong(1, entity.getPlaylistId());
      }
    };
    this.__preparedStmtOfRemoveSongFromPlaylist = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM playlist_musica_cross_ref WHERE playlistId = ? AND musicaId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfRemoveAllSongsFromPlaylist = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM playlist_musica_cross_ref WHERE playlistId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteById = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM playlists WHERE playlistId = ?";
        return _query;
      }
    };
  }

  @Override
  public long insert(final Playlist playlist) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfPlaylist.insertAndReturnId(playlist);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertPlaylistSong(final PlaylistMusicaCrossRef playlistSong) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfPlaylistMusicaCrossRef.insert(playlistSong);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertMultiplePlaylistSongs(final List<PlaylistMusicaCrossRef> crossRefs) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfPlaylistMusicaCrossRef.insert(crossRefs);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void delete(final Playlist playlist) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __deletionAdapterOfPlaylist.handle(playlist);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public int removeSongFromPlaylist(final long playlistId, final long musicaId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveSongFromPlaylist.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, playlistId);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, musicaId);
    try {
      __db.beginTransaction();
      try {
        final int _result = _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
        return _result;
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfRemoveSongFromPlaylist.release(_stmt);
    }
  }

  @Override
  public int removeAllSongsFromPlaylist(final long playlistId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfRemoveAllSongsFromPlaylist.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, playlistId);
    try {
      __db.beginTransaction();
      try {
        final int _result = _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
        return _result;
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfRemoveAllSongsFromPlaylist.release(_stmt);
    }
  }

  @Override
  public int deleteById(final long playlistId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteById.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, playlistId);
    try {
      __db.beginTransaction();
      try {
        final int _result = _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
        return _result;
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteById.release(_stmt);
    }
  }

  @Override
  public LiveData<List<Playlist>> getAllPlaylists() {
    final String _sql = "SELECT * FROM playlists ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return __db.getInvalidationTracker().createLiveData(new String[] {"playlists"}, false, new Callable<List<Playlist>>() {
      @Override
      @Nullable
      public List<Playlist> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPlaylistId = CursorUtil.getColumnIndexOrThrow(_cursor, "playlistId");
          final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final int _cursorIndexOfSongCount = CursorUtil.getColumnIndexOrThrow(_cursor, "songCount");
          final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
          final List<Playlist> _result = new ArrayList<Playlist>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Playlist _item;
            final String _tmpName;
            if (_cursor.isNull(_cursorIndexOfName)) {
              _tmpName = null;
            } else {
              _tmpName = _cursor.getString(_cursorIndexOfName);
            }
            _item = new Playlist(_tmpName);
            final long _tmpPlaylistId;
            _tmpPlaylistId = _cursor.getLong(_cursorIndexOfPlaylistId);
            _item.setPlaylistId(_tmpPlaylistId);
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            _item.setDescription(_tmpDescription);
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item.setCreatedAt(_tmpCreatedAt);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _item.setUpdatedAt(_tmpUpdatedAt);
            final int _tmpSongCount;
            _tmpSongCount = _cursor.getInt(_cursorIndexOfSongCount);
            _item.setSongCount(_tmpSongCount);
            final boolean _tmpIsFavorite;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
            _tmpIsFavorite = _tmp != 0;
            _item.setFavorite(_tmpIsFavorite);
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
  public List<Playlist> getAllPlaylistsSync() {
    final String _sql = "SELECT * FROM playlists ORDER BY name ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfPlaylistId = CursorUtil.getColumnIndexOrThrow(_cursor, "playlistId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSongCount = CursorUtil.getColumnIndexOrThrow(_cursor, "songCount");
      final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
      final List<Playlist> _result = new ArrayList<Playlist>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Playlist _item;
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        _item = new Playlist(_tmpName);
        final long _tmpPlaylistId;
        _tmpPlaylistId = _cursor.getLong(_cursorIndexOfPlaylistId);
        _item.setPlaylistId(_tmpPlaylistId);
        final String _tmpDescription;
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _tmpDescription = null;
        } else {
          _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
        }
        _item.setDescription(_tmpDescription);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _item.setUpdatedAt(_tmpUpdatedAt);
        final int _tmpSongCount;
        _tmpSongCount = _cursor.getInt(_cursorIndexOfSongCount);
        _item.setSongCount(_tmpSongCount);
        final boolean _tmpIsFavorite;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
        _tmpIsFavorite = _tmp != 0;
        _item.setFavorite(_tmpIsFavorite);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public Playlist getPlaylistById(final long playlistId) {
    final String _sql = "SELECT * FROM playlists WHERE playlistId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, playlistId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfPlaylistId = CursorUtil.getColumnIndexOrThrow(_cursor, "playlistId");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
      final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
      final int _cursorIndexOfSongCount = CursorUtil.getColumnIndexOrThrow(_cursor, "songCount");
      final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
      final Playlist _result;
      if (_cursor.moveToFirst()) {
        final String _tmpName;
        if (_cursor.isNull(_cursorIndexOfName)) {
          _tmpName = null;
        } else {
          _tmpName = _cursor.getString(_cursorIndexOfName);
        }
        _result = new Playlist(_tmpName);
        final long _tmpPlaylistId;
        _tmpPlaylistId = _cursor.getLong(_cursorIndexOfPlaylistId);
        _result.setPlaylistId(_tmpPlaylistId);
        final String _tmpDescription;
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _tmpDescription = null;
        } else {
          _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
        }
        _result.setDescription(_tmpDescription);
        final long _tmpCreatedAt;
        _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.setCreatedAt(_tmpCreatedAt);
        final long _tmpUpdatedAt;
        _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
        _result.setUpdatedAt(_tmpUpdatedAt);
        final int _tmpSongCount;
        _tmpSongCount = _cursor.getInt(_cursorIndexOfSongCount);
        _result.setSongCount(_tmpSongCount);
        final boolean _tmpIsFavorite;
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
        _tmpIsFavorite = _tmp != 0;
        _result.setFavorite(_tmpIsFavorite);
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
  public LiveData<List<Musica>> getSongsForPlaylist(final long playlistId) {
    final String _sql = "SELECT m.* FROM musica m INNER JOIN playlist_musica_cross_ref pmc ON m.id = pmc.musicaId WHERE pmc.playlistId = ? ORDER BY m.title ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, playlistId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"musica",
        "playlist_musica_cross_ref"}, false, new Callable<List<Musica>>() {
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
  public LiveData<PlaylistWithSongs> getPlaylistWithSongs(final long playlistId) {
    final String _sql = "SELECT * FROM playlists WHERE playlistId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, playlistId);
    return __db.getInvalidationTracker().createLiveData(new String[] {"playlist_musica_cross_ref",
        "musica", "playlists"}, true, new Callable<PlaylistWithSongs>() {
      @Override
      @Nullable
      public PlaylistWithSongs call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfPlaylistId = CursorUtil.getColumnIndexOrThrow(_cursor, "playlistId");
            final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
            final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
            final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
            final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
            final int _cursorIndexOfSongCount = CursorUtil.getColumnIndexOrThrow(_cursor, "songCount");
            final int _cursorIndexOfIsFavorite = CursorUtil.getColumnIndexOrThrow(_cursor, "isFavorite");
            final LongSparseArray<ArrayList<Musica>> _collectionSongs = new LongSparseArray<ArrayList<Musica>>();
            while (_cursor.moveToNext()) {
              final Long _tmpKey;
              if (_cursor.isNull(_cursorIndexOfPlaylistId)) {
                _tmpKey = null;
              } else {
                _tmpKey = _cursor.getLong(_cursorIndexOfPlaylistId);
              }
              if (_tmpKey != null) {
                if (!_collectionSongs.containsKey(_tmpKey)) {
                  _collectionSongs.put(_tmpKey, new ArrayList<Musica>());
                }
              }
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipmusicaAscomExampleTeste2Teste2ModelMusica(_collectionSongs);
            final PlaylistWithSongs _result;
            if (_cursor.moveToFirst()) {
              final Playlist _tmpPlaylist;
              if (!(_cursor.isNull(_cursorIndexOfPlaylistId) && _cursor.isNull(_cursorIndexOfName) && _cursor.isNull(_cursorIndexOfDescription) && _cursor.isNull(_cursorIndexOfCreatedAt) && _cursor.isNull(_cursorIndexOfUpdatedAt) && _cursor.isNull(_cursorIndexOfSongCount) && _cursor.isNull(_cursorIndexOfIsFavorite))) {
                final String _tmpName;
                if (_cursor.isNull(_cursorIndexOfName)) {
                  _tmpName = null;
                } else {
                  _tmpName = _cursor.getString(_cursorIndexOfName);
                }
                _tmpPlaylist = new Playlist(_tmpName);
                final long _tmpPlaylistId;
                _tmpPlaylistId = _cursor.getLong(_cursorIndexOfPlaylistId);
                _tmpPlaylist.setPlaylistId(_tmpPlaylistId);
                final String _tmpDescription;
                if (_cursor.isNull(_cursorIndexOfDescription)) {
                  _tmpDescription = null;
                } else {
                  _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
                }
                _tmpPlaylist.setDescription(_tmpDescription);
                final long _tmpCreatedAt;
                _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
                _tmpPlaylist.setCreatedAt(_tmpCreatedAt);
                final long _tmpUpdatedAt;
                _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
                _tmpPlaylist.setUpdatedAt(_tmpUpdatedAt);
                final int _tmpSongCount;
                _tmpSongCount = _cursor.getInt(_cursorIndexOfSongCount);
                _tmpPlaylist.setSongCount(_tmpSongCount);
                final boolean _tmpIsFavorite;
                final int _tmp;
                _tmp = _cursor.getInt(_cursorIndexOfIsFavorite);
                _tmpIsFavorite = _tmp != 0;
                _tmpPlaylist.setFavorite(_tmpIsFavorite);
              } else {
                _tmpPlaylist = null;
              }
              final ArrayList<Musica> _tmpSongsCollection;
              final Long _tmpKey_1;
              if (_cursor.isNull(_cursorIndexOfPlaylistId)) {
                _tmpKey_1 = null;
              } else {
                _tmpKey_1 = _cursor.getLong(_cursorIndexOfPlaylistId);
              }
              if (_tmpKey_1 != null) {
                _tmpSongsCollection = _collectionSongs.get(_tmpKey_1);
              } else {
                _tmpSongsCollection = new ArrayList<Musica>();
              }
              _result = new PlaylistWithSongs();
              _result.playlist = _tmpPlaylist;
              _result.songs = _tmpSongsCollection;
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipmusicaAscomExampleTeste2Teste2ModelMusica(
      @NonNull final LongSparseArray<ArrayList<Musica>> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, true, (map) -> {
        __fetchRelationshipmusicaAscomExampleTeste2Teste2ModelMusica(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `musica`.`id` AS `id`,`musica`.`title` AS `title`,`musica`.`artist` AS `artist`,`musica`.`album` AS `album`,`musica`.`album_id` AS `album_id`,`musica`.`duration` AS `duration`,`musica`.`path` AS `path`,`musica`.`date_added` AS `date_added`,`musica`.`year` AS `year`,`musica`.`track_number` AS `track_number`,_junction.`playlistId` FROM `playlist_musica_cross_ref` AS _junction INNER JOIN `musica` ON (_junction.`musicaId` = `musica`.`id`) WHERE _junction.`playlistId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      // _junction.playlistId;
      final int _itemKeyIndex = 10;
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfTitle = 1;
      final int _cursorIndexOfArtist = 2;
      final int _cursorIndexOfAlbum = 3;
      final int _cursorIndexOfAlbumId = 4;
      final int _cursorIndexOfDuration = 5;
      final int _cursorIndexOfPath = 6;
      final int _cursorIndexOfDateAdded = 7;
      final int _cursorIndexOfYear = 8;
      final int _cursorIndexOfTrackNumber = 9;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        final ArrayList<Musica> _tmpRelation = _map.get(_tmpKey);
        if (_tmpRelation != null) {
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
          _tmpRelation.add(_item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
