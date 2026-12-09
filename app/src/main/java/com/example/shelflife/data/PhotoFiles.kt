package com.example.shelflife.data

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** A new, empty file for an item photo in the app's private files/photos folder. */
fun newPhotoFile(context: Context): File {
    val dir = File(context.filesDir, "photos").apply { mkdirs() }
    return File(dir, "item_${System.currentTimeMillis()}.jpg")
}

/** A content:// URI the camera app can write to through our FileProvider. */
fun photoUri(context: Context, file: File): Uri =
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
