package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActiveQuizSession
import com.example.data.AiResultState
import com.example.data.AssistantTool
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.StarGold

@Composable
fun AiAssistantView(
    isHi: Boolean,
    selectedTool: AssistantTool,
    resultState: AiResultState,
    generatedQuizReady: ActiveQuizSession?,
    onSelectTool: (AssistantTool) -> Unit,
    onRun: (String) -> Unit,
    onPlayQuiz: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember(selectedTool) { mutableStateOf("") }
    val isLoading = resultState is AiResultState.Loading || resultState is AiResultState.Streaming

    val quickTopics = when (selectedTool) {
        AssistantTool.HOMEWORK -> if (isHi) listOf("3/4 + 1/2 कैसे जोड़ें?", "प्रकाश संश्लेषण क्या है?") else listOf("How to add 1/2 + 1/4?", "Explain photosynthesis")
        AssistantTool.STORY -> if (isHi) listOf("चाँद पर एक छोटा हाथी", "जादुई पेंसिल") else listOf("A brave puppy on Mars", "The singing rainbow tree")
        AssistantTool.QUIZ_GEN -> if (isHi) listOf("डायनासोर", "सौरमंडल", "भारत की नदियाँ") else listOf("Dinosaurs", "Solar System", "Ocean Animals")
        AssistantTool.FACT -> if (isHi) listOf("बिजली कैसे बनती है?", "तितली") else listOf("Volcanoes", "Honeybees")
        AssistantTool.SPELLING -> if (isHi) listOf("Astronaut", "Rainbow") else listOf("Telescope", "Butterfly")
        AssistantTool.TRANSLATE -> if (isHi) listOf("मैं अंतरिक्ष यात्री बनना चाहता हूँ") else listOf("Knowledge is a superpower")
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = if (isHi) "✨ अपना AI सहायक टूल चुनें" else "✨ Pick an AI Assistant Tool",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // 2x3 Tool Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistantTool.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { tool ->
                            val active = tool == selectedTool
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (active) BerryPink.copy(alpha = 0.16f)
                                        else MaterialTheme.colorScheme.surface
                                    )
                                    .border(
                                        width = if (active) 2.dp else 1.2.dp,
                                        color = if (active) BerryPink else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .testTag("assistant_tool_${tool.id}")
                                    .clickable { onSelectTool(tool) }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(tool.emoji, fontSize = 22.sp)
                                Text(
                                    text = if (isHi) tool.titleHi else tool.titleEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
        }

        // Prompt Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${selectedTool.emoji} ${if (isHi) selectedTool.titleHi else selectedTool.titleEn}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = {
                            Text(if (isHi) selectedTool.hintHi else selectedTool.hintEn)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("assistant_input")
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        quickTopics.forEach { chip ->
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { query = chip },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { onRun(query) },
                        enabled = query.isNotBlank() && !isLoading,
                        colors = ButtonDefaults.buttonColors(containerColor = BerryPink, contentColor = Color.White),
                        shape = RoundedCornerShape(15.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("assistant_run_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(if (isHi) "Sparky बना रहा है..." else "Sparky is creating...")
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (selectedTool.isQuizGenerator) {
                                    if (isHi) "AI क्विज़ बनाएं" else "Build Custom Quiz"
                                } else {
                                    if (isHi) "Sparky से मदद लें" else "Ask Sparky Assistant"
                                }
                            )
                        }
                    }
                }
            }
        }

        // Result Card
        when (resultState) {
            AiResultState.Idle -> Unit
            AiResultState.Loading -> {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, SparkPurple.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text(
                                text = if (isHi) "Sparky आपके लिए जादू तैयार कर रहा है..." else "Sparky is crafting something awesome...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            is AiResultState.Streaming, is AiResultState.Success -> {
                val text = when (resultState) {
                    is AiResultState.Streaming -> resultState.text
                    is AiResultState.Success -> resultState.text
                    else -> ""
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(2.dp, MintGreen)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isHi) "✨ Sparky का उत्तर" else "✨ Sparky's Result",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MintGreen
                                )
                                IconButton(onClick = { onSpeak(text) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.VolumeUp,
                                        contentDescription = stringResource(R.string.cd_speak_aloud),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Text(
                                text = text,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (generatedQuizReady != null) {
                                Spacer(Modifier.height(14.dp))
                                Button(
                                    onClick = onPlayQuiz,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MintGreen,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(15.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .testTag("play_generated_quiz_button")
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (isHi) "अभी क्विज़ खेलें!" else "Play Generated Quiz!"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            is AiResultState.Error -> {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = CoralRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, CoralRed)
                    ) {
                        Text(
                            text = resultState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }
        }
    }
}
