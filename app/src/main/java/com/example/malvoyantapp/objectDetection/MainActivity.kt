//package com.example.malvoyantapp.objectDetection
//
//import android.Manifest
//import android.content.pm.PackageManager
//import android.os.Bundle
//import android.view.View
//import android.widget.Toast
//import androidx.activity.result.contract.ActivityResultContracts
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
//import androidx.recyclerview.widget.LinearLayoutManager
//import com.example.malvoyantapp.objectDetection.Constants.LABELS_PATH
//import com.example.malvoyantapp.objectDetection.Constants.MODEL_PATH
//import com.example.malvoyantapp.ActivityMainBinding
//import java.util.concurrent.Executors
//
//class MainActivity : AppCompatActivity(), Detector.DetectorListener {
//    private lateinit var binding: ActivityMainBinding
//    private lateinit var detectedObjectsAdapter: DetectedObjectsAdapter
//    private lateinit var detector: Detector
//    private lateinit var cameraManager: CameraManager
//
//    private val detectionHistory = mutableMapOf<String, MutableList<BoundingBox>>()
//    private var lastDetectionUpdateTime = 0L
//    private val detectionDebounceInterval = 250L  // Update UI 4 times per second
//    private var previousDetections = listOf<BoundingBox>()
//    private var sceneChangeCounter = 0
//    private val SCENE_CHANGE_THRESHOLD = 3  // Number of consecutive frames with major changes
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        binding = ActivityMainBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        // Initialize RecyclerView and Adapter
//        detectedObjectsAdapter = DetectedObjectsAdapter()
//        binding.detectedObjectsList.apply {
//            layoutManager = LinearLayoutManager(this@MainActivity)
//            adapter = detectedObjectsAdapter
//        }
//
//        // Setup exit button
//        binding.exitButton.setOnClickListener {
//            finish()
//        }
//
//        // Initialize detector
//        initializeDetector()
//    }
//
//    private fun initializeDetector() {
//        val executorService = Executors.newSingleThreadExecutor()
//        executorService.execute {
//            detector = Detector(baseContext, MODEL_PATH, LABELS_PATH, this) {
//                toast(it)
//            }
//
//            // Initialize camera after detector is ready
//            runOnUiThread {
//                if (allPermissionsGranted()) {
//                    initializeCamera()
//                } else {
//                    ActivityCompat.requestPermissions(
//                        this,
//                        REQUIRED_PERMISSIONS,
//                        REQUEST_CODE_PERMISSIONS
//                    )
//                }
//            }
//        }
//    }
//
//    private fun initializeCamera() {
//        cameraManager = CameraManager(
//            context = this,
//            lifecycleOwner = this,
//            viewFinder = binding.viewFinder,
//            detector = detector
//        )
//    }
//
//    private fun allPermissionsGranted() = REQUIRED_PERMISSIONS.all {
//        ContextCompat.checkSelfPermission(baseContext, it) == PackageManager.PERMISSION_GRANTED
//    }
//
//    private val requestPermissionLauncher = registerForActivityResult(
//        ActivityResultContracts.RequestMultiplePermissions()
//    ) {
//        if (it[Manifest.permission.CAMERA] == true) {
//            initializeCamera()
//        }
//    }
//
//    private fun toast(message: String) {
//        runOnUiThread {
//            Toast.makeText(baseContext, message, Toast.LENGTH_LONG).show()
//        }
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        detector.close()
//        if (::cameraManager.isInitialized) {
//            cameraManager.shutdown()
//        }
//    }
//
//    override fun onResume() {
//        super.onResume()
//        if (allPermissionsGranted()) {
//            if (::cameraManager.isInitialized) {
//                cameraManager.startCamera()
//            } else if (::detector.isInitialized) {
//                initializeCamera()
//            }
//        } else {
//            requestPermissionLauncher.launch(REQUIRED_PERMISSIONS)
//        }
//    }
//
//    companion object {
//        private const val TAG = "MainActivity"
//        private const val REQUEST_CODE_PERMISSIONS = 10
//        private val REQUIRED_PERMISSIONS = mutableListOf(
//            Manifest.permission.CAMERA
//        ).toTypedArray()
//    }
//
//    override fun onEmptyDetect() {
//        runOnUiThread {
//            binding.overlay.clear()
//        }
//    }
//
//    override fun onOCRTextUpdated(boundingBox: BoundingBox) {
//        runOnUiThread {
//            detectedObjectsAdapter.updateItem(boundingBox)
//        }
//    }
//
//    override fun onDetect(boundingBoxes: List<BoundingBox>, inferenceTime: Long) {
//        val currentTime = System.currentTimeMillis()
//
//        // Check for major scene change
//        val isSceneChange = detectSceneChange(boundingBoxes)
//        if (isSceneChange) {
//            sceneChangeCounter++
//
//            // If we've detected a scene change for several consecutive frames, clear the history
//            if (sceneChangeCounter >= SCENE_CHANGE_THRESHOLD) {
//                detectionHistory.clear()
//                sceneChangeCounter = 0
//            }
//        } else {
//            sceneChangeCounter = 0  // Reset counter if no scene change detected
//        }
//
//        // Save current detections for next comparison
//        previousDetections = boundingBoxes
//
//        // Process new detections
//        boundingBoxes.forEach { box ->
//            // Create a key based on class name and rough position
//            val key = "${box.clsName}_${box.cx.toInt() / 50}_${box.cy.toInt() / 50}"
//
//            // Get or create history list for this object
//            val history = detectionHistory.getOrPut(key) { mutableListOf() }
//
//            // Add this detection to history
//            history.add(box)
//
//            // Keep only recent history (last 10 frames)
//            if (history.size > 10) {
//                history.removeAt(0)
//            }
//        }
//
//        // Remove stale entries (not seen in last 0.75 seconds - 3 frames at 4 updates/second)
//        val keysToRemove = detectionHistory.keys.filter { key ->
//            val history = detectionHistory[key] ?: return@filter true
//            if (history.isEmpty()) return@filter true
//
//            // Check if this object has been seen in current frame
//            val objectClass = key.split('_').firstOrNull() ?: ""
//            val wasSeen = boundingBoxes.any { it.clsName == objectClass }
//
//            // If object class wasn't seen at all in current frame, mark for potential removal
//            if (!wasSeen) {
//                // Check if it's been absent for multiple frames
//                val lastSeenTime = System.currentTimeMillis() - history.last().ocrConfidence.toLong()
//                return@filter lastSeenTime > 750 // 750ms (3 frames at 4 updates/second)
//            }
//
//            false // Keep this entry
//        }
//
//        keysToRemove.forEach { detectionHistory.remove(it) }
//
//        // Only update UI periodically
//        if (currentTime - lastDetectionUpdateTime >= detectionDebounceInterval) {
//            lastDetectionUpdateTime = currentTime
//
//            // Get stabilized boxes
//            val stableBoxes = detectionHistory.values.mapNotNull { history ->
//                if (history.size < 2) return@mapNotNull null  // Require at least 2 detections
//
//                // Get recent detections
//                val recent = history.takeLast(5)
//
//                // Create smoothed box
//                val smoothedBox = recent.last().copy(
//                    // Average position and size from recent frames
//                    x1 = recent.map { it.x1 }.average().toFloat(),
//                    y1 = recent.map { it.y1 }.average().toFloat(),
//                    x2 = recent.map { it.x2 }.average().toFloat(),
//                    y2 = recent.map { it.y2 }.average().toFloat(),
//                    cx = recent.map { it.cx }.average().toFloat(),
//                    cy = recent.map { it.cy }.average().toFloat(),
//                    w = recent.map { it.w }.average().toFloat(),
//                    h = recent.map { it.h }.average().toFloat(),
//                    // Use max confidence for stability
//                    cnf = recent.maxOf { it.cnf },
//                    // Find best OCR result (with highest confidence)
//                    recognizedText = recent
//                        .filter { !it.recognizedText.isNullOrBlank() }
//                        .maxByOrNull { it.ocrConfidence }?.recognizedText,
//                    ocrConfidence = recent
//                        .filter { !it.recognizedText.isNullOrBlank() }
//                        .maxOfOrNull { it.ocrConfidence } ?: 0f
//                )
//
//                // Store current time in ocrConfidence for removal tracking
//                smoothedBox.copy(ocrConfidence = currentTime.toFloat())
//            }
//
//            runOnUiThread {
//                // Update inference time
//
//
//                // Update overlay
//                binding.overlay.setDetectionResults(stableBoxes)
//
//                // Update RecyclerView with stable detections
//                detectedObjectsAdapter.updateItems(stableBoxes)
//
//                // Show RecyclerView if there are items
//                binding.detectedObjectsList.visibility =
//                    if (stableBoxes.isNotEmpty()) View.VISIBLE else View.GONE
//            }
//        }
//    }
//
//    // Detect if there's been a major scene change
//    private fun detectSceneChange(currentDetections: List<BoundingBox>): Boolean {
//        if (previousDetections.isEmpty()) return false
//
//        // Count objects by class in both frames
//        val previousCounts = previousDetections.groupBy { it.clsName }.mapValues { it.value.size }
//        val currentCounts = currentDetections.groupBy { it.clsName }.mapValues { it.value.size }
//
//        // Calculate total count difference
//        val totalPrevious = previousDetections.size
//        val totalCurrent = currentDetections.size
//
//        // If the count changed dramatically or the composition changed dramatically, it's a scene change
//        val countChange = Math.abs(totalCurrent - totalPrevious)
//        val isCountChangeBig = when {
//            totalPrevious == 0 -> totalCurrent > 3  // New objects appeared
//            else -> countChange > totalPrevious / 2  // More than 50% change
//        }
//
//        // Check if classes changed significantly
//        val previousClasses = previousCounts.keys
//        val currentClasses = currentCounts.keys
//        val classesChanged = previousClasses.union(currentClasses).any { cls ->
//            val prevCount = previousCounts[cls] ?: 0
//            val currCount = currentCounts[cls] ?: 0
//            Math.abs(prevCount - currCount) >= 2  // At least 2 objects of a class appeared/disappeared
//        }
//
//        return isCountChangeBig || classesChanged
//    }
//}