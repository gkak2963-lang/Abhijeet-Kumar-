package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ActiveQuizSession
import com.example.data.AiMode
import com.example.data.AiResultState
import com.example.data.AssistantTool
import com.example.data.CallStage
import com.example.data.CallTranscriptLine
import com.example.data.ChatMessageUi
import com.example.data.Language
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.SparkPurpleDark

@Composable
fun AiHubScreen(
    activeMode: AiMode,
    language: Language,
    chatMessages: List<ChatMessageUi>,
    chatStreamingText: String,
    chatLoading: Boolean,
    chatError: String?,
    selectedTool: AssistantTool,
    assistantState: AiResultState,
    generatedQuizReady: ActiveQuizSession?,
    isCallActive: Boolean,
    callStage: CallStage,
    callDurationSeconds: Int,
    callSpeakerEnabled: Boolean,
    callError: String?,
    callTranscript: List<CallTranscriptLine>,
    callStreamingReply: String,
    onSelectMode: (AiMode) -> Unit,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
    onSelectTool: (AssistantTool) -> Unit,
    onRunAssistant: (String) -> Unit,
    onPlayGeneratedQuiz: () -> Unit,
    onStartCall: () -> Unit,
    onEndCall: () -> Unit,
    onSetCallListening: (Boolean) -> Unit,
    onSendCallTurn: (String) -> Unit,
    onToggleCallSpeaker: () -> Unit,
    onReportCallError: (String) -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == Language.HI

    Column(modifier = modifier.fillMaxSize()) {
        // Mode switcher header
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier.padding(6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AiMode.entries.forEach { mode ->
                    val selected = mode == activeMode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(44.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) Brush.linearGradient(
                                    when (mode) {
                                        AiMode.CHAT -> listOf(SparkPurple, SparkPurpleDark)
                                        AiMode.ASSISTANT -> listOf(BerryPink, Color(0xFFE03E75))
                                        AiMode.CALL -> listOf(MintGreen, Color(0xFF139B74))
                                    }
                                ) else Brush.linearGradient(
                                    listOf(Color.Transparent, Color.Transparent)
                                )
                            )
                            .testTag("ai_mode_${mode.name.lowercase()}")
                            .clickable { onSelectMode(mode) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(mode.emoji, fontSize = 15.sp)
                            Text(
                                text = if (isHi) mode.titleHi else mode.titleEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        when (activeMode) {
            AiMode.CHAT -> AiChatView(
                isHi = isHi,
                messages = chatMessages,
                streamingText = chatStreamingText,
                loading = chatLoading,
                error = chatError,
                onSend = onSendChat,
                onClear = onClearChat,
                onSpeak = onSpeak,
                modifier = Modifier.weight(1f)
            )

            AiMode.ASSISTANT -> AiAssistantView(
                isHi = isHi,
                selectedTool = selectedTool,
                resultState = assistantState,
                generatedQuizReady = generatedQuizReady,
                onSelectTool = onSelectTool,
                onRun = onRunAssistant,
                onPlayQuiz = onPlayGeneratedQuiz,
                onSpeak = onSpeak,
                modifier = Modifier.weight(1f)
            )

            AiMode.CALL -> AiCallView(
                language = language,
                isCallActive = isCallActive,
                callStage = callStage,
                durationSeconds = callDurationSeconds,
                speakerEnabled = callSpeakerEnabled,
                error = callError,
                transcript = callTranscript,
                streamingReply = callStreamingReply,
                onStartCall = onStartCall,
                onEndCall = onEndCall,
                onSetListening = onSetCallListening,
                onSendCallTurn = onSendCallTurn,
                onToggleSpeaker = onToggleCallSpeaker,
                onReportError = onReportCallError,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AiChatView(
    isHi: Boolean,
    messages: List<ChatMessageUi>,
    streamingText: String,
    loading: Boolean,
    error: String?,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    onSpeak: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val starterPrompts = if (isHi) {
        listOf("आसमान नीला क्यों होता है?", "मुझे एक मज़ेदार पहेली पूछो", "अंतरिक्ष के बारे में बताओ", "7×8 की आसान ट्रिक?")
    } else {
        listOf("Why is the sky blue?", "Tell me a fun riddle!", "Explain black holes simply", "Easy trick for 9× table")
    }

    LaunchedEffect(messages.size, streamingText.length) {
        val total = messages.size + (if (streamingText.isNotEmpty() || loading) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sparky Chat Header strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.img_sparky_tutor),
                    contentDescription = stringResource(R.string.cd_sparky_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, SparkPurple, CircleShape)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = if (isHi) "Sparky AI चैट" else "Sparky AI Chat",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (loading) {
                            if (isHi) "सोच रहा है..." else "Thinking..."
                        } else {
                            if (isHi) "सुरक्षित किड्स ट्यूटर • ऑनलाइन" else "Kid-safe Tutor • Online"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MintGreen
                    )
                }
            }
            if (messages.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.testTag("ai_chat_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.cd_clear_chat),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Messages list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && !loading) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_sparky_tutor),
                                contentDescription = stringResource(R.string.cd_sparky_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(24.dp))
                            )
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (isHi) "नमस्ते! मैं Sparky हूँ 👋" else "Hi there! I'm Sparky 👋",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isHi) "विज्ञान, गणित, कहानी या कोई भी सवाल पूछें!" else "Ask me anything about science, math, stories, or fun riddles!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(messages, key = { "${it.id}_${it.timestamp}" }) { msg ->
                ChatBubble(
                    isUser = msg.isUser,
                    text = msg.text,
                    onSpeak = if (!msg.isUser) ({ onSpeak(msg.text) }) else null
                )
            }

            if (loading) {
                item {
                    if (streamingText.isNotEmpty()) {
                        ChatBubble(isUser = false, text = streamingText, onSpeak = null)
                    } else {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text(
                                    text = if (isHi) "Sparky लिख रहा है..." else "Sparky is typing...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            error?.let { err ->
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CoralRed.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, CoralRed)
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Quick prompt chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starterPrompts.forEach { prompt ->
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(enabled = !loading) { onSend(prompt) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = {
                    Text(
                        if (isHi) "Sparky से कुछ भी पूछें..." else "Ask Sparky anything...",
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                shape = RoundedCornerShape(22.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (input.isNotBlank() && !loading) {
                            onSend(input)
                            input = ""
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input")
            )
            Surface(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .testTag("ai_chat_send_button")
                    .clickable(enabled = input.isNotBlank() && !loading) {
                        onSend(input)
                        input = ""
                    },
                color = if (input.isNotBlank() && !loading) SparkPurple else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = if (input.isNotBlank() && !loading) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    isUser: Boolean,
    text: String,
    onSpeak: (() -> Unit)?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 310.dp),
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            color = if (isUser) SparkPurple else MaterialTheme.colorScheme.surface,
            border = if (isUser) null else BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) Color.White else MaterialTheme.colorScheme.onSurface
                )
                if (onSpeak != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = onSpeak) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.cd_speak_aloud),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
