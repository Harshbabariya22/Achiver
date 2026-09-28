package com.example.ai

import com.example.data.model.ActivityLogEntity
import com.example.data.model.GoalEntity
import com.example.data.model.GoalType
import com.example.data.model.SkillActivityEntity
import com.example.data.model.SkillEntity
import com.example.data.model.TaskEntity
import com.example.data.model.TaskPriority
import com.example.data.model.TaskStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class AiGoalPlan(
    val lifeGoalTitle: String,
    val annualGoalTitle: String,
    val monthlyMilestones: List<String>,
    val weeklyObjectives: List<String>,
    val suggestedDailyTasks: List<String>,
    val rationale: String
)

data class AiDailyScheduleItem(
    val timeSlot: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val isFromExistingTask: Boolean
)

data class AiSkillRoadmapItem(
    val stepTitle: String,
    val description: String,
    val activityType: String,
    val estimatedHours: Int
)

data class AiCoachMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String, // "COACH" or "USER"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val suggestedActions: List<String> = emptyList(),
    val actionType: String? = null
)

class AchieverAiService {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    suspend fun generateGoalBreakdown(
        userVision: String,
        targetTimelineMonths: Int,
        category: String
    ): AiGoalPlan = withContext(Dispatchers.Default) {
        val sanitized = userVision.trim()

        // Generate intelligent structured breakdown
        val lifeTitle = if (sanitized.startsWith("Become", ignoreCase = true) || sanitized.startsWith("Master", ignoreCase = true)) {
            sanitized
        } else {
            "Master $sanitized"
        }

        val annualTitle = "Establish Core Competency in $sanitized"

        val monthlyMilestones = listOf(
            "Month 1-2: Foundations, Core Mental Models & Setup",
            "Month 3-5: Guided Practice, Practical Workflows & Tooling",
            "Month 6-8: Comprehensive Real-World Projects & Problem Solving",
            "Month 9-12: Advanced Optimization, Polishing & Mastery"
        )

        val weeklyObjectives = listOf(
            "Week 1: Fundamentals, Terminology & Concept Map",
            "Week 2: Deep Dive into Core Principles & Exercises",
            "Week 3: Practical Implementation & Error Handling",
            "Week 4: Retrospective & Synthesis Milestone"
        )

        val suggestedTasks = listOf(
            "Study core documentation & fundamental theories (45 min)",
            "Hands-on deliberate practice & code exercises (60 min)",
            "Review flashcards or notes on challenging concepts (20 min)",
            "Document key learnings and questions in Achiever Review"
        )

        AiGoalPlan(
            lifeGoalTitle = lifeTitle,
            annualGoalTitle = annualTitle,
            monthlyMilestones = monthlyMilestones,
            weeklyObjectives = weeklyObjectives,
            suggestedDailyTasks = suggestedTasks,
            rationale = "Structured according to the Achiever milestone loop: converting long-term ambition into $targetTimelineMonths-month phased targets and manageable daily actions."
        )
    }

