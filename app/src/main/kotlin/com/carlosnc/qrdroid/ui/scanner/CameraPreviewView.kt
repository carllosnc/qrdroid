package com.carlosnc.qrdroid.ui.scanner

import android.annotation.SuppressLint
import android.util.Log
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ViewGroup
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.carlosnc.qrdroid.scanner.QrBarcodeAnalyzer
import com.google.mlkit.vision.barcode.common.Barcode
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

private const val TAG = "QRDroid_Camera"

@SuppressLint("ClickableViewAccessibility")
@Composable
fun CameraPreviewView(
    isTorchOn: Boolean,
    zoomRatio: Float,
    isFrontCamera: Boolean,
    isScanningActive: Boolean,
    onBarcodeDetected: (Barcode) -> Unit,
    modifier: Modifier = Modifier,
    isActive: Boolean = true,
    onZoomRatioChanged: (Float) -> Unit = {},
    onZoomBoundsChanged: (minZoom: Float, maxZoom: Float) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentZoomRatio by rememberUpdatedState(zoomRatio)
    val currentOnZoomRatioChanged by rememberUpdatedState(onZoomRatioChanged)
    val currentOnZoomBoundsChanged by rememberUpdatedState(onZoomBoundsChanged)

    var camera by remember { mutableStateOf<Camera?>(null) }
    var previewViewInstance by remember { mutableStateOf<PreviewView?>(null) }
    var cameraProviderRef by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }

    val analyzer = remember {
        QrBarcodeAnalyzer { barcode ->
            onBarcodeDetected(barcode)
        }
    }

    LaunchedEffect(isScanningActive, isActive) {
        analyzer.setScanningEnabled(isScanningActive && isActive)
    }

    // Update torch when state changes (only if active)
    LaunchedEffect(isTorchOn, camera, isActive) {
        if (isActive) {
            camera?.cameraControl?.enableTorch(isTorchOn)
        } else {
            camera?.cameraControl?.enableTorch(false)
        }
    }

    // Apply true optical/digital zoom ratio clamped to hardware limits
    LaunchedEffect(zoomRatio, camera) {
        val cam = camera ?: return@LaunchedEffect
        val zoomState = cam.cameraInfo.zoomState.value
        val clamped = if (zoomState != null) {
            zoomRatio.coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio)
        } else {
            zoomRatio.coerceAtLeast(1f)
        }
        cam.cameraControl.setZoomRatio(clamped)
    }

    // Bind or unbind camera lifecycle when previewView is attached, camera flips, or isActive changes
    LaunchedEffect(previewViewInstance, isFrontCamera, lifecycleOwner, isActive) {
        val pv = previewViewInstance
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProviderRef = cameraProvider

                if (!isActive || pv == null) {
                    cameraProvider.unbindAll()
                    camera = null
                    return@addListener
                }

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = pv.surfaceProvider
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also {
                        it.setAnalyzer(cameraExecutor, analyzer)
                    }

                val cameraSelector = if (isFrontCamera) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                cameraProvider.unbindAll()
                val boundCamera = cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    preview,
                    imageAnalysis
                )
                camera = boundCamera

                boundCamera.cameraInfo.zoomState.observe(lifecycleOwner) { zoomState ->
                    if (zoomState != null) {
                        currentOnZoomBoundsChanged(zoomState.minZoomRatio, zoomState.maxZoomRatio)
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in camera provider binding", e)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                analyzer.close()
                cameraProviderRef?.unbindAll()
                camera = null
            } catch (e: Exception) {
                Log.e(TAG, "Error unbinding camera on dispose", e)
            }
            cameraExecutor.shutdown()
        }
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { ctx ->
            PreviewView(ctx).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                scaleType = PreviewView.ScaleType.FILL_CENTER
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE

                val scaleDetector = ScaleGestureDetector(
                    ctx,
                    object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                        override fun onScale(detector: ScaleGestureDetector): Boolean {
                            val cam = camera ?: return false
                            val zoomState = cam.cameraInfo.zoomState.value ?: return false
                            val nextZoom = (currentZoomRatio * detector.scaleFactor)
                                .coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio)
                            currentOnZoomRatioChanged(nextZoom)
                            return true
                        }
                    }
                )

                setOnTouchListener { view, event ->
                    scaleDetector.onTouchEvent(event)
                    if (event.action == MotionEvent.ACTION_UP && !scaleDetector.isInProgress) {
                        val cam = camera
                        if (cam != null) {
                            val point = meteringPointFactory.createPoint(event.x, event.y)
                            val action = FocusMeteringAction.Builder(point)
                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                .build()
                            cam.cameraControl.startFocusAndMetering(action)
                        }
                        view.performClick()
                    }
                    true
                }

                previewViewInstance = this
            }
        }
    )
}
