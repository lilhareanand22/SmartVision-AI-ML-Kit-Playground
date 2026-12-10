package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.usecase

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeScanResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.repository.BarcodeScanningRepository
import com.google.mlkit.vision.common.InputImage
import javax.inject.Inject

class ScanBarcodesUseCase @Inject constructor(
    private val repository: BarcodeScanningRepository
) {
    suspend operator fun invoke(
        inputImage: InputImage,
        formatFilter: BarcodeFormatFilter = BarcodeFormatFilter.ALL
    ): MlKitResult<BarcodeScanResult> {
        return repository.scanBarcodes(inputImage, formatFilter)
    }

    fun release() {
        repository.close()
    }
}
