package com.example.malvoyantapp.objectDetection
import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Base64
import android.util.Log
import com.google.api.gax.core.FixedCredentialsProvider
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.languageid.LanguageIdentifier
import org.json.JSONException
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors
import com.google.cloud.vision.v1.*
import com.google.protobuf.ByteString
import com.google.cloud.vision.v1.ImageAnnotatorSettings

class OCRProcessor(
    private val context: Context,
    private val ocrListener: OCRListener
) {
    var executor = Executors.newSingleThreadExecutor()
    private var imageAnnotatorClient: ImageAnnotatorClient? = null

    private val languageIdentifier: LanguageIdentifier = LanguageIdentification.getClient()

    // Rate limiting variables
    private var lastOcrApiRequestTime = System.currentTimeMillis()
    private var ocrApiRequestCount = 0
    private var OCR_API_MAX_REQUESTS = 170
    private var OCR_API_RESET_PERIOD = 3600000L // 1 hour

    // Debouncing variables
    private var lastUpdateTime = 0L
    private val debounceInterval = 500L

    companion object {

        private const val TAG = "OCRProcessor"
        private const val APIKEY = "5b9eb8b8c688957"
        private const val OCRURL = "https://api.ocr.space/parse/image"
    }

    fun getOCRMaxRequests(): Int {
        return this.OCR_API_MAX_REQUESTS
    }

    fun setOCRMaxRequests(value:Int){
       this.OCR_API_MAX_REQUESTS = value
    }

    fun getOCRAPIRequestCount(): Int {

        return this.ocrApiRequestCount

    }
    fun setOCRAPIRequestCount(value:Int) {
        this.ocrApiRequestCount = value

    }
    fun getOCRAPIRequest():Int {
        return this.ocrApiRequestCount
    }




    fun processImage(bitmap: Bitmap, boundingBox: BoundingBox) {
        val currentTime = SystemClock.uptimeMillis()

        // Debounce check
        if (currentTime - lastUpdateTime < debounceInterval) {
            return
        }

        lastUpdateTime = currentTime

        // Use the best available OCR method
      if (canMakeOcrApiRequest()) {
            ocrApiRequestCount++
            performOCRAPIRequest(
                bitmap,
                boundingBox,
                onSuccess = { recognizedText ->
                    processRecognizedText(recognizedText, boundingBox)
                },
                onFailure = {
                    useMLKitOCR(bitmap, boundingBox)
                }
            )
        } else {
            useMLKitOCR(bitmap, boundingBox)

            if (currentTime % 10000 < 100) {
                Handler(Looper.getMainLooper()).post {
                    ocrListener.onOCRMessage("OCR API rate limit reached. Using local OCR.")
                }
            }
        }
    }


    fun useMLKitOCR(bitmap: Bitmap, boundingBox: BoundingBox) {
        val mlKitRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        val image = InputImage.fromBitmap(bitmap, 0)

        mlKitRecognizer.process(image)
            .addOnSuccessListener { visionText ->
                val mlKitRecognizedText = visionText.text
                processRecognizedText(mlKitRecognizedText, boundingBox)
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "ML Kit OCR failed: ${e.message}", e)
                boundingBox.recognizedText = "OCR Failed"
                ocrListener.onOCRTextUpdated(boundingBox)
            }
    }

    fun processRecognizedText(text: String, boundingBox: BoundingBox) {
        if (text.isBlank()) return

        val currentText = boundingBox.recognizedText ?: ""
        if (currentText.isNotEmpty() && calculateTextSimilarity(currentText, text) > 0.7) {
            return
        }

        identifyLanguage(text) { languageCode ->
            val processedText = when (languageCode) {
                "ar" -> "Arabic: $text"
                "fr" -> "French: $text"
                "en" -> "English: $text"
                else -> text
            }

            boundingBox.recognizedText = processedText
            ocrListener.onOCRTextUpdated(boundingBox)
        }
    }

    fun identifyLanguage(text: String, onLanguageIdentified: (String) -> Unit) {
        languageIdentifier.identifyLanguage(text)
            .addOnSuccessListener { languageCode ->
                onLanguageIdentified(languageCode)
            }
            .addOnFailureListener { e ->
                ocrListener.onOCRMessage("Language identification failed: ${e.message}")
            }
    }

    fun performOCRAPIRequest(
        bitmap: Bitmap,
        boundingBox: BoundingBox,
        onSuccess: (String) -> Unit,
        onFailure: () -> Unit
    ) {
        Thread {
            try {
                val base64Image = bitmapToBase64(bitmap)
                val url = URL(OCRURL)
                val connection = url.openConnection() as HttpURLConnection
                connection.requestMethod = "POST"
                connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                connection.doOutput = true

                val postData = StringBuilder()
                postData.append("apikey=").append(URLEncoder.encode(APIKEY, "UTF-8"))
                postData.append("&isOverlayRequired=").append(URLEncoder.encode("false", "UTF-8"))
                postData.append("&language=").append(URLEncoder.encode("auto", "UTF-8"))
                postData.append("&detectOrientation=").append(URLEncoder.encode("true", "UTF-8"))
                postData.append("&OCREngine=").append(URLEncoder.encode("2", "UTF-8"))
                postData.append("&base64Image=").append(URLEncoder.encode(base64Image, "UTF-8"))

                val outputStream = DataOutputStream(connection.outputStream)
                outputStream.writeBytes(postData.toString())
                outputStream.flush()
                outputStream.close()

                val responseCode = connection.responseCode
                val response = StringBuilder()

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()

                    val result = response.toString()
                    Handler(Looper.getMainLooper()).post {
                        try {
                            val extractedText = extractTextFromOCRResponse(result)
                            if (extractedText.isNotEmpty()) {
                                onSuccess(extractedText)
                            } else {
                                onFailure()
                            }
                        } catch (e: Exception) {
                            onFailure()
                        }
                    }
                } else {
                    val reader = BufferedReader(InputStreamReader(connection.errorStream))
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        response.append(line)
                    }
                    reader.close()

                    Handler(Looper.getMainLooper()).post {
                        onFailure()
                    }
                }

                connection.disconnect()
            } catch (e: Exception) {
                Handler(Looper.getMainLooper()).post {
                    onFailure()
                }
            }
        }.start()
    }

    private fun extractTextFromOCRResponse(jsonResponse: String): String {
        try {
            val jsonObject = JSONObject(jsonResponse)
            if (jsonObject.has("IsErroredOnProcessing") && jsonObject.getBoolean("IsErroredOnProcessing")) {
                return ""
            }

            if (!jsonObject.has("ParsedResults") || jsonObject.isNull("ParsedResults")) {
                return ""
            }

            val parsedResults = jsonObject.getJSONArray("ParsedResults")
            if (parsedResults.length() == 0) {
                return ""
            }

            val firstResult = parsedResults.getJSONObject(0)
            if (!firstResult.has("ParsedText")) {
                return ""
            }

            return firstResult.getString("ParsedText").trim()
        } catch (e: Exception) {
            return ""
        }
    }

    fun bitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
        val byteArray = outputStream.toByteArray()
        val base64String = Base64.encodeToString(byteArray, Base64.DEFAULT)
        return "data:image/jpeg;base64,$base64String"
    }

    fun calculateTextSimilarity(text1: String, text2: String): Double {
        if (text1 == text2) return 1.0
        if (text1.isEmpty() || text2.isEmpty()) return 0.0

        val minLength = minOf(text1.length, text2.length)
        val maxLength = maxOf(text1.length, text2.length)

        var matchingChars = 0
        for (i in 0 until minLength) {
            if (text1[i] == text2[i]) {
                matchingChars++
            }
        }

        return matchingChars.toDouble() / maxLength.toDouble()
    }

    fun canMakeOcrApiRequest(): Boolean {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastOcrApiRequestTime > OCR_API_RESET_PERIOD) {
            ocrApiRequestCount = 0
            lastOcrApiRequestTime = currentTime
        }
        return ocrApiRequestCount < OCR_API_MAX_REQUESTS
    }

    fun close() {
        imageAnnotatorClient?.close()
        executor.shutdown()
    }



    interface OCRListener {
        fun onOCRTextUpdated(boundingBox: BoundingBox)
        fun onOCRMessage(message: String)
    }


}