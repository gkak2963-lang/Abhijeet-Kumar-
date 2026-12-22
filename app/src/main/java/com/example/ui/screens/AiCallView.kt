package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.CallStage
import com.example.data.CallTranscriptLine
import com.example.data.Language
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CoralRed
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.StarGold
import kotlin.math.sin

@Composable
fun AiCallView(
    language: Language,
    isCallActive: Boolean,
    callStage: CallStage,
    durationSeconds: Int,
    speakerEnabled: Boolean,
    error: String?,
    transcript: List<CallTranscriptLine>,
    streamingReply: String,
    onStartCall: () -> Unit,
    onEndCall: () -> Unit,
    onSetListening: (Boolean) -> Unit,
    onSendCallTurn: (String) -> Unit,
    onToggleSpeaker: () -> Unit,
    onReportError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == Language.HI
    val context = LocalContext.current
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var typedFallback by remember { mutableStateOf("") }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else {
            null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                speechRecognizer?.destroy()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(speechRecognizer) {
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {
                onSetListening(false)
            }

            override fun onError(errorCode: Int) {
                onSetListening(false)
                if (errorCode != SpeechRecognizer.ERROR_NO_MATCH && errorCode != SpeechRecognizer.ERROR_CLIENT) {
                    onReportError(
                        if (isHi) "माइक से आवाज़ नहीं मिल सकी। नीचे टाइप करके भी बात कर सकते हैं!"
                        else "Couldn't hear your voice clearly. Tap the mic or type below!"
                    )
                }
            }

            override fun onResults(results: Bundle?) {
                onSetListening(false)
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) {
                    onSendCallTurn(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    val startVoiceListen = {
        if (speechRecognizer == null) {
            onReportError(
                if (isHi) "इस डिवाइस पर वॉइस रिकग्निशन उपलब्ध नहीं है — नीचे टाइप करके बात करें!"
                else "Voice recognition is unavailable here — you can type to speak with Sparky!"
            )
        } else {
            try {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (language == Language.HI) "hi-IN" else "en-US")
                }
                onSetListening(true)
                speechRecognizer.startListening(intent)
            } catch (_: Exception) {
                onSetListening(false)
                onReportError("Could not open microphone. Please type below.")
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted && isCallActive) {
            startVoiceListen()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "call_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    if (!isCallActive) {
        // Pre-call invitation stage
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .scale(pulseScale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(MintGreen.copy(alpha = 0.35f), SparkPurple.copy(alpha = 0.08f))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sparky_tutor),
                    contentDescription = stringResource(R.string.cd_sparky_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(124.dp)
                        .clip(CircleShape)
                        .border(3.dp, MintGreen, CircleShape)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = if (isHi) "Sparky को लाइव कॉल करें 📞" else "Voice Call with Sparky 📞",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (isHi) {
                    "माइक में बोलकर सवाल पूछें और Sparky से हिंदी या इंग्लिश में जवाब सुनें!"
                } else {
                    "Talk naturally in Hindi or English and hear Sparky answer right back!"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    if (!hasMicPermission) {
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                    onStartCall()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MintGreen, contentColor = Color.White),
                shape = CircleShape,
                modifier = Modifier
                    .height(56.dp)
                    .testTag("start_ai_call_button")
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isHi) "अभी कॉल शुरू करें" else "Start AI Call",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
        return
    }

    // Active Call Stage
    val mins = durationSeconds / 60
    val secs = durationSeconds % 60
    val timerText = "%02d:%02d".format(mins, secs)
    val listState = rememberLazyListState()

    LaunchedEffect(transcript.size, streamingReply.length) {
        if (transcript.isNotEmpty()) {
            listState.animateScrollToItem(transcript.size - 1)
        }
    }

    val stageLabel = when (callStage) {
        CallStage.LISTENING -> if (isHi) "सुन रहा हूँ..." else "Listening to you..."
        CallStage.THINKING -> if (isHi) "सोच रहा हूँ..." else "Sparky is thinking..."
        CallStage.SPEAKING -> if (isHi) "बोल रहा हूँ..." else "Sparky is speaking..."
        CallStage.IDLE -> if (isHi) "बोलने के लिए माइक दबाएं" else "Tap mic to speak"
    }

    val auraColor = when (callStage) {
        CallStage.LISTENING -> BerryPink
        CallStage.THINKING -> StarGold
        CallStage.SPEAKING -> MintGreen
        CallStage.IDLE -> SparkPurple
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Call stage card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF15193B),
            border = BorderStroke(1.5.dp, auraColor.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = auraColor.copy(alpha = 0.24f)
                    ) {
                        Text(
                            text = "● $stageLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = timerText,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                Spacer(Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .scale(if (callStage == CallStage.IDLE) 1f else pulseScale)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(auraColor.copy(alpha = 0.45f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sparky_tutor),
                        contentDescription = stringResource(R.string.cd_sparky_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(86.dp)
                            .clip(CircleShape)
                            .border(2.5.dp, auraColor, CircleShape)
                    )
                }

                Spacer(Modifier.height(8.dp))

                // Sound waveform visualizer
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(26.dp)
                ) {
                    val bars = 14
                    val spacing = size.width / bars
                    for (i in 0 until bars) {
                        val activeAmp = if (callStage == CallStage.IDLE) 0.2f else 0.9f
                        val h = (0.22f + activeAmp * ((sin(wavePhase + i * 0.65f) + 1f) * 0.4f)) * size.height
                        drawRoundRect(
                            color = auraColor,
                            topLeft = Offset(i * spacing + 4f, (size.height - h) / 2f),
                            size = Size(spacing * 0.55f, h),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                    }
                }
            }
        }

        if (!hasMicPermission) {
            Spacer(Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = StarGold.copy(alpha = 0.2f),
                border = BorderStroke(1.dp, StarGold)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.mic_permission_needed),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(stringResource(R.string.mic_permission_button), fontSize = 12.sp)
                    }
                }
            }
        }

        error?.let { err ->
            Spacer(Modifier.height(6.dp))
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = CoralRed,
                textAlign = TextAlign.Center
            )
        }

        // Live Transcript
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(transcript) { line ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (line.isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (line.isUser) SparkPurple else MaterialTheme.colorScheme.surface,
                        border = if (line.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text(
                            text = line.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (line.isUser) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
            if (streamingReply.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MintGreen)
                    ) {
                        Text(
                            text = streamingReply,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Fallback text bar for speaking without mic
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = typedFallback,
                onValueChange = { typedFallback = it },
                placeholder = {
                    Text(
                        if (isHi) "या यहाँ बोलने के लिए लिखें..." else "Or type to say during call...",
                        style = MaterialTheme.typography.bodySmall
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (typedFallback.isNotBlank()) {
                            onSendCallTurn(typedFallback)
                            typedFallback = ""
                        }
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_call_text_input")
            )
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = typedFallback.isNotBlank()) {
                        onSendCallTurn(typedFallback)
                        typedFallback = ""
                    },
                color = if (typedFallback.isNotBlank()) SparkPurple else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = if (typedFallback.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Call Action Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .testTag("ai_call_speaker_button")
                    .clickable(onClick = onToggleSpeaker),
                color = if (speakerEnabled) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (speakerEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_toggle_speaker),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .testTag("ai_call_mic_button")
                    .clickable {
                        if (!hasMicPermission) {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else if (callStage == CallStage.LISTENING) {
                            speechRecognizer?.stopListening()
                            onSetListening(false)
                        } else {
                            startVoiceListen()
                        }
                    },
                color = if (callStage == CallStage.LISTENING) BerryPink else MintGreen
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (callStage == CallStage.LISTENING) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = stringResource(R.string.cd_mic_button),
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .testTag("ai_call_end_button")
                    .clickable {
                        speechRecognizer?.stopListening()
                        onEndCall()
                    },
                color = CoralRed
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = stringResource(R.string.cd_end_call),
                        tint = Color.White
                    )
                }
            }
        }
    }
}
