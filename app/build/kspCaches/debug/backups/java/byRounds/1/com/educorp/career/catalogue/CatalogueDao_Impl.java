package com.educorp.career.catalogue;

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
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CatalogueDao_Impl implements CatalogueDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<JobPostingEntity> __insertionAdapterOfJobPostingEntity;

  private final EntityInsertionAdapter<CourseProgrammeEntity> __insertionAdapterOfCourseProgrammeEntity;

  public CatalogueDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfJobPostingEntity = new EntityInsertionAdapter<JobPostingEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `JobPostingEntity` (`id`,`title`,`company`,`location`,`category`,`sourcePlatform`,`retrievalStatus`,`salary`,`experienceRequired`,`seniority`,`qualification`,`branchOfStudy`,`domain`,`keySkills`,`employmentType`,`workMode`,`jobDescription`,`fitReason`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final JobPostingEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getTitle());
        statement.bindString(3, entity.getCompany());
        statement.bindString(4, entity.getLocation());
        statement.bindString(5, entity.getCategory());
        statement.bindString(6, entity.getSourcePlatform());
        statement.bindString(7, entity.getRetrievalStatus());
        statement.bindString(8, entity.getSalary());
        statement.bindString(9, entity.getExperienceRequired());
        statement.bindString(10, entity.getSeniority());
        statement.bindString(11, entity.getQualification());
        statement.bindString(12, entity.getBranchOfStudy());
        statement.bindString(13, entity.getDomain());
        statement.bindString(14, entity.getKeySkills());
        statement.bindString(15, entity.getEmploymentType());
        statement.bindString(16, entity.getWorkMode());
        statement.bindString(17, entity.getJobDescription());
        statement.bindString(18, entity.getFitReason());
      }
    };
    this.__insertionAdapterOfCourseProgrammeEntity = new EntityInsertionAdapter<CourseProgrammeEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `CourseProgrammeEntity` (`id`,`category`,`university`,`programme`,`duration`,`totalCredits`,`moduleCount`,`totalListedCredits`) VALUES (?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CourseProgrammeEntity entity) {
        statement.bindString(1, entity.getId());
        statement.bindString(2, entity.getCategory());
        statement.bindString(3, entity.getUniversity());
        statement.bindString(4, entity.getProgramme());
        statement.bindString(5, entity.getDuration());
        statement.bindString(6, entity.getTotalCredits());
        statement.bindString(7, entity.getModuleCount());
        statement.bindString(8, entity.getTotalListedCredits());
      }
    };
  }

  @Override
  public Object insertJobs(final List<JobPostingEntity> jobs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfJobPostingEntity.insert(jobs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertCourses(final List<CourseProgrammeEntity> courses,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfCourseProgrammeEntity.insert(courses);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object getJobCount(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM JobPostingEntity";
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
  public Flow<List<JobPostingEntity>> searchJobs(final String query, final String category) {
    final String _sql = "SELECT * FROM JobPostingEntity WHERE (? = '' OR title LIKE '%' || ? || '%' OR company LIKE '%' || ? || '%' OR keySkills LIKE '%' || ? || '%') AND (? = '' OR category = ?)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 6);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    _argIndex = 3;
    _statement.bindString(_argIndex, query);
    _argIndex = 4;
    _statement.bindString(_argIndex, query);
    _argIndex = 5;
    _statement.bindString(_argIndex, category);
    _argIndex = 6;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"JobPostingEntity"}, new Callable<List<JobPostingEntity>>() {
      @Override
      @NonNull
      public List<JobPostingEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourcePlatform = CursorUtil.getColumnIndexOrThrow(_cursor, "sourcePlatform");
          final int _cursorIndexOfRetrievalStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "retrievalStatus");
          final int _cursorIndexOfSalary = CursorUtil.getColumnIndexOrThrow(_cursor, "salary");
          final int _cursorIndexOfExperienceRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "experienceRequired");
          final int _cursorIndexOfSeniority = CursorUtil.getColumnIndexOrThrow(_cursor, "seniority");
          final int _cursorIndexOfQualification = CursorUtil.getColumnIndexOrThrow(_cursor, "qualification");
          final int _cursorIndexOfBranchOfStudy = CursorUtil.getColumnIndexOrThrow(_cursor, "branchOfStudy");
          final int _cursorIndexOfDomain = CursorUtil.getColumnIndexOrThrow(_cursor, "domain");
          final int _cursorIndexOfKeySkills = CursorUtil.getColumnIndexOrThrow(_cursor, "keySkills");
          final int _cursorIndexOfEmploymentType = CursorUtil.getColumnIndexOrThrow(_cursor, "employmentType");
          final int _cursorIndexOfWorkMode = CursorUtil.getColumnIndexOrThrow(_cursor, "workMode");
          final int _cursorIndexOfJobDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "jobDescription");
          final int _cursorIndexOfFitReason = CursorUtil.getColumnIndexOrThrow(_cursor, "fitReason");
          final List<JobPostingEntity> _result = new ArrayList<JobPostingEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final JobPostingEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCompany;
            _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourcePlatform;
            _tmpSourcePlatform = _cursor.getString(_cursorIndexOfSourcePlatform);
            final String _tmpRetrievalStatus;
            _tmpRetrievalStatus = _cursor.getString(_cursorIndexOfRetrievalStatus);
            final String _tmpSalary;
            _tmpSalary = _cursor.getString(_cursorIndexOfSalary);
            final String _tmpExperienceRequired;
            _tmpExperienceRequired = _cursor.getString(_cursorIndexOfExperienceRequired);
            final String _tmpSeniority;
            _tmpSeniority = _cursor.getString(_cursorIndexOfSeniority);
            final String _tmpQualification;
            _tmpQualification = _cursor.getString(_cursorIndexOfQualification);
            final String _tmpBranchOfStudy;
            _tmpBranchOfStudy = _cursor.getString(_cursorIndexOfBranchOfStudy);
            final String _tmpDomain;
            _tmpDomain = _cursor.getString(_cursorIndexOfDomain);
            final String _tmpKeySkills;
            _tmpKeySkills = _cursor.getString(_cursorIndexOfKeySkills);
            final String _tmpEmploymentType;
            _tmpEmploymentType = _cursor.getString(_cursorIndexOfEmploymentType);
            final String _tmpWorkMode;
            _tmpWorkMode = _cursor.getString(_cursorIndexOfWorkMode);
            final String _tmpJobDescription;
            _tmpJobDescription = _cursor.getString(_cursorIndexOfJobDescription);
            final String _tmpFitReason;
            _tmpFitReason = _cursor.getString(_cursorIndexOfFitReason);
            _item = new JobPostingEntity(_tmpId,_tmpTitle,_tmpCompany,_tmpLocation,_tmpCategory,_tmpSourcePlatform,_tmpRetrievalStatus,_tmpSalary,_tmpExperienceRequired,_tmpSeniority,_tmpQualification,_tmpBranchOfStudy,_tmpDomain,_tmpKeySkills,_tmpEmploymentType,_tmpWorkMode,_tmpJobDescription,_tmpFitReason);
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
  public Object getJobById(final String id,
      final Continuation<? super JobPostingEntity> $completion) {
    final String _sql = "SELECT * FROM JobPostingEntity WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<JobPostingEntity>() {
      @Override
      @Nullable
      public JobPostingEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfCompany = CursorUtil.getColumnIndexOrThrow(_cursor, "company");
          final int _cursorIndexOfLocation = CursorUtil.getColumnIndexOrThrow(_cursor, "location");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfSourcePlatform = CursorUtil.getColumnIndexOrThrow(_cursor, "sourcePlatform");
          final int _cursorIndexOfRetrievalStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "retrievalStatus");
          final int _cursorIndexOfSalary = CursorUtil.getColumnIndexOrThrow(_cursor, "salary");
          final int _cursorIndexOfExperienceRequired = CursorUtil.getColumnIndexOrThrow(_cursor, "experienceRequired");
          final int _cursorIndexOfSeniority = CursorUtil.getColumnIndexOrThrow(_cursor, "seniority");
          final int _cursorIndexOfQualification = CursorUtil.getColumnIndexOrThrow(_cursor, "qualification");
          final int _cursorIndexOfBranchOfStudy = CursorUtil.getColumnIndexOrThrow(_cursor, "branchOfStudy");
          final int _cursorIndexOfDomain = CursorUtil.getColumnIndexOrThrow(_cursor, "domain");
          final int _cursorIndexOfKeySkills = CursorUtil.getColumnIndexOrThrow(_cursor, "keySkills");
          final int _cursorIndexOfEmploymentType = CursorUtil.getColumnIndexOrThrow(_cursor, "employmentType");
          final int _cursorIndexOfWorkMode = CursorUtil.getColumnIndexOrThrow(_cursor, "workMode");
          final int _cursorIndexOfJobDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "jobDescription");
          final int _cursorIndexOfFitReason = CursorUtil.getColumnIndexOrThrow(_cursor, "fitReason");
          final JobPostingEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpCompany;
            _tmpCompany = _cursor.getString(_cursorIndexOfCompany);
            final String _tmpLocation;
            _tmpLocation = _cursor.getString(_cursorIndexOfLocation);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpSourcePlatform;
            _tmpSourcePlatform = _cursor.getString(_cursorIndexOfSourcePlatform);
            final String _tmpRetrievalStatus;
            _tmpRetrievalStatus = _cursor.getString(_cursorIndexOfRetrievalStatus);
            final String _tmpSalary;
            _tmpSalary = _cursor.getString(_cursorIndexOfSalary);
            final String _tmpExperienceRequired;
            _tmpExperienceRequired = _cursor.getString(_cursorIndexOfExperienceRequired);
            final String _tmpSeniority;
            _tmpSeniority = _cursor.getString(_cursorIndexOfSeniority);
            final String _tmpQualification;
            _tmpQualification = _cursor.getString(_cursorIndexOfQualification);
            final String _tmpBranchOfStudy;
            _tmpBranchOfStudy = _cursor.getString(_cursorIndexOfBranchOfStudy);
            final String _tmpDomain;
            _tmpDomain = _cursor.getString(_cursorIndexOfDomain);
            final String _tmpKeySkills;
            _tmpKeySkills = _cursor.getString(_cursorIndexOfKeySkills);
            final String _tmpEmploymentType;
            _tmpEmploymentType = _cursor.getString(_cursorIndexOfEmploymentType);
            final String _tmpWorkMode;
            _tmpWorkMode = _cursor.getString(_cursorIndexOfWorkMode);
            final String _tmpJobDescription;
            _tmpJobDescription = _cursor.getString(_cursorIndexOfJobDescription);
            final String _tmpFitReason;
            _tmpFitReason = _cursor.getString(_cursorIndexOfFitReason);
            _result = new JobPostingEntity(_tmpId,_tmpTitle,_tmpCompany,_tmpLocation,_tmpCategory,_tmpSourcePlatform,_tmpRetrievalStatus,_tmpSalary,_tmpExperienceRequired,_tmpSeniority,_tmpQualification,_tmpBranchOfStudy,_tmpDomain,_tmpKeySkills,_tmpEmploymentType,_tmpWorkMode,_tmpJobDescription,_tmpFitReason);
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
  public Flow<List<String>> getJobCategories() {
    final String _sql = "SELECT DISTINCT category FROM JobPostingEntity WHERE category != '' ORDER BY category ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"JobPostingEntity"}, new Callable<List<String>>() {
      @Override
      @NonNull
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            _item = _cursor.getString(0);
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
  public Flow<List<CourseProgrammeEntity>> searchCourses(final String query,
      final String category) {
    final String _sql = "SELECT * FROM CourseProgrammeEntity WHERE (? = '' OR programme LIKE '%' || ? || '%' OR university LIKE '%' || ? || '%') AND (? = '' OR category = ?)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 5);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    _argIndex = 3;
    _statement.bindString(_argIndex, query);
    _argIndex = 4;
    _statement.bindString(_argIndex, category);
    _argIndex = 5;
    _statement.bindString(_argIndex, category);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"CourseProgrammeEntity"}, new Callable<List<CourseProgrammeEntity>>() {
      @Override
      @NonNull
      public List<CourseProgrammeEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfUniversity = CursorUtil.getColumnIndexOrThrow(_cursor, "university");
          final int _cursorIndexOfProgramme = CursorUtil.getColumnIndexOrThrow(_cursor, "programme");
          final int _cursorIndexOfDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "duration");
          final int _cursorIndexOfTotalCredits = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCredits");
          final int _cursorIndexOfModuleCount = CursorUtil.getColumnIndexOrThrow(_cursor, "moduleCount");
          final int _cursorIndexOfTotalListedCredits = CursorUtil.getColumnIndexOrThrow(_cursor, "totalListedCredits");
          final List<CourseProgrammeEntity> _result = new ArrayList<CourseProgrammeEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final CourseProgrammeEntity _item;
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpUniversity;
            _tmpUniversity = _cursor.getString(_cursorIndexOfUniversity);
            final String _tmpProgramme;
            _tmpProgramme = _cursor.getString(_cursorIndexOfProgramme);
            final String _tmpDuration;
            _tmpDuration = _cursor.getString(_cursorIndexOfDuration);
            final String _tmpTotalCredits;
            _tmpTotalCredits = _cursor.getString(_cursorIndexOfTotalCredits);
            final String _tmpModuleCount;
            _tmpModuleCount = _cursor.getString(_cursorIndexOfModuleCount);
            final String _tmpTotalListedCredits;
            _tmpTotalListedCredits = _cursor.getString(_cursorIndexOfTotalListedCredits);
            _item = new CourseProgrammeEntity(_tmpId,_tmpCategory,_tmpUniversity,_tmpProgramme,_tmpDuration,_tmpTotalCredits,_tmpModuleCount,_tmpTotalListedCredits);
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
  public Object getCourseById(final String id,
      final Continuation<? super CourseProgrammeEntity> $completion) {
    final String _sql = "SELECT * FROM CourseProgrammeEntity WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CourseProgrammeEntity>() {
      @Override
      @Nullable
      public CourseProgrammeEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfCategory = CursorUtil.getColumnIndexOrThrow(_cursor, "category");
          final int _cursorIndexOfUniversity = CursorUtil.getColumnIndexOrThrow(_cursor, "university");
          final int _cursorIndexOfProgramme = CursorUtil.getColumnIndexOrThrow(_cursor, "programme");
          final int _cursorIndexOfDuration = CursorUtil.getColumnIndexOrThrow(_cursor, "duration");
          final int _cursorIndexOfTotalCredits = CursorUtil.getColumnIndexOrThrow(_cursor, "totalCredits");
          final int _cursorIndexOfModuleCount = CursorUtil.getColumnIndexOrThrow(_cursor, "moduleCount");
          final int _cursorIndexOfTotalListedCredits = CursorUtil.getColumnIndexOrThrow(_cursor, "totalListedCredits");
          final CourseProgrammeEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpId;
            _tmpId = _cursor.getString(_cursorIndexOfId);
            final String _tmpCategory;
            _tmpCategory = _cursor.getString(_cursorIndexOfCategory);
            final String _tmpUniversity;
            _tmpUniversity = _cursor.getString(_cursorIndexOfUniversity);
            final String _tmpProgramme;
            _tmpProgramme = _cursor.getString(_cursorIndexOfProgramme);
            final String _tmpDuration;
            _tmpDuration = _cursor.getString(_cursorIndexOfDuration);
            final String _tmpTotalCredits;
            _tmpTotalCredits = _cursor.getString(_cursorIndexOfTotalCredits);
            final String _tmpModuleCount;
            _tmpModuleCount = _cursor.getString(_cursorIndexOfModuleCount);
            final String _tmpTotalListedCredits;
            _tmpTotalListedCredits = _cursor.getString(_cursorIndexOfTotalListedCredits);
            _result = new CourseProgrammeEntity(_tmpId,_tmpCategory,_tmpUniversity,_tmpProgramme,_tmpDuration,_tmpTotalCredits,_tmpModuleCount,_tmpTotalListedCredits);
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
  public Flow<List<String>> getCourseCategories() {
    final String _sql = "SELECT DISTINCT category FROM CourseProgrammeEntity WHERE category != '' ORDER BY category ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"CourseProgrammeEntity"}, new Callable<List<String>>() {
      @Override
      @NonNull
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            _item = _cursor.getString(0);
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
