package com.educorp.career.roadmap

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        title = { Text("Personalized Career Roadmap", style = DesignTokens.typeSubtitle) },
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

@OptIn(ExperimentalLayoutApi::class)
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
      .padding(top = 16.dp, bottom = 16.dp),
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
        title = "Step 4: Career Roadmap"
      )

      // Hero Pathway Banner Card
      Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF103D35)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Surface(color = Color(0xFF285A50), shape = RoundedCornerShape(50)) {
            Text(
              "PERSONALIZED CAREER PATHWAY",
              Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              style = DesignTokens.typeCaptionBold,
              color = Color(0xFFD8EEE8)
            )
          }
          Text(careerTitle, style = DesignTokens.typeTitle, color = Color.White)
          Text(
            "Designed based on your demonstrated RIASEC traits (${result.riasecProfile.primaryCode}/${result.riasecProfile.secondaryCode}) and gameplay problem-solving evidence.",
            style = DesignTokens.typeBody,
            color = Color(0xFFD5E5DF)
          )
        }
      }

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
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              Box(
                Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
              ) {
                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
              }
              Text("AI Roadmap Summary", style = DesignTokens.typeSubtitle, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(4.dp))
            Text(roadmap.summary, style = DesignTokens.typeBody, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }

          roadmap.milestones.forEachIndexed { index, milestone ->
            Card(
              shape = DesignTokens.cornerCard,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                  ) {
                    Text(
                      text = "MILESTONE 0${index + 1}",
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                      style = DesignTokens.typeCaptionBold,
                      color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                  }

                  Text(
                    text = milestone.timeframe,
                    style = DesignTokens.typeCaptionBold,
                    color = MaterialTheme.colorScheme.primary
                  )
                }

                Text(milestone.phaseTitle, style = DesignTokens.typeSubtitle)

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                Text("Key Action Steps:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                  milestone.keyActions.forEach { act ->
                    Row(
                      verticalAlignment = Alignment.Top,
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp).padding(top = 2.dp)
                      )
                      Text(act, style = DesignTokens.typeBody)
                    }
                  }
                }

                if (milestone.recommendedCourses.isNotEmpty()) {
                  Spacer(Modifier.height(4.dp))
                  Text("Recommended Subjects & Courses:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    milestone.recommendedCourses.forEach { crs ->
                      SuggestionChip(
                        onClick = {},
                        label = { Text(crs, style = DesignTokens.typeCaption) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                          containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                      )
                    }
                  }
                }

                if (milestone.targetSkillFocus.isNotEmpty()) {
                  Spacer(Modifier.height(4.dp))
                  Text("Target Skill Focus:", style = DesignTokens.typeCaptionBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        Icon(Icons.Default.Route, contentDescription = null)
        Spacer(Modifier.width(8.dp))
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
        Icon(Icons.Default.Explore, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Explore career catalogue", style = DesignTokens.typeBodyBold)
      }
    }
  }
}
