package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActiveQuizSession
import com.example.data.Language
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.StarGold

@Composable
fun QuizScreen(
    session: ActiveQuizSession,
    language: Language,
    onSelectOption: (Int) -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == Language.HI
    BackHandler(onBack = onExit)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        // Header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onExit,
                modifier = Modifier.testTag("quiz_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = if (isHi) session.titleHi else session.titleEn,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Surface(
                shape = CircleShape,
                color = StarGold.copy(alpha = 0.25f)
            ) {
                Text(
                    text = "⭐ +${session.earnedStars}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        if (session.isFinished) {
            Spacer(Modifier.height(24.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(2.dp, StarGold)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = if (session.score >= session.questions.size / 2) "🏆" else "🌟", fontSize = 64.sp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = if (isHi) "शाबाश चैंपियन!" else "Awesome Job, Champion!",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isHi) {
                            "आपने ${session.questions.size} में से ${session.score} सही उत्तर दिए!"
                        } else {
                            "You scored ${session.score} out of ${session.questions.size}!"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = CircleShape,
                        color = MintGreen.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = if (isHi) "⭐ ${session.earnedStars} स्टार्स मिले!" else "⭐ Earned ${session.earnedStars} Stars!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MintGreenDark,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    }
                    Spacer(Modifier.height(22.dp))
                    Button(
                        onClick = onExit,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_done_button")
                    ) {
                        Text(if (isHi) "होम पर वापस जाएँ" else "Back to Home")
                    }
                }
            }
            return
        }

        val question = session.questions[session.currentIndex]
        val qText = if (isHi) question.questionHi else question.questionEn
        val options = if (isHi) question.optionsHi else question.optionsEn
        val explanation = if (isHi) question.explanationHi else question.explanationEn
        val progress = (session.currentIndex + 1).toFloat() / session.questions.size.toFloat()

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isHi) "प्रश्न ${session.currentIndex + 1} / ${session.questions.size}" else "Question ${session.currentIndex + 1} of ${session.questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (session.isAiGenerated) {
                Text(
                    text = "✨ AI Quiz",
                    style = MaterialTheme.typography.labelMedium,
                    color = SparkPurple
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape),
            color = MintGreen,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        // Question box
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = question.emoji, fontSize = 48.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = qText,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                IconButton(
                    onClick = { onSpeak(qText) },
                    modifier = Modifier.testTag("quiz_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_speak_aloud),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Options
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.forEachIndexed { idx, opt ->
                val answered = session.selectedOption != null
                val isSelected = session.selectedOption == idx
                val isRight = idx == question.correctIndex

                val bgColor by animateColorAsState(
                    targetValue = when {
                        !answered -> MaterialTheme.colorScheme.surface
                        isRight -> MintGreen.copy(alpha = 0.22f)
                        isSelected && !isRight -> CoralRed.copy(alpha = 0.2f)
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    label = "opt_bg"
                )
                val borderColor by animateColorAsState(
                    targetValue = when {
                        !answered -> MaterialTheme.colorScheme.outline
                        isRight -> MintGreen
                        isSelected && !isRight -> CoralRed
                        else -> MaterialTheme.colorScheme.outline
                    },
                    label = "opt_border"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(bgColor)
                        .border(2.dp, borderColor, RoundedCornerShape(18.dp))
                        .testTag("quiz_option_$idx")
                        .clickable(enabled = !answered) { onSelectOption(idx) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (answered && isRight) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MintGreenDark
                        )
                    }
                }
            }
        }

        // Feedback explanation
        AnimatedVisibility(visible = session.selectedOption != null) {
            val isRight = session.selectedOption == question.correctIndex
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(Modifier.height(14.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (isRight) MintGreen.copy(alpha = 0.16f) else StarGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.5.dp, if (isRight) MintGreen else StarGold)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = if (isRight) {
                                if (isHi) "🎉 बिल्कुल सही! (+5 स्टार्स)" else "🎉 Spot On! (+5 Stars)"
                            } else {
                                if (isHi) "💡 कोई बात नहीं! अगली बार ज़रूर सही होगा:" else "💡 Nice try! Here's why:"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isRight) MintGreenDark else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRight) MintGreen else SparkPurple,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("quiz_next_button")
                ) {
                    Text(
                        text = if (session.currentIndex + 1 >= session.questions.size) {
                            if (isHi) "परिणाम देखें" else "See Results"
                        } else {
                            if (isHi) "अगला प्रश्न" else "Next Question"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
