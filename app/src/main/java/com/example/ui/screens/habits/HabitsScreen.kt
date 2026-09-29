package com.example.ui.screens.habits

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.HabitEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HabitsScreen(
    habits: List<HabitEntity>,
    todayDate: String,
    onToggleHabit: (HabitEntity) -> Unit,
    onSelectHabit: (String) -> Unit,
    onAddHabit: () -> Unit,
    onBack: () -> Unit,
    onUpdateHabit: (HabitEntity) -> Unit = {}
) {
    BackHandler { onBack() }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }
    val colors = AchieverTheme.colors

    // Last 7 days dates (Mon-Sun or relative to today)
    val last7Days = remember(todayDate) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
        val list = mutableListOf<Pair<String, String>>()
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        for (i in 0..6) {
            val dStr = sdf.format(cal.time)
            val dName = dayFormat.format(cal.time).take(1)
            list.add(Pair(dStr, dName))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        list
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("habits_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Habits & Consistency",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Small daily rituals that form deep natural roots.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Button(
                        onClick = onAddHabit,
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.peach,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("add_habit_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Habit", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 2. Consistency Summary Card
            item {
                val totalStreaks = habits.sumOf { it.currentStreak }
                val activeCount = habits.size
                val bestOverall = habits.maxOfOrNull { it.bestStreak } ?: 0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$activeCount",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.peach
                            )
                            Text(
                                text = "Active Habits",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box(modifier = Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$totalStreaks",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.gold
                            )
                            Text(
                                text = "Total Streak Days",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box(modifier = Modifier.width(1.dp).height(36.dp).background(MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$bestOverall d",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.peach
                            )
                            Text(
                                text = "Best Streak",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3. Habits List
            if (habits.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No habits planted yet",
                        message = "Build momentum with one small daily practice like reading or morning movement.",
                        actionText = "Plant First Habit",
                        onActionClick = onAddHabit,
                        iconEmoji = "✨"
                    )
                }
            } else {
                items(habits) { habit ->
                    val isDoneToday = remember(habit.completedDatesJson, todayDate) {
                        try {
                            val array = JSONArray(habit.completedDatesJson)
                            (0 until array.length()).any { array.getString(it) == todayDate }
                        } catch (e: Exception) {
                            false
                        }
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectHabit(habit.id) }
                            .testTag("habit_card_${habit.id}"),
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(
                            1.dp,
                            if (isDoneToday) colors.peach.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Top Row: Emoji + Title + Today Toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isDoneToday) colors.peachContainer else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(habit.iconEmoji, fontSize = 20.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column {
                                        Text(
                                            text = habit.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = habit.category,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "•",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = habit.frequency.lowercase().replaceFirstChar { it.uppercase() },
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = { editingHabit = habit },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit Habit",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    // Today Checkmark Button
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isDoneToday) colors.peach else colors.peachContainer.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, colors.peach),
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clickable { onToggleHabit(habit) }
                                            .testTag("habit_toggle_${habit.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = if (isDoneToday) "Completed" else "Mark Done",
                                                tint = if (isDoneToday) Color.White else colors.peach,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Middle Row: Streak Badges + 7-Day Mini Dots
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Streak badge
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (habit.currentStreak > 0) colors.coral else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "${habit.currentStreak} day streak",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (habit.currentStreak > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "(Best: ${habit.bestStreak}d)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                // 7-day mini tracker
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val completedSet = remember(habit.completedDatesJson) {
                                        try {
                                            val array = JSONArray(habit.completedDatesJson)
                                            (0 until array.length()).map { array.getString(it) }.toSet()
                                        } catch (e: Exception) {
                                            emptySet()
                                        }
                                    }

                                    last7Days.forEach { (dateStr, dayInitial) ->
                                        val isDayDone = completedSet.contains(dateStr)
                                        val isPastOrToday = dateStr <= todayDate

                                        val dotBg = when {
                                            isDayDone -> Color(0xFF2E7D32) // Green
                                            isPastOrToday -> Color(0xFFE53935) // Red
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }

                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(dotBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isDayDone) {
                                                    Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = dayInitial,
                                                fontSize = 9.sp,
                                                color = if (dateStr == todayDate) Color(0xFF2E7D32) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (dateStr == todayDate) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }

    // ============================================================
    // EDIT HABIT DIALOG
    // Allows updating habit title, description, category, frequency, emoji
    // ============================================================
    editingHabit?.let { habit ->
        var editTitle by remember { mutableStateOf(habit.title) }
        var editDesc by remember { mutableStateOf(habit.description) }
        var editCategory by remember { mutableStateOf(habit.category) }
        var editFrequency by remember { mutableStateOf(habit.frequency) }
        var editDays by remember { mutableStateOf(habit.targetDaysPerWeek.toString()) }
        var editEmoji by remember { mutableStateOf(habit.iconEmoji) }

        AlertDialog(
            onDismissRequest = { editingHabit = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text("Edit Habit", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Habit Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        singleLine = true
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editEmoji,
                            onValueChange = { editEmoji = it.take(2) },
                            label = { Text("Emoji") },
                            modifier = Modifier.width(80.dp),
                            colors = calmTextFieldColors(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editCategory,
                            onValueChange = { editCategory = it },
                            label = { Text("Category") },
                            modifier = Modifier.weight(1f),
                            colors = calmTextFieldColors(),
                            singleLine = true
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = editFrequency,
                            onValueChange = { editFrequency = it },
                            label = { Text("Frequency (DAILY, WEEKLY)") },
                            modifier = Modifier.weight(1f),
                            colors = calmTextFieldColors(),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = editDays,
                            onValueChange = { editDays = it },
                            label = { Text("Target Days") },
                            modifier = Modifier.weight(1f),
                            colors = calmTextFieldColors(),
                            singleLine = true
                        )
                    }
                    OutlinedTextField(
                        value = editDesc,
                        onValueChange = { editDesc = it },
                        label = { Text("Cue & Routine Notes") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = calmTextFieldColors(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editTitle.isNotBlank()) {
                            val updated = habit.copy(
                                title = editTitle.trim(),
                                description = editDesc.trim(),
                                category = editCategory.trim().ifBlank { "Personal" },
                                frequency = editFrequency.trim().ifBlank { "DAILY" },
                                targetDaysPerWeek = editDays.toIntOrNull()?.coerceIn(1, 7) ?: habit.targetDaysPerWeek,
                                iconEmoji = editEmoji.trim().ifBlank { "⚡" }
                            )
                            onUpdateHabit(updated)
                            editingHabit = null
                        }
                    },
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.green, contentColor = Color.White)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingHabit = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}
