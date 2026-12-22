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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BotCommand
import com.example.data.GridPos
import com.example.data.LabTool
import com.example.data.Language
import com.example.data.LearningContent
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CyanSpark
import com.example.ui.theme.MintGreen
import com.example.ui.theme.MintGreenDark
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LabsScreen(
    activeTool: LabTool,
    language: Language,
    soundEnabled: Boolean,
    onSelectTool: (LabTool) -> Unit,
    onSpeak: (String) -> Unit,
    onPlayTone: (Double) -> Unit,
    onReward: (stars: Int, badgeId: String?, toastHi: String, toastEn: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHi = language == Language.HI

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Illustrated Labs Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_labs_banner),
                    contentDescription = stringResource(R.string.cd_labs_banner),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xCC1E2952),
                                    Color(0x551E2952),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp)
                ) {
                    Text(
                        text = if (isHi) "खेल और क्रिएटिव लैब्स" else "Play & Creative Labs",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = if (isHi) "फ्लैशकार्ड, कोडिंग, पियानो, ड्राइंग और खोज!" else "Flashcards, Coding, Piano, Art & Explorer!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }

        // Scrollable lab switcher chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabTool.entries.forEach { tool ->
                    val selected = tool == activeTool
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("lab_chip_${tool.name.lowercase()}")
                            .clickable { onSelectTool(tool) },
                        shape = CircleShape,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            1.5.dp,
                            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(tool.emoji, fontSize = 15.sp)
                            Text(
                                text = if (isHi) tool.titleHi else tool.titleEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Active lab body
        item {
            when (activeTool) {
                LabTool.FLASHCARDS -> FlashcardsLabView(isHi = isHi, onSpeak = onSpeak)
                LabTool.CODING -> CodingGridLabView(isHi = isHi, onReward = onReward)
                LabTool.DRAW -> DrawingLabView(isHi = isHi, onReward = onReward)
                LabTool.MEMORY -> MemoryMatchLabView(isHi = isHi, onReward = onReward)
                LabTool.PIANO -> PianoLabView(
                    isHi = isHi,
                    onPlayTone = onPlayTone,
                    onReward = onReward
                )
                LabTool.TABLES -> TablesLabView(isHi = isHi, onSpeak = onSpeak)
                LabTool.EXPLORER -> ExplorerLabView(isHi = isHi, onSpeak = onSpeak)
            }
        }
    }
}

@Composable
private fun FlashcardsLabView(
    isHi: Boolean,
    onSpeak: (String) -> Unit
) {
    val cards = LearningContent.flashcards
    var index by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    val card = cards[index]
    val textToShow = if (flipped) {
        if (isHi) card.backHi else card.backEn
    } else {
        if (isHi) card.frontHi else card.frontEn
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .testTag("flashcard_surface")
                .clickable { flipped = !flipped },
            shape = RoundedCornerShape(26.dp),
            color = if (flipped) MintGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.5.dp, if (flipped) MintGreen else SparkPurple)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${if (isHi) card.categoryHi else card.categoryEn} • ${index + 1}/${cards.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(text = card.emoji, fontSize = 48.sp)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = textToShow,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (flipped) {
                        if (isHi) "प्रश्न देखने के लिए टैप करें" else "Tap to see question"
                    } else {
                        if (isHi) "उत्तर देखने के लिए टैप करें" else "Tap to flip for answer"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    index = if (index == 0) cards.lastIndex else index - 1
                    flipped = false
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isHi) "पिछला" else "Prev")
            }
            IconButton(
                onClick = { onSpeak(textToShow) },
                modifier = Modifier.testTag("flashcard_speak_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.cd_speak_aloud),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Button(
                onClick = {
                    index = (index + 1) % cards.size
                    flipped = false
                },
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isHi) "अगला" else "Next")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun CodingGridLabView(
    isHi: Boolean,
    onReward: (stars: Int, badgeId: String?, toastHi: String, toastEn: String) -> Unit
) {
    var levelIdx by remember { mutableIntStateOf(0) }
    val level = LearningContent.codingLevels[levelIdx]
    var botPos by remember(levelIdx) { mutableStateOf(level.start) }
    val queue = remember(levelIdx) { mutableStateListOf<BotCommand>() }
    var isRunning by remember { mutableStateOf(false) }
    var statusMsg by remember(levelIdx) { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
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
                Text(
                    text = if (isHi) level.titleHi else level.titleEn,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = { levelIdx = (levelIdx + 1) % LearningContent.codingLevels.size },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (isHi) "अगला लेवल" else "Next Level")
                }
            }

            Spacer(Modifier.height(12.dp))

            // 4x4 Grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                for (r in 0 until 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (c in 0 until 4) {
                            val pos = GridPos(r, c)
                            val isBot = botPos == pos
                            val isGoal = level.goal == pos
                            val isWall = level.walls.contains(pos)
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        when {
                                            isWall -> Color(0xFF64748B)
                                            isBot -> SparkPurple.copy(alpha = 0.24f)
                                            isGoal -> StarGold.copy(alpha = 0.26f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        }
                                    )
                                    .border(
                                        2.dp,
                                        when {
                                            isBot -> SparkPurple
                                            isGoal -> StarGold
                                            isWall -> Color(0xFF475569)
                                            else -> MaterialTheme.colorScheme.outline
                                        },
                                        RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        isBot -> "🤖"
                                        isGoal -> "⭐"
                                        isWall -> "🧱"
                                        else -> ""
                                    },
                                    fontSize = 26.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Sequence strip
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (queue.isEmpty()) {
                        Text(
                            text = if (isHi) "नीचे से तीर जोड़ें और Run दबाएं!" else "Tap arrows below, then press Run!",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            queue.forEach { cmd -> Text(cmd.symbol, fontSize = 20.sp) }
                        }
                    }
                }
            }

            if (statusMsg.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = statusMsg,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (botPos == level.goal) MintGreenDark else CoralRed
                )
            }

            Spacer(Modifier.height(12.dp))

            // Arrow controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BotCommand.entries.forEach { cmd ->
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .testTag("code_cmd_${cmd.name.lowercase()}")
                            .clickable(enabled = !isRunning && queue.size < 12) { queue.add(cmd) },
                        color = CyanSpark.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, CyanSpark)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(cmd.symbol, fontSize = 22.sp)
                        }
                    }
                }
                IconButton(
                    onClick = { if (queue.isNotEmpty() && !isRunning) queue.removeAt(queue.lastIndex) }
                ) {
                    Icon(Icons.Rounded.Backspace, contentDescription = "Remove last step")
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        botPos = level.start
                        queue.clear()
                        statusMsg = ""
                    },
                    enabled = !isRunning,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHi) "साफ़" else "Clear")
                }
                Button(
                    onClick = {
                        if (queue.isEmpty() || isRunning) return@Button
                        isRunning = true
                        statusMsg = ""
                        scope.launch {
                            var pos = level.start
                            botPos = pos
                            for (cmd in queue) {
                                delay(320)
                                val next = when (cmd) {
                                    BotCommand.UP -> GridPos((pos.row - 1).coerceIn(0, 3), pos.col)
                                    BotCommand.DOWN -> GridPos((pos.row + 1).coerceIn(0, 3), pos.col)
                                    BotCommand.LEFT -> GridPos(pos.row, (pos.col - 1).coerceIn(0, 3))
                                    BotCommand.RIGHT -> GridPos(pos.row, (pos.col + 1).coerceIn(0, 3))
                                }
                                if (level.walls.contains(next)) {
                                    statusMsg = if (isHi) "अरे! दीवार आ गई! फिर कोशिश करें।" else "Oops! Hit a wall! Try again."
                                    break
                                }
                                pos = next
                                botPos = pos
                            }
                            if (pos == level.goal) {
                                statusMsg = if (isHi) "🎉 रोबोट तारे तक पहुँच गया!" else "🎉 Robot reached the star!"
                                onReward(
                                    10,
                                    "code_star",
                                    "🤖 कोडिंग स्टार! +10 स्टार्स",
                                    "🤖 Coding Star! +10 stars"
                                )
                            } else if (statusMsg.isEmpty()) {
                                statusMsg = if (isHi) "तारे के करीब! कुछ कदम और जोड़ें।" else "Almost there! Add a few more steps."
                            }
                            isRunning = false
                        }
                    },
                    enabled = !isRunning && queue.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("code_run_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHi) "चलाएं (Run)" else "Run Code")
                }
            }
        }
    }
}

