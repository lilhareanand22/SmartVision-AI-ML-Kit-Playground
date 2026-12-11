package android.ai.smartvisionaimlkitplayground.feature.facemesh

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.base.isSuccess
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.DetectedFaceMesh
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshResult
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.FaceMeshUseCaseMode
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.MeshPoint3D
import android.ai.smartvisionaimlkitplayground.feature.facemesh.domain.model.MeshTriangle
import android.ai.smartvisionaimlkitplayground.feature.facemesh.presentation.FaceMeshUiState
import android.graphics.Rect
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceMeshDomainTest {

    @Test
    fun `face mesh result preserves 3D points and triangle topology`() {
        val points = listOf(
            MeshPoint3D(0, 10f, 20f, -5f),
            MeshPoint3D(1, 30f, 20f, -3f),
            MeshPoint3D(2, 20f, 40f, -4f)
        )
        val triangles = listOf(MeshTriangle(0, 1, 2))
        val mesh = DetectedFaceMesh(Rect(), points, triangles)
        val result = MlKitResult.Success(FaceMeshResult(listOf(mesh), FaceMeshUseCaseMode.FACE_MESH))

        assertTrue(result.isSuccess)
        assertEquals(3, result.data.meshes.first().points.size)
        assertEquals(1, result.data.meshes.first().triangles.size)
        assertEquals(-5f, result.data.meshes.first().points.first().z, 0.001f)
    }

    @Test
    fun `default FaceMeshUiState starts in 468-pt mesh mode with triangles and vertices visible`() {
        val state = FaceMeshUiState()
        assertEquals(FaceMeshUseCaseMode.FACE_MESH, state.mode)
        assertTrue(state.showTriangles)
        assertTrue(state.showPoints)
        assertFalse(state.result.isSuccess)
    }
}
