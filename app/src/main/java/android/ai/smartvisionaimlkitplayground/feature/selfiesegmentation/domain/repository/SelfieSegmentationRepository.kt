package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMaskResult
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMode
import com.google.mlkit.vision.common.InputImage

interface SelfieSegmentationRepository {
    suspend fun segmentSelfie(
        inputImage: InputImage,
        mode: SegmentationMode,
        effectMode: SegmentationEffectMode
    ): MlKitResult<SegmentationMaskResult>

    fun close()
}
