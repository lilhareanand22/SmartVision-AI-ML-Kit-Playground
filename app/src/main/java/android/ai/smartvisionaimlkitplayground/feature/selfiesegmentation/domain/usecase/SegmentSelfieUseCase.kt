package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMaskResult
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.repository.SelfieSegmentationRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class SegmentSelfieUseCase @Inject constructor(
    private val repository: SelfieSegmentationRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        mode: SegmentationMode = SegmentationMode.STREAM,
        effectMode: SegmentationEffectMode = SegmentationEffectMode.MASK_OVERLAY
    ): MlKitResult<SegmentationMaskResult> {
        return repository.segmentSelfie(inputImage, mode, effectMode)
    }

    fun release() {
        repository.close()
    }
}
