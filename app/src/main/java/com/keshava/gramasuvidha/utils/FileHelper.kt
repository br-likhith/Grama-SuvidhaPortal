package com.keshava.gramasuvidha.utils

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object FileHelper {
    /**
     * Copies a selected external Uri (from gallery picker) to the app's internal files directory.
     * This provides a persistent local file URI that doesn't expire when the app exits.
     */
    fun saveImageToInternalStorage(context: Context, uri: Uri): Uri? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val extension = "jpg" // Standardize on jpg
            val fileName = "img_${System.currentTimeMillis()}_${(100..999).random()}.$extension"
            val targetFile = File(context.filesDir, fileName)
            
            FileOutputStream(targetFile).use { outputStream ->
                inputStream.use { inputStreamRef ->
                    inputStreamRef.copyTo(outputStream)
                }
            }
            Uri.fromFile(targetFile)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
