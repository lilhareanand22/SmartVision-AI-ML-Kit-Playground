package android.ai.smartvisionaimlkitplayground.core.ui

import android.ai.smartvisionaimlkitplayground.core.camera.FrameInfo
import android.ai.smartvisionaimlkitplayground.ui.theme.OverlayCyan
import android.graphics.Rect
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

/**
 * Represents a bounding box in ML Kit image coordinate space.
 */
data class OverlayBox(
    val boundingBox: Rect,
    val label: String? = null,
    val color: Color = OverlayCyan
)

/**
 * Represents a point/landmark in ML Kit image coordinate space.
 */
data class OverlayPoint(
    val x: Float,
    val y: Float,
    val color: Color = OverlayCyan,
    val radiusDp: Float = 4f
)

/**
 * Maps coordinates from ML Kit's rotated image space onto a Compose [Canvas]
 * matching [PreviewView.ScaleType.FILL_CENTER] and mirroring X for front cameras.
 */
class CoordinateMapper(
    private val frameInfo: FrameInfo,
    private val canvasWidth: Float,
    private val canvasHeight: Float
) {
    private val imageWidth = frameInfo.rotatedWidth.toFloat().coerceAtLeast(1f)
    private val imageHeight = frameInfo.rotatedHeight.toFloat().coerceAtLeast(1f)

    private val scale = max(canvasWidth / imageWidth, canvasHeight / imageHeight)
    private val offsetX = (canvasWidth - imageWidth * scale) / 2f
    private val offsetY = (canvasHeight - imageHeight * scale) / 2f

    fun mapX(x: Float): Float {
        val mapped = x * scale + offsetX
        return if (frameInfo.isFrontCamera) canvasWidth - mapped else mapped
    }

    fun mapY(y: Float): Float {
        return y * scale + offsetY
    }

    fun mapPoint(x: Float, y: Float): Offset = Offset(mapX(x), mapY(y))

    fun mapRect(rect: Rect): androidx.compose.ui.geometry.Rect {
        val left = mapX(rect.left.toFloat())
        val right = mapX(rect.right.toFloat())
        val top = mapY(rect.top.toFloat())
        val bottom = mapY(rect.bottom.toFloat())
        return androidx.compose.ui.geometry.Rect(
            left = minOf(left, right),
            top = minOf(top, bottom),
            right = maxOf(left, right),
            bottom = maxOf(top, bottom)
        )
    }
}

/**
 * Reusable Compose [Canvas] overlay for rendering ML Kit bounding boxes, landmarks,
 * and custom vector graphics aligned with a [CameraPreviewComposable].
 */
@Composable
fun ResultOverlay(
    frameInfo: FrameInfo?,
    modifier: Modifier = Modifier,
    boxes: List<OverlayBox> = emptyList(),
    points: List<OverlayPoint> = emptyList(),
    customDraw: (DrawScope.(CoordinateMapper) -> Unit)? = null
) {
    val textMeasurer: TextMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier.fillMaxSize()) {
        if (frameInfo == null) return@Canvas

        val mapper = CoordinateMapper(
            frameInfo = frameInfo,
            canvasWidth = size.width,
            canvasHeight = size.height
        )

        boxes.forEach { box ->
            val mappedRect = mapper.mapRect(box.boundingBox)
            drawRoundRect(
                color = box.color,
                topLeft = Offset(mappedRect.left, mappedRect.top),
                size = Size(mappedRect.width, mappedRect.height),
                cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx())
            )

            if (!box.label.isNullOrBlank()) {
                val measured = textMeasurer.measure(
                    text = box.label,
                    style = TextStyle(
                        color = Color.Black,
                        fontSize = 12.sp
                    )
                )
                val labelPaddingH = 6.dp.toPx()
                val labelPaddingV = 2.dp.toPx()
                val bgWidth = measured.size.width + labelPaddingH * 2
                val bgHeight = measured.size.height + labelPaddingV * 2
                val bgTop = (mappedRect.top - bgHeight - 4.dp.toPx()).coerceAtLeast(0f)

                drawRoundRect(
                    color = box.color,
                    topLeft = Offset(mappedRect.left, bgTop),
                    size = Size(bgWidth, bgHeight),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawText(
                    textLayoutResult = measured,
                    topLeft = Offset(mappedRect.left + labelPaddingH, bgTop + labelPaddingV)
                )
            }
        }

        points.forEach { point ->
            drawCircle(
                color = point.color,
                radius = point.radiusDp.dp.toPx(),
                center = mapper.mapPoint(point.x, point.y)
            )
        }

        customDraw?.invoke(this, mapper)
    }
}
