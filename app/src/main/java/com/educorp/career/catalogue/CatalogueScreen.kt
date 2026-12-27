package com.educorp.career.catalogue

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogueScreen(
  onNavigateBack: () -> Unit,
  viewModel: CatalogueViewModel = koinViewModel()
) {
  val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
  val selectedJobDetail by viewModel.selectedJobDetail.collectAsStateWithLifecycle()
  val selectedCourseDetail by viewModel.selectedCourseDetail.collectAsStateWithLifecycle()

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            if (selectedJobDetail != null || selectedCourseDetail != null) "Detail View"
            else "Career & Course Catalogue"
          )
        },
        navigationIcon = {
          IconButton(onClick = {
            if (selectedJobDetail != null) {
              viewModel.selectJob(null)
            } else if (selectedCourseDetail != null) {
              viewModel.selectCourse(null)
            } else {
              onNavigateBack()
            }
          }) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        }
      )
    }
  ) { padding ->
    Box(Modifier.padding(padding).fillMaxSize()) {
      when {
        selectedJobDetail != null -> JobDetailView(selectedJobDetail!!) { viewModel.selectJob(null) }
        selectedCourseDetail != null -> CourseDetailView(selectedCourseDetail!!) { viewModel.selectCourse(null) }
        else -> MainCatalogueView(selectedTab, viewModel)
      }
    }
  }
}

@Composable
private fun MainCatalogueView(
  selectedTab: CatalogueTab,
  viewModel: CatalogueViewModel
) {
  Column(Modifier.fillMaxSize()) {
    TabRow(selectedTabIndex = selectedTab.ordinal) {
      Tab(
        selected = selectedTab == CatalogueTab.JOBS,
        onClick = { viewModel.selectedTab.value = CatalogueTab.JOBS },
        text = { Text("Jobs & Occupations (79)") }
      )
      Tab(
        selected = selectedTab == CatalogueTab.COURSES,
        onClick = { viewModel.selectedTab.value = CatalogueTab.COURSES },
        text = { Text("UAE Courses (60)") }
      )
    }

    when (selectedTab) {
      CatalogueTab.JOBS -> JobsTabContent(viewModel)
      CatalogueTab.COURSES -> CoursesTabContent(viewModel)
    }
  }
}

