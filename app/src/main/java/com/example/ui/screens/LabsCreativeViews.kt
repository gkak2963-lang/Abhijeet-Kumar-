package com.example.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LearningContent
import com.example.ui.theme.BerryPink
import com.example.ui.theme.CoralRed
import com.example.ui.theme.CyanSpark
import com.example.ui.theme.MangoOrange
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PianoColors
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SparkPurple
import com.example.ui.theme.StarGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class DrawStroke(
    val color: Color,
    val widthPx: Float,
    val path: Path
)

@Composable
fun DrawingLabView(
    isHi: Boolean,
    onReward: (stars: Int, badgeId: String?, toastHi: String, toastEn: String) -> Unit
) {
    val palette = listOf(SparkPurple, BerryPink, SkyBlue, MintGreen, MangoOrange, CoralRed, Color(0xFF222547))
    var selectedColor by remember { mutableStateOf(palette[0]) }
    var brushSize by remember { mutableFloatStateOf(12f) }
    val strokes = remember { mutableStateListOf<DrawStroke>() }
    var activePath by remember { mutableStateOf<Path?>(null) }
    var pathVersion by remember { mutableIntStateOf(0) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = if (isHi) "🎨 ड्राइंग स्टूडियो" else "🎨 Drawing Studio",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))

            // Color dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                palette.forEach { color ->
                    val active = color == selectedColor
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(if (active) 34.dp else 28.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (active) 3.dp else 1.5.dp,
                                color = if (active) MaterialTheme.colorScheme.onSurface else Color.White,
                                shape = CircleShape
                            )
                            .clickable { selectedColor = color }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHi) "ब्रश" else "Brush",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = brushSize,
                    onValueChange = { brushSize = it },
                    valueRange = 4f..32f,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )
                Text("${brushSize.toInt()}px", style = MaterialTheme.typography.labelSmall)
            }

            // Freehand Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                    .pointerInput(selectedColor, brushSize) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val p = Path().apply { moveTo(offset.x, offset.y) }
                                activePath = p
                                pathVersion += 1
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activePath?.lineTo(change.position.x, change.position.y)
                                pathVersion += 1
                            },
                            onDragEnd = {
                                activePath?.let { finished ->
                                    strokes.add(DrawStroke(selectedColor, brushSize, finished))
                                }
                                activePath = null
                                pathVersion += 1
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Touch read pathVersion so Canvas recomposes smoothly while dragging
                    val versionSnapshot = pathVersion
                    if (versionSnapshot >= 0) {
                        strokes.forEach { stroke ->
                            drawPath(
                                path = stroke.path,
                                color = stroke.color,
                                style = Stroke(
                                    width = stroke.widthPx,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                        activePath?.let { current ->
                            drawPath(
                                path = current,
                                color = selectedColor,
                                style = Stroke(
                                    width = brushSize,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isHi) "अंडू" else "Undo")
                    }
                    OutlinedButton(
                        onClick = { strokes.clear() },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isHi) "साफ़" else "Clear")
                    }
                }
                Button(
                    onClick = {
                        if (strokes.isNotEmpty()) {
                            onReward(
                                8,
                                "artist",
                                "🎨 शानदार कलाकारी! +8 स्टार्स",
                                "🎨 Beautiful artwork! +8 stars"
                            )
                        }
                    },
                    enabled = strokes.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = MintGreen, contentColor = Color.White),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("drawing_finish_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (isHi) "स्टार लें" else "Claim Star")
                }
            }
        }
    }
}

@Composable
fun PianoLabView(
    isHi: Boolean,
    onPlayTone: (Double) -> Unit,
    onReward: (stars: Int, badgeId: String?, toastHi: String, toastEn: String) -> Unit
) {
    var litIndex by remember { mutableIntStateOf(-1) }
    var tapCount by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isHi) "🎹 रेनबो पियानो" else "🎹 Rainbow Piano",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isHi) "बटन दबाकर मधुर धुन बजाएं!" else "Tap colorful keys to play real notes!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        scope.launch {
                            val melody = listOf(0, 0, 4, 4, 5, 5, 4)
                            for (k in melody) {
                                litIndex = k
                                onPlayTone(LearningContent.pianoNotes[k].third)
                                delay(280)
                            }
                            litIndex = -1
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("piano_demo_button")
                ) {
                    Text(if (isHi) "धुन सुनें" else "Demo")
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                LearningContent.pianoNotes.forEachIndexed { idx, (hiNote, enNote, freq) ->
                    val lit = litIndex == idx
                    val dropOffset by animateDpAsState(targetValue = if (lit) 5.dp else 0.dp, label = "key_drop")
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(132.dp)
                            .offset(y = dropOffset)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PianoColors[idx])
                            .border(
                                width = if (lit) 3.dp else 0.dp,
                                color = if (lit) StarGold else Color.Transparent,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .testTag("piano_key_$idx")
                            .clickable {
                                onPlayTone(freq)
                                litIndex = idx
                                tapCount += 1
                                if (tapCount == 6) {
                                    onReward(
                                        6,
                                        "musician",
                                        "🎹 बढ़िया संगीत! +6 स्टार्स",
                                        "🎹 Lovely melody! +6 stars"
                                    )
                                }
                                scope.launch {
                                    delay(160)
                                    if (litIndex == idx) litIndex = -1
                                }
                            }
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Text(
                            text = if (isHi) hiNote else enNote,
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TablesLabView(
    isHi: Boolean,
    onSpeak: (String) -> Unit
) {
    var selectedTable by remember { mutableIntStateOf(2) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = if (isHi) "✖️ पहाड़ा लैब (Tables 1–12)" else "✖️ Times Tables Lab (1–12)",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (2..12).forEach { n ->
                    val active = selectedTable == n
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(44.dp)
                            .clickable { selectedTable = n },
                        shape = CircleShape,
                        color = if (active) SparkPurple else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (active) SparkPurple else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$n",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..10).chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { m ->
                            val line = "$selectedTable × $m = ${selectedTable * m}"
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onSpeak(
                                            if (isHi) "$selectedTable गुना $m बराबर ${selectedTable * m}"
                                            else "$selectedTable times $m equals ${selectedTable * m}"
                                        )
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                            ) {
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(vertical = 11.dp, horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExplorerLabView(
    isHi: Boolean,
    onSpeak: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LearningContent.explorerFacts.forEach { item ->
            val factText = if (isHi) item.factHi else item.factEn
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(CyanSpark.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item.emoji, fontSize = 26.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHi) item.topicHi else item.topicEn,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = factText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { onSpeak(factText) }) {
                        Icon(
                            imageVector = Icons.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_speak_aloud),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