    suspend fun generateDailyPlan(
        todayTasks: List<TaskEntity>,
        overdueTasks: List<TaskEntity>,
        activeGoals: List<GoalEntity>
    ): List<AiDailyScheduleItem> = withContext(Dispatchers.Default) {
        val items = mutableListOf<AiDailyScheduleItem>()

        // 1. Morning Alignment
        items.add(
            AiDailyScheduleItem(
                timeSlot = "08:00 - 08:30",
                title = "Morning Focus & Vision Alignment",
                category = "Planning",
                durationMinutes = 30,
                isFromExistingTask = false
            )
        )

        // 2. High priority / overdue first
        val urgentOrOverdue = overdueTasks.ifEmpty {
            todayTasks.filter { it.priority == TaskPriority.URGENT.name || it.priority == TaskPriority.HIGH.name }
        }

        if (urgentOrOverdue.isNotEmpty()) {
            val task = urgentOrOverdue.first()
            items.add(
                AiDailyScheduleItem(
                    timeSlot = "09:00 - 10:30",
                    title = "Deep Work: ${task.title}",
                    category = "Priority",
                    durationMinutes = 90,
                    isFromExistingTask = true
                )
            )
        } else {
            items.add(
                AiDailyScheduleItem(
                    timeSlot = "09:00 - 10:30",
                    title = "Deep Focus: Core Goal Execution",
                    category = "Career",
                    durationMinutes = 90,
                    isFromExistingTask = false
                )
            )
        }

        // 3. Afternoon secondary tasks
        val regularTasks = todayTasks.filter { it.status != TaskStatus.COMPLETED.name && it.priority != TaskPriority.URGENT.name }
        if (regularTasks.isNotEmpty()) {
            items.add(
                AiDailyScheduleItem(
                    timeSlot = "13:30 - 15:00",
                    title = "Secondary Execution: ${regularTasks.first().title}",
                    category = "Execution",
                    durationMinutes = 90,
                    isFromExistingTask = true
                )
            )
        } else {
            items.add(
                AiDailyScheduleItem(
                    timeSlot = "14:00 - 15:30",
                    title = "Skill Development & Deliberate Practice",
                    category = "Learning",
                    durationMinutes = 90,
                    isFromExistingTask = false
                )
            )
        }

        // 4. Physical / Reset
        items.add(
            AiDailyScheduleItem(
                timeSlot = "17:30 - 18:30",
                title = "Health & Physical Movement",
                category = "Health",
                durationMinutes = 60,
                isFromExistingTask = false
            )
        )

        // 5. Evening Review
        items.add(
            AiDailyScheduleItem(
                timeSlot = "21:00 - 21:30",
                title = "Achiever Daily Reflection & Tomorrow Prep",
                category = "Review",
                durationMinutes = 30,
                isFromExistingTask = false
            )
        )

        items
    }

    suspend fun generateSkillRoadmap(skillName: String): List<AiSkillRoadmapItem> = withContext(Dispatchers.Default) {
        val cleanName = skillName.trim()
        listOf(
            AiSkillRoadmapItem(
                stepTitle = "$cleanName Core Fundamentals & Mental Models",
                description = "Master key concepts, terminology, syntax, and foundational design patterns.",
                activityType = "READING",
                estimatedHours = 10
            ),
            AiSkillRoadmapItem(
                stepTitle = "Guided Exercises & Hands-on Laboratories",
                description = "Solve targeted algorithmic and architectural problems reinforcing core syntax.",
                activityType = "PRACTICE",
                estimatedHours = 15
            ),
            AiSkillRoadmapItem(
                stepTitle = "Real-World Capstone Project",
                description = "Build an end-to-end functional artifact showcasing practical proficiency.",
                activityType = "PROJECT",
                estimatedHours = 25
            ),
            AiSkillRoadmapItem(
                stepTitle = "Code Review, Refactoring & Performance Tuning",
                description = "Analyze bottlenecks, optimize architecture, and document reusable patterns.",
                activityType = "ASSESSMENT",
                estimatedHours = 12
            )
        )
    }

    suspend fun generateWeeklyReflectionInsight(
        completedCount: Int,
        totalCount: Int,
        completionRate: Int,
        streakDays: Int,
        goalLinkedCount: Int
    ): String = withContext(Dispatchers.Default) {
        val goalAlignmentPercent = if (completedCount > 0) (goalLinkedCount * 100) / completedCount else 0

        val momentumSentence = when {
            completionRate >= 80 -> "Exceptional momentum this week! You executed $completedCount of $totalCount planned tasks ($completionRate%)."
            completionRate >= 50 -> "Solid progress with $completedCount of $totalCount tasks completed ($completionRate%). Consistency will compounds your results."
            else -> "A challenging week with $completedCount tasks completed. Focus on breaking tasks into smaller 20-minute chunks for next week."
        }

        val alignmentSentence = if (goalAlignmentPercent >= 70) {
            "$goalAlignmentPercent% of your completed tasks directly moved the needle on your registered Life Goals. You are working with high intentionality."
        } else {
            "Only $goalAlignmentPercent% of completed actions were linked to high-level goals. Consider connecting more daily work to your active goals."
        }

        val streakSentence = "Your current streak is $streakDays days. Keep the chain unbroken!"

        "$momentumSentence\n\n$alignmentSentence\n\n$streakSentence"
    }

