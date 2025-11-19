package com.example.bloom

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.example.bloom.util.*
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class WaterQualityActivity : AppCompatActivity() {

    private lateinit var cameraPreview: PreviewView
    private lateinit var captureButton: com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
    private lateinit var analyzeButton: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var calibrateButton: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var progressOverlay: View
    private lateinit var progressBar: ProgressBar
    private lateinit var photoCountText: android.widget.TextView
    private lateinit var resultsSection: LinearLayout
    private lateinit var instructionText: android.widget.TextView

    // Résultats UI
    private lateinit var qualityCard: com.google.android.material.card.MaterialCardView
    private lateinit var qualityIcon: android.widget.ImageView
    private lateinit var qualityText: android.widget.TextView
    private lateinit var confidenceText: android.widget.TextView
    private lateinit var confidenceProgress: ProgressBar
    private lateinit var measuresCard: com.google.android.material.card.MaterialCardView
    private lateinit var turbidityText: android.widget.TextView
    private lateinit var hueShiftText: android.widget.TextView
    private lateinit var opacityText: android.widget.TextView
    private lateinit var particlesText: android.widget.TextView
    private lateinit var histogramCard: com.google.android.material.card.MaterialCardView
    private lateinit var colorHistogram: BarChart
    private lateinit var adviceCard: com.google.android.material.card.MaterialCardView
    private lateinit var adviceText: android.widget.TextView

    private var imageCapture: ImageCapture? = null
    private var cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val capturedImages = mutableListOf<Bitmap>()
    private val maxPhotos = 3

    private val analyzer = WaterQualityAnalyzer(this)

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(
                this,
                getString(R.string.camera_permission_required),
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_water_quality)

        // Setup back button
        val backButton = findViewById<android.widget.ImageButton>(R.id.backButton)
        backButton.setOnClickListener { finish() }

        initViews()
        setupClickListeners()

        // Vérifier les permissions
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }

        // Analyse basée uniquement sur les heuristiques (sans ML)
    }

    private fun initViews() {
        cameraPreview = findViewById<PreviewView>(R.id.cameraPreview)
        captureButton = findViewById<com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton>(R.id.captureButton)
        analyzeButton = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.analyzeButton)
        calibrateButton = findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.calibrateButton)
        progressOverlay = findViewById<View>(R.id.progressOverlay)
        progressBar = findViewById<ProgressBar>(R.id.progressBar)
        photoCountText = findViewById<android.widget.TextView>(R.id.photoCountText)
        resultsSection = findViewById<LinearLayout>(R.id.resultsSection)
        instructionText = findViewById<android.widget.TextView>(R.id.instructionText)

        qualityCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.qualityCard)
        qualityIcon = findViewById<android.widget.ImageView>(R.id.qualityIcon)
        qualityText = findViewById<android.widget.TextView>(R.id.qualityText)
        confidenceText = findViewById<android.widget.TextView>(R.id.confidenceText)
        confidenceProgress = findViewById<ProgressBar>(R.id.confidenceProgress)
        measuresCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.measuresCard)
        turbidityText = findViewById<android.widget.TextView>(R.id.turbidityText)
        hueShiftText = findViewById<android.widget.TextView>(R.id.hueShiftText)
        opacityText = findViewById<android.widget.TextView>(R.id.opacityText)
        particlesText = findViewById<android.widget.TextView>(R.id.particlesText)
        histogramCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.histogramCard)
        colorHistogram = findViewById<BarChart>(R.id.colorHistogram)
        adviceCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.adviceCard)
        adviceText = findViewById<android.widget.TextView>(R.id.adviceText)

        updatePhotoCount()
    }

    private fun setupClickListeners() {
        captureButton.setOnClickListener {
            captureImage()
        }

        analyzeButton.setOnClickListener {
            analyzeImages()
        }

        calibrateButton.setOnClickListener {
            calibrateCamera()
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(cameraPreview.surfaceProvider)
                }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.camera_init_error), Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun captureImage() {
        val imageCapture = imageCapture ?: return

        if (capturedImages.size >= maxPhotos) {
            Toast.makeText(
                this,
                getString(R.string.max_photos_reached, maxPhotos),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        imageCapture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    val bitmap = imageProxy.toBitmap()
                    capturedImages.add(bitmap)
                    imageProxy.close()

                    runOnUiThread {
                        updatePhotoCount()
                        if (capturedImages.size >= maxPhotos) {
                            captureButton.isEnabled = false
                            analyzeButton.isEnabled = true
                            Toast.makeText(
                                this@WaterQualityActivity,
                                "${capturedImages.size} photo(s) capturée(s). Cliquez sur 'Analyser'.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                this@WaterQualityActivity,
                                "Photo ${capturedImages.size}/$maxPhotos capturée",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(
                        this@WaterQualityActivity,
                        getString(R.string.capture_error, exception.message ?: ""),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    private fun ImageProxy.toBitmap(): Bitmap {
        // Conversion YUV_420_888 vers Bitmap via YuvImage
        val yBuffer = planes[0].buffer
        val uBuffer = planes[1].buffer
        val vBuffer = planes[2].buffer
        
        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()
        
        // Convertir YUV_420_888 en NV21 pour YuvImage
        val nv21 = ByteArray(ySize + uSize + vSize)
        yBuffer.rewind()
        uBuffer.rewind()
        vBuffer.rewind()
        
        yBuffer.get(nv21, 0, ySize)
        // Interleaver U et V pour NV21 (format VU interleaved)
        var offset = ySize
        val uvSize = min(uSize, vSize)
        for (i in 0 until uvSize) {
            nv21[offset++] = vBuffer.get()
            nv21[offset++] = uBuffer.get()
        }
        
        val yuvImage = android.graphics.YuvImage(
            nv21,
            ImageFormat.NV21,
            width,
            height,
            null
        )
        val out = java.io.ByteArrayOutputStream()
        yuvImage.compressToJpeg(
            android.graphics.Rect(0, 0, width, height),
            100,
            out
        )
        val imageBytes = out.toByteArray()
        return android.graphics.BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
    }

    private fun analyzeImages() {
        if (capturedImages.isEmpty()) {
            Toast.makeText(this, getString(R.string.no_images_to_analyze), Toast.LENGTH_SHORT).show()
            return
        }

        progressOverlay.visibility = View.VISIBLE
        analyzeButton.isEnabled = false

        lifecycleScope.launch {
            val result = withContext(Dispatchers.Default) {
                // Mode rapide activé pour meilleures performances
                if (capturedImages.size == 1) {
                    analyzer.analyzeWater(capturedImages[0], fastMode = true)
                } else {
                    analyzer.analyzeMultipleSamples(capturedImages, fastMode = true)
                }
            }

            withContext(Dispatchers.Main) {
                displayResult(result)
                progressOverlay.visibility = View.GONE
                analyzeButton.isEnabled = true

                // Afficher le JSON dans les logs
                val jsonResult = result.toJson()
                android.util.Log.d("WaterQuality", "Résultat JSON: $jsonResult")
            }
        }
    }

    private fun displayResult(result: WaterQualityAnalyzer.QualityResult) {
        // Afficher la section résultats
        resultsSection.visibility = View.VISIBLE
        val instructionCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.instructionCard)
        instructionCard?.visibility = View.GONE

        // Qualité
        val qualityStringRes = when (result.quality) {
            WaterQualityAnalyzer.QualityLevel.Bonne -> R.string.quality_good
            WaterQualityAnalyzer.QualityLevel.Moyenne -> R.string.quality_average
            WaterQualityAnalyzer.QualityLevel.Mauvaise -> R.string.quality_poor
        }
        qualityText.text = getString(qualityStringRes)
        val qualityColor = when (result.quality) {
            WaterQualityAnalyzer.QualityLevel.Bonne -> "#4CAF50"
            WaterQualityAnalyzer.QualityLevel.Moyenne -> "#FF9800"
            WaterQualityAnalyzer.QualityLevel.Mauvaise -> "#F44336"
        }
        qualityText.setTextColor(android.graphics.Color.parseColor(qualityColor))
        qualityCard.setCardBackgroundColor(android.graphics.Color.parseColor(qualityColor + "20"))
        
        // Icône selon qualité
        val iconRes = when (result.quality) {
            WaterQualityAnalyzer.QualityLevel.Bonne -> android.R.drawable.ic_dialog_info
            WaterQualityAnalyzer.QualityLevel.Moyenne -> android.R.drawable.ic_dialog_alert
            WaterQualityAnalyzer.QualityLevel.Mauvaise -> android.R.drawable.ic_dialog_alert
        }
        qualityIcon.setImageResource(iconRes)
        qualityIcon.setColorFilter(android.graphics.Color.parseColor(qualityColor))

        confidenceText.text = getString(R.string.confidence, result.confidence)
        confidenceProgress.progress = result.confidence
        
        // Mettre à jour la couleur de la barre de progression
        val progressDrawable = confidenceProgress.progressDrawable.mutate()
        if (progressDrawable is android.graphics.drawable.LayerDrawable) {
            val progressItem = progressDrawable.findDrawableByLayerId(android.R.id.progress)
            if (progressItem is android.graphics.drawable.GradientDrawable) {
                progressItem.setColor(android.graphics.Color.parseColor(qualityColor))
            } else if (progressItem is android.graphics.drawable.ShapeDrawable) {
                progressItem.paint.color = android.graphics.Color.parseColor(qualityColor)
            }
        }
        confidenceProgress.progressDrawable = progressDrawable

        // Mesures avec format amélioré
        turbidityText.text = "${String.format("%.1f", result.turbidityEst)}%"
        hueShiftText.text = "${String.format("%.1f", result.hueShift)}%"
        opacityText.text = "${String.format("%.1f", result.opacityEst)}%"
        particlesText.text = "${String.format("%.1f", result.particleDensity)}%"

        // Histogramme (utiliser la dernière image)
        if (capturedImages.isNotEmpty()) {
            val histogram = ImageProcessor.generateColorHistogram(capturedImages.last())
            displayHistogram(histogram)
        }

        // Conseils
        adviceText.text = result.advice
    }

    private fun displayHistogram(histogram: Map<String, IntArray>) {
        val entries = mutableListOf<BarEntry>()
        val labels = mutableListOf<String>()

        // Échantillonner l'histogramme (prendre tous les 10 bins pour performance)
        val step = 10
        var index = 0
        for (i in 0 until 256 step step) {
            val rValue = histogram["red"]?.getOrNull(i) ?: 0
            val gValue = histogram["green"]?.getOrNull(i) ?: 0
            val bValue = histogram["blue"]?.getOrNull(i) ?: 0

            entries.add(BarEntry(index.toFloat(), (rValue + gValue + bValue).toFloat()))
            labels.add("$i")
            index++
        }

        val dataSet = BarDataSet(entries, "Couleurs")
        dataSet.color = android.graphics.Color.BLUE
        dataSet.setColors(
            android.graphics.Color.RED,
            android.graphics.Color.GREEN,
            android.graphics.Color.BLUE
        )

        val barData = BarData(dataSet)
        colorHistogram.data = barData
        colorHistogram.description.isEnabled = false
        colorHistogram.legend.isEnabled = false
        colorHistogram.xAxis.position = XAxis.XAxisPosition.BOTTOM
        colorHistogram.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        colorHistogram.axisLeft.axisMinimum = 0f
        colorHistogram.axisRight.isEnabled = false
        colorHistogram.invalidate()
    }

    private fun calibrateCamera() {
        Toast.makeText(
            this,
            "Placez une carte blanche ou un verre d'eau claire devant la caméra, puis capturez une photo",
            Toast.LENGTH_LONG
        ).show()

        val imageCapture = imageCapture ?: return

        imageCapture.takePicture(
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(imageProxy: ImageProxy) {
                    val bitmap = imageProxy.toBitmap()
                    imageProxy.close()

                    lifecycleScope.launch {
                        withContext(Dispatchers.Default) {
                            analyzer.calibrateWithReference(bitmap)
                        }
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                this@WaterQualityActivity,
                                getString(R.string.calibration_success),
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(
                        this@WaterQualityActivity,
                        getString(R.string.calibration_error, exception.message ?: ""),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    private fun updatePhotoCount() {
        photoCountText.text = getString(R.string.photo_count, capturedImages.size, maxPhotos)
        val instructionCard = findViewById<com.google.android.material.card.MaterialCardView>(R.id.instructionCard)
        if (capturedImages.size >= maxPhotos) {
            instructionText.text = getString(R.string.max_reached_analyze)
            instructionCard?.visibility = View.VISIBLE
        } else if (capturedImages.size > 0) {
            instructionText.text = getString(R.string.photo_captured, capturedImages.size, maxPhotos)
            instructionCard?.visibility = View.VISIBLE
        } else {
            instructionCard?.visibility = View.VISIBLE
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}

