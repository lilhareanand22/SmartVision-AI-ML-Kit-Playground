package android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshUseCaseMode
import com.google.mlkit.vision.common.InputImage

interface FaceMeshRepository {
    suspend fun detectFaceMesh(
        inputImage: InputImage,
        mode: FaceMeshUseCaseMode
    ): MlKitResult<FaceMeshResult>

    fun close()
}
