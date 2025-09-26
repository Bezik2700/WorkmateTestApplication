package igor.second.workmatetestapplication.settings.roomDB

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

class ImageDownloader(private val context: Context) {

    private val storageDir: File by lazy {
        File(context.filesDir, "saved_images").apply {
            if (!exists()) mkdirs()
        }
    }

    suspend fun downloadSaveImage(imageUrl: String): String? = withContext(Dispatchers.IO) {
        try {
            val fileName = "${System.currentTimeMillis()}.jpg"

            val outputFile = File(storageDir, fileName)

            val connection = URL(imageUrl).openConnection()
            connection.connect()

            val inputStream = connection.getInputStream()

            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            FileOutputStream(outputFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            }

            outputFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun deleteImage(filePath: String): Boolean {
        return File(filePath).delete()
    }
}