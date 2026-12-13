package com.kidslearning.alphabettracer.ui.screens

import android.graphics.DashPathEffect
import android.graphics.Paint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidslearning.alphabettracer.audio.PronunciationManager
import com.kidslearning.alphabettracer.data.AlphabetRepository
import com.kidslearning.alphabettracer.data.UserPreferences
import com.kidslearning.alphabettracer.model.AlphabetLetter
import com.kidslearning.alphabettracer.model.LearningLanguage
import com.kidslearning.alphabettracer.tracing.LetterTraceEvaluator
import com.kidslearning.alphabettracer.tracing.TraceEvaluationResult
import com.kidslearning.alphabettracer.tracing.TraceFeedbackType
import com.kidslearning.alphabettracer.ui.theme.AccentAmber
import com.kidslearning.alphabettracer.ui.theme.CreamBackground
import com.kidslearning.alphabettracer.ui.theme.SecondaryCoral
import com.kidslearning.alphabettracer.ui.theme.SuccessGreen
import com.kidslearning.alphabettracer.ui.theme.TextDark
import com.kidslearning.alphabettracer.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun TracingScreen(
    language: LearningLanguage,
    userPreferences: UserPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val letters = remember(language) { AlphabetRepository.getLetters(language) }
    var currentIndex by remember(language) { mutableIntStateOf(0) }
    val currentLetter = letters[currentIndex]

    var completedSymbols by remember(language) {
        mutableStateOf(userPreferences.getCompletedLetters(language))
    }

    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var activeStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var evaluation by remember { mutableStateOf<TraceEvaluationResult?>(null) }
    var isVoiceAvailable by remember { mutableStateOf(true) }

    val pronunciationManager = remember(context) {
        PronunciationManager(context) { available ->
            isVoiceAvailable = available
        }
    }

    DisposableEffect(pronunciationManager) {
        onDispose { pronunciationManager.release() }
    }

    LaunchedEffect(language) {
        isVoiceAvailable = pronunciationManager.prepareLanguage(language)
    }

    val listState = rememberLazyListState()
    LaunchedEffect(language, currentIndex) {
        strokes.clear()
        activeStroke = emptyList()
        evaluation = null
        listState.animateScrollToItem(currentIndex)
    }

    fun evaluateCurrentTrace() {
        val w = canvasSize.width.toFloat()
        val h = canvasSize.height.toFloat()
        if (w <= 1f || h <= 1f || strokes.isEmpty()) {
            evaluation = null
            return
        }
        val snapshot = strokes.map { it.toList() }
        val letterSnapshot = currentLetter
        coroutineScope.launch {
            val result = withContext(Dispatchers.Default) {
                LetterTraceEvaluator.evaluate(
                    symbol = letterSnapshot.symbol,
                    language = letterSnapshot.language,
                    strokes = snapshot,
                    canvasWidth = w,
                    canvasHeight = h
                )
            }
            if (currentLetter.symbol != letterSnapshot.symbol) return@launch
            val wasMatched = evaluation?.isMatched == true
            evaluation = result
            if (result.isMatched && !wasMatched) {
                userPreferences.markLetterCompleted(letterSnapshot.language, letterSnapshot.symbol)
                completedSymbols = userPreferences.getCompletedLetters(letterSnapshot.language)
                pronunciationManager.speakLetter(letterSnapshot)
            } else if (!result.isMatched && result.feedbackType != TraceFeedbackType.IDLE) {
                pronunciationManager.speakFeedback(
                    language = letterSnapshot.language,
                    message = spokenTryAgainMessage(letterSnapshot.language, result.feedbackType)
                )
            }
        }
    }

    val isMatched = evaluation?.isMatched == true

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = TextDark
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = language.nativeTitle,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
                Text(
                    text = "${completedSymbols.size} / ${letters.size} ★",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = language.accentColor
                )
            }

            IconButton(
                onClick = { pronunciationManager.speakLetter(currentLetter) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(language.accentColor)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = "Pronounce letter",
                    tint = Color.White
                )
            }
        }

        // Voice Pack Notice if Urdu/Arabic TTS data is missing on device
        if (!isVoiceAvailable) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFFFF3CD)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = voiceMissingMessage(language),
                        fontSize = 12.sp,
                        color = TextDark,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { pronunciationManager.openInstallTtsData() }) {
                        Text("Install", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Scrollable Alphabet Selector Strip
        val stripDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        CompositionLocalProvider(LocalLayoutDirection provides stripDirection) {
            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                itemsIndexed(letters) { index, letter ->
                    val isSelected = index == currentIndex
                    val isDone = completedSymbols.contains(letter.symbol)
                    Surface(
                        modifier = Modifier
                            .size(46.dp)
                            .clickable { currentIndex = index },
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isSelected -> language.accentColor
                            isDone -> Color(0xFFDDF7EE)
                            else -> Color.White
                        },
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = letter.symbol,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextDark
                            )
                            if (isDone && !isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = AccentAmber,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Letter Information & Match Progress Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isMatched) {
                                "${currentLetter.symbol}  —  ${currentLetter.nameInLanguage}"
                            } else {
                                tracePromptTitle(currentLetter)
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isMatched) SuccessGreen else TextDark
                        )
                        Text(
                            text = "${currentLetter.nameInLanguage} (${currentLetter.phoneticHint})",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                    }

                    AnimatedVisibility(
                        visible = isMatched,
                        enter = fadeIn() + scaleIn()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SuccessGreen
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "${evaluation?.scorePercent ?: 100}%",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }

                val progress = ((evaluation?.scorePercent ?: 0) / 100f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (isMatched) SuccessGreen else language.accentColor,
                    trackColor = Color(0xFFE8EDF5)
                )

                Text(
                    text = feedbackMessage(language, evaluation),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when (evaluation?.feedbackType) {
                        TraceFeedbackType.MATCHED -> SuccessGreen
                        TraceFeedbackType.OUTSIDE_LINES -> SecondaryCoral
                        else -> language.accentColor
                    },
                    textAlign = TextAlign.Start
                )
            }
        }

        // Interactive Tracing Board (Touch & Stylus)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(
                width = 3.dp,
                color = if (isMatched) SuccessGreen else language.cardBackground
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(currentLetter.symbol, language) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val currentPoints = mutableListOf(down.position)
                                activeStroke = currentPoints.toList()
                                down.consume()

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.firstOrNull()
                                    if (change == null || !change.pressed) {
                                        break
                                    }
                                    val lastPoint = currentPoints.last()
                                    if ((change.position - lastPoint).getDistance() >= 2f) {
                                        currentPoints.add(change.position)
                                        activeStroke = currentPoints.toList()
                                    }
                                    change.consume()
                                }

                                strokes.add(currentPoints.toList())
                                activeStroke = emptyList()
                                evaluateCurrentTrace()
                            }
                        }
                ) {
                    val w = size.width
                    val h = size.height

                    // Subtle writing guide lines
                    val guideDash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(24f, h * 0.25f),
                        end = Offset(w - 24f, h * 0.25f),
                        strokeWidth = 2f,
                        pathEffect = guideDash
                    )
                    drawLine(
                        color = Color(0xFFCBD5E1),
                        start = Offset(24f, h * 0.5f),
                        end = Offset(w - 24f, h * 0.5f),
                        strokeWidth = 2f,
                        pathEffect = guideDash
                    )
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(24f, h * 0.75f),
                        end = Offset(w - 24f, h * 0.75f),
                        strokeWidth = 2f,
                        pathEffect = guideDash
                    )

                    // Render exact letter structure underneath (soft fill + dashed outline)
                    if (w > 1f && h > 1f) {
                        val glyphLayout = LetterTraceEvaluator.buildGlyphLayout(
                            symbol = currentLetter.symbol,
                            language = language,
                            canvasWidth = w,
                            canvasHeight = h
                        )

                        drawIntoCanvas { canvas ->
                            val fillPaint = Paint(glyphLayout.paint).apply {
                                color = language.accentColor.copy(alpha = 0.12f).toArgb()
                                style = Paint.Style.FILL
                            }
                            canvas.nativeCanvas.drawText(
                                currentLetter.symbol,
                                glyphLayout.drawX,
                                glyphLayout.drawY,
                                fillPaint
                            )

                            val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = language.accentColor.copy(alpha = 0.55f).toArgb()
                                style = Paint.Style.STROKE
                                strokeWidth = 5f
                                strokeCap = Paint.Cap.ROUND
                                strokeJoin = Paint.Join.ROUND
                                pathEffect = DashPathEffect(floatArrayOf(18f, 14f), 0f)
                            }
                            canvas.nativeCanvas.drawPath(glyphLayout.outlinePath, outlinePaint)
                        }
                    }

                    // Render completed & in-progress user strokes
                    val inkColor = if (isMatched) SuccessGreen else Color(0xFF2563EB)
                    val strokeWidthPx = 15.dp.toPx()

                    val allStrokes = if (activeStroke.isNotEmpty()) {
                        strokes + listOf(activeStroke)
                    } else {
                        strokes
                    }

                    allStrokes.forEach { points ->
                        if (points.size == 1) {
                            drawCircle(
                                color = inkColor,
                                radius = strokeWidthPx * 0.55f,
                                center = points.first()
                            )
                        } else if (points.size > 1) {
                            val composePath = Path().apply {
                                moveTo(points.first().x, points.first().y)
                                for (i in 1 until points.size) {
                                    val prev = points[i - 1]
                                    val curr = points[i]
                                    val midX = (prev.x + curr.x) * 0.5f
                                    val midY = (prev.y + curr.y) * 0.5f
                                    quadraticTo(prev.x, prev.y, midX, midY)
                                }
                                lineTo(points.last().x, points.last().y)
                            }
                            drawPath(
                                path = composePath,
                                color = inkColor,
                                style = Stroke(
                                    width = strokeWidthPx,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }

                // Clear / Retry floating button when canvas has ink
                if (strokes.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            strokes.clear()
                            activeStroke = emptyList()
                            evaluation = null
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF1F5F9))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Clear canvas",
                            tint = TextDark
                        )
                    }
                }
            }
        }

        // Action Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    if (strokes.isNotEmpty()) {
                        strokes.removeAt(strokes.lastIndex)
                        evaluateCurrentTrace()
                    }
                },
                enabled = strokes.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(undoLabel(language), fontWeight = FontWeight.Bold, maxLines = 1)
            }

            OutlinedButton(
                onClick = {
                    strokes.clear()
                    activeStroke = emptyList()
                    evaluation = null
                },
                enabled = strokes.isNotEmpty(),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(clearLabel(language), fontWeight = FontWeight.Bold, maxLines = 1)
            }

            Button(
                onClick = { pronunciationManager.speakLetter(currentLetter) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = language.accentColor),
                modifier = Modifier.weight(1.2f)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(listenLabel(language), fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }

        // Previous / Next Letter Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { if (currentIndex > 0) currentIndex-- },
                enabled = currentIndex > 0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(prevLabel(language), fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { if (currentIndex < letters.lastIndex) currentIndex++ },
                enabled = currentIndex < letters.lastIndex,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMatched) SuccessGreen else language.accentColor
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(nextLabel(language), fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
            }
        }
    }
}

