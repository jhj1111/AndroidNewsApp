package com.example.andoridnewsapp.ui.camera

import android.graphics.Rect
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.andoridnewsapp.utils.ObjectDetectorHelper
import java.io.File
import java.util.concurrent.Executors

@Composable
fun CameraScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasCamPermission by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCamPermission = granted
        }
    )

    LaunchedEffect(key1 = true) {
        launcher.launch(android.Manifest.permission.CAMERA)
    }

    if (hasCamPermission) {
        val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
        var previewUseCase by remember { mutableStateOf<Preview?>(null) }
        val imageCaptureUseCase = remember { ImageCapture.Builder().build() }
        var boundingBoxes by remember { mutableStateOf<List<Rect>>(emptyList()) }
        val objectDetectorHelper = remember { ObjectDetectorHelper { boundingBoxes = it } }
        val imageAnalysisUseCase = remember {
            ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { it.setAnalyzer(Executors.newSingleThreadExecutor(), objectDetectorHelper) }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { context ->
                    val previewView = PreviewView(context)
                    val preview = Preview.Builder().build()
                    previewUseCase = preview
                    preview.setSurfaceProvider(previewView.surfaceProvider)
                    previewView
                },
                modifier = Modifier.fillMaxSize(),
            )

            BoundingBoxOverlay(boundingBoxes = boundingBoxes)

            IconButton(
                onClick = {
                    val executor = Executors.newSingleThreadExecutor()
                    val photoFile = File.createTempFile("IMG_", ".jpg")
                    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                    imageCaptureUseCase.takePicture(outputOptions, executor, object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            Log.d("CameraScreen", "Image captured: ${outputFileResults.savedUri}")
                        }

                        override fun onError(exception: ImageCaptureException) {
                            Log.e("CameraScreen", "Error capturing image", exception)
                        }
                    })
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(32.dp)
            ) {
                Icon(Icons.Filled.Camera, contentDescription = "Take picture", modifier = Modifier.fillMaxSize(0.5f))
            }
        }

        LaunchedEffect(previewUseCase) {
            val cameraProvider = cameraProviderFuture.get()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    previewUseCase,
                    imageCaptureUseCase,
                    imageAnalysisUseCase
                )
            } catch (e: Exception) {
                Log.e("CameraScreen", "Use case binding failed", e)
            }
        }
    }
}
