package com.silentdev.employeeprofilemanagement.core_camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSDate
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.Foundation.timeIntervalSince1970
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerViewController
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIImage
import platform.UIKit.UIImageJPEGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.UniformTypeIdentifiers.UTType
import platform.UniformTypeIdentifiers.UTTypePDF
import platform.darwin.NSObject
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toByteArray(): ByteArray {
    val size = length.toInt()
    return ByteArray(size).apply {
        if (size > 0) usePinned { memcpy(it.addressOf(0), bytes, length) }
    }
}

private fun topViewController(): UIViewController? {
    var top = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (top?.presentedViewController != null) top = top.presentedViewController
    return top
}

private class DelegateHolder {
    var image: ImagePickerDelegate? = null
    var document: DocumentPickerDelegate? = null
}

private class ImagePickerDelegate(
    private val onResult: (PickedMedia?) -> Unit,
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        picker.dismissViewControllerAnimated(true, null)
        val data = image?.let { UIImageJPEGRepresentation(it, 0.9) }
        onResult(
            data?.let {
                PickedMedia(
                    it.toByteArray(),
                    "photo_${NSDate().timeIntervalSince1970.toLong()}.jpg",
                    it.length.toLong(),
                )
            },
        )
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, null)
        onResult(null)
    }
}

private class DocumentPickerDelegate(
    private val onResult: (PickedMedia?) -> Unit,
) : NSObject(), UIDocumentPickerDelegateProtocol {

    override fun documentPicker(
        controller: UIDocumentPickerViewController,
        didPickDocumentsAtURLs: List<*>,
    ) {
        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL
        onResult(url?.let { readUrl(it) })
    }

    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
        onResult(null)
    }
}

private fun readUrl(url: NSURL): PickedMedia? {
    val access = url.startAccessingSecurityScopedResource()
    val data = NSData.dataWithContentsOfURL(url)
    if (access) url.stopAccessingSecurityScopedResource()
    if (data == null) return null
    return PickedMedia(data.toByteArray(), url.lastPathComponent ?: "document", data.length.toLong())
}

private fun presentImagePicker(
    sourceType: UIImagePickerControllerSourceType,
    holder: DelegateHolder,
    onResult: (PickedMedia?) -> Unit,
) {
    if (!UIImagePickerController.isSourceTypeAvailable(sourceType)) {
        onResult(null)
        return
    }
    val picker = UIImagePickerController()
    val delegate = ImagePickerDelegate {
        holder.image = null
        onResult(it)
    }
    holder.image = delegate
    picker.sourceType = sourceType
    picker.setDelegate(delegate)
    topViewController()?.presentViewController(picker, true, null)
}

@Composable
actual fun rememberMediaPicker(
    onMediaPicked: (PickedMedia?) -> Unit,
    onDocumentPicked: (PickedMedia?) -> Unit,
): MediaPickerController {
    val holder = remember { DelegateHolder() }
    return remember {
        object : MediaPickerController {
            override fun pickFromGallery() = presentImagePicker(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary,
                holder,
                onMediaPicked,
            )

            override fun captureFromCamera() = presentImagePicker(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera,
                holder,
                onMediaPicked,
            )

            override fun pickDocument() {
                val types = listOfNotNull(
                    UTTypePDF,
                    UTType.typeWithFilenameExtension("doc"),
                    UTType.typeWithFilenameExtension("docx"),
                )
                val picker = UIDocumentPickerViewController(forOpeningContentTypes = types)
                val delegate = DocumentPickerDelegate {
                    holder.document = null
                    onDocumentPicked(it)
                }
                holder.document = delegate
                picker.setDelegate(delegate)
                topViewController()?.presentViewController(picker, true, null)
            }
        }
    }
}
