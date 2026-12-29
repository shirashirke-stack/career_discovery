package com.educorp.career.roadmap

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.educorp.career.ai.DynamicRoadmapResponse
import com.educorp.career.ai.NemotronAiService
import com.educorp.career.assessment.AssessmentResult
import com.educorp.career.assessment.AssessmentUiState
import com.educorp.career.assessment.AssessmentViewModel
import com.educorp.career.ui.components.*
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoadmapScreen(
  sessionId: String,
  onNavigateBack: () -> Unit,
  onOpenCatalogue: () -> Unit,
  viewModel: AssessmentViewModel = koinViewModel(),
  aiService: NemotronAiService = koinInject()
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  var isSaved by remember { mutableStateOf(false) }

  LaunchedEffect(sessionId) {
    viewModel.loadAssessment(sessionId)
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = { Text("Personalized Career Roadmap") },
        navigationIcon = {
          IconButton(onClick = onNavigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { padding ->
    Box(Modifier.padding(padding).fillMaxSize()) {
      when (val s = uiState) {
        AssessmentUiState.Loading -> {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
              Text("Building dynamic AI career roadmap...", style = DesignTokens.typeBody)
            }
          }
        }
        is AssessmentUiState.Error -> {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(s.message, color = MaterialTheme.colorScheme.error)
          }
        }
        is AssessmentUiState.Success -> {
          RoadmapContentView(
            result = s.result,
            aiService = aiService,
            isSaved = isSaved,
            onSaveRoadmap = { isSaved = true },
            onOpenCatalogue = onOpenCatalogue
          )
        }
      }
    }
  }
}

@Composable
private fun RoadmapContentView(
  result: AssessmentResult,
  aiService: NemotronAiService,
  isSaved: Boolean,
  onSaveRoadmap: () -> Unit,
  onOpenCatalogue: () -> Unit
) {
  val careerTitle = result.careerHypotheses.firstOrNull()?.title ?: "Engineering & System Design"
  var dynamicRoadmap by remember { mutableStateOf<DynamicRoadmapResponse?>(null) }
  var isLoadingAi by remember { mutableStateOf(true) }

  LaunchedEffect(careerTitle) {
    isLoadingAi = true
    val topTraits = result.skillScores.take(3).map { it.skillName }
    val res = aiService.generateDynamicRoadmap("Student Assessment Profile", careerTitle, topTraits).getOrNull()
    dynamicRoadmap = res
    isLoadingAi = false
  }

  Column(
    modifier = Modifier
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
        stepNumber = 4,
        title = "Pathway to $careerTitle"
      )

      if (isLoadingAi) {
        InfoCard {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp)
          ) {
            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            Text("Generating dynamic milestone timeline with NVIDIA AI...", style = DesignTokens.typeBody)
          }
        }
      } else {
        val roadmap = dynamicRoadmap
        if (roadmap != null) {
          InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              Text("AI Roadmap Summary", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(4.dp))
            Text(roadmap.summary, style = DesignTokens.typeBody)
          }

          roadmap.milestones.forEach { milestone ->
            InfoCard {
              Text(milestone.phaseTitle, style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
              Text("Timeframe: ${milestone.timeframe}", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(Modifier.height(6.dp))

              Text("Key Action Steps:", style = DesignTokens.typeCaptionBold)
              milestone.keyActions.forEach { act ->
                Text("• $act", style = DesignTokens.typeBody)
              }

              if (milestone.recommendedCourses.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text("Recommended Subjects & Courses:", style = DesignTokens.typeCaptionBold)
                Text(milestone.recommendedCourses.joinToString(", "), style = DesignTokens.typeBody)
              }

              if (milestone.targetSkillFocus.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  milestone.targetSkillFocus.forEach { skill ->
                    EvidenceLabel(evidenceText = skill)
                  }
                }
              }
            }
          }
        }
      }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Button(
        onClick = onSaveRoadmap,
        shape = DesignTokens.cornerButton,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = DesignTokens.minTouchTarget)
      ) {
        Text(if (isSaved) "Roadmap saved ✓" else "Save roadmap", style = DesignTokens.typeBodyBold)
      }

      OutlinedButton(
        onClick = onOpenCatalogue,
        shape = DesignTokens.cornerButton,
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = DesignTokens.minTouchTarget)
      ) {
        Text("Explore another area", style = DesignTokens.typeBodyBold)
      }
    }
  }
}
