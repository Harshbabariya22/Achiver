package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GoalEntity
import com.example.data.model.GoalType
import com.example.data.model.SkillEntity
import com.example.data.model.TaskPriority
import com.example.ui.QuickAddType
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
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftSky
import com.example.ui.theme.SoftSunrise
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddSheet(
    initialType: QuickAddType,
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    todayDate: String,
    onDismiss: () -> Unit,
    onCreateTask: (title: String, desc: String, date: String, startTime: String?, priority: TaskPriority, goalId: String?, skillId: String?) -> Unit,
    onCreateGoal: (title: String, desc: String, category: String, type: GoalType, parentId: String?, targetDate: String) -> Unit,
    onCreateSkill: (name: String, desc: String, category: String, level: String) -> Unit,
    onCreateResource: (title: String, desc: String, type: String, url: String, goalId: String?, skillId: String?) -> Unit,
    onCreateEvent: (title: String, desc: String, date: String, startTime: String, endTime: String, location: String) -> Unit,
    onCreateHabit: (title: String, desc: String, category: String, frequency: String, targetDays: Int, emoji: String) -> Unit = { _, _, _, _, _, _ -> }
) {
    // If opened without a specific choice, show the selection grid (NONE)
    var selectedType by remember { mutableStateOf(initialType) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmIvory,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header: "What would you like to add?"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "What would you like to add?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                IconButton(onClick = onDismiss, modifier = Modifier.testTag("quick_add_close_button")) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SecondaryText)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SCREEN 8: 2x3 Grid of large rounded cards
            val options = listOf(
                QuickAddGridItem(QuickAddType.TASK, "Task", "A simple task to do", Icons.Default.Check, PaleGreen, PrimaryGreen),
                QuickAddGridItem(QuickAddType.GOAL, "Goal", "A bigger achievement", Icons.Default.TrackChanges, Color(0xFFFBECE9), SoftCoral),
                QuickAddGridItem(QuickAddType.SKILL, "Skill", "Learn and grow", Icons.Default.Psychology, SoftLavender, Color(0xFF6B588C)),
                QuickAddGridItem(QuickAddType.HABIT, "Habit", "Build a habit", Icons.Default.Repeat, SoftGreen, DarkGreen),
                QuickAddGridItem(QuickAddType.RESOURCE, "Resource", "Book, video, link", Icons.Default.Book, SoftSky, SkyBlue),
                QuickAddGridItem(QuickAddType.EVENT, "Event", "An appointment", Icons.Default.CalendarMonth, SoftYellow, Color(0xFF91661A))
            )

            // 2-column grid layout
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                options.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            val isSelected = selectedType == item.type
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedType = item.type },
                                shape = RoundedCornerShape(RadiusLarge),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) PaleGreen else White
                                ),
                                border = BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) PrimaryGreen else SoftBorder
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = item.iconBg,
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = item.icon,
                                                contentDescription = null,
                                                tint = item.iconTint,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Inline form when a type is active
            when (selectedType) {
                QuickAddType.TASK -> {
                    TaskQuickForm(
                        goals = goals,
                        skills = skills,
                        todayDate = todayDate,
                        onSubmit = onCreateTask
                    )
                }
                QuickAddType.HABIT -> {
                    HabitQuickForm(
                        onSubmit = onCreateHabit
                    )
                }
                QuickAddType.GOAL -> {
                    GoalQuickForm(
                        existingGoals = goals,
                        onSubmit = onCreateGoal
                    )
                }
                QuickAddType.SKILL -> {
                    SkillQuickForm(
                        onSubmit = onCreateSkill
                    )
                }
                QuickAddType.RESOURCE -> {
                    ResourceQuickForm(
                        goals = goals,
                        skills = skills,
                        onSubmit = onCreateResource
                    )
                }
                QuickAddType.EVENT -> {
                    EventQuickForm(
                        todayDate = todayDate,
                        onSubmit = onCreateEvent
                    )
                }
                else -> Unit
            }
        }
    }
}

private data class QuickAddGridItem(
    val type: QuickAddType,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color
)

