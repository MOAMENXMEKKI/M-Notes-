package com.example.data.local

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

object ImageStorageHelper {

  suspend fun copyPickedImageToAppStorage(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
      runCatching {
          val dir = File(context.filesDir, "task_images")
          if (!dir.exists()) dir.mkdirs()
          val outFile = File(dir, "img_${UUID.randomUUID()}.jpg")
          context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
          } ?: return@withContext null
          outFile.absolutePath
        }
        .getOrNull()
    }

  fun isPresetKey(path: String?): Boolean =
    path != null &&
      (path.startsWith("pixar:") ||
        path.startsWith("badge:") ||
        path.startsWith("icon:"))

  fun deleteImageIfLocal(path: String?) {
    if (path.isNullOrBlank() || isPresetKey(path)) return
    runCatching {
      val file = File(path)
      if (file.exists()) file.delete()
    }
  }
}
