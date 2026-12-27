package com.educorp.career.challenges;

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
public final class ChallengeDao_Impl implements ChallengeDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<ChallengeStateEntity> __insertionAdapterOfChallengeStateEntity;

  private final EntityInsertionAdapter<ChallengeActionLogEntity> __insertionAdapterOfChallengeActionLogEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteChallengeState;

  public ChallengeDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfChallengeStateEntity = new EntityInsertionAdapter<ChallengeStateEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `ChallengeStateEntity` (`challengeId`,`sessionId`,`status`,`elapsedSeconds`,`remainingSeconds`,`triggeredEventIds`,`stateJson`,`updatedAt`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ChallengeStateEntity entity) {
        statement.bindString(1, entity.getChallengeId());
        statement.bindString(2, entity.getSessionId());
        statement.bindString(3, entity.getStatus());
        statement.bindLong(4, entity.getElapsedSeconds());
        statement.bindLong(5, entity.getRemainingSeconds());
        statement.bindString(6, entity.getTriggeredEventIds());
        statement.bindString(7, entity.getStateJson());
        statement.bindLong(8, entity.getUpdatedAt());
      }
    };
    this.__insertionAdapterOfChallengeActionLogEntity = new EntityInsertionAdapter<ChallengeActionLogEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `ChallengeActionLogEntity` (`id`,`challengeId`,`sessionId`,`timestamp`,`elapsedSeconds`,`actionType`,`payloadJson`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ChallengeActionLogEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getChallengeId());
        statement.bindString(3, entity.getSessionId());
        statement.bindLong(4, entity.getTimestamp());
        statement.bindLong(5, entity.getElapsedSeconds());
        statement.bindString(6, entity.getActionType());
        statement.bindString(7, entity.getPayloadJson());
      }
    };
    this.__preparedStmtOfDeleteChallengeState = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM ChallengeStateEntity WHERE challengeId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object saveChallengeState(final ChallengeStateEntity state,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfChallengeStateEntity.insert(state);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object logAction(final ChallengeActionLogEntity action,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfChallengeActionLogEntity.insert(action);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteChallengeState(final String challengeId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteChallengeState.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, challengeId);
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
          __preparedStmtOfDeleteChallengeState.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getChallengeState(final String challengeId,
      final Continuation<? super ChallengeStateEntity> $completion) {
    final String _sql = "SELECT * FROM ChallengeStateEntity WHERE challengeId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, challengeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<ChallengeStateEntity>() {
      @Override
      @Nullable
      public ChallengeStateEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfElapsedSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "elapsedSeconds");
          final int _cursorIndexOfRemainingSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "remainingSeconds");
          final int _cursorIndexOfTriggeredEventIds = CursorUtil.getColumnIndexOrThrow(_cursor, "triggeredEventIds");
          final int _cursorIndexOfStateJson = CursorUtil.getColumnIndexOrThrow(_cursor, "stateJson");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final ChallengeStateEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpElapsedSeconds;
            _tmpElapsedSeconds = _cursor.getInt(_cursorIndexOfElapsedSeconds);
            final int _tmpRemainingSeconds;
            _tmpRemainingSeconds = _cursor.getInt(_cursorIndexOfRemainingSeconds);
            final String _tmpTriggeredEventIds;
            _tmpTriggeredEventIds = _cursor.getString(_cursorIndexOfTriggeredEventIds);
            final String _tmpStateJson;
            _tmpStateJson = _cursor.getString(_cursorIndexOfStateJson);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new ChallengeStateEntity(_tmpChallengeId,_tmpSessionId,_tmpStatus,_tmpElapsedSeconds,_tmpRemainingSeconds,_tmpTriggeredEventIds,_tmpStateJson,_tmpUpdatedAt);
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

  @Override
  public Flow<ChallengeStateEntity> observeChallengeState(final String challengeId) {
    final String _sql = "SELECT * FROM ChallengeStateEntity WHERE challengeId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, challengeId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"ChallengeStateEntity"}, new Callable<ChallengeStateEntity>() {
      @Override
      @Nullable
      public ChallengeStateEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfElapsedSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "elapsedSeconds");
          final int _cursorIndexOfRemainingSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "remainingSeconds");
          final int _cursorIndexOfTriggeredEventIds = CursorUtil.getColumnIndexOrThrow(_cursor, "triggeredEventIds");
          final int _cursorIndexOfStateJson = CursorUtil.getColumnIndexOrThrow(_cursor, "stateJson");
          final int _cursorIndexOfUpdatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "updatedAt");
          final ChallengeStateEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final int _tmpElapsedSeconds;
            _tmpElapsedSeconds = _cursor.getInt(_cursorIndexOfElapsedSeconds);
            final int _tmpRemainingSeconds;
            _tmpRemainingSeconds = _cursor.getInt(_cursorIndexOfRemainingSeconds);
            final String _tmpTriggeredEventIds;
            _tmpTriggeredEventIds = _cursor.getString(_cursorIndexOfTriggeredEventIds);
            final String _tmpStateJson;
            _tmpStateJson = _cursor.getString(_cursorIndexOfStateJson);
            final long _tmpUpdatedAt;
            _tmpUpdatedAt = _cursor.getLong(_cursorIndexOfUpdatedAt);
            _result = new ChallengeStateEntity(_tmpChallengeId,_tmpSessionId,_tmpStatus,_tmpElapsedSeconds,_tmpRemainingSeconds,_tmpTriggeredEventIds,_tmpStateJson,_tmpUpdatedAt);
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
  public Object getActionLogs(final String challengeId,
      final Continuation<? super List<ChallengeActionLogEntity>> $completion) {
    final String _sql = "SELECT * FROM ChallengeActionLogEntity WHERE challengeId = ? ORDER BY timestamp ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, challengeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ChallengeActionLogEntity>>() {
      @Override
      @NonNull
      public List<ChallengeActionLogEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfElapsedSeconds = CursorUtil.getColumnIndexOrThrow(_cursor, "elapsedSeconds");
          final int _cursorIndexOfActionType = CursorUtil.getColumnIndexOrThrow(_cursor, "actionType");
          final int _cursorIndexOfPayloadJson = CursorUtil.getColumnIndexOrThrow(_cursor, "payloadJson");
          final List<ChallengeActionLogEntity> _result = new ArrayList<ChallengeActionLogEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ChallengeActionLogEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final int _tmpElapsedSeconds;
            _tmpElapsedSeconds = _cursor.getInt(_cursorIndexOfElapsedSeconds);
            final String _tmpActionType;
            _tmpActionType = _cursor.getString(_cursorIndexOfActionType);
            final String _tmpPayloadJson;
            _tmpPayloadJson = _cursor.getString(_cursorIndexOfPayloadJson);
            _item = new ChallengeActionLogEntity(_tmpId,_tmpChallengeId,_tmpSessionId,_tmpTimestamp,_tmpElapsedSeconds,_tmpActionType,_tmpPayloadJson);
            _result.add(_item);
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
