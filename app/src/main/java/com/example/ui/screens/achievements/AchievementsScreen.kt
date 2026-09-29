package com.example.ui.screens.achievements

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.data.model.AchievementEntity
import com.example.ui.components.AchieverProgressBar
import com.example.ui.theme.AchieverTheme
import com.example.ui.theme.RadiusLarge
import com.example.ui.theme.RadiusMedium
import com.example.ui.theme.RadiusSmall

@Composable
fun AchievementsScreen(
    achievements: List<AchievementEntity>,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val colors = AchieverTheme.colors
    var selectedTimeframe by remember { mutableStateOf("ALL") }

    // Organize achievements into Weekly, Monthly, Annually
    fun getPeriodForAchievement(ach: AchievementEntity): String {
        val lower = (ach.title + " " + ach.description + " " + ach.category).lowercase()
        return when {
            lower.contains("week") || lower.contains("7-day") || lower.contains("starter") || lower.contains("first") -> "WEEKLY"
            lower.contains("month") || lower.contains("30-day") || lower.contains("habit") || lower.contains("deep") -> "MONTHLY"
            lower.contains("year") || lower.contains("annual") || lower.contains("100") || lower.contains("master") || lower.contains("legend") -> "ANNUALLY"
            else -> "MONTHLY"
        }
    }

    val filteredAchievements = remember(achievements, selectedTimeframe) {
        if (selectedTimeframe == "ALL") {
            achievements
        } else {
            achievements.filter { getPeriodForAchievement(it) == selectedTimeframe }
        }
    }

    val totalUnlocked = achievements.count { it.isUnlocked }
    val totalCount = achievements.size

    val weeklyCount = achievements.count { getPeriodForAchievement(it) == "WEEKLY" && it.isUnlocked }
    val weeklyTotal = achievements.count { getPeriodForAchievement(it) == "WEEKLY" }.coerceAtLeast(1)

    val monthlyCount = achievements.count { getPeriodForAchievement(it) == "MONTHLY" && it.isUnlocked }
    val monthlyTotal = achievements.count { getPeriodForAchievement(it) == "MONTHLY" }.coerceAtLeast(1)

    val annualCount = achievements.count { getPeriodForAchievement(it) == "ANNUALLY" && it.isUnlocked }
    val annualTotal = achievements.count { getPeriodForAchievement(it) == "ANNUALLY" }.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("achievements_screen")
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("achievements_back_button")) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Achievements & Badges 🏆",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Weekly, Monthly, and Annual Growth Trophies",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Summary Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(containerColor = colors.goldContainer),
                    border = BorderStroke(1.dp, colors.gold.copy(alpha = 0.35f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(50.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("🏆", fontSize = 26.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Milestones Unlocked: $totalUnlocked / $totalCount",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.gold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val overallProgress = if (totalCount > 0) (totalUnlocked * 100) / totalCount else 0
                                AchieverProgressBar(progress = overallProgress, color = colors.gold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Category Stats Grid
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Weekly", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.gold)
                                Text("$weeklyCount / $weeklyTotal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Monthly", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.gold)
                                Text("$monthlyCount / $monthlyTotal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Annually", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.gold)
                                Text("$annualCount / $annualTotal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            // Timeframe Filter Chips
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        listOf(
                            "ALL" to "All Badges",
                            "WEEKLY" to "Weekly Badges ⚡",
                            "MONTHLY" to "Monthly Badges 🌙",
                            "ANNUALLY" to "Annually Badges 👑"
                        )
                    ) { (tfKey, tfLabel) ->
                        val isSelected = (selectedTimeframe == tfKey)
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) colors.gold else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { selectedTimeframe = tfKey }
                        ) {
                            Text(
                                text = tfLabel,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Badges List
            items(filteredAchievements) { ach ->
                val periodLabel = when (getPeriodForAchievement(ach)) {
                    "WEEKLY" -> "Weekly Badge"
                    "MONTHLY" -> "Monthly Badge"
                    else -> "Annual Badge"
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(RadiusLarge),
                    colors = CardDefaults.cardColors(
                        containerColor = if (ach.isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (ach.isUnlocked) colors.gold.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = if (ach.isUnlocked) 1.dp else 0.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (ach.isUnlocked) colors.goldContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (ach.isUnlocked) {
                                    Text(ach.iconEmoji, fontSize = 24.sp)
                                } else {
                                    Icon(
                                        Icons.Default.Lock,
                                        contentDescription = "Locked",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ach.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ach.isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = periodLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.gold
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(RadiusSmall),
                                    color = if (ach.isUnlocked) colors.goldContainer else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = if (ach.isUnlocked) "UNLOCKED 🏅" else "${ach.progress}%",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (ach.isUnlocked) colors.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = ach.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )

                            if (!ach.isUnlocked) {
                                Spacer(modifier = Modifier.height(8.dp))
                                AchieverProgressBar(progress = ach.progress, color = colors.gold)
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
}