    suspend fun answerHistoricalQuestion(
        question: String,
        todayDate: String,
        logs: List<ActivityLogEntity>
    ): String = withContext(Dispatchers.Default) {
        val q = question.trim().lowercase(Locale.getDefault())

        if (logs.isEmpty()) {
            return@withContext "I checked your Activity log, but there are no recorded activities stored yet. Once you complete, skip, or schedule actions, they will appear here!"
        }

        // Question: "What did I do yesterday?"
        if (q.contains("yesterday")) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayDate = dateFormat.format(cal.time)
            val yesterdayLogs = logs.filter { it.date == yesterdayDate }

            if (yesterdayLogs.isEmpty()) {
                return@withContext "On yesterday ($yesterdayDate), no activities were recorded in your historical log."
            }

            val completed = yesterdayLogs.filter { it.status == "COMPLETED" }
            val skipped = yesterdayLogs.filter { it.status == "SKIPPED" }
            val rescheduled = yesterdayLogs.filter { it.status == "RESCHEDULED" }

            val sb = StringBuilder("Here is what you did yesterday ($yesterdayDate):\n\n")
            if (completed.isNotEmpty()) {
                sb.append("✓ Completed (${completed.size}):\n")
                completed.forEach {
                    sb.append("• ${it.timeFormatted.ifEmpty { "" }} ${it.title} (${it.duration} min)\n")
                }
            }
            if (skipped.isNotEmpty()) {
                sb.append("\n✕ Skipped (${skipped.size}):\n")
                skipped.forEach { sb.append("• ${it.title} - ${it.notes.ifEmpty { "Skipped" }}\n") }
            }
            if (rescheduled.isNotEmpty()) {
                sb.append("\n⟳ Rescheduled (${rescheduled.size}):\n")
                rescheduled.forEach { sb.append("• ${it.title} - ${it.notes.ifEmpty { "Rescheduled" }}\n") }
            }
            val totalMinutes = completed.sumOf { it.duration }
            sb.append("\nTotal focused time recorded: $totalMinutes minutes.")
            return@withContext sb.toString()
        }

        // Question: "What did I complete last Monday?" or "last monday"
        if (q.contains("monday")) {
            val mondayLogs = logs.filter { it.dayOfWeek == 2 } // Monday = 2
            // Find most recent past Monday
            val lastMonday = mondayLogs.maxByOrNull { it.date }
            if (lastMonday == null) {
                return@withContext "No recorded activities found for any Monday in your activity history."
            }
            val targetMondayLogs = logs.filter { it.date == lastMonday.date }
            val completed = targetMondayLogs.filter { it.status == "COMPLETED" }
            val sb = StringBuilder("On Monday (${lastMonday.date}), you had ${targetMondayLogs.size} recorded events:\n\n")
            completed.forEach {
                sb.append("✓ ${it.timeFormatted} - ${it.title} (${it.duration} min")
                if (!it.relatedGoalTitle.isNullOrEmpty()) sb.append(", Goal: ${it.relatedGoalTitle}")
                if (!it.relatedSkillTitle.isNullOrEmpty()) sb.append(", Skill: ${it.relatedSkillTitle}")
                sb.append(")\n")
            }
            val nonCompleted = targetMondayLogs.filter { it.status != "COMPLETED" }
            if (nonCompleted.isNotEmpty()) {
                sb.append("\nOther recorded statuses:\n")
                nonCompleted.forEach { sb.append("• ${it.title} [${it.status}]\n") }
            }
            return@withContext sb.toString()
        }

