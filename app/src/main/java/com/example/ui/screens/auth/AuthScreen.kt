package com.example.ui.screens.auth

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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AchieverLeafLogo
import com.example.ui.components.HikerPeacefulIllustration
import com.example.ui.components.SereneMountainLandscape
import com.example.ui.components.calmTextFieldColors
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.PaleGreen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White

@Composable
fun AuthScreen(
    onSignIn: (email: String, name: String) -> Unit,
    onCompleteOnboarding: (name: String, focusAreas: List<String>, firstGoal: String, targetDate: String) -> Unit
) {
    // Stage: 0 = Splash, 1 = Onboarding Carousel, 2 = Login / Register Form, 3 = Goal Setup
    var currentStage by remember { mutableIntStateOf(0) }
    var isRegisterMode by remember { mutableStateOf(false) }

    var name by remember { mutableStateOf("Alex") }
    var email by remember { mutableStateOf("alex@achiever.app") }
    var password by remember { mutableStateOf("••••••••") }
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
            // SCREEN 1: SPLASH SCREEN (from design image)
            0 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Spacer(modifier = Modifier.height(10.dp))

                    // Brand logo & title
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AchieverLeafLogo(modifier = Modifier.size(68.dp), tint = PrimaryGreen)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Achiever",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = PrimaryText
                        )
                        Text(
                            text = "Plan · Do · Learn · Grow",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = SecondaryText,
                            letterSpacing = 1.sp
                        )
                    }

                    // Nature illustration banner
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp)
                            .clip(RoundedCornerShape(RadiusLarge)),
                        color = PaleGreen,
                        shape = RoundedCornerShape(RadiusLarge),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                    ) {
                        SereneMountainLandscape(modifier = Modifier.fillMaxSize())
                    }

                    // Footer actions
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "A better you",
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = SecondaryText
                            )
                            Text(
                                text = "One step at a time",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = PrimaryText
                            )
                        }

                        Button(
                            onClick = { currentStage = 1 },
                            shape = RoundedCornerShape(RadiusLarge),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen,
                                contentColor = White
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
                        }

                        Row(
                            modifier = Modifier.clickable {
                                isRegisterMode = false
                                currentStage = 2
                            },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Already have an account? ",
                                style = MaterialTheme.typography.bodySmall,
                                color = SecondaryText
                            )
                            Text(
                                text = "Login",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            // SCREEN 2: ONBOARDING (from design image)
            1 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 28.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top skip row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "Skip",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = SecondaryText,
                            modifier = Modifier
                                .clickable {
                                    onCompleteOnboarding(
                                        name.ifBlank { "Alex" },
                                        selectedAreas.toList(),
                                        firstGoalTitle.ifBlank { "Become Full Stack Developer" },
                                        targetDate
                                    )
                                }
                                .padding(8.dp)
                        )
                    }

                    // Content
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Turn your goals\ninto a brighter you",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = PrimaryText,
                            lineHeight = 32.sp
                        )
                        Text(
                            text = "Plan your day, build good habits, develop skills and track your progress — all in one place.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = SecondaryText
                        )
                    }

                    // Hiker illustration
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(RadiusLarge)),
                        shape = RoundedCornerShape(RadiusLarge),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                    ) {
                        HikerPeacefulIllustration(modifier = Modifier.fillMaxSize())
                    }

                    // Dots indicator
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(PrimaryGreen)
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SoftGreen)
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SoftGreen)
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(SoftGreen)
                        )
                    }

                    // Action button
                    Button(
                        onClick = { currentStage = 3 },
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGreen,
                            contentColor = White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("onboarding_lets_begin_btn")
                    ) {
                        Text(
                            text = "Let's Begin",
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
                }
            }

            // STAGE 2: LOGIN / REGISTER FORM
            2 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AchieverLeafLogo(modifier = Modifier.size(56.dp), tint = PrimaryGreen)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isRegisterMode) "Create Your Account" else "Welcome Back",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = PrimaryText
                    )
                    Text(
                        text = if (isRegisterMode) "Begin your peaceful journey of growth" else "Continue making mindful progress",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = SecondaryText
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(RadiusLarge),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, SoftBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (isRegisterMode) {
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { name = it },
                                    label = { Text("Your Name") },
                                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryGreen) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = calmTextFieldColors()
                                )
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address") },
                                leadingIcon = { Icon(Icons.Default.Mail, contentDescription = null, tint = PrimaryGreen) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = calmTextFieldColors()
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { 
                                    password = it 
                                    authErrorMessage = null
                                },
                                label = { Text("Password") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = PrimaryGreen) },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth(),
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
                                        color = PrimaryGreen,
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
                                    color = androidx.compose.ui.graphics.Color(0xFFFBECE9),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = authErrorMessage ?: "",
                                        color = androidx.compose.ui.graphics.Color(0xFFC53030),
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
                                    if (password.length < 4) {
                                        authErrorMessage = "Password must be at least 4 characters."
                                        return@Button
                                    }
                                    authErrorMessage = null

                                    if (isRegisterMode) {
                                        if (cleanName.isEmpty()) {
                                            authErrorMessage = "Please enter your name."
                                            return@Button
                                        }
                                        currentStage = 3
                                    } else {
                                        onSignIn(cleanEmail, cleanName.ifBlank { "Alex" })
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
                                    .testTag("auth_submit_button")
                            ) {
                                Text(
                                    text = if (isRegisterMode) "Continue" else "Sign In",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (showForgotPasswordDialog) {
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = { showForgotPasswordDialog = false },
                            title = { Text("Reset Password", fontWeight = FontWeight.Bold) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (forgotPasswordSent) {
                                        Text(
                                            text = "A password reset link has been dispatched to $forgotPasswordEmail. Please check your inbox.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DarkGreen
                                        )
                                    } else {
                                        Text(
                                            text = "Enter your registered email address and we'll send you recovery instructions.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SecondaryText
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
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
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
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                                    ) {
                                        Text("Send Reset Link")
                                    }
                                }
                            },
                            dismissButton = {
                                if (!forgotPasswordSent) {
                                    androidx.compose.material3.TextButton(onClick = { showForgotPasswordDialog = false }) {
                                        Text("Cancel", color = SecondaryText)
                                    }
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.clickable { isRegisterMode = !isRegisterMode },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isRegisterMode) "Already have an account? " else "Don't have an account? ",
                            style = MaterialTheme.typography.bodySmall,
                            color = SecondaryText
                        )
                        Text(
                            text = if (isRegisterMode) "Sign In" else "Register",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { currentStage = 0 },
                        shape = RoundedCornerShape(RadiusLarge),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("← Back to Welcome", color = SecondaryText)
                    }
                }
            }

            // STAGE 3: ONBOARDING GOAL CREATION (Select Focus Areas & First Goal)
            3 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Choose Your Growth Focus",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = PrimaryText
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Select what areas matter most to you right now",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = SecondaryText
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
                                            selectedContainerColor = SoftGreen,
                                            selectedLabelColor = DarkGreen,
                                            containerColor = White,
                                            labelColor = PrimaryText
                                        )
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    OutlinedTextField(
                        value = firstGoalTitle,
                        onValueChange = { firstGoalTitle = it },
                        label = { Text("What is your primary milestone?") },
                        placeholder = { Text("e.g. Become Full Stack Developer") },
                        modifier = Modifier.fillMaxWidth(),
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
                            containerColor = PrimaryGreen,
                            contentColor = White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("onboarding_complete_btn")
                    ) {
                        Text("Enter Achiever", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
