package com.example.ui.screens.experiments

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Delete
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
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExperimentEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import org.json.JSONArray

@Composable
fun ExperimentsScreen(
    experiments: List<ExperimentEntity>,
    onCreateExperiment: (title: String, hypothesis: String, metric: String, durationDays: Int) -> Unit,
    onAddObservation: (ExperimentEntity, String) -> Unit,
    onCompleteExperiment: (ExperimentEntity, String, Int) -> Unit,
    onDeleteExperiment: (ExperimentEntity) -> Unit,
    onBack: () -> Unit,
    onUpdateObservation: (ExperimentEntity, String) -> Unit = { _, _ -> },
    onDeleteExperiments: (List<ExperimentEntity>) -> Unit = { _ -> }
) {
    BackHandler { onBack() }

    val colors = AchieverTheme.colors
    var showCreateDialog by remember { mutableStateOf(false) }
    var selectedForObservation by remember { mutableStateOf<ExperimentEntity?>(null) }
    var editingObservationsFor by remember { mutableStateOf<ExperimentEntity?>(null) }
    var selectedForCompletion by remember { mutableStateOf<ExperimentEntity?>(null) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("experiments_screen")
    ) {
        // Top bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("experiments_back_button")) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Growth Experiments 🧪",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Test hypotheses on focus, health, and habits",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (selectedIds.isNotEmpty()) {
                        Button(
                            onClick = {
                                val toDelete = experiments.filter { selectedIds.contains(it.id) }
                                onDeleteExperiments(toDelete)
                                selectedIds = emptySet()
                            },
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Delete Selected (${selectedIds.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = { showCreateDialog = true },
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("add_experiment_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = colors.purpleContainer),
                    border = BorderStroke(1.dp, colors.purple.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Science, contentDescription = null, tint = colors.purple)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "The Scientist's Mindset",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.purple
                            )
                            Text(
                                text = "Treat habits and routines as 14-day experiments rather than permanent pressure.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }
            }

            if (experiments.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No active experiments",
                        message = "Form a hypothesis (e.g., 'Writing 3 priorities before sleep reduces morning fog') and track it for 14 days.",
                        actionText = "Start An Experiment",
                        onActionClick = { showCreateDialog = true },
                        iconEmoji = "🧪"
                    )
                }
            } else {
                items(experiments) { exp ->
                    val observationsList = remember(exp.observationsJson) {
                        try {
                            val array = JSONArray(exp.observationsJson)
                            (0 until array.length()).map { array.getString(it) }
                        } catch (e: Exception) {
                            emptyList()
                        }
                    }

                    val isSelected = selectedIds.contains(exp.id)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedIds = if (isSelected) selectedIds - exp.id else selectedIds + exp.id
                            },
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else if (exp.status == "COMPLETED") colors.green.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    androidx.compose.material3.Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            selectedIds = if (checked == true) selectedIds + exp.id else selectedIds - exp.id
                                        }
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = exp.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${exp.durationDays}-Day Experiment • Starts ${exp.startDate}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(RadiusSmall),
                                        color = if (exp.status == "COMPLETED") colors.greenContainer else colors.blueContainer
                                    ) {
                                        Text(
                                            text = exp.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (exp.status == "COMPLETED") colors.green else colors.blue,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteExperiment(exp) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            androidx.compose.material.icons.Icons.Default.Delete,
                                            contentDescription = "Delete Experiment",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Hypothesis: \"${exp.hypothesis}\"",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                lineHeight = 20.sp
                            )

                            if (exp.metricToObserve.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Metric: ${exp.metricToObserve}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (observationsList.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Today's Observations (${observationsList.size}):",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.purple
                                    )
                                    TextButton(
                                        onClick = { editingObservationsFor = exp },
                                        contentPadding = PaddingValues(0.dp)
                                    ) {
                                        Text("Edit Observations", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    observationsList.takeLast(3).forEach { obs ->
                                        Text(
                                            text = "• $obs",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            if (exp.conclusion.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(RadiusMedium),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Conclusion:",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = exp.conclusion,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Action buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (exp.status != "COMPLETED") {
                                    Button(
                                        onClick = { selectedForObservation = exp },
                                        shape = RoundedCornerShape(RadiusMedium),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                        modifier = Modifier.weight(1f).height(38.dp)
                                    ) {
                                        Text("Today Observation", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }

                                    Button(
                                        onClick = { selectedForCompletion = exp },
                                        shape = RoundedCornerShape(RadiusMedium),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        modifier = Modifier.weight(1f).height(38.dp)
                                    ) {
                                        Text("Complete", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog: New Experiment
    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var hypothesis by remember { mutableStateOf("") }
        var metric by remember { mutableStateOf("") }
        var duration by remember { mutableStateOf("14") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text(
                    "Launch New Experiment",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Experiment Title") },
                        placeholder = { Text("e.g. 90-min Deep Work Block") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hypothesis,
                        onValueChange = { hypothesis = it },
                        label = { Text("Hypothesis") },
                        placeholder = { Text("If I do X, then Y will improve because...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = metric,
                        onValueChange = { metric = it },
                        label = { Text("Metric to Observe") },
                        placeholder = { Text("e.g. Daily focus score (1-10)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank() && hypothesis.isNotBlank()) {
                            onCreateExperiment(title, hypothesis, metric, duration.toIntOrNull() ?: 14)
                            showCreateDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(RadiusMedium)
                ) {
                    Text("Launch")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Modal Dialog: Log Observation
    if (selectedForObservation != null) {
        var note by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { selectedForObservation = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text(
                    "Log Observation",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("What happened today? Any notable effect or friction?") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (note.isNotBlank()) {
                            onAddObservation(selectedForObservation!!, note)
                            selectedForObservation = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(RadiusMedium)
                ) {
                    Text("Save Observation")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedForObservation = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Modal Dialog: Complete Experiment
    if (selectedForCompletion != null) {
        var conclusion by remember { mutableStateOf("") }
        var rating by remember { mutableIntStateOf(4) }

        AlertDialog(
            onDismissRequest = { selectedForCompletion = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text(
                    "Complete Experiment",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "What did you conclude from this test?",
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    OutlinedTextField(
                        value = conclusion,
                        onValueChange = { conclusion = it },
                        placeholder = { Text("e.g. Keeping the screen off was 80% effective. Making this a permanent habit.") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Rating: $rating / 5 stars",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                        Row {
                            (1..5).forEach { star ->
                                IconButton(onClick = { rating = star }, modifier = Modifier.size(32.dp)) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (star <= rating) colors.gold else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCompleteExperiment(selectedForCompletion!!, conclusion, rating)
                        selectedForCompletion = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(RadiusMedium)
                ) {
                    Text("Wrap Up Experiment")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedForCompletion = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }

    // Modal Dialog: Edit Observations
    if (editingObservationsFor != null) {
        val expToEdit = editingObservationsFor!!
        val currentObsList = remember(expToEdit.observationsJson) {
            try {
                val array = JSONArray(expToEdit.observationsJson)
                (0 until array.length()).map { array.getString(it) }.toMutableList()
            } catch (_: Exception) {
                mutableListOf()
            }
        }
        var editedList by remember { mutableStateOf(currentObsList.toList()) }

        AlertDialog(
            onDismissRequest = { editingObservationsFor = null },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(RadiusLarge),
            title = {
                Text("Edit Observations", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (editedList.isEmpty()) {
                        Text("No observations logged yet.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        editedList.forEachIndexed { idx, obsText ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = obsText,
                                    onValueChange = { newVal ->
                                        val mutable = editedList.toMutableList()
                                        mutable[idx] = newVal
                                        editedList = mutable
                                    },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                IconButton(onClick = {
                                    val mutable = editedList.toMutableList()
                                    mutable.removeAt(idx)
                                    editedList = mutable
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete observation", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val arr = JSONArray()
                        editedList.filter { it.isNotBlank() }.forEach { arr.put(it) }
                        onUpdateObservation(expToEdit, arr.toString())
                        editingObservationsFor = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Save Observations")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingObservationsFor = null }) {
                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        )
    }
}
