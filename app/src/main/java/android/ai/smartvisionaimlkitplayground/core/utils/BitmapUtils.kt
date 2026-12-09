package android.ai.smartvisionaimlkitplayground.core.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import androidx.exifinterface.media.ExifInterface
import com.google.mlkit.vision.common.InputImage
import java.io.ByteArrayOutputStream
import java.io.IOException

/**
 * Utility object for Bitmap manipulation, EXIF orientation correction, scaling,
 * and conversion into ML Kit [InputImage] instances.
 */
object BitmapUtils {

    /**
     * Converts a [Uri] (e.g., from Photo Picker or Gallery) into an upright [Bitmap],
     * automatically handling EXIF rotation metadata on older Android versions.
     */
    fun uriToBitmap(context: Context, uri: Uri, maxDimension: Int = 1920): Bitmap? {
        return try {
            val rawBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = true
                    val (width, height) = info.size.width to info.size.height
                    if (width > maxDimension || height > maxDimension) {
                        val ratio = maxDimension.toFloat() / maxOf(width, height)
                        decoder.setTargetSize(
                            (width * ratio).toInt().coerceAtLeast(1),
                            (height * ratio).toInt().coerceAtLeast(1)
                        )
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val bitmap = MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                val rotated = applyExifRotation(context, uri, bitmap)
                scaleBitmapIfNeeded(rotated, maxDimension)
            }
            rawBitmap
        } catch (e: IOException) {
            null
        } catch (e: SecurityException) {
            null
        }
    }

    /**
     * Converts a CameraX [ImageProxy] into an upright [Bitmap].
     * Applies [ImageProxy.getImageInfo().getRotationDegrees()] so the resulting Bitmap
     * matches the display orientation.
     */
    @OptIn(ExperimentalGetImage::class)
    fun imageProxyToBitmap(imageProxy: ImageProxy): Bitmap {
        val bitmap = imageProxy.toBitmap()
        val rotationDegrees = imageProxy.imageInfo.rotationDegrees
        return if (rotationDegrees != 0) {
            rotateBitmap(bitmap, rotationDegrees.toFloat(), recycleSource = true)
        } else {
            bitmap
        }
    }

    /**
     * Converts a [Bitmap] and rotation into an ML Kit [InputImage].
     */
    fun bitmapToInputImage(bitmap: Bitmap, rotationDegrees: Int = 0): InputImage {
        return InputImage.fromBitmap(bitmap, rotationDegrees)
    }

    /**
     * Converts a content [Uri] directly into an ML Kit [InputImage].
     * ML Kit internally reads EXIF orientation from the URI stream.
     */
    fun uriToInputImage(context: Context, uri: Uri): InputImage? {
        return try {
            InputImage.fromFilePath(context, uri)
        } catch (e: IOException) {
            null
        }
    }

    /**
     * Rotates a [Bitmap] by [degrees] clockwise.
     */
    fun rotateBitmap(
        source: Bitmap,
        degrees: Float,
        recycleSource: Boolean = false
    ): Bitmap {
        if (degrees == 0f) return source
        val matrix = Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(
            source,
            0,
            0,
            source.width,
            source.height,
            matrix,
            true
        )
        if (recycleSource && rotated != source) {
            source.recycle()
        }
        return rotated
    }

    /**
     * Scales a [Bitmap] down proportionally if either dimension exceeds [maxDimension].
     */
    fun scaleBitmapIfNeeded(source: Bitmap, maxDimension: Int): Bitmap {
        val maxSide = maxOf(source.width, source.height)
        if (maxSide <= maxDimension) return source

        val scale = maxDimension.toFloat() / maxSide
        val targetWidth = (source.width * scale).toInt().coerceAtLeast(1)
        val targetHeight = (source.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
    }

    /**
     * Compresses a [Bitmap] to a JPEG byte array.
     */
    fun toJpegByteArray(bitmap: Bitmap, quality: Int = 90): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(0, 100), stream)
        return stream.toByteArray()
    }

    /**
     * Decodes a JPEG/PNG byte array into a [Bitmap].
     */
    fun fromByteArray(bytes: ByteArray): Bitmap? {
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private fun applyExifRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } ?: ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        return rotateBitmap(bitmap, degrees, recycleSource = true)
    }
}
