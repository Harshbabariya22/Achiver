package com.example.ui.screens.skills

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SkillEntity
import com.example.ui.components.AchieverProgressBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SoftCard
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.PaleGreen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftSky
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White

import com.example.ui.theme.AchieverTheme

@Composable
fun SkillLabScreen(
    skills: List<SkillEntity>,
    onSelectSkill: (String) -> Unit,
    onAddSkill: () -> Unit,
    onUpdateSkill: (SkillEntity) -> Unit = {}
) {
    val colors = AchieverTheme.colors
    var editingSkill by remember { mutableStateOf<SkillEntity?>(null) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("skill_lab_screen")
        ) {
            // 1. Top Header: Brain icon, "Skill Lab", "Grow one skill at a time."
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.purpleContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = colors.purple,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Skill Lab",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Grow one skill at a time.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // SEPARATE ADD SKILL BUTTON (Neatly in header, non-overlapping)
                Button(
                    onClick = onAddSkill,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = MaterialTheme.colorScheme.onPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("skills_add_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Skill", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 2. Skill Cards List (Screen 6 in mockup)
            if (skills.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = "What would you love to learn?",
                        message = "Build deliberate daily learning activities and watch mastery compound.",
                        actionText = "Add Skill",
                        onActionClick = onAddSkill,
                        iconEmoji = "🧠"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(skills, key = { it.id }) { skill ->
                        val isReact = skill.name.contains("react", ignoreCase = true)
                        val iconBg = if (isReact) colors.skyContainer else colors.goldContainer
                        val emoji = if (isReact) "⚛" else "🐍"

                        val stages = listOf("Learn", "Understand", "Practice", "Apply", "Prove")
                        val currentStageIndex = when {
                            skill.progress >= 85 -> 4
                            skill.progress >= 65 -> 3
                            skill.progress >= 45 -> 2
                            skill.progress >= 25 -> 1
                            else -> 0
                        }
                        val currentStage = stages[currentStageIndex]

                        SoftCard(
                            onClick = { onSelectSkill(skill.id) }
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                // Top row: Skill icon, Name, Level badge, Progress %
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = iconBg,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(emoji, fontSize = 18.sp)
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = skill.name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(RadiusSmall),
                                                    color = colors.purpleContainer
                                                ) {
                                                    Text(
                                                        text = skill.currentLevel.ifBlank { "Intermediate" },
                                                        color = colors.purple,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            Text(
                                                text = "${skill.progress}% · Stage: $currentStage",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { editingSkill = skill },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Skill",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Details",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Smooth progress bar
                                AchieverProgressBar(progress = skill.progress, color = colors.purple)

                                Spacer(modifier = Modifier.height(12.dp))

                                // 5-stage progression chips: Learn -> Understand -> Practice -> Apply -> Prove
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    stages.forEachIndexed { idx, stageName ->
                                        val isCurrent = idx == currentStageIndex
                                        val isPast = idx < currentStageIndex
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = when {
                                                isCurrent -> colors.purple
                                                isPast -> colors.purpleContainer
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            },
                                            modifier = Modifier.padding(horizontal = 1.dp)
                                        ) {
                                            Text(
                                                text = stageName,
                                                fontSize = 10.sp,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                color = when {
                                                    isCurrent -> Color.White
                                                    isPast -> colors.purple
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Learning stages: Current & Next
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Current: ${skill.description.ifBlank { "State Management & Core Concepts" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Next action: Apply skills in project building",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // [ Continue -> ] Button (from Screen 6)
                                Button(
                                    onClick = { onSelectSkill(skill.id) },
                                    shape = RoundedCornerShape(RadiusLarge),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(40.dp)
                                ) {
                                    Text("Continue", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }

    // ============================================================
    // EDIT SKILL DIALOG
    // Allows updating skill name, description, category, and levels
    // ============================================================
    editingSkill?.let { skill ->
        var editName by remember { mutableStateOf(skill.name) }
        var editDesc by remember { mutableStateOf(skill.description) }
        var editCategory by remember { mutableStateOf(skill.category) }
        var editCurrentLevel by remember { mutableStateOf(skill.currentLevel) }
        var editTargetLevel by remember { mutableStateOf(skill.targetLevel) }
        var editProgress by remember { mutableStateOf(skill.progress.toString()) }

        AlertDialog(
            onDismissRequest = { editingSkill = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text("Edit Skill", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Skill Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editCurrentLevel,
                        onValueChange = { editCurrentLevel = it },
                        label = { Text("Current Level (e.g. Beginner, Intermediate)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editTargetLevel,
                        onValueChange = { editTargetLevel = it },
                        label = { Text("Target Level (e.g. Advanced, Master)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editProgress,
                        onValueChange = { editProgress = it },
                        label = { Text("Proficiency Progress (0 - 100)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Skill Roadmap & Focus Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank()) {
                            val parsedProgress = editProgress.toIntOrNull()?.coerceIn(0, 100) ?: skill.progress
                            val updated = skill.copy(
                                name = editName.trim(),
                                description = editDesc.trim(),
                                category = editCategory,
                                currentLevel = editCurrentLevel.trim().ifBlank { skill.currentLevel },
                                targetLevel = editTargetLevel.trim().ifBlank { skill.targetLevel },
                                progress = parsedProgress,
                                updatedAt = System.currentTimeMillis()
                            )
                            onUpdateSkill(updated)
                            editingSkill = null
                        }
                    },
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSkill = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}
