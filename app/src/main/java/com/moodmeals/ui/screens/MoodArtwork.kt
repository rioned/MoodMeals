package com.moodmeals.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale

// Shared, resolution-independent artwork; no network or emoji-font dependency.
fun moodAccent(id: String): Color = when (id) {
    "happy" -> Color(0xFFE5AD39)
    "stressed" -> Color(0xFF9A85C2)
    "tired" -> Color(0xFF7794C5)
    "sad" -> Color(0xFF6BAFAE)
    "energetic" -> Color(0xFFE69850)
    "anxious" -> Color(0xFF80A986)
    "romantic" -> Color(0xFFD98296)
    else -> Color(0xFFA5AC6E)
}

@Composable
fun MoodGlyph(id: String, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension / 64f
        scale(s, s, pivot = Offset.Zero) {
            val ink = Color(0xFF39312C)
            val stroke = Stroke(2.8f, cap = StrokeCap.Round)
            drawCircle(moodAccent(id).copy(alpha = .18f), 32f, Offset(32f, 32f))
            drawCircle(moodAccent(id), 24f, Offset(32f, 32f))
            drawCircle(Color.White.copy(alpha = .16f), 18f, Offset(28f, 27f))
            if (id == "tired" || id == "stressed") {
                drawLine(ink, Offset(20f, 28f), Offset(26f, 30f), 2.8f, StrokeCap.Round)
                drawLine(ink, Offset(38f, 30f), Offset(44f, 28f), 2.8f, StrokeCap.Round)
            } else if (id == "romantic") {
                for (x in listOf(24f, 40f)) {
                    val heart = Path().apply {
                        moveTo(x, 32f); cubicTo(x - 12f, 25f, x - 4f, 21f, x, 26f)
                        cubicTo(x + 4f, 21f, x + 12f, 25f, x, 32f); close()
                    }
                    drawPath(heart, Color(0xFF923C54))
                }
            } else {
                drawCircle(ink, 2.2f, Offset(24f, 28f))
                drawCircle(ink, 2.2f, Offset(40f, 28f))
            }
            when (id) {
                "sad", "anxious", "stressed" -> drawArc(ink, 200f, 140f, false, Offset(25f, 38f), Size(14f, 9f), style = stroke)
                "tired" -> drawOval(ink, Offset(29f, 37f), Size(6f, 8f))
                "sick" -> drawLine(ink, Offset(27f, 40f), Offset(37f, 40f), 2.8f, StrokeCap.Round)
                else -> drawArc(ink, 0f, 180f, false, Offset(23f, 31f), Size(18f, 14f), style = stroke)
            }
            drawOval(Color(0xFFF1A08B).copy(alpha = .65f), Offset(15f, 34f), Size(8f, 4f))
            drawOval(Color(0xFFF1A08B).copy(alpha = .65f), Offset(41f, 34f), Size(8f, 4f))
        }
    }
}

@Composable
fun BowlArtwork(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension / 140f
        scale(s, s, pivot = Offset.Zero) {
            drawCircle(Color.White.copy(alpha = .07f), 66f, Offset(70f, 70f))
            drawCircle(Color.White.copy(alpha = .06f), 52f, Offset(70f, 70f))
            drawOval(Color(0xFF102F27).copy(alpha = .35f), Offset(27f, 112f), Size(88f, 12f))
            val leaves = listOf(Offset(36f, 46f), Offset(58f, 39f), Offset(79f, 46f))
            leaves.forEach { drawOval(Color(0xFF8DC68F), it, Size(29f, 40f)) }
            drawCircle(Color(0xFFEAA34E), 12f, Offset(48f, 73f))
            drawCircle(Color(0xFFE18063), 14f, Offset(87f, 68f))
            drawCircle(Color(0xFFFFD981), 10f, Offset(68f, 64f))
            val bowl = Path().apply {
                moveTo(25f, 77f); lineTo(115f, 77f)
                cubicTo(111f, 129f, 29f, 129f, 25f, 77f); close()
            }
            drawPath(bowl, Color(0xFFFFF2D9))
            drawLine(Color.White, Offset(25f, 77f), Offset(115f, 77f), 6f, StrokeCap.Round)
            drawCircle(Color(0xFF31594B), 2.8f, Offset(57f, 92f))
            drawCircle(Color(0xFF31594B), 2.8f, Offset(83f, 92f))
            drawArc(Color(0xFF31594B), 0f, 180f, false, Offset(61f, 94f), Size(18f, 13f), style = Stroke(2.6f, cap = StrokeCap.Round))
            drawLine(Color(0xFFFFD981), Offset(107f, 30f), Offset(107f, 42f), 3f, StrokeCap.Round)
            drawLine(Color(0xFFFFD981), Offset(101f, 36f), Offset(113f, 36f), 3f, StrokeCap.Round)
        }
    }
}