private fun tracePromptTitle(letter: AlphabetLetter): String = when (letter.language) {
    LearningLanguage.ENGLISH -> "Trace the letter ${letter.symbol}"
    LearningLanguage.URDU -> "حرف ${letter.symbol} پر انگلی پھیریں"
    LearningLanguage.ARABIC -> "تتبّع حرف ${letter.symbol}"
}

private fun feedbackMessage(
    language: LearningLanguage,
    result: TraceEvaluationResult?
): String {
    if (result == null || result.feedbackType == TraceFeedbackType.IDLE) {
        return when (language) {
            LearningLanguage.ENGLISH -> "Use your finger or stylus to trace along the dotted letter."
            LearningLanguage.URDU -> "نیچے بنے حرف کی شکل پر انگلی یا قلم سے لکھیں۔"
            LearningLanguage.ARABIC -> "اكتب فوق الحرف المنقط بإصبعك أو القلم."
        }
    }
    return when (result.feedbackType) {
        TraceFeedbackType.TOO_SHORT -> when (language) {
            LearningLanguage.ENGLISH -> "Keep tracing! Follow the full letter shape."
            LearningLanguage.URDU -> "ابھی پورا حرف نہیں بنا، پوری شکل پر ہاتھ پھیریں!"
            LearningLanguage.ARABIC -> "أكمل كتابة الحرف بالكامل!"
        }
        TraceFeedbackType.OUTSIDE_LINES -> when (language) {
            LearningLanguage.ENGLISH -> "Try again! Stay closer to the dotted outline."
            LearningLanguage.URDU -> "دوبارہ کوشش کریں! لکیروں کے قریب لکھیں۔"
            LearningLanguage.ARABIC -> "حاول مرة أخرى! التزم بخطوط الحرف."
        }
        TraceFeedbackType.ALMOST_THERE -> when (language) {
            LearningLanguage.ENGLISH -> "Almost there! Finish the remaining part (and dots)."
            LearningLanguage.URDU -> "بہت قریب! باقی حصہ اور نقطے مکمل کریں۔"
            LearningLanguage.ARABIC -> "اقتربت! أكمل باقي الحرف والنقاط."
        }
        TraceFeedbackType.MATCHED -> when (language) {
            LearningLanguage.ENGLISH -> "Great job! Well traced!"
            LearningLanguage.URDU -> "شاباش! آپ نے بالکل درست لکھا!"
            LearningLanguage.ARABIC -> "أحسنت! كتابة ممتازة!"
        }
        TraceFeedbackType.IDLE -> ""
    }
}

