package com.educorp.career.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
      // Career Tariq Header
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
          Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.primary),
          contentAlignment = Alignment.Center
        ) {
          Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
        }
        Column {
          Text("CAREER TARIQ", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.primary)
          Text("Find your direction", style = DesignTokens.typeCaption, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      // Hero Compass Card from uiux branch
      Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF103D35)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Surface(color = Color(0xFF285A50), shape = RoundedCornerShape(50)) {
            Text(
              "YOUR CAREER COMPASS",
              Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              style = DesignTokens.typeCaptionBold,
              color = Color(0xFFD8EEE8)
            )
          }
          Text("A future that fits you.", style = DesignTokens.typeTitle, color = Color.White)
          Text(
            "Discover your strengths, explore real career paths, and take your next step with confidence.",
            style = DesignTokens.typeBody,
            color = Color(0xFFD5E5DF)
          )
          Button(
            onClick = { onNavigateTo("catalogue") },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF0CF84), contentColor = Color(0xFF352508)),
            shape = DesignTokens.cornerButton
          ) {
            Text("Explore careers", style = DesignTokens.typeBodyBold)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.Explore, contentDescription = null)
          }
        }
      }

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
