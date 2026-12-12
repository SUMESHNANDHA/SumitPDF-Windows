package com.sumeshnandha.pdfstudio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun SumitPdfBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.26f))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF08443F), Color(0xFF0D7E73), Color(0xFF14B8A6))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Folded white document
            val docPath = Path().apply {
                moveTo(w * 0.26f, h * 0.17f)
                lineTo(w * 0.60f, h * 0.17f)
                lineTo(w * 0.76f, h * 0.33f)
                lineTo(w * 0.76f, h * 0.83f)
                lineTo(w * 0.26f, h * 0.83f)
                close()
            }
            drawPath(docPath, color = Color(0xFFFCFBF8))

            // Warm amber-gold folded corner
            val foldPath = Path().apply {
                moveTo(w * 0.60f, h * 0.17f)
                lineTo(w * 0.60f, h * 0.33f)
                lineTo(w * 0.76f, h * 0.33f)
                close()
            }
            drawPath(foldPath, color = Color(0xFFF59E0B))

            // Hexagonal geometric S monogram
            val sPath = Path().apply {
                moveTo(w * 0.50f, h * 0.36f)
                lineTo(w * 0.64f, h * 0.44f)
                lineTo(w * 0.64f, h * 0.50f)
                lineTo(w * 0.58f, h * 0.50f)
                lineTo(w * 0.58f, h * 0.47f)
                lineTo(w * 0.50f, h * 0.42f)
                lineTo(w * 0.42f, h * 0.47f)
                lineTo(w * 0.42f, h * 0.52f)
                lineTo(w * 0.64f, h * 0.64f)
                lineTo(w * 0.64f, h * 0.72f)
                lineTo(w * 0.50f, h * 0.80f)
                lineTo(w * 0.36f, h * 0.72f)
                lineTo(w * 0.36f, h * 0.66f)
                lineTo(w * 0.42f, h * 0.66f)
                lineTo(w * 0.42f, h * 0.69f)
                lineTo(w * 0.50f, h * 0.74f)
                lineTo(w * 0.58f, h * 0.69f)
                lineTo(w * 0.58f, h * 0.67f)
                lineTo(w * 0.36f, h * 0.55f)
                lineTo(w * 0.36f, h * 0.44f)
                close()
            }
            drawPath(sPath, color = Color(0xFF0B5B53))
        }
    }
}
