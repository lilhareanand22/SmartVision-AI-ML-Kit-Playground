package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model

import android.graphics.Bitmap

enum class SegmentationMode(val displayName: String) {
    STREAM("Stream Mode"),
    SINGLE_IMAGE("Single Image")
}

enum class SegmentationEffectMode(val displayName: String) {
    MASK_OVERLAY("Mask Overlay"),
    BACKGROUND_DIM("Dim Background"),
    BACKGROUND_COLOR("Studio Blue"),
    GREEN_SCREEN("Green Screen")
}

data class SegmentationMaskResult(
    val maskBitmap: Bitmap,
    val maskWidth: Int,
    val maskHeight: Int,
    val foregroundRatio: Float,
    val mode: SegmentationMode
)
