package com.example.ui.screens.skills

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ai.AiSkillRoadmapItem
import com.example.data.model.ResourceEntity
import com.example.data.model.SkillActivityEntity
import com.example.data.model.SkillEntity
import com.example.ui.components.AchieverProgressBar
import com.example.ui.components.SoftCard
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.AchieverTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillDetailScreen(
    skillId: String,
    skills: List<SkillEntity>,
    resources: List<ResourceEntity>,
    skillActivities: List<SkillActivityEntity>,
    aiRoadmapItems: List<AiSkillRoadmapItem>,
    isAiLoading: Boolean,
    onToggleActivity: (SkillActivityEntity, Boolean) -> Unit,
    onAddActivity: (skillId: String, title: String, type: String, duration: String) -> Unit,
    onUpdateActivity: (SkillActivityEntity, String, String, String) -> Unit = { _, _, _, _ -> },
    onDeleteActivity: (SkillActivityEntity) -> Unit,
    onRequestAiRoadmap: (skillName: String) -> Unit,
    onAcceptAiRoadmap: (skillId: String, items: List<AiSkillRoadmapItem>) -> Unit,
    onDismissAiRoadmap: () -> Unit,
    onDeleteSkill: (SkillEntity) -> Unit,
    onUpdateSkill: (SkillEntity) -> Unit = {},
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val colors = AchieverTheme.colors

    val skill = skills.find { it.id == skillId }
    val linkedResources = remember(resources, skillId) { resources.filter { it.skillId == skillId } }
    var showAddActivityDialog by remember { mutableStateOf(false) }
    var showEditSkillDialog by remember { mutableStateOf(false) }
    var editingActivity by remember { mutableStateOf<SkillActivityEntity?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = skill?.name ?: "Skill",
                        maxLines = 1,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("skill_detail_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                actions = {
                    if (skill != null) {
                        IconButton(onClick = { showEditSkillDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Skill",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(onClick = {
                            onDeleteSkill(skill)
                            onBack()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Skill",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { innerPadding ->
        if (skill == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Skill not found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Overview card
            item {
                SoftCard {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = skill.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = colors.purpleContainer
                            ) {
                                Text(
                                    text = "${skill.progress}%",
                                    color = colors.purple,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (skill.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = skill.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                                Text(
                                    text = "Current: ${skill.currentLevel}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(shape = RoundedCornerShape(6.dp), color = colors.purpleContainer) {
                                Text(
                                    text = "Target: ${skill.targetLevel}",
                                    fontSize = 11.sp,
                                    color = colors.purple,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        AchieverProgressBar(progress = skill.progress, color = colors.purple)
                    }
                }
            }

            // LEARNING PATH
            item {
                SoftCard {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "LEARNING PATH",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        val stages = listOf(
                            Triple("Learn", "Core syntax & mental models", skill.progress >= 20),
                            Triple("Understand", "Architecture & design patterns", skill.progress >= 40),
                            Triple("Practice", "Guided projects & code labs", skill.progress >= 60),
                            Triple("Apply", "Independent functional project", skill.progress >= 80),
                            Triple("Prove", "Mastery & advanced optimization", skill.progress >= 100)
                        )

                        stages.forEachIndexed { index, (stageTitle, stageDesc, isDone) ->
                            val isCurrent = !isDone && (index == 0 || stages[index - 1].third)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isDone -> colors.emerald
                                                isCurrent -> colors.purple
                                                else -> MaterialTheme.colorScheme.surfaceVariant
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    } else {
                                        Text(
                                            text = "${index + 1}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = stageTitle,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isCurrent) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(shape = RoundedCornerShape(4.dp), color = colors.purpleContainer) {
                                                Text(
                                                    text = "CURRENT",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.purple,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = stageDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // AI Skill Roadmap Trigger
            item {
                SoftCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = colors.purple, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI SKILL ROADMAP", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.purple)
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "Generate sequential learning modules for ${skill.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = { onRequestAiRoadmap(skill.name) },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.purple,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("request_ai_skill_roadmap_button")
                        ) {
                            if (isAiLoading) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                            } else {
                                Text("Suggest Plan", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // AI Proposed Roadmap Card if active
            if (aiRoadmapItems.isNotEmpty()) {
                item {
                    SoftCard {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Proposed Learning Modules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            aiRoadmapItems.forEach { item ->
                                Row(verticalAlignment = Alignment.Top) {
                                    Text("• ", color = colors.purple, fontWeight = FontWeight.Bold)
                                    Column {
                                        Text(item.stepTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                        Text("${item.activityType} · ${item.estimatedHours}h - ${item.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = onDismissAiRoadmap, modifier = Modifier.weight(1f)) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = { onAcceptAiRoadmap(skillId, aiRoadmapItems) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.purple,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.weight(1f).testTag("accept_ai_roadmap_button")
                                ) {
                                    Text("Add to Lab", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Activities Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LEARNING ACTIVITIES (${skillActivities.size})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.sp
                    )
                    OutlinedButton(
                        onClick = { showAddActivityDialog = true },
                        modifier = Modifier.testTag("add_skill_activity_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Activity", fontSize = 12.sp)
                    }
                }
            }

            if (skillActivities.isNotEmpty()) {
                items(skillActivities) { act ->
                    val isDone = act.status == "COMPLETED"
                    SoftCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isDone,
                                onCheckedChange = { onToggleActivity(act, it) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = colors.emerald,
                                    uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = act.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isDone) FontWeight.Normal else FontWeight.Medium,
                                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${act.activityType} · ${act.estimatedDuration}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { editingActivity = act }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Activity", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = { onDeleteActivity(act) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }

        if (showAddActivityDialog) {
            AddActivityDialog(
                onDismiss = { showAddActivityDialog = false },
                onAdd = { title, type, dur ->
                    onAddActivity(skillId, title, type, dur)
                    showAddActivityDialog = false
                }
            )
        }

        if (editingActivity != null) {
            val actToEdit = editingActivity!!
            AddActivityDialog(
                initialTitle = actToEdit.title,
                initialType = actToEdit.activityType,
                initialDuration = actToEdit.estimatedDuration,
                dialogTitle = "Edit Learning Activity",
                onDismiss = { editingActivity = null },
                onAdd = { title, type, dur ->
                    onUpdateActivity(actToEdit, title, type, dur)
                    editingActivity = null
                }
            )
        }

        if (showEditSkillDialog && skill != null) {
            var editName by remember { mutableStateOf(skill.name) }
            var editDesc by remember { mutableStateOf(skill.description) }
            var editCategory by remember { mutableStateOf(skill.category) }
            var editCurrentLvl by remember { mutableStateOf(skill.currentLevel) }
            var editTargetLvl by remember { mutableStateOf(skill.targetLevel) }

            val levels = listOf("Beginner", "Elementary", "Intermediate", "Advanced", "Expert")

            AlertDialog(
                onDismissRequest = { showEditSkillDialog = false },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(16.dp),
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
                            value = editCategory,
                            onValueChange = { editCategory = it },
                            label = { Text("Category") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = calmTextFieldColors(),
                            singleLine = true
                        )

                        Text("Current Level", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            levels.forEach { lvl ->
                                FilterChip(
                                    selected = editCurrentLvl.equals(lvl, ignoreCase = true),
                                    onClick = { editCurrentLvl = lvl },
                                    label = { Text(lvl, fontSize = 10.sp) }
                                )
                            }
                        }

                        Text("Target Level", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            levels.forEach { lvl ->
                                FilterChip(
                                    selected = editTargetLvl.equals(lvl, ignoreCase = true),
                                    onClick = { editTargetLvl = lvl },
                                    label = { Text(lvl, fontSize = 10.sp) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = editDesc,
                            onValueChange = { editDesc = it },
                            label = { Text("Description & Notes") },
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
                                val updated = skill.copy(
                                    name = editName.trim(),
                                    description = editDesc.trim(),
                                    category = editCategory.trim(),
                                    currentLevel = editCurrentLvl,
                                    targetLevel = editTargetLvl,
                                    updatedAt = System.currentTimeMillis()
                                )
                                onUpdateSkill(updated)
                                showEditSkillDialog = false
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
                    ) {
                        Text("Save Changes", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEditSkillDialog = false }) {
                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
        }
    }
}

@Composable
fun AddActivityDialog(
    initialTitle: String = "",
    initialType: String = "PRACTICE",
    initialDuration: String = "1 hour",
    dialogTitle: String = "Add Learning Activity",
    onDismiss: () -> Unit,
    onAdd: (title: String, type: String, duration: String) -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var type by remember { mutableStateOf(initialType) }
    var duration by remember { mutableStateOf(initialDuration) }

    val types = listOf("READING", "WATCHING", "PRACTICE", "PROJECT", "EXERCISE", "COURSE")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(dialogTitle, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Activity Title") },
                    placeholder = { Text("e.g. Complete state management tutorial") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors()
                )

                Text("Activity Type", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    types.take(3).forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t, fontSize = 10.sp) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    types.drop(3).forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t, fontSize = 10.sp) })
                    }
                }

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Estimated Duration") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onAdd(title, type, duration) },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White)
            ) {
                Text(if (initialTitle.isNotBlank()) "Save Changes" else "Add Activity")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
