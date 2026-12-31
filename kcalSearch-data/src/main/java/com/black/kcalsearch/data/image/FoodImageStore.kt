package com.black.kcalsearch.data.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps downscaled copies of analyzed food photos in the app's internal storage. */
@Singleton
class FoodImageStore
    @Inject
    internal constructor(
        @ApplicationContext private val context: Context,
        private val dataStore: DataStore<Preferences>,
    ) {
        private val imageDir: File
            get() = File(context.filesDir, IMAGE_DIR)

        /** Returns the path of the stored copy, or null when the image can't be read. */
        internal suspend fun save(uriString: String): String? =
            withContext(Dispatchers.IO) {
                // Copied first because a content URI can't be read twice reliably.
                val source = File(context.cacheDir, "${UUID.randomUUID()}$TEMP_SUFFIX")
                try {
                    context.contentResolver.openInputStream(Uri.parse(uriString))?.use { input ->
                        source.outputStream().use { output -> input.copyTo(output) }
                    }
                    imageDir.mkdirs()
                    val target = File(imageDir, "${UUID.randomUUID()}.jpg")
                    if (compress(source, target)) target.absolutePath else null
                } catch (e: IOException) {
                    null
                } catch (e: SecurityException) {
                    null
                } finally {
                    source.delete()
                }
            }

        internal suspend fun delete(paths: List<String>) {
            withContext(Dispatchers.IO) { paths.forEach { File(it).delete() } }
        }

        /**
         * Shrinks full-size photos stored by versions up to 1.1.0, keeping their paths.
         * Runs once; if it is interrupted or a write fails, the next call continues.
         */
        suspend fun compressExisting() {
            if (dataStore.data.first()[KEY_EXISTING_COMPRESSED] == true) return

            val isComplete =
                withContext(Dispatchers.IO) {
                    val files = imageDir.listFiles { file -> !file.name.endsWith(TEMP_SUFFIX) }
                    files.orEmpty().fold(true) { isComplete, file ->
                        ensureActive()
                        try {
                            if (readLongestSide(file) > MAX_SIDE_PX) compress(file, file)
                            isComplete
                        } catch (e: IOException) {
                            false
                        }
                    }
                }
            if (isComplete) dataStore.edit { it[KEY_EXISTING_COMPRESSED] = true }
        }

        /**
         * Writes to a temp file first so that [target] is never left half-written.
         * Returns false when [source] is not a readable image.
         */
        private fun compress(
            source: File,
            target: File,
        ): Boolean {
            val bitmap = decodeUpright(source) ?: return false
            // Not in cacheDir: a file moved from there would still be counted as cache.
            val temp = File("${target.path}$TEMP_SUFFIX")
            try {
                val isWritten =
                    temp.outputStream().use {
                        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, it)
                    }
                if (!isWritten || !temp.renameTo(target)) {
                    throw IOException("Failed to write ${target.name}")
                }
            } finally {
                temp.delete()
            }
            return true
        }

        private fun decodeUpright(file: File): Bitmap? {
            val longestSide = readLongestSide(file)
            if (longestSide <= 0) return null

            var sampleSize = 1
            while (longestSide / (sampleSize * 2) >= MAX_SIDE_PX) sampleSize *= 2
            val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val bitmap = BitmapFactory.decodeFile(file.path, options) ?: return null

            // The re-encoded file has no EXIF data, so the rotation must be in the pixels.
            val matrix = readOrientation(file).toMatrix()
            val scale = MAX_SIDE_PX / maxOf(bitmap.width, bitmap.height).toFloat()
            if (scale < 1f) matrix.postScale(scale, scale)
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        }

        private fun readLongestSide(file: File): Int {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            return maxOf(bounds.outWidth, bounds.outHeight)
        }

        private fun readOrientation(file: File): Int =
            try {
                ExifInterface(file.path).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            } catch (e: IOException) {
                ExifInterface.ORIENTATION_NORMAL
            }

        companion object {
            private const val IMAGE_DIR = "food_images"
            private const val TEMP_SUFFIX = ".tmp"
            private const val MAX_SIDE_PX = 1080
            private const val JPEG_QUALITY = 80
            private val KEY_EXISTING_COMPRESSED =
                booleanPreferencesKey("existing_food_images_compressed")
        }
    }

private fun Int.toMatrix(): Matrix =
    Matrix().apply {
        when (this@toMatrix) {
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
            ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                postRotate(90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                postRotate(-90f)
                postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(-90f)
        }
    }
