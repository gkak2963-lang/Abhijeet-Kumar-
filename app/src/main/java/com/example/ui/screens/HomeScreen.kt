package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AgeGroup
import com.example.data.AiMode
import com.example.data.DAILY_STAR_GOAL
import com.example.data.Language
import com.example.data.Subject
import com.example.data.UserPreferences
import com.example.ui.components.subjectGradient
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CyanSpark
import com.example.ui.theme.CyanSparkDark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.SparkPurpleDark
import com.example.ui.theme.StarGold

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    recommendedSubject: Subject,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onAvatarClick: () -> Unit,
    onStartQuiz: (Subject) -> Unit,
    onResumeQuiz: () -> Unit,
    onDiscardQuiz: () -> Unit,
    onOpenAiMode: (AiMode) -> Unit,
    onOpenAiQuizBuilder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = prefs.language == Language.HI
    val dailyFraction by animateFloatAsState(
        targetValue = (prefs.dailyStars.toFloat() / DAILY_STAR_GOAL).coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "daily_progress"
    )
    val dailyPct = (dailyFraction * 100).toInt()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Illustrated Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(SparkPurple, BerryPink)))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_kidspark),
                    contentDescription = stringResource(R.string.cd_hero_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    SparkPurpleDark.copy(alpha = 0.88f),
                                    SparkPurple.copy(alpha = 0.56f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHi) "नमस्ते छोटे चैंपियन! 🚀" else "Hi Little Champion! 🚀",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (isHi) "आज 5 मिनट सीखें, खेलें और चमचमाते बैज जीतें!" else "Learn, play & earn shiny stars in 5 fun minutes!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.94f)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(Color.White.copy(alpha = 0.24f))
                                .border(2.5.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(22.dp))
                                .testTag("avatar_button")
                                .clickable(onClick = onAvatarClick),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = prefs.avatar,
                                fontSize = 34.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgeGroup.entries.forEach { age ->
                            val active = age == prefs.ageGroup
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("age_chip_${age.id}")
                                    .clickable { onSelectAgeGroup(age) },
                                shape = CircleShape,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.2f),
                                border = BorderStroke(1.5.dp, if (active) Color.White else Color.White.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = age.label,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = if (active) SparkPurpleDark else Color.White,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (isHi) "आज का लक्ष्य: ${prefs.dailyStars} / $DAILY_STAR_GOAL स्टार्स" else "Daily Goal: ${prefs.dailyStars} / $DAILY_STAR_GOAL stars",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                        Text(
                            text = "$dailyPct%",
                            style = MaterialTheme.typography.labelMedium,
                            color = StarGold
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(dailyFraction.coerceAtLeast(0.03f))
                                .height(12.dp)
                                .clip(CircleShape)
                                .background(Brush.horizontalGradient(listOf(StarGold, MintGreen)))
                        )
                    }
                }
            }
        }

        // Featured Sparky AI Hub Card (Chat / Assistant / Voice Call)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                tonalElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_sparky_tutor),
                            contentDescription = stringResource(R.string.cd_sparky_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(2.dp, SparkPurple.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHi) "Sparky AI दोस्त से मिलें ✨" else "Meet Sparky AI Buddy ✨",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isHi) "चैट करें, होमवर्क पूछें या लाइव वॉइस कॉल करें!" else "Chat, get homework help, or start a live voice call!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiQuickLaunchButton(
                            label = if (isHi) "AI चैट" else "AI Chat",
                            icon = Icons.Rounded.ChatBubble,
                            colors = listOf(SparkPurple, SparkPurpleDark),
                            testTag = "launch_ai_chat",
                            onClick = { onOpenAiMode(AiMode.CHAT) },
                            modifier = Modifier.weight(1f)
                        )
                        AiQuickLaunchButton(
                            label = if (isHi) "सहायक" else "Assistant",
                            icon = Icons.Rounded.AutoAwesome,
                            colors = listOf(BerryPink, Color(0xFFE03E75)),
                            testTag = "launch_ai_assistant",
                            onClick = { onOpenAiMode(AiMode.ASSISTANT) },
                            modifier = Modifier.weight(1f)
                        )
                        AiQuickLaunchButton(
                            label = if (isHi) "AI कॉल" else "AI Call",
                            icon = Icons.Rounded.Call,
                            colors = listOf(MintGreen, Color(0xFF139B74)),
                            testTag = "launch_ai_call",
                            onClick = { onOpenAiMode(AiMode.CALL) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Smart Adaptive Pick & Resume Quiz
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 600.dp
                if (wide && prefs.unfinishedQuiz != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AdaptivePickCard(
                            isHi = isHi,
                            subject = recommendedSubject,
                            onStart = { onStartQuiz(recommendedSubject) },
                            modifier = Modifier.weight(1f)
                        )
                        ResumeQuizCard(
                            isHi = isHi,
                            unfinished = prefs.unfinishedQuiz,
                            onResume = onResumeQuiz,
                            onDiscard = onDiscardQuiz,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AdaptivePickCard(
                            isHi = isHi,
                            subject = recommendedSubject,
                            onStart = { onStartQuiz(recommendedSubject) }
                        )
                        prefs.unfinishedQuiz?.let { saved ->
                            ResumeQuizCard(
                                isHi = isHi,
                                unfinished = saved,
                                onResume = onResumeQuiz,
                                onDiscard = onDiscardQuiz
                            )
                        }
                    }
                }
            }
        }

        // Subject Quizzes Header
        item {
            Text(
                text = if (isHi) "📚 विषय चुनें (Quizzes)" else "📚 Pick a Subject Quiz",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Colorful Subject Grid
        item {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val cols = if (maxWidth >= 640.dp) 3 else 2
                val cards = Subject.entries.map { subject ->
                    SubjectCardSpec(
                        emoji = subject.emoji,
                        title = if (isHi) subject.titleHi else subject.titleEn,
                        subtitle = if (isHi) subject.subtitleHi else subject.subtitleEn,
                        gradient = subjectGradient(subject),
                        testTag = "subject_card_${subject.id}",
                        onClick = { onStartQuiz(subject) }
                    )
                } + SubjectCardSpec(
                    emoji = "🪄",
                    title = if (isHi) "AI क्विज़ मेकर" else "AI Quiz Maker",
                    subtitle = if (isHi) "अपनी पसंद का कोई भी विषय!" else "Any topic via Sparky AI!",
                    gradient = Brush.linearGradient(listOf(CyanSpark, CyanSparkDark)),
                    testTag = "subject_card_ai_quiz",
                    onClick = onOpenAiQuizBuilder
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    cards.chunked(cols).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { spec ->
                                SubjectCard(
                                    emoji = spec.emoji,
                                    title = spec.title,
                                    subtitle = spec.subtitle,
                                    gradient = spec.gradient,
                                    testTag = spec.testTag,
                                    onClick = spec.onClick,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(cols - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class SubjectCardSpec(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val gradient: Brush,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
private fun AiQuickLaunchButton(
    label: String,
    icon: ImageVector,
    colors: List<Color>,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(colors))
            .testTag(testTag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
    }
}

@Composable
private fun AdaptivePickCard(
    isHi: Boolean,
    subject: Subject,
    onStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isHi) "स्मार्ट सलाह" else "Smart Adaptive Pick",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = if (isHi) "सुझाव" else "Best Next",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isHi) {
                    "${subject.emoji} ${subject.titleHi} में थोड़ा अभ्यास करें और +25 स्टार्स जीतें!"
                } else {
                    "Boost your ${subject.emoji} ${subject.titleEn} skills next and win shiny stars!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onStart,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("adaptive_quiz_button")
            ) {
                Text(if (isHi) "क्विज़ शुरू करें" else "Start Recommended Quiz")
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ResumeQuizCard(
    isHi: Boolean,
    unfinished: com.example.data.UnfinishedQuiz,
    onResume: () -> Unit,
    onDiscard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = StarGold.copy(alpha = 0.14f),
        border = BorderStroke(1.5.dp, StarGold)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PauseCircle,
                    contentDescription = null,
                    tint = Color(0xFF9C7600)
                )
                Text(
                    text = if (isHi) "अधूरा क्विज़ सहेजा गया" else "Unfinished Quiz Saved",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isHi) {
                    "${unfinished.titleHi}: प्रश्न ${unfinished.currentIndex + 1}/${unfinished.totalCount} (स्कोर ${unfinished.score})"
                } else {
                    "${unfinished.titleEn}: Question ${unfinished.currentIndex + 1}/${unfinished.totalCount} (Score ${unfinished.score})"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("resume_quiz_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHi) "जारी रखें" else "Resume")
                }
                OutlinedButton(
                    onClick = onDiscard,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("discard_quiz_button")
                ) {
                    Text(if (isHi) "हटाएं" else "Discard")
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    emoji: String,
    title: String,
    subtitle: String,
    gradient: Brush,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(126.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(gradient)
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = emoji, fontSize = 30.sp)
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 2
            )
        }
    }
}
