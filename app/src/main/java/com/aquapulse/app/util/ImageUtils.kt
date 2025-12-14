package com.aquapulse.app.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

/**
 * Utility functions for image encoding/decoding
 * Used for Base64 photo storage in Firestore
 */
object ImageUtils {
    
    /**
     * Decode Base64 string to Bitmap
     */
    fun base64ToBitmap(base64String: String): Bitmap? {
        return try {
            val decodedBytes = Base64.decode(base64String, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    /**
     * Decode Base64 string to ImageBitmap (for Compose)
     */
    fun base64ToImageBitmap(base64String: String): ImageBitmap? {
        return base64ToBitmap(base64String)?.asImageBitmap()
    }
    
    /**
     * Check if a string is a Base64 encoded image
     */
    fun isBase64Image(string: String): Boolean {
        return try {
            // Base64 strings are typically long and don't start with common URI schemes
            !string.startsWith("content://") && 
            !string.startsWith("file://") && 
            !string.startsWith("http://") && 
            !string.startsWith("https://") &&
            string.length > 100 // Base64 images are typically large
        } catch (e: Exception) {
            false
        }
    }
}

