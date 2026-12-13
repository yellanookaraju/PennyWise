package com.nookaraju.pennywise.ui.screens

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.nookaraju.pennywise.data.receipt.ReceiptStorage
import com.nookaraju.pennywise.ui.theme.Teal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun ReceiptCaptureControl(
    userId: String,
    receiptFileName: String?,
    onReceiptChanged: (String?) -> Unit,
    enabled: Boolean = true
) {

    val context = LocalContext.current

    val storage = remember(userId) {
        ReceiptStorage(context, userId)
    }

    var pendingFileName by rememberSaveable(userId) {
        mutableStateOf<String?>(null)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    val latestOnReceiptChanged by rememberUpdatedState(
        onReceiptChanged
    )

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.TakePicture()
        ) { success ->

            val capturedFileName = pendingFileName

            pendingFileName = null

            if (capturedFileName != null) {

                try {

                    if (
                        success &&
                        storage.receiptExists(capturedFileName)
                    ) {

                        latestOnReceiptChanged(capturedFileName)
                        errorMessage = null

                    } else {

                        storage.deleteReceipt(capturedFileName)
                    }

                } catch (exception: Exception) {

                    errorMessage =
                        "Unable to access the captured receipt."
                }
            }
        }

    val preview by produceState<
        androidx.compose.ui.graphics.ImageBitmap?
    >(
        initialValue = null,
        key1 = receiptFileName,
        key2 = userId
    ) {

        value = null

        val fileName = receiptFileName

        if (fileName != null) {

            value = withContext(Dispatchers.IO) {

                try {

                    val file =
                        storage.getReceiptFile(fileName)

                    val bounds = BitmapFactory.Options().apply {
                        inJustDecodeBounds = true
                    }

                    BitmapFactory.decodeFile(
                        file.absolutePath,
                        bounds
                    )

                    var sampleSize = 1

                    while (
                        bounds.outWidth / sampleSize > 1200 ||
                        bounds.outHeight / sampleSize > 1200
                    ) {
                        sampleSize *= 2
                    }

                    val options = BitmapFactory.Options().apply {
                        inSampleSize = sampleSize
                    }

                    BitmapFactory.decodeFile(
                        file.absolutePath,
                        options
                    )?.asImageBitmap()

                } catch (exception: Exception) {
                    null
                }
            }
        }
    }

    fun captureReceipt() {

        if (!enabled || pendingFileName != null) return

        errorMessage = null

        try {

            val file = storage.createReceiptFile()

            pendingFileName = file.name

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.receiptprovider",
                file
            )

            cameraLauncher.launch(uri)

        } catch (exception: Exception) {

            pendingFileName?.let { fileName ->
                runCatching {
                    storage.deleteReceipt(fileName)
                }
            }

            pendingFileName = null

            errorMessage =
                "Unable to open the camera. Please try again."
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Receipt (Optional)",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                val image = preview

                if (image != null) {

                    Image(
                        bitmap = image,
                        contentDescription = "Captured receipt",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Fit
                    )

                    Text(
                        text = "Receipt attached",
                        color = Teal
                    )

                } else {

                    Text(
                        text = if (receiptFileName == null) {
                            "No receipt attached"
                        } else {
                            "Receipt preview unavailable"
                        }
                    )
                }

                Button(
                    onClick = { captureReceipt() },
                    enabled = enabled &&
                        pendingFileName == null,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (receiptFileName == null) {
                            "Capture Receipt"
                        } else {
                            "Replace Receipt"
                        }
                    )
                }

                if (receiptFileName != null) {

                    OutlinedButton(
                        onClick = {
                            onReceiptChanged(null)
                        },
                        enabled = enabled &&
                            pendingFileName == null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Remove Receipt")
                    }
                }

                Text(
                    text = "Receipts are stored privately on this device.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        errorMessage?.let { message ->

            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}