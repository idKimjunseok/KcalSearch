package com.black.kcalsearch.data.image

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.net.Uri
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FoodImageStoreTest {
    @get:Rule
    val folder = TemporaryFolder()

    private lateinit var context: Context
    private lateinit var store: FoodImageStore

    @Before
    fun setUp() {
        context = RuntimeEnvironment.getApplication()
        store =
            FoodImageStore(
                context,
                PreferenceDataStoreFactory.create {
                    File(folder.root, "test.preferences_pb")
                },
            )
    }

    @Test
    fun `save shrinks the image and leaves no temp file`() =
        runTest {
            val source = writeJpeg(File(folder.root, "source.jpg"), width = 4000, height = 3000)

            val path = store.save(Uri.fromFile(source).toString())

            assertNotNull(path)
            val saved = BitmapFactory.decodeFile(path)
            assertEquals(1080 to 810, saved.width to saved.height)
            assertTrue(context.cacheDir.listFiles().orEmpty().isEmpty())
            assertEquals(1, File(context.filesDir, "food_images").listFiles().orEmpty().size)
        }

    @Test
    fun `save turns a rotated photo upright`() =
        runTest {
            val source = writeJpeg(File(folder.root, "source.jpg"), width = 2000, height = 1000)
            ExifInterface(source.path).apply {
                setAttribute(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_ROTATE_90.toString(),
                )
                saveAttributes()
            }

            val saved = BitmapFactory.decodeFile(store.save(Uri.fromFile(source).toString()))

            // The left half of the source is red; after a clockwise turn it is the top half.
            assertEquals(540 to 1080, saved.width to saved.height)
            assertTrue(Color.red(saved.getPixel(270, 200)) > 200)
            assertTrue(Color.blue(saved.getPixel(270, 900)) > 200)
        }

    @Test
    fun `save keeps the size of a small image`() =
        runTest {
            val source = writeJpeg(File(folder.root, "source.jpg"), width = 640, height = 480)

            val saved = BitmapFactory.decodeFile(store.save(Uri.fromFile(source).toString()))

            assertEquals(640 to 480, saved.width to saved.height)
        }

    @Test
    fun `save returns null when the image is missing or unreadable`() =
        runTest {
            val broken = File(folder.root, "broken.jpg").apply { writeBytes(byteArrayOf(1, 2, 3)) }

            assertNull(store.save(Uri.fromFile(File(folder.root, "missing.jpg")).toString()))
            assertNull(store.save(Uri.fromFile(broken).toString()))
        }

    @Test
    fun `compressExisting shrinks only large images in place and runs once`() =
        runTest {
            val dir = File(context.filesDir, "food_images").apply { mkdirs() }
            val large = writeJpeg(File(dir, "large.jpg"), width = 3000, height = 4000)
            val small = writeJpeg(File(dir, "small.jpg"), width = 800, height = 600)
            val smallBytes = small.readBytes()
            val broken = File(dir, "broken.jpg").apply { writeBytes(byteArrayOf(1, 2, 3)) }

            store.compressExisting()

            val compressed = BitmapFactory.decodeFile(large.path)
            assertEquals(810 to 1080, compressed.width to compressed.height)
            assertTrue(smallBytes.contentEquals(small.readBytes()))
            assertEquals(3, broken.length())

            val later = writeJpeg(File(dir, "later.jpg"), width = 2000, height = 2000)
            store.compressExisting()
            assertEquals(2000, BitmapFactory.decodeFile(later.path).width)
        }

    /** Left half red, right half blue. */
    private fun writeJpeg(
        file: File,
        width: Int,
        height: Int,
    ): File {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(Color.BLUE)
            clipRect(0, 0, width / 2, height)
            drawColor(Color.RED)
        }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
        return file
    }
}
