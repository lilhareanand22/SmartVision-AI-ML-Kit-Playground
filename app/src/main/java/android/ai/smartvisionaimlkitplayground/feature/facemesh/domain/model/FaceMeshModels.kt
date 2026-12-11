package android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model

import android.graphics.Rect

enum class FaceMeshUseCaseMode(val displayName: String) {
    FACE_MESH("468-Pt 3D Mesh"),
    BOUNDING_BOX_ONLY("Bounding Box Only")
}

data class MeshPoint3D(
    val index: Int,
    val x: Float,
    val y: Float,
    val z: Float
)

data class MeshTriangle(
    val index1: Int,
    val index2: Int,
    val index3: Int
)

data class DetectedFaceMesh(
    val boundingBox: Rect,
    val points: List<MeshPoint3D>,
    val triangles: List<MeshTriangle>
)

data class FaceMeshResult(
    val meshes: List<DetectedFaceMesh>,
    val mode: FaceMeshUseCaseMode
)
