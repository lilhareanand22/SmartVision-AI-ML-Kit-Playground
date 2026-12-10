package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.data.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.core.di.DefaultDispatcher
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.data.processor.BarcodeScanningProcessor
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeScanResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.repository.BarcodeScanningRepository
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BarcodeScanningRepositoryImpl @Inject constructor(
    private val processor: BarcodeScanningProcessor,
    @param:DefaultDispatcher private val defaultDispatcher: CoroutineDispatcher
) : BarcodeScanningRepository {

    override suspend fun scanBarcodes(
        inputImage: InputImage,
        formatFilter: BarcodeFormatFilter
    ): MlKitResult<BarcodeScanResult> = withContext(defaultDispatcher) {
        try {
            val result = processor.process(inputImage, formatFilter)
            MlKitResult.Success(result)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            MlKitResult.Error(
                exception = e,
                message = e.localizedMessage ?: "Barcode scanning failed."
            )
        }
    }

    override fun close() {
        processor.close()
    }
}
