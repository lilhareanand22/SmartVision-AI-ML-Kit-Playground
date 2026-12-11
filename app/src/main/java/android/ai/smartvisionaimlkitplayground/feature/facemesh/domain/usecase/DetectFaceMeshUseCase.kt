package android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshUseCaseMode
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.repository.FaceMeshRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class DetectFaceMeshUseCase @Inject constructor(
    private val repository: FaceMeshRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        mode: FaceMeshUseCaseMode = FaceMeshUseCaseMode.FACE_MESH
    ): MlKitResult<FaceMeshResult> {
        return repository.detectFaceMesh(inputImage, mode)
    }

    fun release() {
        repository.close()
    }
}