@Composable
private fun JobsTabContent(viewModel: CatalogueViewModel) {
  val query by viewModel.jobQuery.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedJobCategory.collectAsStateWithLifecycle()
  val categories by viewModel.jobCategories.collectAsStateWithLifecycle()
  val jobs by viewModel.jobsList.collectAsStateWithLifecycle()

  Column(Modifier.fillMaxSize()) {
    OutlinedTextField(
      value = query,
      onValueChange = { viewModel.jobQuery.value = it },
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      placeholder = { Text("Search by title, company, skills...") },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
      trailingIcon = {
        if (query.isNotEmpty()) {
          IconButton(onClick = { viewModel.jobQuery.value = "" }) {
            Icon(Icons.Default.Close, contentDescription = "Clear")
          }
        }
      },
      singleLine = true
    )

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      item {
        FilterChip(
          selected = selectedCategory.isEmpty(),
          onClick = { viewModel.selectedJobCategory.value = "" },
          label = { Text("All Categories") }
        )
      }
      items(categories) { cat ->
        FilterChip(
          selected = selectedCategory == cat,
          onClick = { viewModel.selectedJobCategory.value = if (selectedCategory == cat) "" else cat },
          label = { Text(cat) }
        )
      }
    }

    if (jobs.isEmpty()) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No jobs found matching your filters.", style = MaterialTheme.typography.bodyLarge)
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(jobs, key = { it.id }) { job ->
          Card(
            modifier = Modifier.fillMaxWidth().clickable { viewModel.selectJob(job) },
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
          ) {
            Column(Modifier.padding(16.dp)) {
              Text(job.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              if (job.company.isNotBlank()) {
                Text(job.company, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
              }
              Spacer(Modifier.height(4.dp))
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                if (job.location.isNotBlank()) {
                  Text(job.location, style = MaterialTheme.typography.bodySmall)
                }
                if (job.category.isNotBlank()) {
                  SuggestionChip(onClick = {}, label = { Text(job.category, style = MaterialTheme.typography.labelSmall) })
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CoursesTabContent(viewModel: CatalogueViewModel) {
  val query by viewModel.courseQuery.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCourseCategory.collectAsStateWithLifecycle()
  val categories by viewModel.courseCategories.collectAsStateWithLifecycle()
  val courses by viewModel.coursesList.collectAsStateWithLifecycle()

  Column(Modifier.fillMaxSize()) {
    OutlinedTextField(
      value = query,
      onValueChange = { viewModel.courseQuery.value = it },
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
      placeholder = { Text("Search by programme, university...") },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
      trailingIcon = {
        if (query.isNotEmpty()) {
          IconButton(onClick = { viewModel.courseQuery.value = "" }) {
            Icon(Icons.Default.Close, contentDescription = "Clear")
          }
        }
      },
      singleLine = true
    )

    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      item {
        FilterChip(
          selected = selectedCategory.isEmpty(),
          onClick = { viewModel.selectedCourseCategory.value = "" },
          label = { Text("All Categories") }
        )
      }
      items(categories) { cat ->
        FilterChip(
          selected = selectedCategory == cat,
          onClick = { viewModel.selectedCourseCategory.value = if (selectedCategory == cat) "" else cat },
          label = { Text(cat) }
        )
      }
    }

    if (courses.isEmpty()) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No courses found matching your filters.", style = MaterialTheme.typography.bodyLarge)
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        items(courses, key = { it.id }) { course ->
          Card(
            modifier = Modifier.fillMaxWidth().clickable { viewModel.selectCourse(course) },
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
          ) {
            Column(Modifier.padding(16.dp)) {
              Text(course.programme, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
              Text(course.university, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
              Spacer(Modifier.height(4.dp))
              Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Duration: ${course.duration}", style = MaterialTheme.typography.bodySmall)
                Text("Credits: ${course.totalCredits}", style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun JobDetailView(job: JobPostingEntity, onClose: () -> Unit) {
  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(job.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    if (job.company.isNotBlank()) Text("Company: ${job.company}", style = MaterialTheme.typography.titleMedium)
    if (job.location.isNotBlank()) Text("Location: ${job.location}", style = MaterialTheme.typography.bodyMedium)
    if (job.category.isNotBlank()) Text("Category: ${job.category}", style = MaterialTheme.typography.bodyMedium)
    if (job.salary.isNotBlank()) Text("Salary: ${job.salary}", style = MaterialTheme.typography.bodyMedium)
    if (job.keySkills.isNotBlank()) {
      Text("Key Skills / Tech Stack:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Text(job.keySkills, style = MaterialTheme.typography.bodyMedium)
    }
    if (job.fitReason.isNotBlank()) {
      Text("Fit Assessment:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Text(job.fitReason, style = MaterialTheme.typography.bodyMedium)
    }
    if (job.jobDescription.isNotBlank()) {
      Text("Job Description:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Text(job.jobDescription, style = MaterialTheme.typography.bodySmall)
    }
    Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
      Text("Close Detail")
    }
  }
}

@Composable
private fun CourseDetailView(course: CourseProgrammeEntity, onClose: () -> Unit) {
  Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(course.programme, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    Text("University: ${course.university}", style = MaterialTheme.typography.titleMedium)
    Text("Category: ${course.category}", style = MaterialTheme.typography.bodyMedium)
    Text("Duration: ${course.duration}", style = MaterialTheme.typography.bodyMedium)
    Text("Total Credits: ${course.totalCredits}", style = MaterialTheme.typography.bodyMedium)
    if (course.moduleCount.isNotBlank()) Text("Module Count: ${course.moduleCount}", style = MaterialTheme.typography.bodyMedium)
    if (course.totalListedCredits.isNotBlank()) Text("Total Listed Credits: ${course.totalListedCredits}", style = MaterialTheme.typography.bodyMedium)

    Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
      Text("Close Detail")
    }
  }
}