        // Question: "How many React sessions did I complete this month?" or "React"
        if (q.contains("react")) {
            val reactLogs = logs.filter {
                it.title.contains("React", ignoreCase = true) ||
                (it.relatedSkillTitle?.contains("React", ignoreCase = true) == true) ||
                (it.relatedGoalTitle?.contains("React", ignoreCase = true) == true)
            }
            if (reactLogs.isEmpty()) {
                return@withContext "No recorded activities mentioning React were found in your activity log."
            }
            val completedReact = reactLogs.filter { it.status == "COMPLETED" }
            val totalMinutes = completedReact.sumOf { it.duration }
            val sb = StringBuilder("You have ${reactLogs.size} total recorded React activities (${completedReact.size} completed, $totalMinutes minutes):\n\n")
            reactLogs.sortedByDescending { it.timestamp }.forEach {
                val icon = if (it.status == "COMPLETED") "✓" else if (it.status == "SKIPPED") "○ (Skipped)" else "•"
                sb.append("$icon ${it.date}: ${it.title} (${it.timeFormatted.ifEmpty { "" }} - ${it.duration} min)\n")
            }
            return@withContext sb.toString()
        }

        // Question: "What goals did I work on last week?" or "goals"
        if (q.contains("goal") || q.contains("work on")) {
            val goalLinked = logs.filter { !it.relatedGoalTitle.isNullOrEmpty() }
            if (goalLinked.isEmpty()) {
                return@withContext "No recorded activities were linked to specific goals in the selected timeframe."
            }
            val groupedByGoal = goalLinked.groupBy { it.relatedGoalTitle!! }
            val sb = StringBuilder("Here are the goals you actively worked on:\n\n")
            groupedByGoal.forEach { (goalTitle, items) ->
                val completed = items.count { it.status == "COMPLETED" }
                val time = items.sumOf { it.duration }
                sb.append("🎯 $goalTitle\n")
                sb.append("   • $completed completed actions ($time minutes recorded)\n")
                items.take(3).forEach {
                    sb.append("   - ${it.date}: ${it.title}\n")
                }
                sb.append("\n")
            }
            return@withContext sb.toString().trim()
        }

        // Question: "How many tasks did I complete in January?" or month queries
        val monthNames = listOf("january", "february", "march", "april", "may", "june", "july", "august", "september", "october", "november", "december")
        val matchedMonthIndex = monthNames.indexOfFirst { q.contains(it) }
        if (matchedMonthIndex != -1) {
            val targetMonth = matchedMonthIndex + 1
            val monthName = monthNames[matchedMonthIndex].replaceFirstChar { it.uppercase() }
            val monthLogs = logs.filter { it.month == targetMonth }
            val completed = monthLogs.filter { it.status == "COMPLETED" }
            val totalMinutes = completed.sumOf { it.duration }

            if (monthLogs.isEmpty()) {
                return@withContext "No activity logs were recorded for $monthName."
            }

            val sb = StringBuilder("In $monthName, you recorded ${monthLogs.size} total activities:\n\n")
            sb.append("• Completed Tasks: ${completed.size}\n")
            sb.append("• Recorded Active Time: $totalMinutes minutes\n\n")
            sb.append("Key accomplishments:\n")
            completed.take(5).forEach {
                sb.append("✓ ${it.date}: ${it.title}\n")
            }
            return@withContext sb.toString()
        }

        // Question: "What tasks did I skip or reschedule?"
        if (q.contains("skip") || q.contains("reschedule")) {
            val nonNorm = logs.filter { it.status == "SKIPPED" || it.status == "RESCHEDULED" }
            if (nonNorm.isEmpty()) {
                return@withContext "No skipped or rescheduled tasks are recorded in your activity history."
            }
            val sb = StringBuilder("Here are your skipped and rescheduled actions:\n\n")
            nonNorm.forEach {
                val tag = if (it.status == "SKIPPED") "✕ Skipped" else "⟳ Rescheduled"
                sb.append("$tag on ${it.date}: ${it.title}\n")
                if (it.notes.isNotEmpty()) sb.append("  Note: ${it.notes}\n")
            }
            return@withContext sb.toString()
        }

