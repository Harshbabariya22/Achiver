package com.example.ui.screens.resources

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEntity
import com.example.data.model.ResourceEntity
import com.example.data.model.SkillEntity
import com.example.ui.components.CategoryBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SoftCard
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.DeepCharcoalText
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.PaleGreen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.SoftSky
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White

@Composable
fun ResourcesScreen(
    resources: List<ResourceEntity>,
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    initialOpenAdd: Boolean = false,
    onToggleCompleted: (ResourceEntity) -> Unit,
    onUpdateResource: (ResourceEntity) -> Unit = {},
    onDeleteResource: (ResourceEntity) -> Unit,
    onAddResource: (title: String, desc: String, type: String, url: String, goalId: String?, skillId: String?) -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf("ALL") } // ALL, VIDEO, PDF, ARTICLE, COMPLETED
    var searchQuery by remember { mutableStateOf("") }

    // Dialog state
    var isAddDialogOpen by remember(initialOpenAdd) { mutableStateOf(initialOpenAdd) }
    var editingResource by remember { mutableStateOf<ResourceEntity?>(null) }

    val goalMap = remember(goals) { goals.associateBy { it.id } }
    val skillMap = remember(skills) { skills.associateBy { it.id } }

    val filteredResources = remember(resources, selectedTab, searchQuery) {
        resources.filter { res ->
            val matchesTab = when (selectedTab) {
                "ALL" -> true
                "VIDEO" -> res.resourceType.equals("VIDEO", ignoreCase = true)
                "PDF" -> res.resourceType.equals("PDF", ignoreCase = true) || res.resourceType.equals("BOOK", ignoreCase = true)
                "ARTICLE" -> res.resourceType.equals("ARTICLE", ignoreCase = true) || res.resourceType.equals("WEBSITE", ignoreCase = true)
                "COMPLETED" -> res.isCompleted
                else -> true
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                res.title.contains(searchQuery, ignoreCase = true) ||
                    res.description.contains(searchQuery, ignoreCase = true) ||
                    res.url.contains(searchQuery, ignoreCase = true)
            }
            matchesTab && matchesSearch
        }
    }

    val totalVideos = remember(resources) { resources.count { it.resourceType.equals("VIDEO", ignoreCase = true) } }
    val totalPdfs = remember(resources) { resources.count { it.resourceType.equals("PDF", ignoreCase = true) || it.resourceType.equals("BOOK", ignoreCase = true) } }
    val completedCount = remember(resources) { resources.count { it.isCompleted } }

    val colors = com.example.ui.theme.AchieverTheme.colors

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("resources_screen")
        ) {
            // 1. Top Header with Title & Separate Non-overlapping Add Button
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Resource Library",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Structured videos, PDFs, and articles for self-improvement",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Separate Add Resource Button in Header (Clean, non-disturbing, non-overlapping)
                    Button(
                        onClick = { isAddDialogOpen = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("resources_add_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Resource", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Summary Stats Row (Videos, PDFs, Completed)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResourceSummaryChip(
                        emoji = "🎥",
                        label = "$totalVideos Videos",
                        color = colors.blueContainer,
                        textColor = colors.blue,
                        modifier = Modifier.weight(1f)
                    )
                    ResourceSummaryChip(
                        emoji = "📄",
                        label = "$totalPdfs PDFs & Books",
                        color = colors.greenContainer,
                        textColor = colors.green,
                        modifier = Modifier.weight(1f)
                    )
                    ResourceSummaryChip(
                        emoji = "✓",
                        label = "$completedCount Finished",
                        color = colors.goldContainer,
                        textColor = colors.gold,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search videos, PDFs, or articles...", fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = calmTextFieldColors(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Filter Tabs: [All] [🎥 Videos] [📄 PDFs & Books] [🌐 Articles] [✓ Completed]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "ALL" to "All Resources",
                        "VIDEO" to "🎥 Videos",
                        "PDF" to "📄 PDFs & Books",
                        "ARTICLE" to "🌐 Articles",
                        "COMPLETED" to "✓ Finished"
                    ).forEach { (tabKey, tabLabel) ->
                        val isSelected = selectedTab == tabKey
                        Surface(
                            shape = RoundedCornerShape(RadiusMedium),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(RadiusMedium))
                                .clickable { selectedTab = tabKey }
                        ) {
                            Text(
                                text = tabLabel,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 3. Resource List
            if (filteredResources.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = when (selectedTab) {
                            "VIDEO" -> "No self-improvement videos yet"
                            "PDF" -> "No PDFs or books saved"
                            "ARTICLE" -> "No web articles added"
                            "COMPLETED" -> "No finished resources"
                            else -> "No resources found"
                        },
                        message = "Add a YouTube video, TED talk, or PDF guide to build your personalized learning archive.",
                        actionText = "Add Resource",
                        onActionClick = { isAddDialogOpen = true },
                        iconEmoji = "📚"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredResources, key = { it.id }) { res ->
                        StructuredResourceCard(
                            resource = res,
                            linkedGoal = res.goalId?.let { goalMap[it] },
                            linkedSkill = res.skillId?.let { skillMap[it] },
                            onToggleCompleted = { onToggleCompleted(res) },
                            onEdit = { editingResource = res },
                            onDelete = { onDeleteResource(res) },
                            onOpenUrl = { url ->
                                if (url.isNotBlank()) {
                                    val safeUrl = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
                                        context.startActivity(intent)
                                    } catch (_: Exception) {}
                                }
                            }
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(90.dp))
                    }
                }
            }
        }
    }

    // ============================================================
    // ADD RESOURCE DIALOG (Structured URL vs PDF)
    // ============================================================
    if (isAddDialogOpen) {
        ResourceEditOrAddDialog(
            resource = null,
            goals = goals,
            skills = skills,
            onDismiss = { isAddDialogOpen = false },
            onSave = { title, desc, type, url, goalId, skillId ->
                onAddResource(title, desc, type, url, goalId, skillId)
                isAddDialogOpen = false
            }
        )
    }

    // ============================================================
    // EDIT RESOURCE DIALOG
    // ============================================================
    editingResource?.let { res ->
        ResourceEditOrAddDialog(
            resource = res,
            goals = goals,
            skills = skills,
            onDismiss = { editingResource = null },
            onSave = { title, desc, type, url, goalId, skillId ->
                val updated = res.copy(
                    title = title,
                    description = desc,
                    resourceType = type,
                    url = url,
                    goalId = goalId,
                    skillId = skillId,
                    updatedAt = System.currentTimeMillis()
                )
                onUpdateResource(updated)
                editingResource = null
            }
        )
    }
}

