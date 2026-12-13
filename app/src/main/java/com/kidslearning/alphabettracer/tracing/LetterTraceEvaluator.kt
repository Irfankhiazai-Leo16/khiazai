package com.kidslearning.alphabettracer.tracing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.ui.geometry.Offset
import com.kidslearning.alphabettracer.model.LearningLanguage
import kotlin.math.max
import kotlin.math.min

enum class TraceFeedbackType {
    IDLE,
    TOO_SHORT,
    OUTSIDE_LINES,
    ALMOST_THERE,
    MATCHED
}

data class TraceEvaluationResult(
    val isMatched: Boolean,
    val scorePercent: Int,
    val coverage: Float,
    val precision: Float,
    val feedbackType: TraceFeedbackType
)

data class GlyphLayout(
    val paint: Paint,
    val drawX: Float,
    val drawY: Float,
    val outlinePath: Path
)

/**
 * Shared glyph layout and offscreen bitmap similarity evaluator.
 * Uses identical centering math for the visible tracing guide and the shape matcher
 * so finger/stylus strokes align 1:1 with every English, Urdu, and Arabic letter.
 */
object LetterTraceEvaluator {

    private const val EVAL_SIZE = 200
    private const val MIN_USER_PIXELS = 70
    private const val REQUIRED_COVERAGE = 0.52f
    private const val REQUIRED_PRECISION = 0.40f

    fun buildGlyphLayout(
        symbol: String,
        language: LearningLanguage,
        canvasWidth: Float,
        canvasHeight: Float
    ): GlyphLayout {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.LEFT
            typeface = if (language == LearningLanguage.ENGLISH) {
                Typeface.DEFAULT_BOLD
            } else {
                Typeface.DEFAULT
            }
            textSize = 100f
        }

        val probeBounds = Rect()
        paint.getTextBounds(symbol, 0, symbol.length, probeBounds)

        val maxGlyphExtent = max(probeBounds.width(), probeBounds.height()).coerceAtLeast(1)
        val targetBoxExtent = min(canvasWidth, canvasHeight) * 0.62f
        val scale = targetBoxExtent / maxGlyphExtent.toFloat()

        paint.textSize = (100f * scale).coerceAtLeast(12f)

        val finalBounds = Rect()
        paint.getTextBounds(symbol, 0, symbol.length, finalBounds)

        val drawX = (canvasWidth / 2f) - finalBounds.exactCenterX()
        val drawY = (canvasHeight / 2f) - finalBounds.exactCenterY()

        val outlinePath = Path()
        paint.getTextPath(symbol, 0, symbol.length, drawX, drawY, outlinePath)

