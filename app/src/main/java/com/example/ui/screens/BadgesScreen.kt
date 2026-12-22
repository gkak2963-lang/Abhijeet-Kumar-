package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Language
import com.example.data.LearningContent
import com.example.data.SubjectStatUi
import com.example.data.UserPreferences
import com.example.ui.theme.BerryPink
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.StarGold

@Composable
fun BadgesScreen(
    prefs: UserPreferences,
    subjectStats: List<SubjectStatUi>,
    modifier: Modifier = Modifier
) {
    val isHi = prefs.language == Language.HI
    val levelProgress = (prefs.stars % 100) / 100f

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(SparkPurple, BerryPink)))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHi) "स्तर ${prefs.level} चैंपियन" else "Level ${prefs.level} Champion",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isHi) {
                                "⭐ ${prefs.stars} कुल स्टार्स • 🔥 ${prefs.streak} दिन स्ट्रीक"
                            } else {
                                "⭐ ${prefs.stars} total stars • 🔥 ${prefs.streak}-day streak"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.92f)
                        )
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { levelProgress.coerceAtLeast(0.05f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape),
                            color = StarGold,
                            trackColor = Color.White.copy(alpha = 0.28f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isHi) "अगले स्तर के लिए ${100 - (prefs.stars % 100)} स्टार्स और" else "${100 - (prefs.stars % 100)} stars to Level ${prefs.level + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Text(
                        text = prefs.avatar,
                        fontSize = 48.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }

        // Badge Cabinet
        item {
            Text(
                text = if (isHi) "🏅 मेरे बैज (${prefs.unlockedBadges.size}/${LearningContent.badges.size})" else "🏅 Trophy Cabinet (${prefs.unlockedBadges.size}/${LearningContent.badges.size})",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LearningContent.badges.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { badge ->
                            val unlocked = prefs.unlockedBadges.contains(badge.id)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .alpha(if (unlocked) 1f else 0.55f),
                                shape = RoundedCornerShape(20.dp),
                                color = if (unlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    width = if (unlocked) 2.dp else 1.dp,
                                    color = if (unlocked) StarGold else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(text = if (unlocked) badge.emoji else "🔒", fontSize = 34.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (isHi) badge.titleHi else badge.titleEn,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (isHi) badge.descHi else badge.descEn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Subject Mastery
        item {
            Text(
                text = if (isHi) "📊 विषय महारत (Mastery)" else "📊 Subject Mastery",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    subjectStats.forEach { stat ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${stat.subject.emoji} ${if (isHi) stat.subject.titleHi else stat.subject.titleEn}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (stat.attempted == 0) {
                                        if (isHi) "अभी शुरू नहीं" else "New"
                                    } else {
                                        "${stat.accuracyPercent}% (${stat.correct}/${stat.attempted})"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(5.dp))
                            LinearProgressIndicator(
                                progress = { (stat.accuracyPercent / 100f).coerceAtLeast(if (stat.attempted == 0) 0f else 0.05f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(CircleShape),
                                color = if (stat.accuracyPercent >= 70) MintGreen else SparkPurple,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