// ============================================================
// STRUCTURED RESOURCE CARD COMPONENT
// Crisp, high-contrast, responsive click effects & direct action button
// ============================================================

@Composable
fun StructuredResourceCard(
    resource: ResourceEntity,
    linkedGoal: GoalEntity?,
    linkedSkill: SkillEntity?,
    onToggleCompleted: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenUrl: (String) -> Unit
) {
    val isVideo = resource.resourceType.equals("VIDEO", ignoreCase = true)
    val isPdf = resource.resourceType.equals("PDF", ignoreCase = true) || resource.resourceType.equals("BOOK", ignoreCase = true)
    val isDone = resource.isCompleted

    val colors = AchieverTheme.colors
    val badgeInfo = when {
        isVideo -> ResourceBadgeInfo("🎥 VIDEO", colors.skyContainer, colors.sky, "Watch Video", Icons.Default.PlayCircle)
        isPdf -> ResourceBadgeInfo("📄 PDF / BOOK", colors.emeraldContainer, colors.emerald, "Read PDF", Icons.Default.PictureAsPdf)
        else -> ResourceBadgeInfo("🌐 ARTICLE", colors.goldContainer, colors.gold, "Read Article", Icons.Default.OpenInNew)
    }

    SoftCard(
        borderColor = if (isDone) colors.border else colors.border
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Top Row: Type Badge + Action Buttons (Edit, Delete, Checkbox)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(RadiusSmall),
                    color = badgeInfo.badgeColor
                ) {
                    Text(
                        text = badgeInfo.badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeInfo.badgeTextColor,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Checkbox(
                        checked = isDone,
                        onCheckedChange = { onToggleCompleted() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.emerald,
                            uncheckedColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )

                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Resource", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = colors.coral, modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Resource Title
            Text(
                text = resource.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
            )

            // Self-Improvement Notes / Description
            if (resource.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(RadiusSmall),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = resource.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            // Linked Goal / Skill Badges
            if (linkedGoal != null || linkedSkill != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    linkedGoal?.let {
                        Text(
                            text = "🎯 ${it.title}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    linkedSkill?.let {
                        Text(
                            text = "🧠 ${it.name}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = com.example.ui.theme.AchieverTheme.colors.purple,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Bottom Action: Direct Button to Watch or Read
            if (resource.url.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onOpenUrl(resource.url) },
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDone) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                        contentColor = if (isDone) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(badgeInfo.actionIcon, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = badgeInfo.actionButtonText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// ADD / EDIT RESOURCE DIALOG (URL vs PDF Choice)
// ============================================================

@Composable
fun ResourceEditOrAddDialog(
    resource: ResourceEntity?,
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    onDismiss: () -> Unit,
    onSave: (title: String, desc: String, type: String, url: String, goalId: String?, skillId: String?) -> Unit
) {
    val isEditing = resource != null
    var resourceFormat by remember {
        mutableStateOf(if (resource?.resourceType == "PDF" || resource?.resourceType == "BOOK") "PDF" else "URL")
    }
    var specificType by remember {
        mutableStateOf(resource?.resourceType ?: if (resourceFormat == "URL") "VIDEO" else "PDF")
    }
    var title by remember { mutableStateOf(resource?.title ?: "") }
    var linkUrl by remember { mutableStateOf(resource?.url ?: "") }
    var notes by remember { mutableStateOf(resource?.description ?: "") }
    var selectedGoalId by remember { mutableStateOf(resource?.goalId) }
    var selectedSkillId by remember { mutableStateOf(resource?.skillId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(RadiusLarge),
        title = {
            Text(
                text = if (isEditing) "Edit Resource" else "Add Growth Resource",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Choice: URL vs PDF
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(RadiusMedium),
                        color = if (resourceFormat == "URL") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (resourceFormat == "URL") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(RadiusMedium))
                            .clickable {
                                resourceFormat = "URL"
                                specificType = "VIDEO"
                            }
                    ) {
                        Text(
                            text = "🔗 Web / Video URL",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (resourceFormat == "URL") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(RadiusMedium),
                        color = if (resourceFormat == "PDF") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (resourceFormat == "PDF") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(RadiusMedium))
                            .clickable {
                                resourceFormat = "PDF"
                                specificType = "PDF"
                            }
                    ) {
                        Text(
                            text = "📄 PDF / Document",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (resourceFormat == "PDF") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
                        )
                    }
                }

                // Sub-type choices
                if (resourceFormat == "URL") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("VIDEO" to "🎥 Video", "ARTICLE" to "🌐 Article").forEach { (typeKey, typeLabel) ->
                            val isSelected = specificType == typeKey
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { specificType = typeKey }
                            ) {
                                Text(
                                    text = typeLabel,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("PDF" to "📄 PDF Document", "BOOK" to "📚 Book / Summary").forEach { (typeKey, typeLabel) ->
                            val isSelected = specificType == typeKey
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(RadiusSmall))
                                    .clickable { specificType = typeKey }
                            ) {
                                Text(
                                    text = typeLabel,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    placeholder = { Text(if (resourceFormat == "URL") "e.g. Deep Work Video Guide" else "e.g. Atomic Habits PDF") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors()
                )

                OutlinedTextField(
                    value = linkUrl,
                    onValueChange = { linkUrl = it },
                    label = { Text(if (resourceFormat == "URL") "Video or Web Link (URL)" else "PDF File URL or Link") },
                    placeholder = { Text(if (resourceFormat == "URL") "https://youtube.com/..." else "https://drive.google.com/... or .pdf link") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors()
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Self-Improvement Notes & Key Takeaways") },
                    placeholder = { Text("Key insights, timestamps, or action items") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = calmTextFieldColors(),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title.trim(), notes.trim(), specificType, linkUrl.trim(), selectedGoalId, selectedSkillId)
                    }
                },
                shape = RoundedCornerShape(RadiusMedium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(if (isEditing) "Save Changes" else "Add Resource", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

@Composable
fun ResourceSummaryChip(
    emoji: String,
    label: String,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(RadiusMedium),
        color = color,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(emoji, fontSize = 13.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = textColor, maxLines = 1)
        }
    }
}

private data class ResourceBadgeInfo(
    val badgeText: String,
    val badgeColor: Color,
    val badgeTextColor: Color,
    val actionButtonText: String,
    val actionIcon: androidx.compose.ui.graphics.vector.ImageVector
)
