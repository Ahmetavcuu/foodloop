@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.foodloop.app.scan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import platform.UIKit.UIApplication
import platform.UIKit.UIImage
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UIViewController
import platform.Vision.VNImageRequestHandler
import platform.Vision.VNRecognizeTextRequest
import platform.Vision.VNRecognizedText
import platform.Vision.VNRecognizedTextObservation
import platform.Vision.VNRequestTextRecognitionLevelAccurate
import platform.darwin.NSObject

@Composable
actual fun rememberExpiryScanner(onText: (String?) -> Unit): ExpiryScanLauncher {
    val currentOnText by rememberUpdatedState(onText)
    val delegate = remember { PickerDelegate() }
    delegate.onText = { currentOnText(it) }

    return remember {
        ExpiryScanLauncher(
            takePhoto = {
                present(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera, delegate)
            },
            pickPhoto = {
                present(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary, delegate)
            },
        )
    }
}

private class PickerDelegate : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    var onText: (String?) -> Unit = {}

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>,
    ) {
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        picker.dismissViewControllerAnimated(true, null)
        if (image == null) {
            onText(null)
        } else {
            onText(recognizeText(image))
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, null)
        onText(null)
    }
}

private fun present(source: UIImagePickerControllerSourceType, delegate: PickerDelegate) {
    val available = UIImagePickerController.isSourceTypeAvailable(source)
    val picker = UIImagePickerController()
    picker.sourceType = if (available) {
        source
    } else {
        UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary
    }
    picker.delegate = delegate
    topViewController()?.presentViewController(picker, animated = true, completion = null)
}

private fun topViewController(): UIViewController? {
    var controller = UIApplication.sharedApplication.keyWindow?.rootViewController
    while (controller?.presentedViewController != null) {
        controller = controller.presentedViewController
    }
    return controller
}


private fun recognizeText(image: UIImage): String? {
    val cgImage = image.CGImage ?: return null
    var recognized: String? = null

    val request = VNRecognizeTextRequest { request, _ ->
        val observations = request?.results?.filterIsInstance<VNRecognizedTextObservation>().orEmpty()
        recognized = observations
            .mapNotNull { (it.topCandidates(1uL).firstOrNull() as? VNRecognizedText)?.string }
            .joinToString("\n")
            .ifBlank { null }
    }
    request.recognitionLevel = VNRequestTextRecognitionLevelAccurate

    val handler = VNImageRequestHandler(cGImage = cgImage, options = emptyMap<Any?, Any?>())
    handler.performRequests(listOf(request), null)

    return recognized
}
