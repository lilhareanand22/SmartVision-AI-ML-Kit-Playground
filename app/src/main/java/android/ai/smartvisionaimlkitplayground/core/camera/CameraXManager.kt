package android.ai.smartvisionaimlkitplayground.core.camera

import android.content.Context
import android.graphics.Bitmap
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import android.ai.smartvisionaimlkitplayground.core.utils.BitmapUtils
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import javax.inject.Inject

/**
 * Hilt-injectable, lifecycle-aware manager encapsulating CameraX setup,
 * Preview binding, real-time [ImageAnalysis] streaming, [ImageCapture],
 * lens switching (front/back), and torch/flash toggling.
 */
class CameraXManager @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var imageAnalysis: ImageAnalysis? = null
    private var imageCapture: ImageCapture? = null

    private val analysisExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private val _lensFacing = MutableStateFlow(CameraSelector.LENS_FACING_BACK)
    val lensFacing: StateFlow<Int> = _lensFacing.asStateFlow()

    private val _isFlashEnabled = MutableStateFlow(false)
    val isFlashEnabled: StateFlow<Boolean> = _isFlashEnabled.asStateFlow()

    private val _hasFlashUnit = MutableStateFlow(false)
    val hasFlashUnit: StateFlow<Boolean> = _hasFlashUnit.asStateFlow()

    /**
     * Binds CameraX [Preview], optional [ImageAnalysis], and optional [ImageCapture]
     * use cases to [lifecycleOwner] and attaches the preview surface to [previewView].
     */
    fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        lensFacing: Int = _lensFacing.value,
        enableImageCapture: Boolean = true,
        analyzerCallback: ImageAnalyzerCallback? = null,
        onError: (Throwable) -> Unit = {}
    ) {
        _lensFacing.value = lensFacing
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener(
            {
                try {
                    val provider = cameraProviderFuture.get()
                    cameraProvider = provider

                    val preview = Preview.Builder()
                        .build()
                        .also { it.surfaceProvider = previewView.surfaceProvider }

                    val cameraSelector = CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build()

                    val useCases = mutableListOf<androidx.camera.core.UseCase>(preview)

                    if (analyzerCallback != null) {
                        imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_YUV_420_888)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(
                                    analysisExecutor,
                                    MlKitImageAnalyzer(
                                        isFrontCamera = {
                                            _lensFacing.value == CameraSelector.LENS_FACING_FRONT
                                        },
                                        callback = analyzerCallback
                                    )
                                )
                            }
                        imageAnalysis?.let { useCases.add(it) }
                    } else {
                        imageAnalysis = null
                    }

                    if (enableImageCapture) {
                        imageCapture = ImageCapture.Builder()
                            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                            .build()
                        imageCapture?.let { useCases.add(it) }
                    } else {
                        imageCapture = null
                    }

                    provider.unbindAll()
                    val boundCamera = provider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        *useCases.toTypedArray()
                    )
                    camera = boundCamera
                    _hasFlashUnit.value = boundCamera.cameraInfo.hasFlashUnit()
                    if (!_hasFlashUnit.value) {
                        _isFlashEnabled.value = false
                    } else {
                        boundCamera.cameraControl.enableTorch(_isFlashEnabled.value)
                    }
                } catch (e: Exception) {
                    onError(e)
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    }

    /**
     * Toggles between [CameraSelector.LENS_FACING_BACK] and [CameraSelector.LENS_FACING_FRONT].
     * Re-binding is driven by observing [lensFacing] or calling [bindCamera] with the new value.
     */
    fun toggleLensFacing(): Int {
        val nextLens = if (_lensFacing.value == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }
        _lensFacing.value = nextLens
        if (nextLens == CameraSelector.LENS_FACING_FRONT) {
            _isFlashEnabled.value = false
        }
        return nextLens
    }

    /**
     * Toggles the camera torch (flash) if the current camera lens has a flash unit.
     */
    fun toggleFlash(): Boolean {
        val currentCamera = camera ?: return false
        if (!currentCamera.cameraInfo.hasFlashUnit()) return false

        val nextState = !_isFlashEnabled.value
        currentCamera.cameraControl.enableTorch(nextState)
        _isFlashEnabled.value = nextState
        return nextState
    }

    /**
     * Captures a single still frame from the bound [ImageCapture] use case
     * and returns an upright [Bitmap].
     */
    fun captureBitmap(
        onCaptured: (Bitmap) -> Unit,
        onError: (Throwable) -> Unit
    ) {
        val captureUseCase = imageCapture
        if (captureUseCase == null) {
            onError(IllegalStateException("ImageCapture use case is not bound."))
            return
        }

        captureUseCase.takePicture(
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val bitmap = BitmapUtils.imageProxyToBitmap(image)
                        onCaptured(bitmap)
                    } catch (e: Exception) {
                        onError(e)
                    } finally {
                        image.close()
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception)
                }
            }
        )
    }

    /**
     * Unbinds all active CameraX use cases and turns off torch.
     */
    fun unbindAll() {
        camera?.cameraControl?.enableTorch(false)
        _isFlashEnabled.value = false
        cameraProvider?.unbindAll()
        camera = null
        imageAnalysis = null
        imageCapture = null
    }

    /**
     * Releases the background [ExecutorService]. Call when the owning component is destroyed.
     */
    fun release() {
        unbindAll()
        if (!analysisExecutor.isShutdown) {
            analysisExecutor.shutdown()
        }
    }
}