@Composable
private fun MemoryMatchLabView(
    isHi: Boolean,
    onReward: (stars: Int, badgeId: String?, toastHi: String, toastEn: String) -> Unit
) {
    val pairEmojis = remember { listOf("🚀", "🦁", "🌈", "🪐", "🐬", "🎨", "⭐", "🦉") }
    var seed by remember { mutableIntStateOf(0) }
    val deck = remember(seed) { (pairEmojis + pairEmojis).shuffled() }
    val opened = remember(seed) { mutableStateListOf<Int>() }
    val matched = remember(seed) { mutableStateListOf<Int>() }
    var moves by remember(seed) { mutableIntStateOf(0) }
    var locked by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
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
                Text(
                    text = if (isHi) "चालें: $moves • जोड़े: ${matched.size / 2}/8" else "Moves: $moves • Pairs: ${matched.size / 2}/8",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = { seed += 1 }) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Restart memory game")
                }
            }
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (r in 0 until 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (c in 0 until 4) {
                            val idx = r * 4 + c
                            val isFaceUp = opened.contains(idx) || matched.contains(idx)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        when {
                                            matched.contains(idx) -> MintGreen.copy(alpha = 0.22f)
                                            isFaceUp -> MaterialTheme.colorScheme.surfaceVariant
                                            else -> SparkPurple
                                        }
                                    )
                                    .border(
                                        2.dp,
                                        if (matched.contains(idx)) MintGreen else SparkPurple,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable(enabled = !locked && !isFaceUp) {
                                        opened.add(idx)
                                        if (opened.size == 2) {
                                            moves += 1
                                            val a = opened[0]
                                            val b = opened[1]
                                            if (deck[a] == deck[b]) {
                                                matched.add(a)
                                                matched.add(b)
                                                opened.clear()
                                                if (matched.size == deck.size) {
                                                    onReward(
                                                        10,
                                                        null,
                                                        "🧠 कमाल की याददाश्त! +10 स्टार्स",
                                                        "🧠 Super memory! +10 stars"
                                                    )
                                                }
                                            } else {
                                                locked = true
                                                scope.launch {
                                                    delay(650)
                                                    opened.clear()
                                                    locked = false
                                                }
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isFaceUp) deck[idx] else "?",
                                    fontSize = 26.sp,
                                    color = if (isFaceUp) MaterialTheme.colorScheme.onSurface else Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
