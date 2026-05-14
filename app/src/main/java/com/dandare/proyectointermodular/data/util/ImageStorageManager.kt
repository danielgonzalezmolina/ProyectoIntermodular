package com.dandare.proyectointermodular.data.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageStorageManager @Inject constructor(
    private val context: Context
) {
    fun saveImageToInternalStorage(uriString: String): String {
        if (uriString.isEmpty()) return ""
        
        // If it's already an internal path, return it
        if (uriString.contains(context.packageName) && !uriString.startsWith("content://")) {
            return uriString
        }

        return try {
            val uri = Uri.parse(uriString)
            val inputStream = context.contentResolver.openInputStream(uri)
            val fileName = "game_image_${UUID.randomUUID()}.jpg"
            val file = File(context.filesDir, fileName)
            
            inputStream?.use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            uriString // Return original if failed
        }
    }
}
