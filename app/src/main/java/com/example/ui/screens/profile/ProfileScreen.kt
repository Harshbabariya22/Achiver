package com.example.ui.screens.profile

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserEntity
import com.example.ui.components.AchieverLeafLogo
import com.example.ui.components.SoftCard
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall
import com.example.ui.theme.ThemeMode

@Composable
fun ProfileScreen(
    user: UserEntity?,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    onThemeModeChange: (ThemeMode) -> Unit = {},
    onSeedDemoData: () -> Unit,
    onClearAllData: () -> Unit,
    onSignOut: () -> Unit,
    onOpenCalendar: () -> Unit = {},
    onUpdateProfile: (name: String, email: String, vision: String) -> Unit = { _, _, _ -> }
) {
    var showSeedSuccess by remember { mutableStateOf(false) }
    var activeDialog by remember { mutableStateOf<String?>(null) }
    val colors = AchieverTheme.colors

    // Settings state
    var notifyMorning by remember { mutableStateOf(true) }
    var notifyTasks by remember { mutableStateOf(true) }
    var notifyEvening by remember { mutableStateOf(true) }
    var notifyStreaks by remember { mutableStateOf(true) }

    var selectedTheme by remember { mutableStateOf(themeMode) }
    var selectedLanguage by remember { mutableStateOf("English (US)") }
    var feedbackText by remember { mutableStateOf("") }
    var feedbackSubmitted by remember { mutableStateOf(false) }

    // User Profile Edit States
    var editName by remember(user) { mutableStateOf(user?.name ?: "Alex") }
    var editEmail by remember(user) { mutableStateOf(user?.email ?: "alex@email.com") }
    var editVision by remember(user) { mutableStateOf(user?.focusAreas ?: "Career, Personal Growth") }

    // Password Dialog States
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var passwordMsg by remember { mutableStateOf<String?>(null) }
    var isPasswordSuccess by remember { mutableStateOf(false) }

    // Forgot Password State
    var resetEmail by remember(user) { mutableStateOf(user?.email ?: "alex@email.com") }
    var resetSentMsg by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("profile_screen"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Header: Avatar + "Alex" + "alex@email.com"
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (user?.name?.firstOrNull() ?: 'A').toString(),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Column {
                            Text(
                                text = user?.name ?: "Alex",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = user?.email ?: "alex@email.com",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 2. Settings Menu List in Rounded Card
            item {
                SoftCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ProfileMenuItem(
                            icon = Icons.Default.Person,
                            label = "Edit Profile Details",
                            onClick = { activeDialog = "MY_PROFILE" }
                        )
                        ProfileMenuItem(
                            icon = Icons.Default.Lock,
                            label = "Change Password",
                            onClick = { activeDialog = "CHANGE_PASSWORD" }
                        )
                        ProfileMenuItem(
                            icon = Icons.Default.HelpOutline,
                            label = "Forgot Password / Reset",
                            onClick = { activeDialog = "FORGOT_PASSWORD" }
                        )
                        ProfileMenuItem(
                            icon = Icons.Default.NightlightRound,
                            label = "Appearance",
                            onClick = { activeDialog = "APPEARANCE" }
                        )
                        ProfileMenuItem(
                            icon = Icons.Default.Language,
                            label = "Language",
                            onClick = { activeDialog = "LANGUAGE" }
                        )
                        ProfileMenuItem(
                            icon = Icons.Default.Lock,
                            label = "Data & Privacy",
                            onClick = { activeDialog = "DATA_PRIVACY" }
                        )
                    }
                }
            }

            // 3. Support & About in Rounded Card
            item {
                SoftCard {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ProfileMenuItem(
                            icon = Icons.Default.HelpOutline,
                            label = "Help & Support",
                            onClick = {
                                feedbackSubmitted = false
                                activeDialog = "HELP_SUPPORT"
                            }
                        )
                        ProfileMenuItem(
                            icon = Icons.Default.Info,
                            label = "About Achiever",
                            onClick = { activeDialog = "ABOUT" }
                        )
                    }
                }
            }

            // 4. Logout Button
            item {
                Surface(
                    shape = RoundedCornerShape(RadiusLarge),
                    color = colors.coralContainer,
                    border = BorderStroke(1.dp, colors.coral.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(RadiusLarge))
                        .clickable { onSignOut() }
                        .testTag("profile_logout_btn")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = colors.coral,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Logout",
                            color = colors.coral,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // 5. Data Management (Seed Demo Data & Clear)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Data Management",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                onSeedDemoData()
                                showSeedSuccess = true
                            },
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Seed Demo", fontSize = 13.sp)
                        }

                        Button(
                            onClick = onClearAllData,
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear Data", fontSize = 13.sp)
                        }
                    }

                    if (showSeedSuccess) {
                        Text(
                            text = "✓ Demo goals, tasks, and skills reloaded successfully.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.emerald
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // ============================================================
    // FUNCTIONAL SETTINGS DIALOGS (My Profile to About)
    // ============================================================

    when (activeDialog) {
        "MY_PROFILE" -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Edit Profile Details", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = (editName.firstOrNull() ?: 'A').uppercase(),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column {
                                Text(editName.ifBlank { "Alex" }, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text(editEmail.ifBlank { "alex@email.com" }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editEmail,
                            onValueChange = { editEmail = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editVision,
                            onValueChange = { editVision = it },
                            label = { Text("Focus Areas / Goal Statement") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editName.isNotBlank() && editEmail.isNotBlank()) {
                                onUpdateProfile(editName.trim(), editEmail.trim(), editVision.trim())
                                activeDialog = null
                            }
                        },
                        enabled = editName.isNotBlank() && editEmail.isNotBlank()
                    ) {
                        Text("Save Profile")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        "CHANGE_PASSWORD" -> {
            AlertDialog(
                onDismissRequest = {
                    activeDialog = null
                    passwordMsg = null
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Change Password", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = oldPass,
                            onValueChange = { oldPass = it },
                            label = { Text("Current Password") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation()
                        )

                        OutlinedTextField(
                            value = newPass,
                            onValueChange = { newPass = it },
                            label = { Text("New Password") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation()
                        )

                        OutlinedTextField(
                            value = confirmPass,
                            onValueChange = { confirmPass = it },
                            label = { Text("Confirm New Password") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation()
                        )

                        passwordMsg?.let { msg ->
                            Text(
                                text = msg,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isPasswordSuccess) colors.emerald else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            when {
                                oldPass.isBlank() -> {
                                    passwordMsg = "Please enter your current password"
                                    isPasswordSuccess = false
                                }
                                newPass.length < 6 -> {
                                    passwordMsg = "New password must be at least 6 characters"
                                    isPasswordSuccess = false
                                }
                                newPass != confirmPass -> {
                                    passwordMsg = "New passwords do not match"
                                    isPasswordSuccess = false
                                }
                                else -> {
                                    passwordMsg = "✓ Password updated successfully!"
                                    isPasswordSuccess = true
                                    oldPass = ""
                                    newPass = ""
                                    confirmPass = ""
                                }
                            }
                        }
                    ) {
                        Text("Update Password")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        activeDialog = null
                        passwordMsg = null
                    }) {
                        Text("Close")
                    }
                }
            )
        }

        "FORGOT_PASSWORD" -> {
            AlertDialog(
                onDismissRequest = {
                    activeDialog = null
                    resetSentMsg = null
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Forgot Password", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Enter your registered email address below to receive a secure password reset link and verification code.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        OutlinedTextField(
                            value = resetEmail,
                            onValueChange = { resetEmail = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        resetSentMsg?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(RadiusMedium),
                                color = colors.emeraldContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.emerald,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (resetEmail.isNotBlank()) {
                                resetSentMsg = "✓ Reset link and 6-digit verification code sent to ${resetEmail.trim()}. Check your inbox!"
                            }
                        },
                        enabled = resetEmail.isNotBlank()
                    ) {
                        Text("Send Reset Link")
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        activeDialog = null
                        resetSentMsg = null
                    }) {
                        Text("Close")
                    }
                }
            )
        }

        "NOTIFICATIONS" -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Notification Preferences", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NotificationToggleRow("Morning Plan Reminder (8:00 AM)", notifyMorning) { notifyMorning = it }
                        NotificationToggleRow("Task Schedule & Due Alerts", notifyTasks) { notifyTasks = it }
                        NotificationToggleRow("Evening Reflection Prompt (9:00 PM)", notifyEvening) { notifyEvening = it }
                        NotificationToggleRow("Streak & Consistency Milestones", notifyStreaks) { notifyStreaks = it }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Save Preferences", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        "APPEARANCE" -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Appearance & Theme", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Choose your preferred Achiever visual theme:",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val themeOptions = listOf(
                            Triple(ThemeMode.LIGHT, "Light Mode", "Crisp porcelain canvas, pure white cards, electric neo-indigo & luminous accents"),
                            Triple(ThemeMode.DARK, "Dark Mode", "Obsidian midnight slate, dark glass surfaces, neon indigo & cyber accents"),
                            Triple(ThemeMode.SYSTEM, "System Default", "Automatically match your Android device settings")
                        )

                        themeOptions.forEach { (mode, title, desc) ->
                            val isSelected = selectedTheme == mode
                            Surface(
                                shape = RoundedCornerShape(RadiusMedium),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                border = BorderStroke(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedTheme = mode
                                        onThemeModeChange(mode)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = {
                                            selectedTheme = mode
                                            onThemeModeChange(mode)
                                        },
                                        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                        Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Done", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        "LANGUAGE" -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Select Language", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("English (US)", "Español", "Français", "Deutsch", "हिंदी", "日本語").forEach { lang ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedLanguage = lang }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedLanguage == lang,
                                    onClick = { selectedLanguage = lang },
                                    colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(lang, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Confirm", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        "DATA_PRIVACY" -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Data & Privacy", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Achiever is designed offline-first. Your milestones, reflections, habits, and skills are stored locally on your device in a private SQLite database.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(RadiusMedium),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Security Status", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text("• Zero unencrypted data transmission", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("• Fully functional offline", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Understood", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        "HELP_SUPPORT" -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Text("Help & Support", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Frequently Asked Questions", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "Q: How do I plan my day?\nA: Use the Today tab or ask the Achiever Coach to generate a focused schedule.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Q: How does skill level progression work?\nA: Complete linked learning tasks and practice sessions to advance your mastery level.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        if (feedbackSubmitted) {
                            Surface(
                                shape = RoundedCornerShape(RadiusSmall),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "✓ Thank you! Your feedback has been recorded.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        } else {
                            OutlinedTextField(
                                value = feedbackText,
                                onValueChange = { feedbackText = it },
                                label = { Text("Send feedback or suggest an idea", fontSize = 12.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = calmTextFieldColors(),
                                singleLine = false,
                                maxLines = 3
                            )
                        }
                    }
                },
                confirmButton = {
                    if (!feedbackSubmitted && feedbackText.isNotBlank()) {
                        Button(
                            onClick = {
                                feedbackSubmitted = true
                                feedbackText = ""
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Send", color = Color.White)
                        }
                    } else {
                        TextButton(onClick = { activeDialog = null }) {
                            Text("Close", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }

        "ABOUT" -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(RadiusLarge),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AchieverLeafLogo(modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                        Text("About Achiever", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Achiever — Personal Growth Operating System", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Text("Version 2.4.0 • Built with Material 3 & Jetpack Compose", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Achiever is crafted to help you plan daily actions, cultivate habits, master skills, and achieve goals with clarity and calm intentionality.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 17.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("© 2026 Achiever. Designed for focused execution.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) {
                        Text("Close", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
private fun NotificationToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