private fun voiceMissingMessage(language: LearningLanguage): String = when (language) {
    LearningLanguage.ENGLISH -> "English voice pack is missing in device TTS settings."
    LearningLanguage.URDU -> "اردو آواز (TTS Voice) فون میں انسٹال نہیں ہے۔"
    LearningLanguage.ARABIC -> "حزمة الصوت العربية غير مثبتة على الجهاز."
}

private fun prevLabel(language: LearningLanguage): String = when (language) {
    LearningLanguage.ENGLISH -> "Previous"
    LearningLanguage.URDU -> "پچھلا حرف"
    LearningLanguage.ARABIC -> "السابق"
}

private fun nextLabel(language: LearningLanguage): String = when (language) {
    LearningLanguage.ENGLISH -> "Next"
    LearningLanguage.URDU -> "اگلا حرف"
    LearningLanguage.ARABIC -> "التالي"
}

private fun undoLabel(language: LearningLanguage): String = when (language) {
    LearningLanguage.ENGLISH -> "Undo"
    LearningLanguage.URDU -> "واپس"
    LearningLanguage.ARABIC -> "تراجع"
}

private fun clearLabel(language: LearningLanguage): String = when (language) {
    LearningLanguage.ENGLISH -> "Clear"
    LearningLanguage.URDU -> "صاف"
    LearningLanguage.ARABIC -> "مسح"
}

private fun listenLabel(language: LearningLanguage): String = when (language) {
    LearningLanguage.ENGLISH -> "Listen"
    LearningLanguage.URDU -> "سنیں"
    LearningLanguage.ARABIC -> "استمع"
}

private fun spokenTryAgainMessage(
    language: LearningLanguage,
    feedbackType: TraceFeedbackType
): String = when (feedbackType) {
    TraceFeedbackType.OUTSIDE_LINES -> when (language) {
        LearningLanguage.ENGLISH -> "Try again, stay closer to the lines"
        LearningLanguage.URDU -> "دوبارہ کوشش کریں، لکیروں کے قریب لکھیں"
        LearningLanguage.ARABIC -> "حاول مرة أخرى، التزم بالخطوط"
    }
    TraceFeedbackType.TOO_SHORT, TraceFeedbackType.ALMOST_THERE -> when (language) {
        LearningLanguage.ENGLISH -> "Try again, finish the whole letter"
        LearningLanguage.URDU -> "دوبارہ کوشش کریں، پورا حرف مکمل کریں"
        LearningLanguage.ARABIC -> "حاول مرة أخرى، أكمل الحرف"
    }
    else -> ""
}
