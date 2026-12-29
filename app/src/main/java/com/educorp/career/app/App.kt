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
        single { get<AppDb>().aiInsightDao() }
        single { KeystoreManager(androidContext()) }
        single<NemotronAiService> { NemotronAiServiceImpl(get(), get(), get()) }
        single { CatalogueInitializer(androidContext(), get()) }
        single { CareerInitializer(androidContext(), get()) }
        single { CatalogueRepository(get(), get()) }
        single { ChallengeRepository(androidContext(), get()) }
        single { TelemetryRepository(get()) }
        single { AssessmentRepository(get(), get(), get(), get(), get(), get()) }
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
      val isDark = isSystemInDarkTheme()
      val colors = if (isDark) {
        darkColorScheme(
          primary = Color(0xFF2DD4BF),
          onPrimary = Color(0xFF0F172A),
          primaryContainer = Color(0xFF134E4A),
          onPrimaryContainer = Color(0xFFCCFBF1),
          secondary = Color(0xFF38BDF8),
          onSecondary = Color(0xFF0F172A),
          secondaryContainer = Color(0xFF0369A1),
          onSecondaryContainer = Color(0xFFE0F2FE),
          background = Color(0xFF0F172A),
          onBackground = Color(0xFFF8FAFC),
          surface = Color(0xFF1E293B),
          onSurface = Color(0xFFF8FAFC),
          surfaceVariant = Color(0xFF334155),
          onSurfaceVariant = Color(0xFFCBD5E1),
          outline = Color(0xFF475569)
        )
      } else {
        lightColorScheme(
          primary = Color(0xFF0D9488),
          onPrimary = Color(0xFFFFFFFF),
          primaryContainer = Color(0xFFCCFBF1),
          onPrimaryContainer = Color(0xFF134E4A),
          secondary = Color(0xFF0284C7),
          onSecondary = Color(0xFFFFFFFF),
          secondaryContainer = Color(0xFFE0F2FE),
          onSecondaryContainer = Color(0xFF075985),
          background = Color(0xFFF8FAFC),
          onBackground = Color(0xFF0F172A),
          surface = Color(0xFFFFFFFF),
          onSurface = Color(0xFF0F172A),
          surfaceVariant = Color(0xFFF1F5F9),
          onSurfaceVariant = Color(0xFF334155),
          outline = Color(0xFFE2E8F0)
        )
      }
      MaterialTheme(colors) { Surface(color = colors.background) { AppNav() } }
    }
  }
}
