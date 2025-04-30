package com.example.malvoyantapp.ui.components

import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.malvoyantapp.objectDetection.BoundingBox

@Composable
fun DetectionOverlay(
    boundingBoxes: List<BoundingBox>,
    previewWidth: Int,
    previewHeight: Int,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current

    Canvas(modifier = modifier.fillMaxSize()) {
        boundingBoxes.forEach { box ->
            // Convert normalized coordinates to canvas coordinates
            val rectLeft = box.x1 * size.width
            val rectTop = box.y1 * size.height
            val rectRight = box.x2 * size.width
            val rectBottom = box.y2 * size.height

            // Calculate rect size
            val rectWidth = rectRight - rectLeft
            val rectHeight = rectBottom - rectTop

            // Draw bounding box
            drawBoundingBox(
                left = rectLeft,
                top = rectTop,
                width = rectWidth,
                height = rectHeight,
                confidence = box.cnf,
                className = box.clsName,
                textMeasurer = textMeasurer
            )

            // Draw OCR text if available
            if (!box.recognizedText.isNullOrBlank()) {
                drawOcrText(
                    text = box.recognizedText ?: "",
                    left = rectLeft,
                    top = rectBottom + 5f,
                    textMeasurer = textMeasurer,
                    confidence = box.ocrConfidence
                )
            }
        }
    }
}

private fun DrawScope.drawBoundingBox(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    confidence: Float,
    className: String,
    textMeasurer: TextMeasurer
) {
    // Get color based on confidence
    val color = when {
        confidence > 0.8f -> Color(0xFF2ECC71) // Green for high confidence
        confidence > 0.5f -> Color(0xFFF39C12) // Orange for medium confidence
        else -> Color(0xFFE74C3C) // Red for low confidence
    }

    // Draw rectangle
    drawRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(width, height),
        style = Stroke(width = 4f)
    )

    // Draw label background
    val label = "$className ${(confidence * 100).toInt()}%"
    val textLayoutResult = textMeasurer.measure(
        text = label,
        style = TextStyle(
            fontSize = 16.sp,
            color = Color.White
        )
    )
    val textWidth = textLayoutResult.size.width
    val textHeight = textLayoutResult.size.height

    drawRect(
        color = color.copy(alpha = 0.7f),
        topLeft = Offset(left, top - textHeight - 4),
        size = Size(textWidth + 8f, textHeight + 4f)
    )

    // Draw label text
    drawText(
        textMeasurer = textMeasurer,
        text = label,
        topLeft = Offset(left + 4, top - textHeight),
        style = TextStyle(
            fontSize = 16.sp,
            color = Color.White
        )
    )
}

private fun DrawScope.drawOcrText(
    text: String,
    left: Float,
    top: Float,
    textMeasurer: TextMeasurer,
    confidence: Float
) {
    val color = Color(0xFF3498DB) // Blue for OCR text

    val textLayoutResult = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontSize = 14.sp,
            color = Color.White
        )
    )
    val textWidth = textLayoutResult.size.width
    val textHeight = textLayoutResult.size.height

    // Draw background
    drawRect(
        color = color.copy(alpha = 0.7f),
        topLeft = Offset(left, top),
        size = Size(textWidth + 8f, textHeight + 4f)
    )

    // Draw text
    drawText(
        textMeasurer = textMeasurer,
        text = text,
        topLeft = Offset(left + 4, top + 2),
        style = TextStyle(
            fontSize = 14.sp,
            color = Color.White
        )
    )
}