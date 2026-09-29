package com.example.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AchieverLeafLogo
import com.example.ui.components.SereneMountainLandscape
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge

@Composable
fun AuthScreen(
    onSignIn: (email: String, name: String) -> Unit,
    onCompleteOnboarding: (name: String, focusAreas: List<String>, firstGoal: String, targetDate: String) -> Unit
) {
    val colors = AchieverTheme.colors
    // Stages: 
    // 0 = Welcome / Get Started Splash
    // 1 = Authentication / Login & Register Interface (Capturing profile details)
    // 2 = Onboarding (Focus Areas & First Goal Setup)
    var currentStage by remember { mutableIntStateOf(0) }
    var isRegisterMode by remember { mutableStateOf(true) }

    var name by remember { mutableStateOf("Alex") }
    var email by remember { mutableStateOf("alex@achiever.app") }
    var password by remember { mutableStateOf("") }
    var userBio by remember { mutableStateOf("Dedicated to growth, consistency, and daily execution.") }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }

    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    var forgotPasswordEmail by remember { mutableStateOf("") }
    var forgotPasswordSent by remember { mutableStateOf(false) }

    var selectedAreas by remember { mutableStateOf(setOf("Career", "Personal Growth", "Health")) }
    var firstGoalTitle by remember { mutableStateOf("Become Full Stack Developer") }
    var targetDate by remember { mutableStateOf("2027-12-31") }

    val allAreas = listOf(
        "Career", "Education", "Health", "Finance", "Business",
        "Personal Growth", "Relationships", "Travel", "Creativity"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        when (currentStage) {
            // STAGE 0: GET STARTED / WELCOME SPLASH SCREEN
            0 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // Brand logo & title
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AchieverLeafLogo(
                            modifier = Modifier.size(76.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Achiever",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Plan · Do · Learn · Grow",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.5.sp
                        )
                    }

                    // Gorgeous nature illustration banner
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(RadiusLarge)),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(RadiusLarge),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        SereneMountainLandscape(modifier = Modifier.fillMaxSize())
                    }

                    // Footer actions
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Your personal momentum engine",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Achieve mastery, one step at a time",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Button(
                            onClick = { 
                                isRegisterMode = true
                                currentStage = 1 
                            },
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("splash_get_started_btn")
                        ) {
                            Text(
                                text = "Get Started",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clickable {
                                    isRegisterMode = false
                                    currentStage = 1
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Already have an account? ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Login here",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // STAGE 1: AUTHENTICATION / LOGIN & REGISTER FORM (Saving profile details)
            1 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AchieverLeafLogo(modifier = Modifier.size(60.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isRegisterMode) "Create Your Account" else "Welcome Back",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isRegisterMode) "Enter your details to build your profile & secure your vault" else "Sign in to resume your daily streak & momentum",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (isRegisterMode) {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Full Name") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_name_input"),
                                    colors = calmTextFieldColors()
                                )

                                OutlinedTextField(
                                    value = userBio,
                                    onValueChange = { userBio = it },
                                    label = { Text("Profile Bio / Vision Statement") },
                                    leadingIcon = { Icon(Icons.Default.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("auth_bio_input"),
                                    colors = calmTextFieldColors()
                                )
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_email_input"),
                                colors = calmTextFieldColors()
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { 
                                    password = it 
                                    authErrorMessage = null
                                },
                                label = { Text(if (isRegisterMode) "Create Password" else "Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                visualTransformation = PasswordVisualTransformation(),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("auth_password_input"),
                                colors = calmTextFieldColors()
                            )

                            if (!isRegisterMode) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "Forgot password?",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier
                                            .clickable { 
                                                forgotPasswordEmail = email
                                                forgotPasswordSent = false
                                                showForgotPasswordDialog = true 
                                            }
                                            .padding(vertical = 4.dp)
                                            .testTag("auth_forgot_password_link")
                                    )
                                }
                            }

                            if (authErrorMessage != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.coralContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authErrorMessage ?: "",
                                        color = colors.coral,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    val cleanEmail = email.trim()
                                    val cleanName = name.trim()
                                    if (cleanEmail.isEmpty() || !cleanEmail.contains("@")) {
                                        authErrorMessage = "Please enter a valid email address."
                                        return@Button
                                    }
                                    if (password.isBlank() && isRegisterMode) {
                                        authErrorMessage = "Please create a password."
                                        return@Button
                                    }
                                    if (password.length < 4 && !isRegisterMode) {
                                        authErrorMessage = "Password must be at least 4 characters."
                                        return@Button
                                    }
                                    authErrorMessage = null

                                    // Trigger sign in / registration save
                                    onSignIn(cleanEmail, cleanName.ifBlank { "Alex" })

                                    if (isRegisterMode) {
                                        // Move to onboarding focus & goal setup stage
                                        currentStage = 2
                                    } else {
                                        // If login mode, can go straight to onboarding/home or complete
                                        currentStage = 2
                                    }
                                },
                                shape = RoundedCornerShape(RadiusLarge),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("auth_submit_button")
                            ) {
                                Text(
                                    text = if (isRegisterMode) "Continue to Onboarding" else "Sign In & Enter",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }

                    if (showForgotPasswordDialog) {
                        AlertDialog(
                            onDismissRequest = { showForgotPasswordDialog = false },
                            containerColor = MaterialTheme.colorScheme.surface,
                            title = { Text("Reset Password", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (forgotPasswordSent) {
                                        Text(
                                            text = "A password reset link has been dispatched to $forgotPasswordEmail. Please check your inbox.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.emerald
                                        )
                                    } else {
                                        Text(
                                            text = "Enter your registered email address and we'll send you recovery instructions.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedTextField(
                                            value = forgotPasswordEmail,
                                            onValueChange = { forgotPasswordEmail = it },
                                            label = { Text("Email Address") },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = calmTextFieldColors()
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                if (forgotPasswordSent) {
                                    Button(
                                        onClick = { showForgotPasswordDialog = false },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("Done")
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            if (forgotPasswordEmail.contains("@")) {
                                                forgotPasswordSent = true
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                    ) {
                                        Text("Send Reset Link")
                                    }
                                }
                            },
                            dismissButton = {
                                if (!forgotPasswordSent) {
                                    TextButton(onClick = { showForgotPasswordDialog = false }) {
                                        Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .clickable { isRegisterMode = !isRegisterMode }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isRegisterMode) "Already have an account? " else "Don't have an account? ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = if (isRegisterMode) "Sign In" else "Register",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { currentStage = 0 },
                        shape = RoundedCornerShape(RadiusLarge),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("← Back to Welcome", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // STAGE 2: ONBOARDING (Focus Areas & First Milestone Goal Setup)
            2 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AchieverLeafLogo(modifier = Modifier.size(52.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Choose Your Growth Focus",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Select what areas matter most to customize your dashboard & AI coach",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        allAreas.chunked(3).forEach { rowAreas ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowAreas.forEach { area ->
                                    val isSelected = selectedAreas.contains(area)
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            selectedAreas = if (isSelected) selectedAreas - area else selectedAreas + area
                                        },
                                        label = { Text(area, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            labelColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    OutlinedTextField(
                        value = firstGoalTitle,
                        onValueChange = { firstGoalTitle = it },
                        label = { Text("What is your primary milestone?") },
                        placeholder = { Text("e.g. Become Full Stack Developer") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_goal_input"),
                        colors = calmTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            onCompleteOnboarding(
                                name.ifBlank { "Alex" },
                                selectedAreas.toList(),
                                firstGoalTitle.ifBlank { "Become Full Stack Developer" },
                                targetDate
                            )
                        },
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("onboarding_complete_btn")
                    ) {
                        Text(
                            text = "Enter Achiever",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(onClick = { currentStage = 1 }) {
                        Text("← Back to Authentication", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
