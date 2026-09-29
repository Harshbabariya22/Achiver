package com.example.ui.screens.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.NotificationItemEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItemEntity>,
    onMarkAllRead: () -> Unit,
    onClearAll: () -> Unit,
    onTriggerMorning: () -> Unit,
    onTriggerEvening: () -> Unit,
    onTriggerEndOfDay: () -> Unit,
    onTriggerNudge: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }

    // Reminder Timer States (Customizable)
    var morningTime by remember { mutableStateOf("08:00 AM") }
    var eveningTime by remember { mutableStateOf("07:00 PM") }
    var endOfDayTime by remember { mutableStateOf("09:30 PM") }
    var nudgeInterval by remember { mutableStateOf("Every 3 Hours") }

    var morningEnabled by remember { mutableStateOf(true) }
    var eveningEnabled by remember { mutableStateOf(true) }
    var endOfDayEnabled by remember { mutableStateOf(true) }
    var nudgeEnabled by remember { mutableStateOf(true) }

    var showTimePickerModal by remember { mutableStateOf<String?>(null) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmIvory)
            .testTag("notifications_screen")
    ) {
        // Top bar
        Surface(color = White, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("notifications_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = PrimaryText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Notifications & Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                }

                Row {
                    TextButton(onClick = onMarkAllRead) {
                        Text("Mark all read", fontSize = 12.sp, color = PrimaryGreen)
                    }
                    IconButton(onClick = onClearAll) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear all", tint = SecondaryText)
                    }
                }
            }
        }

        // Main Content List
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Permission Banner if needed
            if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = CardDefaults.cardColors(containerColor = SoftCoral.copy(alpha = 0.2f)),
                        border = BorderStroke(1.dp, SoftCoral)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🔔", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Enable Push Notifications", fontWeight = FontWeight.Bold, color = PrimaryText, fontSize = 14.sp)
                                Text("Receive daily morning hustle and evening task alerts on time.", fontSize = 12.sp, color = SecondaryText)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                            ) {
                                Text("Allow", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // 2. The 3 Main Reminders & Intraday Hub Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(1.dp, SoftBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = PaleGreen,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Alarm, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text("Daily Reminder Hub", fontWeight = FontWeight.Bold, color = PrimaryText, fontSize = 16.sp)
                                    Text("Customize times & test reminders instantly", fontSize = 12.sp, color = SecondaryText)
                                }
                            }
                        }

                        HorizontalDivider(color = SoftBorder)

                        // 1. Morning Hustle Reminder
                        ReminderScheduleRow(
                            emoji = "☀️",
                            title = "Morning Hustle Kick-off",
                            description = "Start your hustle & review daily goals",
                            time = morningTime,
                            isEnabled = morningEnabled,
                            onToggle = { morningEnabled = it },
                            onTest = {
                                onTriggerMorning()
                                snackbarMessage = "Triggered: Morning Hustle Reminder!"
                            },
                            onChangeTime = { showTimePickerModal = "Morning" }
                        )

                        HorizontalDivider(color = SoftBorder.copy(alpha = 0.5f))

                        // 2. Evening Task Completion Reminder
                        ReminderScheduleRow(
                            emoji = "🌙",
                            title = "Evening Task Completion Alert",
                            description = "Check pending items & wrap up tasks",
                            time = eveningTime,
                            isEnabled = eveningEnabled,
                            onToggle = { eveningEnabled = it },
                            onTest = {
                                onTriggerEvening()
                                snackbarMessage = "Triggered: Evening Task Completion Alert!"
                            },
                            onChangeTime = { showTimePickerModal = "Evening" }
                        )

                        HorizontalDivider(color = SoftBorder.copy(alpha = 0.5f))

                        // 3. End of Day Planning Reminder
                        ReminderScheduleRow(
                            emoji = "📝",
                            title = "End of Day Planning & Review",
                            description = "Plan tomorrow's task list & reflection",
                            time = endOfDayTime,
                            isEnabled = endOfDayEnabled,
                            onToggle = { endOfDayEnabled = it },
                            onTest = {
                                onTriggerEndOfDay()
                                snackbarMessage = "Triggered: End of Day Planning Reminder!"
                            },
                            onChangeTime = { showTimePickerModal = "Planning" }
                        )

                        HorizontalDivider(color = SoftBorder.copy(alpha = 0.5f))

                        // 4. Intraday Focus Nudges
                        ReminderScheduleRow(
                            emoji = "⚡",
                            title = "Intraday Focus Nudge",
                            description = "Periodic prompts to fulfill tasks",
                            time = nudgeInterval,
                            isEnabled = nudgeEnabled,
                            onToggle = { nudgeEnabled = it },
                            onTest = {
                                onTriggerNudge()
                                snackbarMessage = "Triggered: Intraday Focus Nudge!"
                            },
                            onChangeTime = { showTimePickerModal = "Nudge" }
                        )
                    }
                }
            }

            // 3. Notification History Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Notifications & Feed",
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "${notifications.size} total",
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }
            }

            // 4. Notifications List or Empty State
            if (notifications.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "All caught up!",
                        message = "Tap 'Test Now' on any reminder above to simulate notification alerts.",
                        actionText = "Trigger Morning Hustle",
                        onActionClick = {
                            onTriggerMorning()
                            snackbarMessage = "Triggered: Morning Hustle Reminder!"
                        },
                        iconEmoji = "🔔"
                    )
                }
            } else {
                items(notifications) { notif ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.isRead) White else PaleGreen
                        ),
                        border = BorderStroke(1.dp, if (notif.isRead) SoftBorder else SoftGreen),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (notif.isRead) WarmCream else White,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when (notif.type) {
                                            "MORNING" -> Icons.Default.WbSunny
                                            "EVENING" -> Icons.Default.NightlightRound
                                            "PLANNING" -> Icons.Default.EditCalendar
                                            "NUDGE" -> Icons.Default.Bolt
                                            else -> Icons.Default.Notifications
                                        },
                                        contentDescription = null,
                                        tint = if (notif.isRead) SecondaryText else PrimaryGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = notif.title,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryText,
                                        fontSize = 14.sp
                                    )
                                    val dateStr = remember(notif.createdAt) {
                                        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(notif.createdAt))
                                    }
                                    Text(
                                        text = dateStr,
                                        fontSize = 11.sp,
                                        color = SecondaryText
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = notif.message,
                                    fontSize = 13.sp,
                                    color = SecondaryText,
                                    lineHeight = 18.sp
                                )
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

    // Snackbar for instant feedback
    snackbarMessage?.let { msg ->
        androidx.compose.material3.Snackbar(
            action = {
                TextButton(onClick = { snackbarMessage = null }) {
                    Text("OK", color = PrimaryGreen)
                }
            },
            modifier = Modifier.padding(16.dp),
            containerColor = PrimaryText,
            contentColor = White
        ) {
            Text(msg, fontSize = 13.sp)
        }
    }

    // Time Customization Dialog
    showTimePickerModal?.let { reminderType ->
        var tempTime by remember {
            mutableStateOf(
                when (reminderType) {
                    "Morning" -> morningTime
                    "Evening" -> eveningTime
                    "Planning" -> endOfDayTime
                    else -> nudgeInterval
                }
            )
        }

        AlertDialog(
            onDismissRequest = { showTimePickerModal = null },
            title = { Text("Customize $reminderType Schedule", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Select time or interval for your $reminderType notification:", fontSize = 13.sp, color = SecondaryText)
                    OutlinedTextField(
                        value = tempTime,
                        onValueChange = { tempTime = it },
                        label = { Text("Time / Interval (e.g. 08:30 AM)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        when (reminderType) {
                            "Morning" -> morningTime = tempTime
                            "Evening" -> eveningTime = tempTime
                            "Planning" -> endOfDayTime = tempTime
                            "Nudge" -> nudgeInterval = tempTime
                        }
                        showTimePickerModal = null
                        snackbarMessage = "$reminderType schedule updated to $tempTime!"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePickerModal = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ReminderScheduleRow(
    emoji: String,
    title: String,
    description: String,
    time: String,
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onTest: () -> Unit,
    onChangeTime: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(emoji, fontSize = 22.sp)
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, color = PrimaryText, fontSize = 13.sp)
                Text(description, fontSize = 11.sp, color = SecondaryText)
                Spacer(modifier = Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = PaleGreen,
                    modifier = Modifier.clickable { onChangeTime() }
                ) {
                    Text(
                        text = "⏰ $time (Tap to change)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryGreen,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(
                onClick = onTest,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.height(30.dp),
                border = BorderStroke(1.dp, PrimaryGreen)
            ) {
                Text("Test Now", fontSize = 10.sp, color = PrimaryGreen)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = isEnabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(checkedThumbColor = PrimaryGreen)
            )
        }
    }
}
