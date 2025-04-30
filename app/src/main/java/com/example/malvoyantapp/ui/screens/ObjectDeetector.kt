package com.example.malvoyantapp.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.invisibleToUser
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.malvoyantapp.objectDetection.BoundingBox
import com.example.malvoyantapp.objectDetection.CameraManager
import com.example.malvoyantapp.objectDetection.Constants
import com.example.malvoyantapp.objectDetection.Detector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import kotlin.math.abs

@Composable
fun ObjectDetectionScreen(
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    val focusManager = LocalFocusManager.current

    // Live description for TalkBack
    val liveDescription = remember { mutableStateOf("") }
    var lastSpokenDescription by remember { mutableStateOf("") }

    // State variables
    val detectedObjects = remember { mutableStateListOf<BoundingBox>() }
    val detectionHistory = remember { mutableStateMapOf<String, MutableList<BoundingBox>>() }
    var lastDetectionUpdateTime = remember { mutableStateOf(0L) }
    val previousDetections = remember { mutableStateListOf<BoundingBox>() }
    var sceneChangeCounter = remember { mutableStateOf(0) }
    val SCENE_CHANGE_THRESHOLD = 3
    val detectionDebounceInterval = 250L

    // Camera permission state
    val cameraPermissionGranted = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // Permission launcher
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            cameraPermissionGranted.value = true
        } else {
            Toast.makeText(context, "Camera permission is required for object detection", Toast.LENGTH_LONG).show()
        }
    }

    // References for the camera manager and detector
    val cameraManagerRef = remember { mutableStateOf<CameraManager?>(null) }
    val detectorRef = remember { mutableStateOf<Detector?>(null) }
    val previewView = remember { mutableStateOf<PreviewView?>(null) }

    // Initialize detector
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val detector = Detector(
                context = context,
                modelPath = Constants.MODEL_PATH,
                labelPath = Constants.LABELS_PATH,
                detectorListener = object : Detector.DetectorListener {
                    override fun onDetect(boundingBoxes: List<BoundingBox>, inferenceTime: Long) {
                        val currentTime = System.currentTimeMillis()

                        // Check for scene change
                        val isSceneChange = detectSceneChange(
                            boundingBoxes,
                            previousDetections,
                            sceneChangeCounter
                        )

                        if (isSceneChange) {
                            sceneChangeCounter.value++

                            if (sceneChangeCounter.value >= SCENE_CHANGE_THRESHOLD) {
                                detectionHistory.clear()
                                sceneChangeCounter.value = 0
                            }
                        } else {
                            sceneChangeCounter.value = 0
                        }

                        // Save current detections for next comparison
                        previousDetections.clear()
                        previousDetections.addAll(boundingBoxes)

                        // Process new detections
                        boundingBoxes.forEach { box ->
                            val key = "${box.clsName}_${box.cx.toInt() / 50}_${box.cy.toInt() / 50}"
                            val history = detectionHistory.getOrPut(key) { mutableListOf() }

                            history.add(box)

                            if (history.size > 10) {
                                history.removeAt(0)
                            }
                        }

                        // Remove stale entries
                        val keysToRemove = detectionHistory.keys.filter { key ->
                            val history = detectionHistory[key] ?: return@filter true
                            if (history.isEmpty()) return@filter true

                            val objectClass = key.split('_').firstOrNull() ?: ""
                            val wasSeen = boundingBoxes.any { it.clsName == objectClass }

                            if (!wasSeen) {
                                val lastSeenTime =
                                    System.currentTimeMillis() - history.last().ocrConfidence.toLong()
                                return@filter lastSeenTime > 750
                            }

                            false
                        }

                        keysToRemove.forEach { detectionHistory.remove(it) }

                        // Update UI periodically
                        if (currentTime - lastDetectionUpdateTime.value >= detectionDebounceInterval) {
                            lastDetectionUpdateTime.value = currentTime

                            // Get stabilized boxes
                            val stableBoxes = detectionHistory.values.mapNotNull { history ->
                                if (history.size < 2) return@mapNotNull null

                                val recent = history.takeLast(5)

                                val smoothedBox = recent.last().copy(
                                    x1 = recent.map { it.x1 }.average().toFloat(),
                                    y1 = recent.map { it.y1 }.average().toFloat(),
                                    x2 = recent.map { it.x2 }.average().toFloat(),
                                    y2 = recent.map { it.y2 }.average().toFloat(),
                                    cx = recent.map { it.cx }.average().toFloat(),
                                    cy = recent.map { it.cy }.average().toFloat(),
                                    w = recent.map { it.w }.average().toFloat(),
                                    h = recent.map { it.h }.average().toFloat(),
                                    cnf = recent.maxOf { it.cnf },
                                    recognizedText = recent
                                        .filter { !it.recognizedText.isNullOrBlank() }
                                        .maxByOrNull { it.ocrConfidence }?.recognizedText,
                                    ocrConfidence = recent
                                        .filter { !it.recognizedText.isNullOrBlank() }
                                        .maxOfOrNull { it.ocrConfidence } ?: 0f
                                )

                                smoothedBox.copy(ocrConfidence = currentTime.toFloat())
                            }

                            // Update the state with stable detections
                            detectedObjects.clear()
                            detectedObjects.addAll(stableBoxes)
                        }
                    }

                    override fun onEmptyDetect() {
                        // Clear overlay or update UI
                        detectedObjects.clear()
                    }
                    private fun boxesMatch(box1: BoundingBox, box2: BoundingBox): Boolean {
                        val positionThreshold = 20f // Adjust based on your needs
                        val sizeThreshold = 0.2f // 20% size difference allowed

                        return box1.cls == box2.cls &&
                                box1.clsName == box2.clsName &&
                                abs(box1.cx - box2.cx) < positionThreshold &&
                                abs(box1.cy - box2.cy) < positionThreshold &&
                                abs(box1.w - box2.w) < box1.w * sizeThreshold &&
                                abs(box1.h - box2.h) < box1.h * sizeThreshold
                    }

                    override fun onOCRTextUpdated(updatedBox: BoundingBox) {
                        // Find matching box based on position and class
                        val index = detectedObjects.indexOfFirst { existingBox ->
                            boxesMatch(existingBox, updatedBox)
                        }

                        if (index != -1) {
                            detectedObjects[index] = detectedObjects[index].copy(
                                recognizedText = updatedBox.recognizedText,
                                ocrConfidence = updatedBox.ocrConfidence
                            )
                        }
                    }
                },
                message = { message ->
                    coroutineScope.launch(Dispatchers.Main) {
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    }
                },

            )

            detectorRef.value = detector
        }
    }

    // Initialize camera when detector is ready and permission is granted
    LaunchedEffect(detectorRef.value, cameraPermissionGranted.value, previewView.value) {
        val detector = detectorRef.value
        val preview = previewView.value

        if (detector != null && cameraPermissionGranted.value && preview != null) {
            withContext(Dispatchers.Main) {
                val cameraManager = CameraManager(
                    context = context,
                    lifecycleOwner = lifecycleOwner,
                    viewFinder = preview,
                    detector = detector
                )

                cameraManagerRef.value = cameraManager
                cameraManager.startCamera()
            }
        } else if (!cameraPermissionGranted.value) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    LaunchedEffect(detectedObjects) {
        if (detectedObjects.isNotEmpty()) {
            val description = buildString {
                append("Detected: ")
                detectedObjects.groupBy { it.clsName }.forEach { (name, boxes) ->
                    append("${boxes.size} $name")
                    if (boxes.any { !it.recognizedText.isNullOrBlank() }) {
                        append(" with text: ")
                        boxes.filter { !it.recognizedText.isNullOrBlank() }
                            .joinToString { it.recognizedText!! }
                    }
                    append(", ")
                }
            }.trimEnd(',', ' ')

            if (description != lastSpokenDescription) {
                liveDescription.value = description
                lastSpokenDescription = description
            }
        } else {
            liveDescription.value = "No objects detected"
        }
    }

    // Clean up resources when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            cameraManagerRef.value?.shutdown()
            detectorRef.value?.close()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = liveDescription.value
            }
    ) {
        // Camera Preview - hidden from TalkBack since it's not useful for blind users
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .semantics {
                   // invisibleToUser()
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        previewView.value = this
                        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Detected Objects List - enhanced for accessibility
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .semantics {
                    heading()
                    contentDescription = "Detected objects: ${liveDescription.value}"
                }
        ) {
            Column(
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    text = "Detected Objects",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics {
                        heading()
                        // Don't read this separately since the card already announces it
                        contentDescription = ""
                    }
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    items(detectedObjects) { box ->
                        DetectedObjectItem(box)
                    }
                }
            }
        }

        // Exit button with better accessibility
        Button(
            onClick = {
                onBackPressed()
                focusManager.clearFocus()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(60.dp)
                .semantics {
                    // Provide custom click label
                    onClick(label = "Exit object detection", action = null)
                },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.outline
            ),
            shape = MaterialTheme.shapes.large
        ) {
            Text(
                text = "EXIT",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics {
                    // Don't read text separately since button has its own label
                    contentDescription = ""
                }
            )
        }
    }
}

