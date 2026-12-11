package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model

import android.graphics.Bitmap

data class SegmentedSubject(
    val index: Int,
    val startX: Int,
    val startY: Int,
    val width: Int,
    val height: Int,
    val cutoutBitmap: Bitmap?
)

data class SubjectSegmentationResult(
    val foregroundCutout: Bitmap?,
    val subjects: List<SegmentedSubject>
) {
    val subjectCount: Int
        get() = subjects.size
}
