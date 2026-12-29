package com.educorp.career.app

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.educorp.career.core.SessionEntity
import com.educorp.career.core.Stage
import com.educorp.career.onboarding.SessionViewModel
import com.educorp.career.ui.components.*

@Composable
fun HomeScreen(
  session: SessionEntity?,
  vm: SessionViewModel,
  onStartFirstChallenge: () -> Unit,
  onNavigateTo: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val savedProfile by vm.userProfile.collectAsStateWithLifecycle()
  val courseOptions by vm.courseOptions.collectAsStateWithLifecycle()
  val jobOptions by vm.jobOptions.collectAsStateWithLifecycle()

  var name by rememberSaveable { mutableStateOf("") }
  var detail by rememberSaveable { mutableStateOf("Grade 8") }
  var stage by rememberSaveable { mutableStateOf(Stage.SCHOOL) }
  val grades = remember { listOf("KG 1", "KG 2") + (1..12).map { "Grade $it" } }

  LaunchedEffect(savedProfile) {
    savedProfile?.let {
      if (name.isBlank()) name = it.name
      stage = it.stage
      if (it.detail.isNotBlank()) detail = it.detail
    }
  }

  LaunchedEffect(stage) {
    if (savedProfile?.stage != stage) {
      detail = when (stage) {
        Stage.SCHOOL -> "Grade 8"
        Stage.UNIVERSITY -> courseOptions.firstOrNull() ?: "B.Sc Computer Science"
        Stage.PROFESSIONAL -> jobOptions.firstOrNull() ?: "Software Engineer"
      }
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp)
      .padding(top = 24.dp, bottom = 16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      StepHeader(
        stepNumber = 0,
        title = "Discover what you enjoy"
      )

      Text(
        text = "There are no wrong answers. Complete three short interactive challenges to discover your natural problem-solving strengths.",
        style = DesignTokens.typeBody,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )

      // Student Onboarding Profile Card (Searchable & Editable Dropdowns)
      InfoCard {
        Text("Student Onboarding Profile", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          modifier = Modifier.fillMaxWidth(),
          label = { Text("Name") },
          placeholder = { Text("Enter your name") }
        )

        Spacer(Modifier.height(4.dp))
        Text("Education Level:", style = DesignTokens.typeCaptionBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Stage.entries.forEach { stg ->
            FilterChip(
              selected = stage == stg,
              onClick = { stage = stg },
              label = { Text(stg.label, style = DesignTokens.typeCaptionBold) }
            )
          }
        }

        Spacer(Modifier.height(4.dp))

        when (stage) {
          Stage.SCHOOL -> {
            SearchableDropdown(
              value = detail,
              onValueChange = { detail = it },
              label = "Class or Grade",
              options = grades,
              placeholder = "Type or select grade..."
            )
          }
          Stage.UNIVERSITY -> {
            SearchableDropdown(
              value = detail,
              onValueChange = { detail = it },
              label = "University Course / Degree",
              options = courseOptions,
              placeholder = "Type to search courses (e.g. Computer Science)..."
            )
          }
          Stage.PROFESSIONAL -> {
            SearchableDropdown(
              value = detail,
              onValueChange = { detail = it },
              label = "Professional Job / Occupation",
              options = jobOptions,
              placeholder = "Type to search jobs (e.g. Software Engineer)..."
            )
          }
        }
      }

      // Three Challenge Preview Cards as per Spec
      InfoCard(onClick = onStartFirstChallenge) {
        Text("Design a park", style = DesignTokens.typeSubtitle)
        Text("Space and safety · 3 min", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      InfoCard(onClick = onStartFirstChallenge) {
        Text("Plan a budget", style = DesignTokens.typeSubtitle)
        Text("Priorities and trade-offs · 3 min", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      InfoCard(onClick = onStartFirstChallenge) {
        Text("Emergency dispatch", style = DesignTokens.typeSubtitle)
        Text("Decisions under pressure · 3 min", style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    // Pinned Primary CTA Button
    Button(
      onClick = {
        if (name.isNotBlank()) {
          vm.create(name, stage, detail)
        }
        onStartFirstChallenge()
      },
      enabled = name.isNotBlank() || savedProfile != null,
      shape = DesignTokens.cornerButton,
      colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary
      ),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = DesignTokens.minTouchTarget)
    ) {
      Text("Start first challenge", style = DesignTokens.typeBodyBold)
    }
  }
}