@Composable
fun TaskQuickForm(
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    todayDate: String,
    onSubmit: (String, String, String, String?, TaskPriority, String?, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(todayDate) }
    var time by remember { mutableStateOf("10:00 AM") }
    var selectedGoalId by remember { mutableStateOf<String?>(goals.firstOrNull()?.id) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Task Title") },
            placeholder = { Text("e.g. Read 20 pages or Complete React lesson") },
            modifier = Modifier.fillMaxWidth().testTag("quick_add_task_title"),
            colors = calmTextFieldColors()
        )

        OutlinedTextField(
            value = time,
            onValueChange = { time = it },
            label = { Text("Scheduled Time") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onSubmit(title, description, date, time, TaskPriority.MEDIUM, selectedGoalId, null)
                }
            },
            shape = RoundedCornerShape(RadiusLarge),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quick_add_submit_task")
        ) {
            Text("Add Task", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun GoalQuickForm(
    existingGoals: List<GoalEntity>,
    onSubmit: (String, String, String, GoalType, String?, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Career") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Goal Title") },
            placeholder = { Text("e.g. Become Full Stack Developer") },
            modifier = Modifier.fillMaxWidth().testTag("quick_add_goal_title"),
            colors = calmTextFieldColors()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("First Milestone Description") },
            placeholder = { Text("e.g. Master core fundamentals") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onSubmit(title, description, category, GoalType.LIFE, null, "2027-12-31")
                }
            },
            shape = RoundedCornerShape(RadiusLarge),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quick_add_submit_goal")
        ) {
            Text("Create Goal", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun SkillQuickForm(
    onSubmit: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var stage by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Skill Name") },
            placeholder = { Text("e.g. React or Python") },
            modifier = Modifier.fillMaxWidth().testTag("quick_add_skill_name"),
            colors = calmTextFieldColors()
        )

        OutlinedTextField(
            value = stage,
            onValueChange = { stage = it },
            label = { Text("Current Learning Stage") },
            placeholder = { Text("e.g. State Management") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        Button(
            onClick = {
                if (name.isNotBlank()) {
                    onSubmit(name, stage, "Education", "Intermediate")
                }
            },
            shape = RoundedCornerShape(RadiusLarge),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quick_add_submit_skill")
        ) {
            Text("Add Skill", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun ResourceQuickForm(
    goals: List<GoalEntity>,
    skills: List<SkillEntity>,
    onSubmit: (String, String, String, String, String?, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var resourceFormat by remember { mutableStateOf("URL") } // URL, PDF
    var specificType by remember { mutableStateOf("VIDEO") } // VIDEO, ARTICLE, PDF, BOOK
    var linkUrl by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Format Switcher: URL (Video/Article) vs PDF / Document
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(RadiusMedium),
                color = if (resourceFormat == "URL") PrimaryGreen else White,
                border = BorderStroke(1.dp, if (resourceFormat == "URL") PrimaryGreen else SoftBorder),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(RadiusMedium))
                    .clickable {
                        resourceFormat = "URL"
                        specificType = "VIDEO"
                    }
            ) {
                Text(
                    text = "🔗 Video or Web URL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (resourceFormat == "URL") White else PrimaryText,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(RadiusMedium),
                color = if (resourceFormat == "PDF") PrimaryGreen else White,
                border = BorderStroke(1.dp, if (resourceFormat == "PDF") PrimaryGreen else SoftBorder),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(RadiusMedium))
                    .clickable {
                        resourceFormat = "PDF"
                        specificType = "PDF"
                    }
            ) {
                Text(
                    text = "📄 PDF or Book",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (resourceFormat == "PDF") White else PrimaryText,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                )
            }
        }

        // Sub-type chips
        if (resourceFormat == "URL") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("VIDEO" to "🎥 Video / Webinar", "ARTICLE" to "🌐 Web Article").forEach { (typeKey, typeLabel) ->
                    val isSelected = specificType == typeKey
                    Surface(
                        shape = RoundedCornerShape(RadiusSmall),
                        color = if (isSelected) PaleGreen else White,
                        border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else SoftBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(RadiusSmall))
                            .clickable { specificType = typeKey }
                    ) {
                        Text(
                            text = typeLabel,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DarkGreen else SecondaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("PDF" to "📄 PDF Document", "BOOK" to "📚 E-Book / Guide").forEach { (typeKey, typeLabel) ->
                    val isSelected = specificType == typeKey
                    Surface(
                        shape = RoundedCornerShape(RadiusSmall),
                        color = if (isSelected) PaleGreen else White,
                        border = BorderStroke(1.dp, if (isSelected) PrimaryGreen else SoftBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(RadiusSmall))
                            .clickable { specificType = typeKey }
                    ) {
                        Text(
                            text = typeLabel,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) DarkGreen else SecondaryText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(if (resourceFormat == "URL") "Video / Article Title" else "Document / Book Title") },
            placeholder = { Text(if (resourceFormat == "URL") "e.g. Huberman Deep Focus Guide" else "e.g. Atomic Habits Summary PDF") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        OutlinedTextField(
            value = linkUrl,
            onValueChange = { linkUrl = it },
            label = { Text(if (resourceFormat == "URL") "Web / Video URL" else "PDF Link or File Location") },
            placeholder = { Text(if (resourceFormat == "URL") "https://youtube.com/watch?v=..." else "https://example.com/guide.pdf") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Key Takeaways & Self-Improvement Notes") },
            placeholder = { Text("What core lesson or mindset does this teach?") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onSubmit(title, notes, specificType, linkUrl, null, null)
                }
            },
            shape = RoundedCornerShape(RadiusLarge),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Save Resource", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun EventQuickForm(
    todayDate: String,
    onSubmit: (String, String, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("2:00 PM") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Event Title") },
            placeholder = { Text("e.g. Team Meeting or Workshop") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onSubmit(title, "", todayDate, time, "3:00 PM", "")
                }
            },
            shape = RoundedCornerShape(RadiusLarge),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Schedule Event", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

@Composable
fun HabitQuickForm(
    onSubmit: (String, String, String, String, Int, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Health") }
    var frequency by remember { mutableStateOf("DAILY") }
    var emoji by remember { mutableStateOf("🌱") }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Habit Title") },
            placeholder = { Text("e.g. Morning Sunlight Walk or Read 20 Pages") },
            modifier = Modifier.fillMaxWidth().testTag("quick_add_habit_title"),
            colors = calmTextFieldColors()
        )

        OutlinedTextField(
            value = desc,
            onValueChange = { desc = it },
            label = { Text("Routine Cue & Description") },
            placeholder = { Text("e.g. Immediately upon getting out of bed") },
            modifier = Modifier.fillMaxWidth(),
            colors = calmTextFieldColors()
        )

        Text(
            text = "Choose Icon:",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = SecondaryText
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf("🌱", "☀️", "📚", "🧘", "⚡", "💧").forEach { em ->
                Surface(
                    shape = CircleShape,
                    color = if (emoji == em) PaleGreen else WarmCream,
                    border = BorderStroke(1.dp, if (emoji == em) PrimaryGreen else SoftBorder),
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { emoji = em }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(em, fontSize = 20.sp)
                    }
                }
            }
        }

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    onSubmit(title, desc, category, frequency, 7, emoji)
                }
            },
            shape = RoundedCornerShape(RadiusLarge),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryGreen,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("quick_add_submit_habit")
        ) {
            Text("Plant Habit", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}
