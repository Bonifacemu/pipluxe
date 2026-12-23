package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.settings.LearningProgressState
import com.example.domain.AcademyCategory
import com.example.domain.AcademyLesson
import com.example.domain.AcademyLevel
import com.example.domain.AcademyPracticeTarget
import com.example.domain.AcademyTrack
import com.example.domain.TradingAcademyCatalog
import com.example.ui.components.GlassPanel
import com.example.ui.components.GlassPresetChip
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonPrimaryButton
import com.example.ui.components.NeonStatusPill
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonElectricBlue
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonRose
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class LearnTab(val label: String) {
    LESSONS("Lessons"),
    GLOSSARY("Glossary"),
    GUIDES("Web Guides")
}

@Composable
fun LearnScreen(
    progress: LearningProgressState,
    isOnline: Boolean,
    onBack: () -> Unit,
    onMarkLessonComplete: (String) -> Unit,
    onRecordQuizScore: (lessonId: String, scorePercent: Int, passed: Boolean) -> Unit,
    onAskAiTutor: (String) -> Unit,
    onOpenPracticeTarget: (AcademyPracticeTarget) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(LearnTab.LESSONS) }
    var selectedTrack by remember { mutableStateOf<AcademyTrack?>(null) }
    var selectedLevel by remember { mutableStateOf<AcademyLevel?>(null) }
    var selectedCategory by remember { mutableStateOf<AcademyCategory?>(null) }
    var activeLesson by remember { mutableStateOf<AcademyLesson?>(null) }
    var glossaryQuery by remember { mutableStateOf("") }

    BackHandler {
        if (activeLesson != null) activeLesson = null else onBack()
    }

    val openUrl: (String) -> Unit = { url ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(context, "No browser app found to open link.", Toast.LENGTH_SHORT).show()
        }
    }

    val currentLesson = activeLesson
    if (currentLesson != null) {
        LessonDetailView(
            lesson = currentLesson,
            isCompleted = currentLesson.id in progress.completedLessonIds,
            bestScore = progress.bestQuizScores[currentLesson.id],
            isOnline = isOnline,
            onBack = { activeLesson = null },
            onMarkComplete = { onMarkLessonComplete(currentLesson.id) },
            onQuizFinished = { scorePct, passed ->
                onRecordQuizScore(currentLesson.id, scorePct, passed)
            },
            onAskAiTutor = { onAskAiTutor(currentLesson.aiTutorPrompt) },
            onPractice = { onOpenPracticeTarget(currentLesson.practiceTarget) },
            onOpenSource = { openUrl(currentLesson.sourceUrl) },
            modifier = modifier
        )
        return
    }

    val allLessons = TradingAcademyCatalog.lessons
    val completedCount = allLessons.count { it.id in progress.completedLessonIds }
    val completionRatio = if (allLessons.isEmpty()) 0f else completedCount.toFloat() / allLessons.size.toFloat()

    val filteredLessons = remember(selectedTrack, selectedLevel, selectedCategory) {
        allLessons.filter { lesson ->
            val trackOk = selectedTrack == null || lesson.track == selectedTrack
            val levelOk = selectedLevel == null || lesson.level == selectedLevel
            val catOk = selectedCategory == null || lesson.category == selectedCategory
            trackOk && levelOk && catOk
        }
    }

    val filteredGlossary = remember(glossaryQuery, selectedCategory) {
        val q = glossaryQuery.trim()
        TradingAcademyCatalog.glossary.filter { entry ->
            val catOk = selectedCategory == null || entry.category == selectedCategory
            val qOk = q.isEmpty() ||
                entry.term.contains(q, ignoreCase = true) ||
                entry.definition.contains(q, ignoreCase = true) ||
                entry.simpleExample.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    val tutorChips = remember {
        listOf(
            "Explain Candlestick Bible simply",
            "What is FVG & Volume Profile?",
            "Put vs Call options table",
            "How do I start on NSE Kenya?"
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("learn_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Learn to Trade",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Beginner Academy · Works Offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                if (!isOnline) {
                    NeonStatusPill(
                        label = "OFFLINE READY",
                        accentColor = NeonEmerald,
                        showDot = false
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Progress & AI Tutor Card
                item(key = "hero") {
                    GlassPanel(
                        modifier = Modifier.fillMaxWidth(),
                        accentGlow = NeonElectricBlue,
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    NeonElectricBlue.copy(alpha = 0.25f),
                                                    NeonPurple.copy(alpha = 0.25f)
                                                )
                                            )
                                        )
                                        .border(1.dp, NeonElectricBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.School,
                                        contentDescription = null,
                                        tint = NeonElectricBlue,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Beginner Path",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$completedCount of ${allLessons.size} lessons completed",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            NeonStatusPill(
                                label = "${(completionRatio * 100).toInt()}%",
                                accentColor = if (completedCount == allLessons.size) NeonEmerald else NeonElectricBlue,
                                showDot = false
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { completionRatio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = NeonEmerald,
                            trackColor = GlassBorderSubtle
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        NeonPrimaryButton(
                            text = if (isOnline) "Ask AI Trading Tutor" else "AI Tutor (Needs Internet)",
                            leadingIcon = Icons.Filled.AutoAwesome,
                            onClick = {
                                onAskAiTutor(
                                    "I'm a complete beginner learning to trade Forex and Kenyan NSE stocks. Give me a simple 3-step roadmap of what to study first inside PipLuxe."
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("learn_ask_ai_button")
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tutorChips.forEach { prompt ->
                                GlassPresetChip(
                                    label = prompt,
                                    selected = false,
                                    accentColor = NeonPurple,
                                    onClick = { onAskAiTutor(prompt) }
                                )
                            }
                        }
                    }
                }

                // Featured RealPizzofx YouTube Channel Card
                item(key = "realpizzofx_banner") {
                    GlassPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { openUrl(TradingAcademyCatalog.REALPIZZOFX_CHANNEL_URL) }
                            .testTag("realpizzofx_channel_card"),
                        accentGlow = NeonRose,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                NeonRose.copy(alpha = 0.28f),
                                                NeonAmber.copy(alpha = 0.22f)
                                            )
                                        )
                                    )
                                    .border(1.dp, NeonRose.copy(alpha = 0.50f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayCircle,
                                    contentDescription = "RealPizzofx YouTube channel",
                                    tint = NeonRose,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "RealPizzofx",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    NeonStatusPill(
                                        label = "YOUTUBE",
                                        accentColor = NeonRose,
                                        showDot = false
                                    )
                                }
                                Text(
                                    text = "${TradingAcademyCatalog.REALPIZZOFX_HANDLE} · ${TradingAcademyCatalog.REALPIZZOFX_STATS}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "Options table, VIX vs Fear & Greed, FVG & 4 Indicators",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonAmber,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = "Open YouTube channel",
                                tint = NeonAmber,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedTab = LearnTab.LESSONS
                                    selectedTrack = AcademyTrack.REALPIZZOFX
                                    selectedLevel = null
                                    selectedCategory = null
                                },
                                border = androidx.compose.foundation.BorderStroke(1.dp, NeonAmber.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonAmber),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("filter_realpizzofx_notes_button")
                            ) {
                                Text("Read Study Notes", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { openUrl(TradingAcademyCatalog.REALPIZZOFX_CHANNEL_URL) },
                                border = androidx.compose.foundation.BorderStroke(1.dp, NeonRose.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRose),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("open_realpizzofx_youtube_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Open Channel", maxLines = 1)
                            }
                        }
                    }
                }

                // Tab Switcher
                item(key = "tabs") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LearnTab.entries.forEach { tab ->
                            val tabAccent = when (tab) {
                                LearnTab.LESSONS -> NeonElectricBlue
                                LearnTab.GLOSSARY -> NeonPurple
                                LearnTab.GUIDES -> NeonEmerald
                            }
                            GlassPresetChip(
                                label = tab.label,
                                selected = selectedTab == tab,
                                accentColor = tabAccent,
                                onClick = { selectedTab = tab },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("learn_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                if (selectedTab == LearnTab.LESSONS) {
                    item(key = "tracks_and_levels") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlassPresetChip(
                                    label = "All Tracks (${allLessons.size})",
                                    selected = selectedTrack == null,
                                    accentColor = NeonElectricBlue,
                                    onClick = { selectedTrack = null },
                                    modifier = Modifier.testTag("learn_track_all")
                                )
                                AcademyTrack.entries.forEach { track ->
                                    val count = allLessons.count { it.track == track }
                                    GlassPresetChip(
                                        label = "${track.label} ($count)",
                                        selected = selectedTrack == track,
                                        accentColor = trackColor(track),
                                        onClick = { selectedTrack = track },
                                        modifier = Modifier.testTag("learn_track_${track.name.lowercase()}")
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlassPresetChip(
                                    label = "All Levels",
                                    selected = selectedLevel == null,
                                    accentColor = NeonElectricBlue,
                                    onClick = { selectedLevel = null }
                                )
                                AcademyLevel.entries.forEach { lvl ->
                                    GlassPresetChip(
                                        label = lvl.label,
                                        selected = selectedLevel == lvl,
                                        accentColor = levelColor(lvl),
                                        onClick = { selectedLevel = lvl },
                                        modifier = Modifier.testTag("learn_level_${lvl.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                } else if (selectedTab == LearnTab.GLOSSARY) {
                    item(key = "categories") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassPresetChip(
                                label = "All",
                                selected = selectedCategory == null,
                                accentColor = NeonElectricBlue,
                                onClick = { selectedCategory = null }
                            )
                            AcademyCategory.entries.forEach { cat ->
                                GlassPresetChip(
                                    label = cat.label,
                                    selected = selectedCategory == cat,
                                    accentColor = categoryColor(cat),
                                    onClick = { selectedCategory = cat }
                                )
                            }
                        }
                    }
                }

                when (selectedTab) {
                    LearnTab.LESSONS -> {
                        if (filteredLessons.isEmpty()) {
                            item(key = "lessons_empty") {
                                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No lessons match those filters. Try switching to All Tracks or All Levels.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                        items(filteredLessons, key = { it.id }) { lesson ->
                            val isDone = lesson.id in progress.completedLessonIds
                            val best = progress.bestQuizScores[lesson.id]
                            val accent = trackColor(lesson.track)
                            val lvlAccent = levelColor(lesson.level)

                            GlassPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { activeLesson = lesson }
                                    .testTag("lesson_card_${lesson.id}"),
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isDone) NeonEmerald.copy(alpha = 0.20f)
                                                    else accent.copy(alpha = 0.16f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isDone) NeonEmerald.copy(alpha = 0.65f)
                                                    else accent.copy(alpha = 0.45f),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isDone) {
                                                Icon(
                                                    imageVector = Icons.Filled.CheckCircle,
                                                    contentDescription = "Completed",
                                                    tint = NeonEmerald,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "${lesson.order}",
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = accent
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.horizontalScroll(rememberScrollState())
                                            ) {
                                                Text(
                                                    text = lesson.track.label.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = accent
                                                )
                                                Text(
                                                    text = "· ${lesson.level.label.uppercase()}",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = lvlAccent
                                                )
                                                Text(
                                                    text = "· ${lesson.readMinutes} min",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                                if (best != null) {
                                                    Text(
                                                        text = "· $best%",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (best >= 60) NeonEmerald else NeonAmber
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = lesson.title,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                                color = TextPrimary
                                            )
                                            Text(
                                                text = lesson.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!lesson.videoMeta.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.PlayCircle,
                                                        contentDescription = null,
                                                        tint = NeonRose,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = lesson.videoMeta,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = NeonAmber
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Outlined.ChevronRight,
                                        contentDescription = "Open lesson",
                                        tint = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    LearnTab.GLOSSARY -> {
                        item(key = "glossary_search") {
                            GlassTextField(
                                value = glossaryQuery,
                                onValueChange = { glossaryQuery = it },
                                label = "Search beginner terms",
                                placeholder = "Pip, Lot, CDS, Stop-Loss, RSI...",
                                leadingIcon = Icons.Outlined.Search,
                                modifier = Modifier.testTag("glossary_search_input")
                            )
                        }
                        if (filteredGlossary.isEmpty()) {
                            item(key = "glossary_empty") {
                                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "No matching terms found. Try asking the AI Tutor!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            }
                        } else {
                            items(filteredGlossary, key = { it.term }) { entry ->
                                val accent = categoryColor(entry.category)
                                GlassPanel(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = entry.term,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        NeonStatusPill(
                                            label = entry.category.label.uppercase(),
                                            accentColor = accent,
                                            showDot = false
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = entry.definition,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Example: ${entry.simpleExample}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                        color = NeonElectricBlue
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            onAskAiTutor("Explain '${entry.term}' to a total beginner with one simple Forex or NSE Kenya example.")
                                        },
                                        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Explain More with AI", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    LearnTab.GUIDES -> {
                        item(key = "guides_intro") {
                            GlassPanel(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Book,
                                        contentDescription = null,
                                        tint = NeonElectricBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Trusted Free Web Resources",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = TextPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "All core lessons above are already saved offline inside PipLuxe. Tap any official site below when online to go deeper.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        items(TradingAcademyCatalog.webGuides, key = { it.url }) { guide ->
                            GlassPanel(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable { openUrl(guide.url) },
                                contentPadding = PaddingValues(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = guide.publisher.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonElectricBlue
                                        )
                                        Text(
                                            text = guide.title,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = TextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(
                                            text = guide.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                        contentDescription = "Open ${guide.title}",
                                        tint = NeonElectricBlue,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "disclaimer") {
                    Text(
                        text = "Educational content only · Always verify brokers are CMA/regulator-licensed and practice on a demo account before risking real funds.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LessonDetailView(
    lesson: AcademyLesson,
    isCompleted: Boolean,
    bestScore: Int?,
    isOnline: Boolean,
    onBack: () -> Unit,
    onMarkComplete: () -> Unit,
    onQuizFinished: (scorePercent: Int, passed: Boolean) -> Unit,
    onAskAiTutor: () -> Unit,
    onPractice: () -> Unit,
    onOpenSource: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = categoryColor(lesson.category)
    val selectedAnswers = remember(lesson.id) { mutableStateMapOf<Int, Int>() }
    var submittedQuiz by remember(lesson.id) { mutableStateOf(false) }

    val answeredAll = lesson.quiz.indices.all { it in selectedAnswers }
    val correctCount = lesson.quiz.indices.count { i -> selectedAnswers[i] == lesson.quiz[i].correctIndex }
    val scorePercent = if (lesson.quiz.isEmpty()) 100 else ((correctCount * 100f) / lesson.quiz.size).toInt()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("lesson_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to lessons",
                            tint = TextPrimary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lesson ${lesson.order} · ${lesson.category.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Lesson completed",
                        tint = NeonEmerald,
                        modifier = Modifier.padding(end = 12.dp).size(24.dp)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "summary") {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), accentGlow = accent) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            NeonStatusPill(
                                label = lesson.track.label.uppercase(),
                                accentColor = trackColor(lesson.track),
                                showDot = false
                            )
                            NeonStatusPill(
                                label = lesson.level.label.uppercase(),
                                accentColor = levelColor(lesson.level),
                                showDot = false
                            )
                            NeonStatusPill(label = "${lesson.readMinutes} MIN", accentColor = accent, showDot = false)
                            if (!isOnline) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = "Available offline",
                                    tint = NeonEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (bestScore != null) {
                                NeonStatusPill(
                                    label = "BEST $bestScore%",
                                    accentColor = if (bestScore >= 60) NeonEmerald else NeonAmber,
                                    showDot = false
                                )
                            }
                        }
                        if (!lesson.videoMeta.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayCircle,
                                    contentDescription = null,
                                    tint = NeonRose,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Video companion: ${lesson.videoMeta}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonAmber
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = lesson.summary,
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                }

                items(lesson.sections, key = { it.heading }) { section ->
                    GlassPanel(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = section.heading,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = section.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        if (section.bullets.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            section.bullets.forEach { bullet ->
                                Row(
                                    modifier = Modifier.padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = accent,
                                        modifier = Modifier.padding(end = 8.dp)
                                    )
                                    Text(
                                        text = bullet,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "example") {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), accentGlow = NeonEmerald) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = NeonEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lesson.workedExampleTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = lesson.workedExampleBody,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = TextPrimary
                        )
                    }
                }

                item(key = "mistake") {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), accentGlow = NeonAmber) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Common Beginner Mistake",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NeonAmber
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lesson.beginnerMistake,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }

                // Interactive Quick Quiz
                item(key = "quiz") {
                    GlassPanel(modifier = Modifier.fillMaxWidth(), accentGlow = NeonPurple) {
                        Text(
                            text = "Quick Quiz (${lesson.quiz.size} Questions)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                        Text(
                            text = "Score 60%+ to mark this lesson complete — works offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        lesson.quiz.forEachIndexed { qIndex, q ->
                            if (qIndex > 0) {
                                HorizontalDivider(
                                    color = GlassBorderSubtle,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                            Text(
                                text = "${qIndex + 1}. ${q.question}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            q.options.forEachIndexed { optIndex, optText ->
                                val isPicked = selectedAnswers[qIndex] == optIndex
                                val isRight = optIndex == q.correctIndex
                                val bg = when {
                                    submittedQuiz && isRight -> NeonEmerald.copy(alpha = 0.18f)
                                    submittedQuiz && isPicked && !isRight -> NeonRose.copy(alpha = 0.18f)
                                    isPicked -> NeonElectricBlue.copy(alpha = 0.18f)
                                    else -> ObsidianVoid.copy(alpha = 0.35f)
                                }
                                val borderColor = when {
                                    submittedQuiz && isRight -> NeonEmerald
                                    submittedQuiz && isPicked && !isRight -> NeonRose
                                    isPicked -> NeonElectricBlue
                                    else -> GlassBorderSubtle
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bg)
                                        .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                                        .clickable(enabled = !submittedQuiz) {
                                            selectedAnswers[qIndex] = optIndex
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = optText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                }
                            }
                            if (submittedQuiz) {
                                val userRight = selectedAnswers[qIndex] == q.correctIndex
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (userRight) "Correct! ${q.explanation}" else "Not quite — ${q.explanation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (userRight) NeonEmerald else NeonRose
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        AnimatedContent(
                            targetState = submittedQuiz,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "quiz_result"
                        ) { done ->
                            if (!done) {
                                NeonPrimaryButton(
                                    text = "Check My Answers",
                                    enabled = answeredAll,
                                    onClick = {
                                        submittedQuiz = true
                                        onQuizFinished(scorePercent, scorePercent >= 60)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("submit_quiz_button")
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = if (scorePercent >= 60) {
                                            "Nice work! You scored $scorePercent% ($correctCount/${lesson.quiz.size}) · Lesson completed."
                                        } else {
                                            "You scored $scorePercent% ($correctCount/${lesson.quiz.size}). Review the explanations and retry!"
                                        },
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = if (scorePercent >= 60) NeonEmerald else NeonAmber
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            selectedAnswers.clear()
                                            submittedQuiz = false
                                        },
                                        border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Retake Quiz")
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Tutor & Practice Actions
                item(key = "actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        NeonPrimaryButton(
                            text = if (isOnline) "Ask AI Tutor About This Lesson" else "Ask AI Tutor (Needs Internet)",
                            leadingIcon = Icons.Filled.AutoAwesome,
                            onClick = onAskAiTutor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("lesson_ask_ai_button")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPractice,
                                border = androidx.compose.foundation.BorderStroke(1.dp, NeonElectricBlue.copy(alpha = 0.55f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonElectricBlue),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(lesson.practiceTarget.buttonLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (!isCompleted) {
                                OutlinedButton(
                                    onClick = onMarkComplete,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonEmerald),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Mark Done", maxLines = 1)
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenSource,
                            border = androidx.compose.foundation.BorderStroke(1.dp, GlassBorderSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Source: ${lesson.sourceLabel}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

private fun categoryColor(category: AcademyCategory): Color = when (category) {
    AcademyCategory.FOREX -> NeonElectricBlue
    AcademyCategory.RISK -> NeonRose
    AcademyCategory.KENYA_NSE -> NeonEmerald
    AcademyCategory.CHARTS -> NeonPurple
    AcademyCategory.MINDSET -> NeonAmber
}

private fun trackColor(track: AcademyTrack): Color = when (track) {
    AcademyTrack.CORE -> NeonElectricBlue
    AcademyTrack.CANDLESTICK_BIBLE -> NeonPurple
    AcademyTrack.REALPIZZOFX -> NeonAmber
}

private fun levelColor(level: AcademyLevel): Color = when (level) {
    AcademyLevel.BEGINNER -> NeonEmerald
    AcademyLevel.INTERMEDIATE -> NeonAmber
    AcademyLevel.PRO -> NeonPurple
}
