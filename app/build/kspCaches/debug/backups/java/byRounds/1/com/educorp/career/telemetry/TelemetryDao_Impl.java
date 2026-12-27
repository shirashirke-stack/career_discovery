package com.educorp.career.telemetry;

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
import java.lang.Long;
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
public final class TelemetryDao_Impl implements TelemetryDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<TelemetryEventEntity> __insertionAdapterOfTelemetryEventEntity;

  private final EntityInsertionAdapter<QuestionnaireResponseEntity> __insertionAdapterOfQuestionnaireResponseEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteEventsBySession;

  private final SharedSQLiteStatement __preparedStmtOfDeleteQuestionnaireBySession;

  public TelemetryDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfTelemetryEventEntity = new EntityInsertionAdapter<TelemetryEventEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `telemetry_events` (`eventId`,`sessionId`,`challengeRunId`,`challengeId`,`challengeVersion`,`sequenceNumber`,`eventType`,`elapsedMs`,`timestamp`,`payload`,`schemaVersion`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final TelemetryEventEntity entity) {
        statement.bindString(1, entity.getEventId());
        statement.bindString(2, entity.getSessionId());
        statement.bindString(3, entity.getChallengeRunId());
        statement.bindString(4, entity.getChallengeId());
        statement.bindString(5, entity.getChallengeVersion());
        statement.bindLong(6, entity.getSequenceNumber());
        statement.bindString(7, entity.getEventType());
        statement.bindLong(8, entity.getElapsedMs());
        statement.bindLong(9, entity.getTimestamp());
        statement.bindString(10, entity.getPayload());
        statement.bindLong(11, entity.getSchemaVersion());
      }
    };
    this.__insertionAdapterOfQuestionnaireResponseEntity = new EntityInsertionAdapter<QuestionnaireResponseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `questionnaire_responses` (`id`,`sessionId`,`challengeId`,`challengeRunId`,`timestamp`,`strategyDescription`,`adaptReasoning`,`satisfactionRating`,`schemaVersion`) VALUES (?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final QuestionnaireResponseEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getSessionId());
        statement.bindString(3, entity.getChallengeId());
        statement.bindString(4, entity.getChallengeRunId());
        statement.bindLong(5, entity.getTimestamp());
        statement.bindString(6, entity.getStrategyDescription());
        statement.bindString(7, entity.getAdaptReasoning());
        statement.bindLong(8, entity.getSatisfactionRating());
        statement.bindLong(9, entity.getSchemaVersion());
      }
    };
    this.__preparedStmtOfDeleteEventsBySession = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM telemetry_events WHERE sessionId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteQuestionnaireBySession = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM questionnaire_responses WHERE sessionId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertEvent(final TelemetryEventEntity event,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfTelemetryEventEntity.insert(event);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertQuestionnaireResponse(final QuestionnaireResponseEntity response,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfQuestionnaireResponseEntity.insert(response);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteEventsBySession(final String sessionId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteEventsBySession.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, sessionId);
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
          __preparedStmtOfDeleteEventsBySession.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteQuestionnaireBySession(final String sessionId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteQuestionnaireBySession.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, sessionId);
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
          __preparedStmtOfDeleteQuestionnaireBySession.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<TelemetryEventEntity>> observeEventsBySession(final String sessionId) {
    final String _sql = "SELECT * FROM telemetry_events WHERE sessionId = ? ORDER BY sequenceNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sessionId);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"telemetry_events"}, new Callable<List<TelemetryEventEntity>>() {
      @Override
      @NonNull
      public List<TelemetryEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "eventId");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfChallengeRunId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeRunId");
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfChallengeVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeVersion");
          final int _cursorIndexOfSequenceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "sequenceNumber");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfElapsedMs = CursorUtil.getColumnIndexOrThrow(_cursor, "elapsedMs");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfPayload = CursorUtil.getColumnIndexOrThrow(_cursor, "payload");
          final int _cursorIndexOfSchemaVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "schemaVersion");
          final List<TelemetryEventEntity> _result = new ArrayList<TelemetryEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TelemetryEventEntity _item;
            final String _tmpEventId;
            _tmpEventId = _cursor.getString(_cursorIndexOfEventId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final String _tmpChallengeRunId;
            _tmpChallengeRunId = _cursor.getString(_cursorIndexOfChallengeRunId);
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpChallengeVersion;
            _tmpChallengeVersion = _cursor.getString(_cursorIndexOfChallengeVersion);
            final long _tmpSequenceNumber;
            _tmpSequenceNumber = _cursor.getLong(_cursorIndexOfSequenceNumber);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final long _tmpElapsedMs;
            _tmpElapsedMs = _cursor.getLong(_cursorIndexOfElapsedMs);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpPayload;
            _tmpPayload = _cursor.getString(_cursorIndexOfPayload);
            final int _tmpSchemaVersion;
            _tmpSchemaVersion = _cursor.getInt(_cursorIndexOfSchemaVersion);
            _item = new TelemetryEventEntity(_tmpEventId,_tmpSessionId,_tmpChallengeRunId,_tmpChallengeId,_tmpChallengeVersion,_tmpSequenceNumber,_tmpEventType,_tmpElapsedMs,_tmpTimestamp,_tmpPayload,_tmpSchemaVersion);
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
  public Object getEventsBySession(final String sessionId,
      final Continuation<? super List<TelemetryEventEntity>> $completion) {
    final String _sql = "SELECT * FROM telemetry_events WHERE sessionId = ? ORDER BY sequenceNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TelemetryEventEntity>>() {
      @Override
      @NonNull
      public List<TelemetryEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "eventId");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfChallengeRunId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeRunId");
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfChallengeVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeVersion");
          final int _cursorIndexOfSequenceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "sequenceNumber");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfElapsedMs = CursorUtil.getColumnIndexOrThrow(_cursor, "elapsedMs");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfPayload = CursorUtil.getColumnIndexOrThrow(_cursor, "payload");
          final int _cursorIndexOfSchemaVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "schemaVersion");
          final List<TelemetryEventEntity> _result = new ArrayList<TelemetryEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TelemetryEventEntity _item;
            final String _tmpEventId;
            _tmpEventId = _cursor.getString(_cursorIndexOfEventId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final String _tmpChallengeRunId;
            _tmpChallengeRunId = _cursor.getString(_cursorIndexOfChallengeRunId);
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpChallengeVersion;
            _tmpChallengeVersion = _cursor.getString(_cursorIndexOfChallengeVersion);
            final long _tmpSequenceNumber;
            _tmpSequenceNumber = _cursor.getLong(_cursorIndexOfSequenceNumber);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final long _tmpElapsedMs;
            _tmpElapsedMs = _cursor.getLong(_cursorIndexOfElapsedMs);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpPayload;
            _tmpPayload = _cursor.getString(_cursorIndexOfPayload);
            final int _tmpSchemaVersion;
            _tmpSchemaVersion = _cursor.getInt(_cursorIndexOfSchemaVersion);
            _item = new TelemetryEventEntity(_tmpEventId,_tmpSessionId,_tmpChallengeRunId,_tmpChallengeId,_tmpChallengeVersion,_tmpSequenceNumber,_tmpEventType,_tmpElapsedMs,_tmpTimestamp,_tmpPayload,_tmpSchemaVersion);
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

  @Override
  public Object getEventsByChallengeRun(final String challengeRunId,
      final Continuation<? super List<TelemetryEventEntity>> $completion) {
    final String _sql = "SELECT * FROM telemetry_events WHERE challengeRunId = ? ORDER BY sequenceNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, challengeRunId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<TelemetryEventEntity>>() {
      @Override
      @NonNull
      public List<TelemetryEventEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfEventId = CursorUtil.getColumnIndexOrThrow(_cursor, "eventId");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfChallengeRunId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeRunId");
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfChallengeVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeVersion");
          final int _cursorIndexOfSequenceNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "sequenceNumber");
          final int _cursorIndexOfEventType = CursorUtil.getColumnIndexOrThrow(_cursor, "eventType");
          final int _cursorIndexOfElapsedMs = CursorUtil.getColumnIndexOrThrow(_cursor, "elapsedMs");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfPayload = CursorUtil.getColumnIndexOrThrow(_cursor, "payload");
          final int _cursorIndexOfSchemaVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "schemaVersion");
          final List<TelemetryEventEntity> _result = new ArrayList<TelemetryEventEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final TelemetryEventEntity _item;
            final String _tmpEventId;
            _tmpEventId = _cursor.getString(_cursorIndexOfEventId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final String _tmpChallengeRunId;
            _tmpChallengeRunId = _cursor.getString(_cursorIndexOfChallengeRunId);
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpChallengeVersion;
            _tmpChallengeVersion = _cursor.getString(_cursorIndexOfChallengeVersion);
            final long _tmpSequenceNumber;
            _tmpSequenceNumber = _cursor.getLong(_cursorIndexOfSequenceNumber);
            final String _tmpEventType;
            _tmpEventType = _cursor.getString(_cursorIndexOfEventType);
            final long _tmpElapsedMs;
            _tmpElapsedMs = _cursor.getLong(_cursorIndexOfElapsedMs);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpPayload;
            _tmpPayload = _cursor.getString(_cursorIndexOfPayload);
            final int _tmpSchemaVersion;
            _tmpSchemaVersion = _cursor.getInt(_cursorIndexOfSchemaVersion);
            _item = new TelemetryEventEntity(_tmpEventId,_tmpSessionId,_tmpChallengeRunId,_tmpChallengeId,_tmpChallengeVersion,_tmpSequenceNumber,_tmpEventType,_tmpElapsedMs,_tmpTimestamp,_tmpPayload,_tmpSchemaVersion);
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

  @Override
  public Object getMaxSequenceNumber(final String sessionId,
      final Continuation<? super Long> $completion) {
    final String _sql = "SELECT MAX(sequenceNumber) FROM telemetry_events WHERE sessionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Long>() {
      @Override
      @Nullable
      public Long call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Long _result;
          if (_cursor.moveToFirst()) {
            final Long _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getLong(0);
            }
            _result = _tmp;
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
  public Object getQuestionnaireResponse(final String sessionId, final String challengeId,
      final Continuation<? super QuestionnaireResponseEntity> $completion) {
    final String _sql = "SELECT * FROM questionnaire_responses WHERE sessionId = ? AND challengeId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sessionId);
    _argIndex = 2;
    _statement.bindString(_argIndex, challengeId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<QuestionnaireResponseEntity>() {
      @Override
      @Nullable
      public QuestionnaireResponseEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfChallengeRunId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeRunId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfStrategyDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "strategyDescription");
          final int _cursorIndexOfAdaptReasoning = CursorUtil.getColumnIndexOrThrow(_cursor, "adaptReasoning");
          final int _cursorIndexOfSatisfactionRating = CursorUtil.getColumnIndexOrThrow(_cursor, "satisfactionRating");
          final int _cursorIndexOfSchemaVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "schemaVersion");
          final QuestionnaireResponseEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpChallengeRunId;
            _tmpChallengeRunId = _cursor.getString(_cursorIndexOfChallengeRunId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpStrategyDescription;
            _tmpStrategyDescription = _cursor.getString(_cursorIndexOfStrategyDescription);
            final String _tmpAdaptReasoning;
            _tmpAdaptReasoning = _cursor.getString(_cursorIndexOfAdaptReasoning);
            final int _tmpSatisfactionRating;
            _tmpSatisfactionRating = _cursor.getInt(_cursorIndexOfSatisfactionRating);
            final int _tmpSchemaVersion;
            _tmpSchemaVersion = _cursor.getInt(_cursorIndexOfSchemaVersion);
            _result = new QuestionnaireResponseEntity(_tmpId,_tmpSessionId,_tmpChallengeId,_tmpChallengeRunId,_tmpTimestamp,_tmpStrategyDescription,_tmpAdaptReasoning,_tmpSatisfactionRating,_tmpSchemaVersion);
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
  public Object getQuestionnaireResponsesBySession(final String sessionId,
      final Continuation<? super List<QuestionnaireResponseEntity>> $completion) {
    final String _sql = "SELECT * FROM questionnaire_responses WHERE sessionId = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sessionId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<QuestionnaireResponseEntity>>() {
      @Override
      @NonNull
      public List<QuestionnaireResponseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSessionId = CursorUtil.getColumnIndexOrThrow(_cursor, "sessionId");
          final int _cursorIndexOfChallengeId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeId");
          final int _cursorIndexOfChallengeRunId = CursorUtil.getColumnIndexOrThrow(_cursor, "challengeRunId");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final int _cursorIndexOfStrategyDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "strategyDescription");
          final int _cursorIndexOfAdaptReasoning = CursorUtil.getColumnIndexOrThrow(_cursor, "adaptReasoning");
          final int _cursorIndexOfSatisfactionRating = CursorUtil.getColumnIndexOrThrow(_cursor, "satisfactionRating");
          final int _cursorIndexOfSchemaVersion = CursorUtil.getColumnIndexOrThrow(_cursor, "schemaVersion");
          final List<QuestionnaireResponseEntity> _result = new ArrayList<QuestionnaireResponseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final QuestionnaireResponseEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpSessionId;
            _tmpSessionId = _cursor.getString(_cursorIndexOfSessionId);
            final String _tmpChallengeId;
            _tmpChallengeId = _cursor.getString(_cursorIndexOfChallengeId);
            final String _tmpChallengeRunId;
            _tmpChallengeRunId = _cursor.getString(_cursorIndexOfChallengeRunId);
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            final String _tmpStrategyDescription;
            _tmpStrategyDescription = _cursor.getString(_cursorIndexOfStrategyDescription);
            final String _tmpAdaptReasoning;
            _tmpAdaptReasoning = _cursor.getString(_cursorIndexOfAdaptReasoning);
            final int _tmpSatisfactionRating;
            _tmpSatisfactionRating = _cursor.getInt(_cursorIndexOfSatisfactionRating);
            final int _tmpSchemaVersion;
            _tmpSchemaVersion = _cursor.getInt(_cursorIndexOfSchemaVersion);
            _item = new QuestionnaireResponseEntity(_tmpId,_tmpSessionId,_tmpChallengeId,_tmpChallengeRunId,_tmpTimestamp,_tmpStrategyDescription,_tmpAdaptReasoning,_tmpSatisfactionRating,_tmpSchemaVersion);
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
