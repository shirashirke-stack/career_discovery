package com.educorp.career.careers;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CareerDao_Impl implements CareerDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CareerEntity> __insertionAdapterOfCareerEntity;

  public CareerDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCareerEntity = new EntityInsertionAdapter<CareerEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `careers` (`id`,`title`,`description`,`domain`,`specialization`,`requiredSkillsJson`,`preferredSkillsJson`,`minEducationStage`,`qualificationPathway`,`typicalResponsibilities`,`careerProgression`) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CareerEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getDescription());
        statement.bindString(4, entity.getDomain());
        statement.bindString(5, entity.getSpecialization());
        statement.bindString(6, entity.getRequiredSkillsJson());
        statement.bindString(7, entity.getPreferredSkillsJson());
        statement.bindString(8, entity.getMinEducationStage());
        statement.bindString(9, entity.getQualificationPathway());
        statement.bindString(10, entity.getTypicalResponsibilities());
        statement.bindString(11, entity.getCareerProgression());
      }
    };
  }

  @Override
  public Object insertCareers(final List<CareerEntity> careers,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCareerEntity.insert(careers);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getCareerCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM careers";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
  public Object getAllCareers(final Continuation<? super List<CareerEntity>> $completion) {
    final String _sql = "SELECT * FROM careers";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CareerEntity>>() {
      @Override
      @NonNull
      public List<CareerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDomain = CursorUtil.getColumnIndexOrThrow(_cursor, "domain");
          final int _cursorIndexOfSpecialization = CursorUtil.getColumnIndexOrThrow(_cursor, "specialization");
          final int _cursorIndexOfRequiredSkillsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "requiredSkillsJson");
          final int _cursorIndexOfPreferredSkillsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "preferredSkillsJson");
          final int _cursorIndexOfMinEducationStage = CursorUtil.getColumnIndexOrThrow(_cursor, "minEducationStage");
          final int _cursorIndexOfQualificationPathway = CursorUtil.getColumnIndexOrThrow(_cursor, "qualificationPathway");
          final int _cursorIndexOfTypicalResponsibilities = CursorUtil.getColumnIndexOrThrow(_cursor, "typicalResponsibilities");
          final int _cursorIndexOfCareerProgression = CursorUtil.getColumnIndexOrThrow(_cursor, "careerProgression");
          final List<CareerEntity> _result = new ArrayList<CareerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CareerEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpDomain;
            _tmpDomain = _cursor.getString(_cursorIndexOfDomain);
            final String _tmpSpecialization;
            _tmpSpecialization = _cursor.getString(_cursorIndexOfSpecialization);
            final String _tmpRequiredSkillsJson;
            _tmpRequiredSkillsJson = _cursor.getString(_cursorIndexOfRequiredSkillsJson);
            final String _tmpPreferredSkillsJson;
            _tmpPreferredSkillsJson = _cursor.getString(_cursorIndexOfPreferredSkillsJson);
            final String _tmpMinEducationStage;
            _tmpMinEducationStage = _cursor.getString(_cursorIndexOfMinEducationStage);
            final String _tmpQualificationPathway;
            _tmpQualificationPathway = _cursor.getString(_cursorIndexOfQualificationPathway);
            final String _tmpTypicalResponsibilities;
            _tmpTypicalResponsibilities = _cursor.getString(_cursorIndexOfTypicalResponsibilities);
            final String _tmpCareerProgression;
            _tmpCareerProgression = _cursor.getString(_cursorIndexOfCareerProgression);
            _item = new CareerEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDomain,_tmpSpecialization,_tmpRequiredSkillsJson,_tmpPreferredSkillsJson,_tmpMinEducationStage,_tmpQualificationPathway,_tmpTypicalResponsibilities,_tmpCareerProgression);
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
  public Object getCareerById(final String id,
      final Continuation<? super CareerEntity> $completion) {
    final String _sql = "SELECT * FROM careers WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CareerEntity>() {
      @Override
      @Nullable
      public CareerEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDomain = CursorUtil.getColumnIndexOrThrow(_cursor, "domain");
          final int _cursorIndexOfSpecialization = CursorUtil.getColumnIndexOrThrow(_cursor, "specialization");
          final int _cursorIndexOfRequiredSkillsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "requiredSkillsJson");
          final int _cursorIndexOfPreferredSkillsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "preferredSkillsJson");
          final int _cursorIndexOfMinEducationStage = CursorUtil.getColumnIndexOrThrow(_cursor, "minEducationStage");
          final int _cursorIndexOfQualificationPathway = CursorUtil.getColumnIndexOrThrow(_cursor, "qualificationPathway");
          final int _cursorIndexOfTypicalResponsibilities = CursorUtil.getColumnIndexOrThrow(_cursor, "typicalResponsibilities");
          final int _cursorIndexOfCareerProgression = CursorUtil.getColumnIndexOrThrow(_cursor, "careerProgression");
          final CareerEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpDomain;
            _tmpDomain = _cursor.getString(_cursorIndexOfDomain);
            final String _tmpSpecialization;
            _tmpSpecialization = _cursor.getString(_cursorIndexOfSpecialization);
            final String _tmpRequiredSkillsJson;
            _tmpRequiredSkillsJson = _cursor.getString(_cursorIndexOfRequiredSkillsJson);
            final String _tmpPreferredSkillsJson;
            _tmpPreferredSkillsJson = _cursor.getString(_cursorIndexOfPreferredSkillsJson);
            final String _tmpMinEducationStage;
            _tmpMinEducationStage = _cursor.getString(_cursorIndexOfMinEducationStage);
            final String _tmpQualificationPathway;
            _tmpQualificationPathway = _cursor.getString(_cursorIndexOfQualificationPathway);
            final String _tmpTypicalResponsibilities;
            _tmpTypicalResponsibilities = _cursor.getString(_cursorIndexOfTypicalResponsibilities);
            final String _tmpCareerProgression;
            _tmpCareerProgression = _cursor.getString(_cursorIndexOfCareerProgression);
            _result = new CareerEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDomain,_tmpSpecialization,_tmpRequiredSkillsJson,_tmpPreferredSkillsJson,_tmpMinEducationStage,_tmpQualificationPathway,_tmpTypicalResponsibilities,_tmpCareerProgression);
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
  public Object getCareersByDomain(final String domain,
      final Continuation<? super List<CareerEntity>> $completion) {
    final String _sql = "SELECT * FROM careers WHERE domain = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, domain);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<CareerEntity>>() {
      @Override
      @NonNull
      public List<CareerEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfDomain = CursorUtil.getColumnIndexOrThrow(_cursor, "domain");
          final int _cursorIndexOfSpecialization = CursorUtil.getColumnIndexOrThrow(_cursor, "specialization");
          final int _cursorIndexOfRequiredSkillsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "requiredSkillsJson");
          final int _cursorIndexOfPreferredSkillsJson = CursorUtil.getColumnIndexOrThrow(_cursor, "preferredSkillsJson");
          final int _cursorIndexOfMinEducationStage = CursorUtil.getColumnIndexOrThrow(_cursor, "minEducationStage");
          final int _cursorIndexOfQualificationPathway = CursorUtil.getColumnIndexOrThrow(_cursor, "qualificationPathway");
          final int _cursorIndexOfTypicalResponsibilities = CursorUtil.getColumnIndexOrThrow(_cursor, "typicalResponsibilities");
          final int _cursorIndexOfCareerProgression = CursorUtil.getColumnIndexOrThrow(_cursor, "careerProgression");
          final List<CareerEntity> _result = new ArrayList<CareerEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CareerEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpDescription;
            _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            final String _tmpDomain;
            _tmpDomain = _cursor.getString(_cursorIndexOfDomain);
            final String _tmpSpecialization;
            _tmpSpecialization = _cursor.getString(_cursorIndexOfSpecialization);
            final String _tmpRequiredSkillsJson;
            _tmpRequiredSkillsJson = _cursor.getString(_cursorIndexOfRequiredSkillsJson);
            final String _tmpPreferredSkillsJson;
            _tmpPreferredSkillsJson = _cursor.getString(_cursorIndexOfPreferredSkillsJson);
            final String _tmpMinEducationStage;
            _tmpMinEducationStage = _cursor.getString(_cursorIndexOfMinEducationStage);
            final String _tmpQualificationPathway;
            _tmpQualificationPathway = _cursor.getString(_cursorIndexOfQualificationPathway);
            final String _tmpTypicalResponsibilities;
            _tmpTypicalResponsibilities = _cursor.getString(_cursorIndexOfTypicalResponsibilities);
            final String _tmpCareerProgression;
            _tmpCareerProgression = _cursor.getString(_cursorIndexOfCareerProgression);
            _item = new CareerEntity(_tmpId,_tmpTitle,_tmpDescription,_tmpDomain,_tmpSpecialization,_tmpRequiredSkillsJson,_tmpPreferredSkillsJson,_tmpMinEducationStage,_tmpQualificationPathway,_tmpTypicalResponsibilities,_tmpCareerProgression);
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