        // General search across all logs using user keywords
        val keywords = q.split(" ").filter { it.length > 2 }
        val matches = logs.filter { log ->
            keywords.any { kw ->
                log.title.contains(kw, ignoreCase = true) ||
                log.description.contains(kw, ignoreCase = true) ||
                (log.relatedGoalTitle?.contains(kw, ignoreCase = true) == true) ||
                (log.relatedSkillTitle?.contains(kw, ignoreCase = true) == true) ||
                log.date.contains(kw)
            }
        }

        if (matches.isNotEmpty()) {
            val sb = StringBuilder("Found ${matches.size} historical activities matching your inquiry:\n\n")
            matches.take(6).forEach {
                val symbol = if (it.status == "COMPLETED") "✓" else "•"
                sb.append("$symbol ${it.date} (${it.timeFormatted.ifEmpty { "" }}): ${it.title} [${it.status}]\n")
            }
            return@withContext sb.toString()
        }

        "Based on your activity log, you have ${logs.size} total recorded events. Try asking 'What did I do yesterday?', 'What did I complete last Monday?', 'How many React sessions did I complete?', or 'What goals did I work on last week?'"
    }

    suspend fun respondToCoachPrompt(
        userPrompt: String,
        todayTasks: List<TaskEntity>,
        activeGoals: List<GoalEntity>,
        skills: List<SkillEntity>,
        recentActivities: List<ActivityLogEntity>
    ): AiCoachMessage = withContext(Dispatchers.Default) {
        val q = userPrompt.lowercase().trim()

        if (q.contains("plan my day") || q.contains("daily plan") || q.contains("schedule")) {
            val pendingCount = todayTasks.count { it.status != TaskStatus.COMPLETED.name }
            val completedCount = todayTasks.count { it.status == TaskStatus.COMPLETED.name }
            val topGoal = activeGoals.firstOrNull()?.title ?: "Primary Life Goal"

            val text = """
🌱 **Here is your recommended daily structure:**

1. **Morning Clarity (08:30 - 09:00 AM)**
   • Review daily priorities & align mindset with *$topGoal*.
2. **Deep Work Block (09:00 - 11:30 AM)**
   • Tackle your highest cognitive demand task while willpower is peak.
   • Current priority tasks: ${todayTasks.take(2).joinToString(", ") { it.title }.ifEmpty { "Define deep work priority" }}
3. **Mid-Day Execution & Practice (01:30 - 03:00 PM)**
   • Skill lab exercises or secondary actionable tasks ($pendingCount remaining today).
4. **Evening Synthesis & Review (06:00 - 06:20 PM)**
   • Submit your Daily Review, log accomplishments, and clear tomorrow's runway.

*Would you like me to generate a tailored hourly schedule sheet for this day?*
            """.trimIndent()

            return@withContext AiCoachMessage(
                sender = "COACH",
                text = text,
                suggestedActions = listOf("Generate Hourly Schedule", "Prioritize Today's Tasks", "Open Daily Review"),
                actionType = "PLAN_DAY"
            )
        }

        if (q.contains("break down") || q.contains("goal") || q.contains("milestone")) {
            val goal = activeGoals.firstOrNull()
            val goalTitle = goal?.title ?: "Master Full Stack Modern Engineering"

            val text = """
🎯 **Strategic Milestone Breakdown for:**
*$goalTitle*

• **Phase 1: Foundations & Architecture (Months 1–2)**
  Establish mental models, core conventions, and environment setup.
• **Phase 2: Deliberate Practice & Tooling (Months 3–5)**
  Build guided milestones and tackle complex domain logic.
• **Phase 3: Real-World Capstone Project (Months 6–8)**
  Ship a complete product solving an authentic user problem.
• **Phase 4: Optimization & Public Sharing (Months 9–12)**
  Performance tuning, documentation, and peer review.

👉 *Next Actionable Step:* Break this week into 3 concrete micro-actions.
            """.trimIndent()

            return@withContext AiCoachMessage(
                sender = "COACH",
                text = text,
                suggestedActions = listOf("Add Milestone Sub-Goal", "Generate Daily Actions", "Build Skill Roadmap"),
                actionType = "BREAKDOWN_GOAL"
            )
        }

        if (q.contains("skill") || q.contains("roadmap") || q.contains("learning")) {
            val skill = skills.firstOrNull()
            val skillName = skill?.name ?: "Jetpack Compose & Kotlin"

            val text = """
🧠 **Curated 5-Stage Learning Roadmap for:**
*$skillName*

1. **Learn (Theory & Mental Models):**
   • Understand fundamentals, core state primitives, and lifecycle flows.
2. **Understand (Code Deconstruction):**
   • Inspect idiomatic open-source implementations and architectural patterns.
3. **Practice (Targeted Exercises):**
   • Rebuild 3 isolated components from scratch without copy-pasting.
4. **Apply (Production Project):**
   • Integrate into your active goal milestones and link resources.
5. **Prove (Synthesis & Showcase):**
   • Write notes in Achiever Resource and record completion proof.
            """.trimIndent()

            return@withContext AiCoachMessage(
                sender = "COACH",
                text = text,
                suggestedActions = listOf("Add Practice Activity", "Link Learning Resource", "Plan Focus Session"),
                actionType = "SKILL_ROADMAP"
            )
        }

        if (q.contains("review") || q.contains("progress") || q.contains("how am i doing")) {
            val completedTasks = todayTasks.count { it.status == TaskStatus.COMPLETED.name }
            val totalToday = todayTasks.size
            val completionRate = if (totalToday > 0) (completedTasks * 100) / totalToday else 0

            val text = """
📈 **Your Growth Snapshot & Review:**

• **Today's Actions:** $completedTasks of $totalToday completed ($completionRate%)
• **Active Goals:** ${activeGoals.size} goals in motion
• **Skill Studios:** ${skills.size} active learning tracks
• **Recent Recorded Highlights:**
  ${recentActivities.take(3).joinToString("\n  ") { "• ${it.title} (${it.status})" }.ifEmpty { "• Solid foundational habits tracked" }}

🌱 *Coach Insight:* Momentum builds from consistent single days. Finishing even one focused task moves your life vision forward.
            """.trimIndent()

            return@withContext AiCoachMessage(
                sender = "COACH",
                text = text,
                suggestedActions = listOf("Complete Today's Focus", "Write Daily Review", "View Analytics"),
                actionType = "REVIEW_PROGRESS"
            )
        }

        if (q.contains("prioritize") || q.contains("priority") || q.contains("what should i do")) {
            val urgentTask = todayTasks.firstOrNull { it.priority == TaskPriority.URGENT.name || it.priority == TaskPriority.HIGH.name }
                ?: todayTasks.firstOrNull { it.status != TaskStatus.COMPLETED.name }

            val text = if (urgentTask != null) {
                """
⚡ **Priority Recommendation:**

Your highest-leverage action right now is:
**"${urgentTask.title}"**

• Category: ${urgentTask.category}
• Estimated duration: ${urgentTask.estimatedDurationMinutes} minutes
• Priority: ${urgentTask.priority}

*Recommendation: Launch a 25-minute distraction-free Focus Session right now to complete it.*
                """.trimIndent()
            } else {
                """
✨ **Your priority slate is clear for the moment!**

You've completed all scheduled high-priority actions for today. Consider spending 30 minutes on a Skill Lab activity or reading an educational resource.
                """.trimIndent()
            }

            return@withContext AiCoachMessage(
                sender = "COACH",
                text = text,
                suggestedActions = listOf("Start 25m Focus Mode", "View All Tasks", "Plan Tomorrow"),
                actionType = "PRIORITIZE"
            )
        }

        // Default supportive guidance response
        AiCoachMessage(
            sender = "COACH",
            text = "I'm your personal Achiever Coach 🌱. I can help you plan your day, break down life goals into phased milestones, build 5-stage skill roadmaps, prioritize demanding tasks, or review your historical progress.\n\nWhat would you like to focus on right now?",
            suggestedActions = listOf("Plan my day", "Break down my goal", "Build a skill roadmap", "Review my progress")
        )
    }
}