@Composable
fun DetectedObjectItem(box: BoundingBox) {
    val context = LocalContext.current
    val description = remember(box) {
        buildString {
            append(box.clsName)
            if (!box.recognizedText.isNullOrBlank()) {
                append(", with text: ${box.recognizedText}")
            }

        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                onClick {
                    // Speak the item details when tapped
                    Toast.makeText(context, description, Toast.LENGTH_SHORT).show()
                    true
                }
            }
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = "${box.clsName} ",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.semantics {
                    // Don't read separately since parent has full description
                    contentDescription = ""
                }
            )

            if (!box.recognizedText.isNullOrBlank()) {
                Text(
                    text = "Text: ${box.recognizedText}",
                    fontSize = 14.sp,
                    modifier = Modifier.semantics {
                        // Don't read separately
                        contentDescription = ""
                    }
                )
            }
        }
    }
}
// Helper function to detect scene changes
private fun detectSceneChange(
    currentDetections: List<BoundingBox>,
    previousDetections: List<BoundingBox>,
    sceneChangeCounter: MutableState<Int>
): Boolean {
    if (previousDetections.isEmpty()) return false

    // Count objects by class in both frames
    val previousCounts = previousDetections.groupBy { it.clsName }.mapValues { it.value.size }
    val currentCounts = currentDetections.groupBy { it.clsName }.mapValues { it.value.size }

    // Calculate total count difference
    val totalPrevious = previousDetections.size
    val totalCurrent = currentDetections.size

    // If the count changed dramatically or the composition changed dramatically, it's a scene change
    val countChange = Math.abs(totalCurrent - totalPrevious)
    val isCountChangeBig = when {
        totalPrevious == 0 -> totalCurrent > 3  // New objects appeared
        else -> countChange > totalPrevious / 2  // More than 50% change
    }

    // Check if classes changed significantly
    val previousClasses = previousCounts.keys
    val currentClasses = currentCounts.keys
    val classesChanged = previousClasses.union(currentClasses).any { cls ->
        val prevCount = previousCounts[cls] ?: 0
        val currCount = currentCounts[cls] ?: 0
        Math.abs(prevCount - currCount) >= 2  // At least 2 objects of a class appeared/disappeared
    }

    return isCountChangeBig || classesChanged
}