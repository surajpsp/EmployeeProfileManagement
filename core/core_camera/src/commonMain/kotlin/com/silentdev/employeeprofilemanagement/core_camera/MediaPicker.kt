package com.silentdev.employeeprofilemanagement.core_camera

import androidx.compose.runtime.Composable

data class PickedMedia(
    val bytes: ByteArray,
    val fileName: String,
    val sizeBytes: Long,
) {
    override fun equals(other: Any?): Boolean =
        this === other ||
            (other is PickedMedia && fileName == other.fileName && sizeBytes == other.sizeBytes)

    override fun hashCode(): Int = 31 * fileName.hashCode() + sizeBytes.hashCode()
}

interface MediaPickerController {
    fun pickFromGallery()
    fun captureFromCamera()
    fun pickDocument()
}

/**
 * Platform image/document picker. Android wires the ActivityResult APIs;
 * iOS wires UIImagePickerController and UIDocumentPickerViewController.
 */
@Composable
expect fun rememberMediaPicker(
    onMediaPicked: (PickedMedia?) -> Unit,
    onDocumentPicked: (PickedMedia?) -> Unit,
): MediaPickerController
