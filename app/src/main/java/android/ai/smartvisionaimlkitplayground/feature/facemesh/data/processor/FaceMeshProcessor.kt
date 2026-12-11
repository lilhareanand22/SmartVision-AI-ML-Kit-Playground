package android.ai.smartvisionaimlkitplayground.feature.facemesh.data.processor

import android.ai.smartvisionaimlkitplayground.core.utils.awaitResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.DetectedFaceMesh
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshUseCaseMode
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.MeshPoint3D
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.MeshTriangle
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.facemesh.FaceMesh
import com.google.mlkit.vision.facemesh.FaceMeshDetection
import com.google.mlkit.vision.facemesh.FaceMeshDetector
import com.google.mlkit.vision.facemesh.FaceMeshDetectorOptions
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject

/**
 * Wraps Google ML Kit's [FaceMeshDetector] to detect 468 3D face mesh points
 * and triangle topology in real time.
 */
class FaceMeshProcessor @Inject constructor() {

    private val detectors = ConcurrentHashMap<FaceMeshUseCaseMode, FaceMeshDetector>()

    suspend fun process(
        inputImage: InputImage,
        mode: FaceMeshUseCaseMode
    ): FaceMeshResult {
        val detector = getOrCreateDetector(mode)
        val meshes = detector.process(inputImage).awaitResult()
        return FaceMeshResult(
            meshes = meshes.map { it.toDomain() },
            mode = mode
        )
    }

    private fun getOrCreateDetector(mode: FaceMeshUseCaseMode): FaceMeshDetector {
        return detectors.getOrPut(mode) {
            val useCase = when (mode) {
                FaceMeshUseCaseMode.FACE_MESH -> FaceMeshDetectorOptions.FACE_MESH
                FaceMeshUseCaseMode.BOUNDING_BOX_ONLY -> FaceMeshDetectorOptions.BOUNDING_BOX_ONLY
            }
            val options = FaceMeshDetectorOptions.Builder()
                .setUseCase(useCase)
                .build()
            FaceMeshDetection.getClient(options)
        }
    }

    fun close() {
        detectors.values.forEach { detector ->
            runCatching { detector.close() }
        }
        detectors.clear()
    }

    private fun FaceMesh.toDomain(): DetectedFaceMesh {
        val mappedPoints = allPoints.map { point ->
            MeshPoint3D(
                index = point.index,
                x = point.position.x,
                y = point.position.y,
                z = point.position.z
            )
        }
        val mappedTriangles = allTriangles.mapNotNull { triangle ->
            val pts = triangle.allPoints
            if (pts.size >= 3) {
                MeshTriangle(
                    index1 = pts[0].index,
                    index2 = pts[1].index,
                    index3 = pts[2].index
                )
            } else {
                null
            }
        }
        return DetectedFaceMesh(
            boundingBox = boundingBox,
            points = mappedPoints,
            triangles = mappedTriangles
        )
    }
}