        return GlyphLayout(
            paint = paint,
            drawX = drawX,
            drawY = drawY,
            outlinePath = outlinePath
        )
    }

    fun evaluate(
        symbol: String,
        language: LearningLanguage,
        strokes: List<List<Offset>>,
        canvasWidth: Float,
        canvasHeight: Float
    ): TraceEvaluationResult {
        if (strokes.isEmpty() || canvasWidth <= 1f || canvasHeight <= 1f) {
            return TraceEvaluationResult(
                isMatched = false,
                scorePercent = 0,
                coverage = 0f,
                precision = 0f,
                feedbackType = TraceFeedbackType.IDLE
            )
        }

        val size = EVAL_SIZE
        val targetBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val dilatedTargetBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val userThinBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val userWideBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)

        try {
            val layout = buildGlyphLayout(
                symbol = symbol,
                language = language,
                canvasWidth = size.toFloat(),
                canvasHeight = size.toFloat()
            )

            // 1. Exact filled letter shape
            val targetPaint = Paint(layout.paint).apply {
                color = Color.BLACK
                style = Paint.Style.FILL
            }
            Canvas(targetBitmap).drawText(symbol, layout.drawX, layout.drawY, targetPaint)

            // 2. Dilated tolerance corridor around the letter (~14px radius in 200x200 space)
            val dilatedPaint = Paint(layout.paint).apply {
                color = Color.BLACK
                style = Paint.Style.FILL_AND_STROKE
                strokeWidth = 28f
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
            }
            Canvas(dilatedTargetBitmap).drawText(symbol, layout.drawX, layout.drawY, dilatedPaint)

            // 3. Render user strokes scaled into the 200x200 evaluation space
            val scaleX = size.toFloat() / canvasWidth
            val scaleY = size.toFloat() / canvasHeight
            val userPath = buildScaledStrokePath(strokes, scaleX, scaleY)

            val thinStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                style = Paint.Style.STROKE
                strokeWidth = 14f
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
            }
            Canvas(userThinBitmap).drawPath(userPath, thinStrokePaint)

            val wideStrokePaint = Paint(thinStrokePaint).apply {
                strokeWidth = 28f
            }
            Canvas(userWideBitmap).drawPath(userPath, wideStrokePaint)

            val pixelCount = size * size
            val targetPixels = IntArray(pixelCount)
            val dilatedPixels = IntArray(pixelCount)
            val userThinPixels = IntArray(pixelCount)
            val userWidePixels = IntArray(pixelCount)

            targetBitmap.getPixels(targetPixels, 0, size, 0, 0, size, size)
            dilatedTargetBitmap.getPixels(dilatedPixels, 0, size, 0, 0, size, size)
            userThinBitmap.getPixels(userThinPixels, 0, size, 0, 0, size, size)
            userWideBitmap.getPixels(userWidePixels, 0, size, 0, 0, size, size)

            var totalTarget = 0
            var coveredTarget = 0
            var totalUser = 0
            var onTargetUser = 0

            for (i in 0 until pixelCount) {
                val isTarget = Color.alpha(targetPixels[i]) > 80
                val isDilatedTarget = Color.alpha(dilatedPixels[i]) > 80
                val isUserThin = Color.alpha(userThinPixels[i]) > 80
                val isUserWide = Color.alpha(userWidePixels[i]) > 80

                if (isTarget) {
                    totalTarget++
                    if (isUserWide) {
                        coveredTarget++
                    }
                }
                if (isUserThin) {
                    totalUser++
                    if (isDilatedTarget) {
                        onTargetUser++
                    }
                }
            }

            if (totalTarget == 0 || totalUser < MIN_USER_PIXELS) {
                return TraceEvaluationResult(
                    isMatched = false,
                    scorePercent = 10,
                    coverage = 0f,
                    precision = 0f,
                    feedbackType = TraceFeedbackType.TOO_SHORT
                )
            }

            val coverage = coveredTarget.toFloat() / totalTarget.toFloat()
            val precision = onTargetUser.toFloat() / totalUser.toFloat()
            val combined = (coverage * 0.6f + precision * 0.4f).coerceIn(0f, 1f)
            val scorePercent = (combined * 100f).toInt()
            val isMatched = coverage >= REQUIRED_COVERAGE && precision >= REQUIRED_PRECISION

            val feedback = when {
                isMatched -> TraceFeedbackType.MATCHED
                precision < REQUIRED_PRECISION -> TraceFeedbackType.OUTSIDE_LINES
                else -> TraceFeedbackType.ALMOST_THERE
            }

            return TraceEvaluationResult(
                isMatched = isMatched,
                scorePercent = scorePercent,
                coverage = coverage,
                precision = precision,
                feedbackType = feedback
            )
        } finally {
            targetBitmap.recycle()
            dilatedTargetBitmap.recycle()
            userThinBitmap.recycle()
            userWideBitmap.recycle()
        }
    }

    private fun buildScaledStrokePath(
        strokes: List<List<Offset>>,
        scaleX: Float,
        scaleY: Float
    ): Path {
        val path = Path()
        for (stroke in strokes) {
            if (stroke.isEmpty()) continue
            val first = stroke.first()
            val fx = first.x * scaleX
            val fy = first.y * scaleY
            if (stroke.size == 1) {
                // Support tapping dots (e.g. nuqta in ب، پ، ت، ج)
                path.moveTo(fx, fy)
                path.lineTo(fx + 0.5f, fy + 0.5f)
            } else {
                path.moveTo(fx, fy)
                for (i in 1 until stroke.size) {
                    val prev = stroke[i - 1]
                    val curr = stroke[i]
                    val midX = ((prev.x + curr.x) * 0.5f) * scaleX
                    val midY = ((prev.y + curr.y) * 0.5f) * scaleY
                    path.quadTo(prev.x * scaleX, prev.y * scaleY, midX, midY)
                }
                val last = stroke.last()
                path.lineTo(last.x * scaleX, last.y * scaleY)
            }
        }
        return path
    }
}
