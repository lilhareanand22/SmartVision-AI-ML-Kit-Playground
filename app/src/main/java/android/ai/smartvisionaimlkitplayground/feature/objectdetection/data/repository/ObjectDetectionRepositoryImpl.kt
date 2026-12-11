package android.ai.smartvisionaimlkitplayground.feature.objectdetection.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.data.processor.ObjectDetectionProcessor
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionConfig
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.model.ObjectDetectionResult
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.domain.repository.ObjectDetectionRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ObjectDetectionRepositoryImpl @Inject constructor(
    private val processor: ObjectDetectionProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : ObjectDetectionRepository {

    override suspend fun detectObjects(
        inputImage: InputImage,
        config: ObjectDetectionConfig
    ): MlKitResult<ObjectDetectionResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, config)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Object detection failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
