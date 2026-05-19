package com.dandare.proyectointermodular.data.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gestor de almacenamiento local de imágenes.
 *
 * Copia imágenes seleccionadas desde el selector de medios del sistema (URIs de contenido)
 * al directorio de archivos privados de la aplicación, garantizando que las imágenes
 * permanezcan accesibles aunque el usuario elimine o mueva el archivo original.
 *
 * @param context Contexto de aplicación para acceder al sistema de archivos.
 *
 * @author Daniel González Molina
 */
@Singleton
class ImageStorageManager @Inject constructor(
    private val context: Context
) {
    /**
     * Copia una imagen desde su URI de contenido al almacenamiento interno de la aplicación.
     *
     * Si la URI ya apunta a un archivo interno de la app, se devuelve tal cual sin copiar.
     * En caso de error durante la copia, se devuelve la URI original sin modificar.
     *
     * @param uriString Cadena con la URI de la imagen a copiar (puede ser `content://` o ruta interna).
     * @return Ruta absoluta del archivo copiado en el almacenamiento interno, o la URI original si falla.
     */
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
