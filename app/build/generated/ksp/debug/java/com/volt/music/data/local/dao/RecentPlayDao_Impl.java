package com.volt.music.data.local.dao;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.volt.music.data.local.entity.RecentPlayEntity;
import com.volt.music.data.local.entity.SongEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class RecentPlayDao_Impl implements RecentPlayDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<RecentPlayEntity> __insertionAdapterOfRecentPlayEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  public RecentPlayDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfRecentPlayEntity = new EntityInsertionAdapter<RecentPlayEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `recent_plays` (`idKey`,`itemType`,`itemKey`,`title`,`subtitle`,`artworkPath`,`playedAtMs`) VALUES (?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final RecentPlayEntity entity) {
        statement.bindString(1, entity.getIdKey());
        statement.bindString(2, entity.getItemType());
        statement.bindString(3, entity.getItemKey());
        statement.bindString(4, entity.getTitle());
        statement.bindString(5, entity.getSubtitle());
        if (entity.getArtworkPath() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getArtworkPath());
        }
        statement.bindLong(7, entity.getPlayedAtMs());
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM recent_plays";
        return _query;
      }
    };
  }

  @Override
  public Object upsertRecent(final RecentPlayEntity entity,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfRecentPlayEntity.insert(entity);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<RecentPlayEntity>> observeRecentItems(final int limit) {
    final String _sql = "SELECT * FROM recent_plays ORDER BY playedAtMs DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"recent_plays"}, new Callable<List<RecentPlayEntity>>() {
      @Override
      @NonNull
      public List<RecentPlayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfIdKey = CursorUtil.getColumnIndexOrThrow(_cursor, "idKey");
          final int _cursorIndexOfItemType = CursorUtil.getColumnIndexOrThrow(_cursor, "itemType");
          final int _cursorIndexOfItemKey = CursorUtil.getColumnIndexOrThrow(_cursor, "itemKey");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSubtitle = CursorUtil.getColumnIndexOrThrow(_cursor, "subtitle");
          final int _cursorIndexOfArtworkPath = CursorUtil.getColumnIndexOrThrow(_cursor, "artworkPath");
          final int _cursorIndexOfPlayedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "playedAtMs");
          final List<RecentPlayEntity> _result = new ArrayList<RecentPlayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RecentPlayEntity _item;
            final String _tmpIdKey;
            _tmpIdKey = _cursor.getString(_cursorIndexOfIdKey);
            final String _tmpItemType;
            _tmpItemType = _cursor.getString(_cursorIndexOfItemType);
            final String _tmpItemKey;
            _tmpItemKey = _cursor.getString(_cursorIndexOfItemKey);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSubtitle;
            _tmpSubtitle = _cursor.getString(_cursorIndexOfSubtitle);
            final String _tmpArtworkPath;
            if (_cursor.isNull(_cursorIndexOfArtworkPath)) {
              _tmpArtworkPath = null;
            } else {
              _tmpArtworkPath = _cursor.getString(_cursorIndexOfArtworkPath);
            }
            final long _tmpPlayedAtMs;
            _tmpPlayedAtMs = _cursor.getLong(_cursorIndexOfPlayedAtMs);
            _item = new RecentPlayEntity(_tmpIdKey,_tmpItemType,_tmpItemKey,_tmpTitle,_tmpSubtitle,_tmpArtworkPath,_tmpPlayedAtMs);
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
  public Flow<List<SongEntity>> observeRecentSongs(final int limit) {
    final String _sql = "\n"
            + "        SELECT s.* FROM songs s\n"
            + "        INNER JOIN recent_plays r ON CAST(s.id AS TEXT) = r.itemKey\n"
            + "        WHERE r.itemType = 'SONG'\n"
            + "        ORDER BY r.playedAtMs DESC\n"
            + "        LIMIT ?\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"songs",
        "recent_plays"}, new Callable<List<SongEntity>>() {
      @Override
      @NonNull
      public List<SongEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfUri = CursorUtil.getColumnIndexOrThrow(_cursor, "uri");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "artist");
          final int _cursorIndexOfAlbum = CursorUtil.getColumnIndexOrThrow(_cursor, "album");
          final int _cursorIndexOfAlbumArtist = CursorUtil.getColumnIndexOrThrow(_cursor, "albumArtist");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfArtworkPath = CursorUtil.getColumnIndexOrThrow(_cursor, "artworkPath");
          final int _cursorIndexOfFolderPath = CursorUtil.getColumnIndexOrThrow(_cursor, "folderPath");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
          final int _cursorIndexOfMimeType = CursorUtil.getColumnIndexOrThrow(_cursor, "mimeType");
          final int _cursorIndexOfFormatLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "formatLabel");
          final int _cursorIndexOfBitrateKbps = CursorUtil.getColumnIndexOrThrow(_cursor, "bitrateKbps");
          final int _cursorIndexOfSampleRateHz = CursorUtil.getColumnIndexOrThrow(_cursor, "sampleRateHz");
          final int _cursorIndexOfSizeBytes = CursorUtil.getColumnIndexOrThrow(_cursor, "sizeBytes");
          final int _cursorIndexOfDateAddedMs = CursorUtil.getColumnIndexOrThrow(_cursor, "dateAddedMs");
          final int _cursorIndexOfLastModifiedMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastModifiedMs");
          final int _cursorIndexOfTrackNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "trackNumber");
          final int _cursorIndexOfIsLiked = CursorUtil.getColumnIndexOrThrow(_cursor, "isLiked");
          final List<SongEntity> _result = new ArrayList<SongEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SongEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpUri;
            _tmpUri = _cursor.getString(_cursorIndexOfUri);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpArtist;
            _tmpArtist = _cursor.getString(_cursorIndexOfArtist);
            final String _tmpAlbum;
            _tmpAlbum = _cursor.getString(_cursorIndexOfAlbum);
            final String _tmpAlbumArtist;
            _tmpAlbumArtist = _cursor.getString(_cursorIndexOfAlbumArtist);
            final long _tmpDurationMs;
            _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            final String _tmpArtworkPath;
            if (_cursor.isNull(_cursorIndexOfArtworkPath)) {
              _tmpArtworkPath = null;
            } else {
              _tmpArtworkPath = _cursor.getString(_cursorIndexOfArtworkPath);
            }
            final String _tmpFolderPath;
            _tmpFolderPath = _cursor.getString(_cursorIndexOfFolderPath);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final String _tmpMimeType;
            _tmpMimeType = _cursor.getString(_cursorIndexOfMimeType);
            final String _tmpFormatLabel;
            _tmpFormatLabel = _cursor.getString(_cursorIndexOfFormatLabel);
            final int _tmpBitrateKbps;
            _tmpBitrateKbps = _cursor.getInt(_cursorIndexOfBitrateKbps);
            final int _tmpSampleRateHz;
            _tmpSampleRateHz = _cursor.getInt(_cursorIndexOfSampleRateHz);
            final long _tmpSizeBytes;
            _tmpSizeBytes = _cursor.getLong(_cursorIndexOfSizeBytes);
            final long _tmpDateAddedMs;
            _tmpDateAddedMs = _cursor.getLong(_cursorIndexOfDateAddedMs);
            final long _tmpLastModifiedMs;
            _tmpLastModifiedMs = _cursor.getLong(_cursorIndexOfLastModifiedMs);
            final int _tmpTrackNumber;
            _tmpTrackNumber = _cursor.getInt(_cursorIndexOfTrackNumber);
            final boolean _tmpIsLiked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLiked);
            _tmpIsLiked = _tmp != 0;
            _item = new SongEntity(_tmpId,_tmpUri,_tmpTitle,_tmpArtist,_tmpAlbum,_tmpAlbumArtist,_tmpDurationMs,_tmpArtworkPath,_tmpFolderPath,_tmpFileName,_tmpMimeType,_tmpFormatLabel,_tmpBitrateKbps,_tmpSampleRateHz,_tmpSizeBytes,_tmpDateAddedMs,_tmpLastModifiedMs,_tmpTrackNumber,_tmpIsLiked);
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
  public Flow<List<RecentPlayEntity>> observeRecentByType(final String type, final int limit) {
    final String _sql = "SELECT * FROM recent_plays WHERE itemType = ? ORDER BY playedAtMs DESC LIMIT ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, type);
    _argIndex = 2;
    _statement.bindLong(_argIndex, limit);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"recent_plays"}, new Callable<List<RecentPlayEntity>>() {
      @Override
      @NonNull
      public List<RecentPlayEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfIdKey = CursorUtil.getColumnIndexOrThrow(_cursor, "idKey");
          final int _cursorIndexOfItemType = CursorUtil.getColumnIndexOrThrow(_cursor, "itemType");
          final int _cursorIndexOfItemKey = CursorUtil.getColumnIndexOrThrow(_cursor, "itemKey");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSubtitle = CursorUtil.getColumnIndexOrThrow(_cursor, "subtitle");
          final int _cursorIndexOfArtworkPath = CursorUtil.getColumnIndexOrThrow(_cursor, "artworkPath");
          final int _cursorIndexOfPlayedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "playedAtMs");
          final List<RecentPlayEntity> _result = new ArrayList<RecentPlayEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final RecentPlayEntity _item;
            final String _tmpIdKey;
            _tmpIdKey = _cursor.getString(_cursorIndexOfIdKey);
            final String _tmpItemType;
            _tmpItemType = _cursor.getString(_cursorIndexOfItemType);
            final String _tmpItemKey;
            _tmpItemKey = _cursor.getString(_cursorIndexOfItemKey);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSubtitle;
            _tmpSubtitle = _cursor.getString(_cursorIndexOfSubtitle);
            final String _tmpArtworkPath;
            if (_cursor.isNull(_cursorIndexOfArtworkPath)) {
              _tmpArtworkPath = null;
            } else {
              _tmpArtworkPath = _cursor.getString(_cursorIndexOfArtworkPath);
            }
            final long _tmpPlayedAtMs;
            _tmpPlayedAtMs = _cursor.getLong(_cursorIndexOfPlayedAtMs);
            _item = new RecentPlayEntity(_tmpIdKey,_tmpItemType,_tmpItemKey,_tmpTitle,_tmpSubtitle,_tmpArtworkPath,_tmpPlayedAtMs);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
