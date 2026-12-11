package android.ai.smartvisionaimlkitplayground.feature.imagelabeling.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.data.processor.ImageLabelingProcessor
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.model.ImageLabelingResult
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.domain.repository.ImageLabelingRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ImageLabelingRepositoryImpl @Inject constructor(
    private val processor: ImageLabelingProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : ImageLabelingRepository {

    override suspend fun labelImage(
        inputImage: InputImage,
        confidenceThreshold: Float
    ): MlKitResult<ImageLabelingResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, confidenceThreshold)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Image labeling failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
