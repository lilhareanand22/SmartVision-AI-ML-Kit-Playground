package android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SegmentedSubject
import android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation.domain.model.SubjectSegmentationResult
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import javax.inject.Inject

/**
 * Wraps Google Play Services ML Kit [SubjectSegmenter] to isolate both
 * the combined foreground cutout and individual foreground subjects.
 */
class SubjectSegmentationProcessor @Inject constructor() {

    private var segmenter: SubjectSegmenter? = null

    suspend fun process(inputImage: InputImage): SubjectSegmentationResult {
        val client = getOrCreateSegmenter()
        val result = client.process(inputImage).awaitResult()

        val subjects = result.subjects.mapIndexed { index, subject ->
            SegmentedSubject(
                index = index,
                startX = subject.startX,
                startY = subject.startY,
                width = subject.width,
                height = subject.height,
                cutoutBitmap = subject.bitmap
            )
        }

        return SubjectSegmentationResult(
            foregroundCutout = result.foregroundBitmap,
            subjects = subjects
        )
    }

    private fun getOrCreateSegmenter(): SubjectSegmenter {
        return segmenter ?: synchronized(this) {
            val subjectOptions = SubjectSegmenterOptions.SubjectResultOptions.Builder()
                .enableSubjectBitmap()
                .build()
            val options = SubjectSegmenterOptions.Builder()
                .enableForegroundBitmap()
                .enableMultipleSubjects(subjectOptions)
                .build()
            SubjectSegmentation.getClient(options).also { segmenter = it }
        }
    }

    fun close() {
        runCatching { segmenter?.close() }
        segmenter = null
    }
}
