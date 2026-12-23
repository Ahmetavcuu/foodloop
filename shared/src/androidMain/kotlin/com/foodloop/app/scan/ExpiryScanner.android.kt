package com.foodloop.app.scan

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File

@Composable
actual fun rememberExpiryScanner(onText: (String?) -> Unit): ExpiryScanLauncher {
    val context = LocalContext.current
    val currentOnText by rememberUpdatedState(onText)
    var pendingUri by remember { mutableStateOf<Uri?>(null) }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingUri
        if (saved && uri != null) recognize(context, uri) { currentOnText(it) } else currentOnText(null)
    }

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) recognize(context, uri) { currentOnText(it) } else currentOnText(null)
    }

    return remember {
        ExpiryScanLauncher(
            takePhoto = {
                val file = File(context.cacheDir, "skt_photo.jpg")
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.foodloop.fileprovider", file)
                pendingUri = uri
                cameraLauncher.launch(uri)
            },
            pickPhoto = {
                galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
        )
    }
}

private fun recognize(context: Context, uri: Uri, onText: (String?) -> Unit) {
    val image = runCatching { InputImage.fromFilePath(context, uri) }.getOrNull()
    if (image == null) {
        onText(null)
        return
    }
    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        .process(image)
        .addOnSuccessListener { result -> onText(result.text) }
        .addOnFailureListener { onText(null) }
}
