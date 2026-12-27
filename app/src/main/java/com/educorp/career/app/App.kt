package com.educorp.career.app

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Color
import androidx.room.Room
import com.educorp.career.ai.AiSettingsViewModel
import com.educorp.career.ai.KeystoreManager
import com.educorp.career.ai.NemotronAiService
import com.educorp.career.ai.NemotronAiServiceImpl
import com.educorp.career.assessment.AssessmentRepository
import com.educorp.career.assessment.AssessmentViewModel
import com.educorp.career.careers.CareerInitializer
import com.educorp.career.catalogue.CatalogueInitializer
import com.educorp.career.catalogue.CatalogueRepository
import com.educorp.career.catalogue.CatalogueViewModel
import com.educorp.career.challenges.ChallengeRepository
import com.educorp.career.challenges.ChallengeViewModel
import com.educorp.career.core.AppDb
import com.educorp.career.onboarding.*
import com.educorp.career.telemetry.QuestionnaireViewModel
import com.educorp.career.telemetry.TelemetryRepository
import com.educorp.career.telemetry.TelemetryViewerViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

class CareerApp : Application() {
  override fun onCreate() {
    super.onCreate()
    startKoin {
      androidContext(this@CareerApp)
      modules(module {
        single { Room.databaseBuilder(androidContext(), AppDb::class.java, "career.db").fallbackToDestructiveMigration().build() }
        single { get<AppDb>().catalogueDao() }
        single { get<AppDb>().challengeDao() }
        single { get<AppDb>().telemetryDao() }
        single { get<AppDb>().userProfileDao() }
        single { get<AppDb>().careerDao() }
        single { KeystoreManager(androidContext()) }
        single<NemotronAiService> { NemotronAiServiceImpl(get(), get(), get()) }
        single { CatalogueInitializer(androidContext(), get()) }
        single { CareerInitializer(androidContext(), get()) }
        single { CatalogueRepository(get(), get()) }
        single { ChallengeRepository(androidContext(), get()) }
        single { TelemetryRepository(get()) }
        single { AssessmentRepository(get(), get(), get(), get()) }
        single { SessionRepository(get()) }
        viewModelOf(::SessionViewModel)
        viewModelOf(::CatalogueViewModel)
        viewModelOf(::ChallengeViewModel)
        viewModelOf(::QuestionnaireViewModel)
        viewModelOf(::TelemetryViewerViewModel)
        viewModelOf(::AssessmentViewModel)
        viewModelOf(::AiSettingsViewModel)
      })
    }
  }
}

class MainActivity : ComponentActivity() {
  override fun onCreate(b: Bundle?) {
    super.onCreate(b)
    setContent {
      val colors = if (isSystemInDarkTheme()) darkColorScheme(primary = Color(0xFF8FD3C1))
        else lightColorScheme(primary = Color(0xFF12665A))
      MaterialTheme(colors) { Surface { AppNav() } }
    }
  }
}
