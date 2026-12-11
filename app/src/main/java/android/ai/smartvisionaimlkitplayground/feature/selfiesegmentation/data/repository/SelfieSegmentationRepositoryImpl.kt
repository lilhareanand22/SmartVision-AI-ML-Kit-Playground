package android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.data.processor.SelfieSegmentationProcessor
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationEffectMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMaskResult
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.model.SegmentationMode
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.domain.repository.SelfieSegmentationRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class SelfieSegmentationRepositoryImpl @Inject constructor(
    private val processor: SelfieSegmentationProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : SelfieSegmentationRepository {

    override suspend fun segmentSelfie(
        inputImage: InputImage,
        mode: SegmentationMode,
        effectMode: SegmentationEffectMode
    ): MlKitResult<SegmentationMaskResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, mode, effectMode)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Selfie segmentation failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
