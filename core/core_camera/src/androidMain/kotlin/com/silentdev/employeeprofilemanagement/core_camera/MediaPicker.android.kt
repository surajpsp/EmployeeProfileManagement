package com.silentdev.employeeprofilemanagement.core_camera

import android.graphics.Bitmap
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberMediaPicker(
    onMediaPicked: (PickedMedia?) -> Unit,
    onDocumentPicked: (PickedMedia?) -> Unit,
): MediaPickerController {
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        onMediaPicked(uri?.let { readMedia(context, it) })
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        onMediaPicked(bitmap?.let {
            val stream = ByteArrayOutputStream()
            it.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            val bytes = stream.toByteArray()
            PickedMedia(bytes, "capture_${System.currentTimeMillis()}.jpg", bytes.size.toLong())
        })
    }

    val documentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        onDocumentPicked(uri?.let { readMedia(context, it) })
    }

    return remember(galleryLauncher, cameraLauncher, documentLauncher) {
        object : MediaPickerController {
            override fun pickFromGallery() = galleryLauncher.launch("image/*")
            override fun captureFromCamera() = cameraLauncher.launch(null)
            override fun pickDocument() = documentLauncher.launch(
                arrayOf(
                    "application/pdf",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                ),
            )
        }
    }
}

private fun readMedia(
    context: android.content.Context,
    uri: Uri,
): PickedMedia? {
    val resolver = context.contentResolver
    var name = "file"
    var size = 0L
    resolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
        if (cursor.moveToFirst()) {
            if (nameIndex >= 0) name = cursor.getString(nameIndex)
            if (sizeIndex >= 0) size = cursor.getLong(sizeIndex)
        }
    }
    val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
    return PickedMedia(bytes, name, if (size > 0) size else bytes.size.toLong())
}
