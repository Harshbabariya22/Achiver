package com.example.ui.screens.habits

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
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
import com.example.ui.components.AchieverProgressBar
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.PaleGreen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.SoftSunrise
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun HabitDetailScreen(
    habitId: String,
    habits: List<HabitEntity>,
    todayDate: String,
    onToggleHabit: (HabitEntity) -> Unit,
    onDeleteHabit: (HabitEntity) -> Unit,
    onBack: () -> Unit,
    onUpdateHabit: (HabitEntity) -> Unit = {}
) {
    BackHandler { onBack() }
    var isEditing by remember { mutableStateOf(false) }

    val habit = habits.firstOrNull { it.id == habitId }

    if (habit == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(WarmIvory),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Habit not found", style = MaterialTheme.typography.titleMedium, color = PrimaryText)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Go Back") }
            }
        }
        return
    }

    val completedDatesSet = remember(habit.completedDatesJson) {
        try {
            val array = JSONArray(habit.completedDatesJson)
            (0 until array.length()).map { array.getString(it) }.toSet()
        } catch (e: Exception) {
            emptySet()
        }
    }

    val isDoneToday = completedDatesSet.contains(todayDate)

    // Current Month Calendar Grid
    val monthDays = remember {
        val list = mutableListOf<String>()
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        for (i in 1..maxDays) {
            cal.set(Calendar.DAY_OF_MONTH, i)
            list.add(sdf.format(cal.time))
        }
        list
    }

    val monthName = remember {
        SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Calendar.getInstance().time)
    }

    val monthlyConsistencyRate = remember(completedDatesSet, monthDays) {
        val daysInMonthPassed = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val doneCountThisMonth = monthDays.take(daysInMonthPassed).count { completedDatesSet.contains(it) }
        if (daysInMonthPassed > 0) (doneCountThisMonth * 100) / daysInMonthPassed else 0
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory)
            .testTag("habit_detail_screen")
    ) {
        // 1. Top Bar
        Surface(color = White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("habit_detail_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Habit Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { isEditing = true },
                        modifier = Modifier.testTag("habit_detail_edit")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Habit", tint = DarkGreen)
                    }

                    IconButton(
                        onClick = {
                            onDeleteHabit(habit)
                            onBack()
                        },
                        modifier = Modifier.testTag("habit_detail_delete")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Habit", tint = SoftCoral)
                    }
                }
            }
        }

        // 2. Body
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Habit Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = BorderStroke(1.dp, SoftBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = PaleGreen,
                                    modifier = Modifier.size(54.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(habit.iconEmoji, fontSize = 28.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText
                                    )
                                    Text(
                                        text = "${habit.category} • ${habit.frequency}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SecondaryText
                                    )
                                }
                            }
                        }

                        if (habit.description.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = habit.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SecondaryText,
                                lineHeight = 20.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Complete Today Action Button
                        Button(
                            onClick = { onToggleHabit(habit) },
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDoneToday) PaleGreen else PrimaryGreen,
                                contentColor = if (isDoneToday) DarkGreen else White
                            ),
                            border = if (isDoneToday) BorderStroke(1.dp, SoftGreen) else null,
                            modifier = Modifier.fillMaxWidth().height(46.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isDoneToday) "Completed Today! Tap to undo" else "Complete for Today",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            // Streak & Metrics Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = BorderStroke(1.dp, SoftBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${habit.currentStreak}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                            Text("Current Streak", fontSize = 12.sp, color = SecondaryText)
                        }
                        Box(modifier = Modifier.width(1.dp).height(40.dp).background(SoftBorder))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${habit.bestStreak}",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreen
                            )
                            Text("Best Streak", fontSize = 12.sp, color = SecondaryText)
                        }
                        Box(modifier = Modifier.width(1.dp).height(40.dp).background(SoftBorder))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$monthlyConsistencyRate%",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                            Text("Consistency", fontSize = 12.sp, color = SecondaryText)
                        }
                    }
                }
            }

            // Habit Calendar History
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = White),
                    border = BorderStroke(1.dp, SoftBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Habit Calendar History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )
                            Text(
                                text = monthName,
                                style = MaterialTheme.typography.labelMedium,
                                color = SecondaryText
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Grid of days
                        val daysChunked = monthDays.chunked(7)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            daysChunked.forEach { week ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    week.forEach { dateStr ->
                                        val dayNum = dateStr.substringAfterLast("-").toIntOrNull() ?: 1
                                        val isCompleted = completedDatesSet.contains(dateStr)
                                        val isToday = dateStr == todayDate

                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(RoundedCornerShape(RadiusSmall))
                                                .background(
                                                    if (isCompleted) PrimaryGreen
                                                    else if (isToday) PaleGreen
                                                    else WarmCream
                                                )
                                                .then(if (isToday) Modifier.background(PaleGreen) else Modifier),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$dayNum",
                                                fontSize = 12.sp,
                                                fontWeight = if (isToday || isCompleted) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isCompleted) White else if (isToday) DarkGreen else SecondaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(PrimaryGreen))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Completed", fontSize = 11.sp, color = SecondaryText)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(PaleGreen))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Today", fontSize = 11.sp, color = SecondaryText)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(WarmCream))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Skipped", fontSize = 11.sp, color = SecondaryText)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // ============================================================
    // EDIT HABIT DIALOG
    // Allows updating habit title, description, category, frequency, emoji
    // ============================================================
    if (isEditing) {
        var editTitle by remember { mutableStateOf(habit.title) }
        var editDesc by remember { mutableStateOf(habit.description) }
        var editCategory by remember { mutableStateOf(habit.category) }
        var editFrequency by remember { mutableStateOf(habit.frequency) }
        var editDays by remember { mutableStateOf(habit.targetDaysPerWeek.toString()) }
        var editEmoji by remember { mutableStateOf(habit.iconEmoji) }

        AlertDialog(
            onDismissRequest = { isEditing = false },
            containerColor = White,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text("Edit Habit", fontWeight = FontWeight.Bold, color = PrimaryText)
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
                            isEditing = false
                        }
                    },
                    shape = RoundedCornerShape(RadiusMedium),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkGreen, contentColor = White)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { isEditing = false }) {
                    Text("Cancel", color = SecondaryText)
                }
            }
        )
    }
}
