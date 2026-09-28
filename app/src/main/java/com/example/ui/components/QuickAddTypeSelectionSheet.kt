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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.PaleGreen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.PrimaryText
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.SecondaryText
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.SoftLavender
import com.example.ui.theme.SoftSky
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmIvory
import com.example.ui.theme.White

data class QuickAddSelectionOption(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val iconBg: Color,
    val iconTint: Color,
    val tag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddTypeSelectionSheet(
    onDismiss: () -> Unit,
    onSelectTask: () -> Unit,
    onSelectGoal: () -> Unit,
    onSelectSkill: () -> Unit,
    onSelectResource: () -> Unit,
    onSelectHabit: () -> Unit,
    onSelectActivity: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = WarmIvory,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Surface(
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp),
                color = SoftBorder,
                shape = RoundedCornerShape(2.dp)
            ) {
                Box(modifier = Modifier.size(width = 36.dp, height = 4.dp))
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quick Add",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Select what to create. You'll jump straight to the section to configure complete details.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText,
                        lineHeight = 16.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("quick_add_selection_close")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = SecondaryText)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val options = listOf(
                QuickAddSelectionOption(
                    title = "Task",
                    description = "Schedule focused action, time, duration & priority",
                    icon = Icons.Default.CheckCircle,
                    iconBg = PaleGreen,
                    iconTint = PrimaryGreen,
                    tag = "quick_add_type_task",
                    onClick = onSelectTask
                ),
                QuickAddSelectionOption(
                    title = "Goal",
                    description = "Define milestone targets, timeline & long-term vision",
                    icon = Icons.Default.Flag,
                    iconBg = Color(0xFFFBECE9),
                    iconTint = SoftCoral,
                    tag = "quick_add_type_goal",
                    onClick = onSelectGoal
                ),
                QuickAddSelectionOption(
                    title = "Skill",
                    description = "Track skill mastery, practice hours & roadmap",
                    icon = Icons.Default.Psychology,
                    iconBg = SoftLavender,
                    iconTint = Color(0xFF6B588C),
                    tag = "quick_add_type_skill",
                    onClick = onSelectSkill
                ),
                QuickAddSelectionOption(
                    title = "Resource",
                    description = "Save learning article, book, video, tool or guide",
                    icon = Icons.Default.Book,
                    iconBg = SoftSky,
                    iconTint = SkyBlue,
                    tag = "quick_add_type_resource",
                    onClick = onSelectResource
                ),
                QuickAddSelectionOption(
                    title = "Habit",
                    description = "Build daily rituals, frequency & streak tracking",
                    icon = Icons.Default.Repeat,
                    iconBg = SoftGreen,
                    iconTint = DarkGreen,
                    tag = "quick_add_type_habit",
                    onClick = onSelectHabit
                ),
                QuickAddSelectionOption(
                    title = "Activity Log",
                    description = "Record completed work, energy & reflection notes",
                    icon = Icons.Default.History,
                    iconBg = SoftYellow,
                    iconTint = Color(0xFF91661A),
                    tag = "quick_add_type_activity",
                    onClick = onSelectActivity
                )
            )

            // 2-column or list cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.forEach { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(RadiusMedium))
                            .clickable { item.onClick() }
                            .testTag(item.tag),
                        shape = RoundedCornerShape(RadiusMedium),
                        colors = CardDefaults.cardColors(containerColor = White),
                        border = BorderStroke(1.dp, SoftBorder),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = item.iconBg,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = null,
                                        tint = item.iconTint,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SecondaryText,
                                    lineHeight = 15.sp
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = SecondaryText.copy(alpha = 0.6f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
