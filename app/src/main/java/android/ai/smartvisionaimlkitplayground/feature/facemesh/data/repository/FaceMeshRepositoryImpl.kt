package android.ai.smartvisionaimlkitplayground.feature.facemesh.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.facemesh.data.processor.FaceMeshProcessor
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshUseCaseMode
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.repository.FaceMeshRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class FaceMeshRepositoryImpl @Inject constructor(
    private val processor: FaceMeshProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : FaceMeshRepository {

    override suspend fun detectFaceMesh(
        inputImage: InputImage,
        mode: FaceMeshUseCaseMode
    ): MlKitResult<FaceMeshResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, mode)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Face mesh detection failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
