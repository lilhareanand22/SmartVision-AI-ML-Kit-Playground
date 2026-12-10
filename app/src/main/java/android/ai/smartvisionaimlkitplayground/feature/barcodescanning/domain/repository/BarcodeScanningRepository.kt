package android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.repository

import android.ai.smartvisionaimlkitplayground.core.base.MlKitResult
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeFormatFilter
import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.domain.model.BarcodeScanResult
import com.google.mlkit.vision.common.InputImage

interface BarcodeScanningRepository {
    suspend fun scanBarcodes(
        inputImage: InputImage,
        formatFilter: BarcodeFormatFilter
    ): MlKitResult<BarcodeScanResult>

    fun close()
}
