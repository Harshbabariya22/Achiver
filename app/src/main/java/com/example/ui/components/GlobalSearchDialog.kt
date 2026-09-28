package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.EventEntity
import com.example.data.model.GoalEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.SkillEntity
import com.example.data.model.TaskEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchSheet(
    query: String,
    onQueryChange: (String) -> Unit,
    tasks: List<TaskEntity>,
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    resources: List<ResourceEntity>,
    events: List<EventEntity>,
    onSelectGoal: (String) -> Unit,
    onSelectSkill: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val cleanQuery = query.trim().lowercase()

    val matchedTasks = if (cleanQuery.isEmpty()) emptyList() else tasks.filter {
        it.title.lowercase().contains(cleanQuery) || it.description.lowercase().contains(cleanQuery)
    }

    val matchedGoals = if (cleanQuery.isEmpty()) emptyList() else goals.filter {
        it.title.lowercase().contains(cleanQuery) || it.description.lowercase().contains(cleanQuery)
    }

    val matchedSkills = if (cleanQuery.isEmpty()) emptyList() else skills.filter {
        it.name.lowercase().contains(cleanQuery) || it.description.lowercase().contains(cleanQuery)
    }

    val matchedResources = if (cleanQuery.isEmpty()) emptyList() else resources.filter {
        it.title.lowercase().contains(cleanQuery) || it.description.lowercase().contains(cleanQuery)
    }

    val matchedEvents = if (cleanQuery.isEmpty()) emptyList() else events.filter {
        it.title.lowercase().contains(cleanQuery) || it.description.lowercase().contains(cleanQuery)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Search Everything", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search tasks, goals, skills, resources...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_search_input"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.height(350.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (cleanQuery.isEmpty()) {
                    item {
                        Text(
                            text = "Type keywords above to find connected tasks, goals, and resources.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else if (matchedTasks.isEmpty() && matchedGoals.isEmpty() && matchedSkills.isEmpty() && matchedResources.isEmpty() && matchedEvents.isEmpty()) {
                    item {
                        Text(
                            text = "No results found for '$query'",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Goals
                if (matchedGoals.isNotEmpty()) {
                    item {
                        Text("Goals (${matchedGoals.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    items(matchedGoals) { goal ->
                        SearchResultCard(
                            title = goal.title,
                            subtitle = "${goal.category} • ${goal.goalType}",
                            icon = Icons.Default.Flag,
                            onClick = {
                                onSelectGoal(goal.id)
                                onDismiss()
                            }
                        )
                    }
                }

                // Tasks
                if (matchedTasks.isNotEmpty()) {
                    item {
                        Text("Tasks (${matchedTasks.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    items(matchedTasks) { task ->
                        SearchResultCard(
                            title = task.title,
                            subtitle = "${task.scheduledDate} • ${task.status}",
                            icon = Icons.Default.CheckCircle,
                            onClick = onDismiss
                        )
                    }
                }

                // Skills
                if (matchedSkills.isNotEmpty()) {
                    item {
                        Text("Skills (${matchedSkills.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    items(matchedSkills) { skill ->
                        SearchResultCard(
                            title = skill.name,
                            subtitle = "${skill.currentLevel} • ${skill.progress}%",
                            icon = Icons.Default.Psychology,
                            onClick = {
                                onSelectSkill(skill.id)
                                onDismiss()
                            }
                        )
                    }
                }

                // Resources
                if (matchedResources.isNotEmpty()) {
                    item {
                        Text("Resources (${matchedResources.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    items(matchedResources) { res ->
                        SearchResultCard(
                            title = res.title,
                            subtitle = res.resourceType,
                            icon = Icons.Default.Book,
                            onClick = onDismiss
                        )
                    }
                }

                // Events
                if (matchedEvents.isNotEmpty()) {
                    item {
                        Text("Events (${matchedEvents.size})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    items(matchedEvents) { ev ->
                        SearchResultCard(
                            title = ev.title,
                            subtitle = "${ev.date} ${ev.startTime} - ${ev.endTime}",
                            icon = Icons.Default.CalendarMonth,
                            onClick = onDismiss
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchResultCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
