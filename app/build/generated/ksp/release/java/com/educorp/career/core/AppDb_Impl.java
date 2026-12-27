package com.educorp.career.core;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.educorp.career.careers.CareerDao;
import com.educorp.career.careers.CareerDao_Impl;
import com.educorp.career.catalogue.CatalogueDao;
import com.educorp.career.catalogue.CatalogueDao_Impl;
import com.educorp.career.challenges.ChallengeDao;
import com.educorp.career.challenges.ChallengeDao_Impl;
import com.educorp.career.telemetry.TelemetryDao;
import com.educorp.career.telemetry.TelemetryDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDb_Impl extends AppDb {
  private volatile SessionDao _sessionDao;

  private volatile UserProfileDao _userProfileDao;

  private volatile ConsentDao _consentDao;

  private volatile CatalogueDao _catalogueDao;

  private volatile ChallengeDao _challengeDao;

  private volatile TelemetryDao _telemetryDao;

  private volatile CareerDao _careerDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(5) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `SessionEntity` (`id` TEXT NOT NULL, `state` TEXT NOT NULL, `resume` TEXT, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `UserProfileEntity` (`sessionId` TEXT NOT NULL, `name` TEXT NOT NULL, `stage` TEXT NOT NULL, `detail` TEXT NOT NULL, PRIMARY KEY(`sessionId`), FOREIGN KEY(`sessionId`) REFERENCES `SessionEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ConsentEntity` (`sessionId` TEXT NOT NULL, `version` TEXT NOT NULL, `acceptedAt` INTEGER NOT NULL, PRIMARY KEY(`sessionId`), FOREIGN KEY(`sessionId`) REFERENCES `SessionEntity`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE TABLE IF NOT EXISTS `JobPostingEntity` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `company` TEXT NOT NULL, `location` TEXT NOT NULL, `category` TEXT NOT NULL, `sourcePlatform` TEXT NOT NULL, `retrievalStatus` TEXT NOT NULL, `salary` TEXT NOT NULL, `experienceRequired` TEXT NOT NULL, `seniority` TEXT NOT NULL, `qualification` TEXT NOT NULL, `branchOfStudy` TEXT NOT NULL, `domain` TEXT NOT NULL, `keySkills` TEXT NOT NULL, `employmentType` TEXT NOT NULL, `workMode` TEXT NOT NULL, `jobDescription` TEXT NOT NULL, `fitReason` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `CourseProgrammeEntity` (`id` TEXT NOT NULL, `category` TEXT NOT NULL, `university` TEXT NOT NULL, `programme` TEXT NOT NULL, `duration` TEXT NOT NULL, `totalCredits` TEXT NOT NULL, `moduleCount` TEXT NOT NULL, `totalListedCredits` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ChallengeStateEntity` (`challengeId` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `status` TEXT NOT NULL, `elapsedSeconds` INTEGER NOT NULL, `remainingSeconds` INTEGER NOT NULL, `triggeredEventIds` TEXT NOT NULL, `stateJson` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`challengeId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `ChallengeActionLogEntity` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `challengeId` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `elapsedSeconds` INTEGER NOT NULL, `actionType` TEXT NOT NULL, `payloadJson` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `telemetry_events` (`eventId` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `challengeRunId` TEXT NOT NULL, `challengeId` TEXT NOT NULL, `challengeVersion` TEXT NOT NULL, `sequenceNumber` INTEGER NOT NULL, `eventType` TEXT NOT NULL, `elapsedMs` INTEGER NOT NULL, `timestamp` INTEGER NOT NULL, `payload` TEXT NOT NULL, `schemaVersion` INTEGER NOT NULL, PRIMARY KEY(`eventId`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `questionnaire_responses` (`id` TEXT NOT NULL, `sessionId` TEXT NOT NULL, `challengeId` TEXT NOT NULL, `challengeRunId` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, `strategyDescription` TEXT NOT NULL, `adaptReasoning` TEXT NOT NULL, `satisfactionRating` INTEGER NOT NULL, `schemaVersion` INTEGER NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `careers` (`id` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `domain` TEXT NOT NULL, `specialization` TEXT NOT NULL, `requiredSkillsJson` TEXT NOT NULL, `preferredSkillsJson` TEXT NOT NULL, `minEducationStage` TEXT NOT NULL, `qualificationPathway` TEXT NOT NULL, `typicalResponsibilities` TEXT NOT NULL, `careerProgression` TEXT NOT NULL, PRIMARY KEY(`id`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '60d6df3ff9c9d51a9f53d795538f0026')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `SessionEntity`");
        db.execSQL("DROP TABLE IF EXISTS `UserProfileEntity`");
        db.execSQL("DROP TABLE IF EXISTS `ConsentEntity`");
        db.execSQL("DROP TABLE IF EXISTS `JobPostingEntity`");
        db.execSQL("DROP TABLE IF EXISTS `CourseProgrammeEntity`");
        db.execSQL("DROP TABLE IF EXISTS `ChallengeStateEntity`");
        db.execSQL("DROP TABLE IF EXISTS `ChallengeActionLogEntity`");
        db.execSQL("DROP TABLE IF EXISTS `telemetry_events`");
        db.execSQL("DROP TABLE IF EXISTS `questionnaire_responses`");
        db.execSQL("DROP TABLE IF EXISTS `careers`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsSessionEntity = new HashMap<String, TableInfo.Column>(4);
        _columnsSessionEntity.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSessionEntity.put("state", new TableInfo.Column("state", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSessionEntity.put("resume", new TableInfo.Column("resume", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSessionEntity.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSessionEntity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSessionEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSessionEntity = new TableInfo("SessionEntity", _columnsSessionEntity, _foreignKeysSessionEntity, _indicesSessionEntity);
        final TableInfo _existingSessionEntity = TableInfo.read(db, "SessionEntity");
        if (!_infoSessionEntity.equals(_existingSessionEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "SessionEntity(com.educorp.career.core.SessionEntity).\n"
                  + " Expected:\n" + _infoSessionEntity + "\n"
                  + " Found:\n" + _existingSessionEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsUserProfileEntity = new HashMap<String, TableInfo.Column>(4);
        _columnsUserProfileEntity.put("sessionId", new TableInfo.Column("sessionId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfileEntity.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfileEntity.put("stage", new TableInfo.Column("stage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsUserProfileEntity.put("detail", new TableInfo.Column("detail", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysUserProfileEntity = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysUserProfileEntity.add(new TableInfo.ForeignKey("SessionEntity", "CASCADE", "NO ACTION", Arrays.asList("sessionId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesUserProfileEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoUserProfileEntity = new TableInfo("UserProfileEntity", _columnsUserProfileEntity, _foreignKeysUserProfileEntity, _indicesUserProfileEntity);
        final TableInfo _existingUserProfileEntity = TableInfo.read(db, "UserProfileEntity");
        if (!_infoUserProfileEntity.equals(_existingUserProfileEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "UserProfileEntity(com.educorp.career.core.UserProfileEntity).\n"
                  + " Expected:\n" + _infoUserProfileEntity + "\n"
                  + " Found:\n" + _existingUserProfileEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsConsentEntity = new HashMap<String, TableInfo.Column>(3);
        _columnsConsentEntity.put("sessionId", new TableInfo.Column("sessionId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsentEntity.put("version", new TableInfo.Column("version", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsConsentEntity.put("acceptedAt", new TableInfo.Column("acceptedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysConsentEntity = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysConsentEntity.add(new TableInfo.ForeignKey("SessionEntity", "CASCADE", "NO ACTION", Arrays.asList("sessionId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesConsentEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoConsentEntity = new TableInfo("ConsentEntity", _columnsConsentEntity, _foreignKeysConsentEntity, _indicesConsentEntity);
        final TableInfo _existingConsentEntity = TableInfo.read(db, "ConsentEntity");
        if (!_infoConsentEntity.equals(_existingConsentEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "ConsentEntity(com.educorp.career.core.ConsentEntity).\n"
                  + " Expected:\n" + _infoConsentEntity + "\n"
                  + " Found:\n" + _existingConsentEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsJobPostingEntity = new HashMap<String, TableInfo.Column>(18);
        _columnsJobPostingEntity.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("company", new TableInfo.Column("company", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("location", new TableInfo.Column("location", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("sourcePlatform", new TableInfo.Column("sourcePlatform", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("retrievalStatus", new TableInfo.Column("retrievalStatus", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("salary", new TableInfo.Column("salary", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("experienceRequired", new TableInfo.Column("experienceRequired", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("seniority", new TableInfo.Column("seniority", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("qualification", new TableInfo.Column("qualification", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("branchOfStudy", new TableInfo.Column("branchOfStudy", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("domain", new TableInfo.Column("domain", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("keySkills", new TableInfo.Column("keySkills", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("employmentType", new TableInfo.Column("employmentType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("workMode", new TableInfo.Column("workMode", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("jobDescription", new TableInfo.Column("jobDescription", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsJobPostingEntity.put("fitReason", new TableInfo.Column("fitReason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysJobPostingEntity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesJobPostingEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoJobPostingEntity = new TableInfo("JobPostingEntity", _columnsJobPostingEntity, _foreignKeysJobPostingEntity, _indicesJobPostingEntity);
        final TableInfo _existingJobPostingEntity = TableInfo.read(db, "JobPostingEntity");
        if (!_infoJobPostingEntity.equals(_existingJobPostingEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "JobPostingEntity(com.educorp.career.catalogue.JobPostingEntity).\n"
                  + " Expected:\n" + _infoJobPostingEntity + "\n"
                  + " Found:\n" + _existingJobPostingEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsCourseProgrammeEntity = new HashMap<String, TableInfo.Column>(8);
        _columnsCourseProgrammeEntity.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCourseProgrammeEntity.put("category", new TableInfo.Column("category", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCourseProgrammeEntity.put("university", new TableInfo.Column("university", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCourseProgrammeEntity.put("programme", new TableInfo.Column("programme", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCourseProgrammeEntity.put("duration", new TableInfo.Column("duration", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCourseProgrammeEntity.put("totalCredits", new TableInfo.Column("totalCredits", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCourseProgrammeEntity.put("moduleCount", new TableInfo.Column("moduleCount", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCourseProgrammeEntity.put("totalListedCredits", new TableInfo.Column("totalListedCredits", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCourseProgrammeEntity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCourseProgrammeEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCourseProgrammeEntity = new TableInfo("CourseProgrammeEntity", _columnsCourseProgrammeEntity, _foreignKeysCourseProgrammeEntity, _indicesCourseProgrammeEntity);
        final TableInfo _existingCourseProgrammeEntity = TableInfo.read(db, "CourseProgrammeEntity");
        if (!_infoCourseProgrammeEntity.equals(_existingCourseProgrammeEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "CourseProgrammeEntity(com.educorp.career.catalogue.CourseProgrammeEntity).\n"
                  + " Expected:\n" + _infoCourseProgrammeEntity + "\n"
                  + " Found:\n" + _existingCourseProgrammeEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsChallengeStateEntity = new HashMap<String, TableInfo.Column>(8);
        _columnsChallengeStateEntity.put("challengeId", new TableInfo.Column("challengeId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeStateEntity.put("sessionId", new TableInfo.Column("sessionId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeStateEntity.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeStateEntity.put("elapsedSeconds", new TableInfo.Column("elapsedSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeStateEntity.put("remainingSeconds", new TableInfo.Column("remainingSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeStateEntity.put("triggeredEventIds", new TableInfo.Column("triggeredEventIds", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeStateEntity.put("stateJson", new TableInfo.Column("stateJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeStateEntity.put("updatedAt", new TableInfo.Column("updatedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysChallengeStateEntity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesChallengeStateEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoChallengeStateEntity = new TableInfo("ChallengeStateEntity", _columnsChallengeStateEntity, _foreignKeysChallengeStateEntity, _indicesChallengeStateEntity);
        final TableInfo _existingChallengeStateEntity = TableInfo.read(db, "ChallengeStateEntity");
        if (!_infoChallengeStateEntity.equals(_existingChallengeStateEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "ChallengeStateEntity(com.educorp.career.challenges.ChallengeStateEntity).\n"
                  + " Expected:\n" + _infoChallengeStateEntity + "\n"
                  + " Found:\n" + _existingChallengeStateEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsChallengeActionLogEntity = new HashMap<String, TableInfo.Column>(7);
        _columnsChallengeActionLogEntity.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeActionLogEntity.put("challengeId", new TableInfo.Column("challengeId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeActionLogEntity.put("sessionId", new TableInfo.Column("sessionId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeActionLogEntity.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeActionLogEntity.put("elapsedSeconds", new TableInfo.Column("elapsedSeconds", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeActionLogEntity.put("actionType", new TableInfo.Column("actionType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsChallengeActionLogEntity.put("payloadJson", new TableInfo.Column("payloadJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysChallengeActionLogEntity = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesChallengeActionLogEntity = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoChallengeActionLogEntity = new TableInfo("ChallengeActionLogEntity", _columnsChallengeActionLogEntity, _foreignKeysChallengeActionLogEntity, _indicesChallengeActionLogEntity);
        final TableInfo _existingChallengeActionLogEntity = TableInfo.read(db, "ChallengeActionLogEntity");
        if (!_infoChallengeActionLogEntity.equals(_existingChallengeActionLogEntity)) {
          return new RoomOpenHelper.ValidationResult(false, "ChallengeActionLogEntity(com.educorp.career.challenges.ChallengeActionLogEntity).\n"
                  + " Expected:\n" + _infoChallengeActionLogEntity + "\n"
                  + " Found:\n" + _existingChallengeActionLogEntity);
        }
        final HashMap<String, TableInfo.Column> _columnsTelemetryEvents = new HashMap<String, TableInfo.Column>(11);
        _columnsTelemetryEvents.put("eventId", new TableInfo.Column("eventId", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("sessionId", new TableInfo.Column("sessionId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("challengeRunId", new TableInfo.Column("challengeRunId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("challengeId", new TableInfo.Column("challengeId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("challengeVersion", new TableInfo.Column("challengeVersion", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("sequenceNumber", new TableInfo.Column("sequenceNumber", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("eventType", new TableInfo.Column("eventType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("elapsedMs", new TableInfo.Column("elapsedMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("payload", new TableInfo.Column("payload", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsTelemetryEvents.put("schemaVersion", new TableInfo.Column("schemaVersion", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysTelemetryEvents = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesTelemetryEvents = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoTelemetryEvents = new TableInfo("telemetry_events", _columnsTelemetryEvents, _foreignKeysTelemetryEvents, _indicesTelemetryEvents);
        final TableInfo _existingTelemetryEvents = TableInfo.read(db, "telemetry_events");
        if (!_infoTelemetryEvents.equals(_existingTelemetryEvents)) {
          return new RoomOpenHelper.ValidationResult(false, "telemetry_events(com.educorp.career.telemetry.TelemetryEventEntity).\n"
                  + " Expected:\n" + _infoTelemetryEvents + "\n"
                  + " Found:\n" + _existingTelemetryEvents);
        }
        final HashMap<String, TableInfo.Column> _columnsQuestionnaireResponses = new HashMap<String, TableInfo.Column>(9);
        _columnsQuestionnaireResponses.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("sessionId", new TableInfo.Column("sessionId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("challengeId", new TableInfo.Column("challengeId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("challengeRunId", new TableInfo.Column("challengeRunId", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("strategyDescription", new TableInfo.Column("strategyDescription", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("adaptReasoning", new TableInfo.Column("adaptReasoning", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("satisfactionRating", new TableInfo.Column("satisfactionRating", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsQuestionnaireResponses.put("schemaVersion", new TableInfo.Column("schemaVersion", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysQuestionnaireResponses = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesQuestionnaireResponses = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoQuestionnaireResponses = new TableInfo("questionnaire_responses", _columnsQuestionnaireResponses, _foreignKeysQuestionnaireResponses, _indicesQuestionnaireResponses);
        final TableInfo _existingQuestionnaireResponses = TableInfo.read(db, "questionnaire_responses");
        if (!_infoQuestionnaireResponses.equals(_existingQuestionnaireResponses)) {
          return new RoomOpenHelper.ValidationResult(false, "questionnaire_responses(com.educorp.career.telemetry.QuestionnaireResponseEntity).\n"
                  + " Expected:\n" + _infoQuestionnaireResponses + "\n"
                  + " Found:\n" + _existingQuestionnaireResponses);
        }
        final HashMap<String, TableInfo.Column> _columnsCareers = new HashMap<String, TableInfo.Column>(11);
        _columnsCareers.put("id", new TableInfo.Column("id", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("domain", new TableInfo.Column("domain", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("specialization", new TableInfo.Column("specialization", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("requiredSkillsJson", new TableInfo.Column("requiredSkillsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("preferredSkillsJson", new TableInfo.Column("preferredSkillsJson", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("minEducationStage", new TableInfo.Column("minEducationStage", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("qualificationPathway", new TableInfo.Column("qualificationPathway", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("typicalResponsibilities", new TableInfo.Column("typicalResponsibilities", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCareers.put("careerProgression", new TableInfo.Column("careerProgression", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCareers = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCareers = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoCareers = new TableInfo("careers", _columnsCareers, _foreignKeysCareers, _indicesCareers);
        final TableInfo _existingCareers = TableInfo.read(db, "careers");
        if (!_infoCareers.equals(_existingCareers)) {
          return new RoomOpenHelper.ValidationResult(false, "careers(com.educorp.career.careers.CareerEntity).\n"
                  + " Expected:\n" + _infoCareers + "\n"
                  + " Found:\n" + _existingCareers);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "60d6df3ff9c9d51a9f53d795538f0026", "eb61f8b30d8d4d6616fa2543c260fe40");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "SessionEntity","UserProfileEntity","ConsentEntity","JobPostingEntity","CourseProgrammeEntity","ChallengeStateEntity","ChallengeActionLogEntity","telemetry_events","questionnaire_responses","careers");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `SessionEntity`");
      _db.execSQL("DELETE FROM `UserProfileEntity`");
      _db.execSQL("DELETE FROM `ConsentEntity`");
      _db.execSQL("DELETE FROM `JobPostingEntity`");
      _db.execSQL("DELETE FROM `CourseProgrammeEntity`");
      _db.execSQL("DELETE FROM `ChallengeStateEntity`");
      _db.execSQL("DELETE FROM `ChallengeActionLogEntity`");
      _db.execSQL("DELETE FROM `telemetry_events`");
      _db.execSQL("DELETE FROM `questionnaire_responses`");
      _db.execSQL("DELETE FROM `careers`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(SessionDao.class, SessionDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(UserProfileDao.class, UserProfileDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ConsentDao.class, ConsentDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CatalogueDao.class, CatalogueDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(ChallengeDao.class, ChallengeDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(TelemetryDao.class, TelemetryDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(CareerDao.class, CareerDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public SessionDao sessionDao() {
    if (_sessionDao != null) {
      return _sessionDao;
    } else {
      synchronized(this) {
        if(_sessionDao == null) {
          _sessionDao = new SessionDao_Impl(this);
        }
        return _sessionDao;
      }
    }
  }

  @Override
  public UserProfileDao userProfileDao() {
    if (_userProfileDao != null) {
      return _userProfileDao;
    } else {
      synchronized(this) {
        if(_userProfileDao == null) {
          _userProfileDao = new UserProfileDao_Impl(this);
        }
        return _userProfileDao;
      }
    }
  }

  @Override
  public ConsentDao consentDao() {
    if (_consentDao != null) {
      return _consentDao;
    } else {
      synchronized(this) {
        if(_consentDao == null) {
          _consentDao = new ConsentDao_Impl(this);
        }
        return _consentDao;
      }
    }
  }

  @Override
  public CatalogueDao catalogueDao() {
    if (_catalogueDao != null) {
      return _catalogueDao;
    } else {
      synchronized(this) {
        if(_catalogueDao == null) {
          _catalogueDao = new CatalogueDao_Impl(this);
        }
        return _catalogueDao;
      }
    }
  }

  @Override
  public ChallengeDao challengeDao() {
    if (_challengeDao != null) {
      return _challengeDao;
    } else {
      synchronized(this) {
        if(_challengeDao == null) {
          _challengeDao = new ChallengeDao_Impl(this);
        }
        return _challengeDao;
      }
    }
  }

  @Override
  public TelemetryDao telemetryDao() {
    if (_telemetryDao != null) {
      return _telemetryDao;
    } else {
      synchronized(this) {
        if(_telemetryDao == null) {
          _telemetryDao = new TelemetryDao_Impl(this);
        }
        return _telemetryDao;
      }
    }
  }

  @Override
  public CareerDao careerDao() {
    if (_careerDao != null) {
      return _careerDao;
    } else {
      synchronized(this) {
        if(_careerDao == null) {
          _careerDao = new CareerDao_Impl(this);
        }
        return _careerDao;
      }
    }
  }
}
