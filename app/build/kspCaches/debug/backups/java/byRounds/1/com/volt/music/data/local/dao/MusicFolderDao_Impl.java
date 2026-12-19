package com.volt.music.data.local.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.volt.music.data.local.entity.MusicFolderEntity;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class MusicFolderDao_Impl implements MusicFolderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<MusicFolderEntity> __insertionAdapterOfMusicFolderEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateScanInfo;

  private final SharedSQLiteStatement __preparedStmtOfClearFolder;

  public MusicFolderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfMusicFolderEntity = new EntityInsertionAdapter<MusicFolderEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `music_folders` (`treeUri`,`displayName`,`lastScannedAtMs`,`trackCount`) VALUES (?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final MusicFolderEntity entity) {
        statement.bindString(1, entity.getTreeUri());
        statement.bindString(2, entity.getDisplayName());
        if (entity.getLastScannedAtMs() == null) {
          statement.bindNull(3);
        } else {
          statement.bindLong(3, entity.getLastScannedAtMs());
        }
        statement.bindLong(4, entity.getTrackCount());
      }
    };
    this.__preparedStmtOfUpdateScanInfo = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE music_folders SET lastScannedAtMs = ?, trackCount = ? WHERE treeUri = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearFolder = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM music_folders";
        return _query;
      }
    };
  }

  @Override
  public Object upsertFolder(final MusicFolderEntity folder,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfMusicFolderEntity.insert(folder);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateScanInfo(final String treeUri, final long timestampMs, final int trackCount,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateScanInfo.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, timestampMs);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, trackCount);
        _argIndex = 3;
        _stmt.bindString(_argIndex, treeUri);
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
          __preparedStmtOfUpdateScanInfo.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearFolder(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearFolder.acquire();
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
          __preparedStmtOfClearFolder.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<MusicFolderEntity> observeSelectedFolder() {
    final String _sql = "SELECT * FROM music_folders LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"music_folders"}, new Callable<MusicFolderEntity>() {
      @Override
      @Nullable
      public MusicFolderEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTreeUri = CursorUtil.getColumnIndexOrThrow(_cursor, "treeUri");
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfLastScannedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastScannedAtMs");
          final int _cursorIndexOfTrackCount = CursorUtil.getColumnIndexOrThrow(_cursor, "trackCount");
          final MusicFolderEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpTreeUri;
            _tmpTreeUri = _cursor.getString(_cursorIndexOfTreeUri);
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final Long _tmpLastScannedAtMs;
            if (_cursor.isNull(_cursorIndexOfLastScannedAtMs)) {
              _tmpLastScannedAtMs = null;
            } else {
              _tmpLastScannedAtMs = _cursor.getLong(_cursorIndexOfLastScannedAtMs);
            }
            final int _tmpTrackCount;
            _tmpTrackCount = _cursor.getInt(_cursorIndexOfTrackCount);
            _result = new MusicFolderEntity(_tmpTreeUri,_tmpDisplayName,_tmpLastScannedAtMs,_tmpTrackCount);
          } else {
            _result = null;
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
  public Object getSelectedFolderOnce(final Continuation<? super MusicFolderEntity> $completion) {
    final String _sql = "SELECT * FROM music_folders LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<MusicFolderEntity>() {
      @Override
      @Nullable
      public MusicFolderEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfTreeUri = CursorUtil.getColumnIndexOrThrow(_cursor, "treeUri");
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfLastScannedAtMs = CursorUtil.getColumnIndexOrThrow(_cursor, "lastScannedAtMs");
          final int _cursorIndexOfTrackCount = CursorUtil.getColumnIndexOrThrow(_cursor, "trackCount");
          final MusicFolderEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpTreeUri;
            _tmpTreeUri = _cursor.getString(_cursorIndexOfTreeUri);
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final Long _tmpLastScannedAtMs;
            if (_cursor.isNull(_cursorIndexOfLastScannedAtMs)) {
              _tmpLastScannedAtMs = null;
            } else {
              _tmpLastScannedAtMs = _cursor.getLong(_cursorIndexOfLastScannedAtMs);
            }
            final int _tmpTrackCount;
            _tmpTrackCount = _cursor.getInt(_cursorIndexOfTrackCount);
            _result = new MusicFolderEntity(_tmpTreeUri,_tmpDisplayName,_tmpLastScannedAtMs,_tmpTrackCount);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
