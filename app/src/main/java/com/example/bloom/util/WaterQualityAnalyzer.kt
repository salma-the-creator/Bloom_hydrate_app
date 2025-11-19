package com.example.bloom.util

import android.content.Context
import android.graphics.Bitmap
import org.json.JSONObject
import kotlin.math.*

/**
 * Analyseur de qualité d'eau qui combine plusieurs mesures heuristiques
 * pour classifier l'eau en 3 niveaux : Bonne / Moyenne / Mauvaise
 */
class WaterQualityAnalyzer(private val context: Context? = null) {

    /**
     * Résultat de l'analyse de qualité d'eau
     */
    data class QualityResult(
        val quality: QualityLevel,
        val confidence: Int, // 0-100
        val turbidityEst: Double, // 0-100
        val hueShift: Double, // 0-100
        val opacityEst: Double, // 0-100
        val particleDensity: Double, // 0-100
        val advice: String
    ) {
        fun toJson(): JSONObject {
            return JSONObject().apply {
                put("quality", quality.name)
                put("confidence", confidence)
                put("turbidity_est", turbidityEst)
                put("hue_shift", hueShift)
                put("opacity_est", opacityEst)
                put("particle_density", particleDensity)
                put("advice", advice)
            }
        }
    }

    enum class QualityLevel {
        Bonne, Moyenne, Mauvaise
    }

    /**
     * Analyse une image d'eau et retourne le résultat
     */
    fun analyzeWater(bitmap: Bitmap, fastMode: Boolean = true): QualityResult {
        // Prétraitement (mode rapide par défaut)
        val processed = ImageProcessor.preprocessImage(bitmap, fastMode = fastMode)

        // Mesures heuristiques
        val turbidity = ImageProcessor.estimateTurbidity(processed)
        val hueShift = ImageProcessor.detectHueShift(processed)
        val opacity = ImageProcessor.estimateOpacity(processed)
        val particles = ImageProcessor.detectParticles(processed)

        // Classification basée sur des seuils
        val (quality, confidence) = classifyQuality(turbidity, hueShift, opacity, particles)

        // Générer conseil
        val advice = generateAdvice(quality, turbidity, hueShift, opacity)

        return QualityResult(
            quality = quality,
            confidence = confidence,
            turbidityEst = turbidity,
            hueShift = hueShift,
            opacityEst = opacity,
            particleDensity = particles,
            advice = advice
        )
    }

    /**
     * Analyse plusieurs images et retourne la moyenne
     */
    fun analyzeMultipleSamples(bitmaps: List<Bitmap>, fastMode: Boolean = true): QualityResult {
        if (bitmaps.isEmpty()) {
            throw IllegalArgumentException("Au moins une image est requise")
        }

        val results = bitmaps.map { analyzeWater(it, fastMode) }

        // Moyenne des mesures
        val avgTurbidity = results.map { it.turbidityEst }.average()
        val avgHueShift = results.map { it.hueShift }.average()
        val avgOpacity = results.map { it.opacityEst }.average()
        val avgParticles = results.map { it.particleDensity }.average()

        // Classification finale
        val (quality, confidence) = classifyQuality(avgTurbidity, avgHueShift, avgOpacity, avgParticles)

        // Calculer la confiance moyenne pondérée
        val avgConfidence = results.map { it.confidence }.average().toInt()

        val advice = generateAdvice(quality, avgTurbidity, avgHueShift, avgOpacity)

        return QualityResult(
            quality = quality,
            confidence = avgConfidence,
            turbidityEst = avgTurbidity,
            hueShift = avgHueShift,
            opacityEst = avgOpacity,
            particleDensity = avgParticles,
            advice = advice
        )
    }

    /**
     * Classifie la qualité de l'eau basée sur les mesures
     * Seuils ajustables selon calibration
     */
    private fun classifyQuality(
        turbidity: Double,
        hueShift: Double,
        opacity: Double,
        particles: Double
    ): Pair<QualityLevel, Int> {
        // Score composite (0-100, plus bas = meilleur)
        val compositeScore = (
            turbidity * 0.3 +
            hueShift * 0.25 +
            opacity * 0.25 +
            particles * 0.2
        )

        val quality = when {
            compositeScore < 25 -> QualityLevel.Bonne
            compositeScore < 50 -> QualityLevel.Moyenne
            else -> QualityLevel.Mauvaise
        }

        // Calculer la confiance basée sur la cohérence des mesures
        val variance = calculateVariance(listOf(turbidity, hueShift, opacity, particles))
        val confidence = (100 - (variance * 2).coerceIn(0.0, 50.0)).toInt()

        return Pair(quality, confidence)
    }

    /**
     * Calcule la variance d'une liste de valeurs
     */
    private fun calculateVariance(values: List<Double>): Double {
        val mean = values.average()
        val variance = values.map { (it - mean).pow(2) }.average()
        return sqrt(variance)
    }

    /**
     * Génère un conseil basé sur la qualité détectée
     */
    private fun generateAdvice(
        quality: QualityLevel,
        turbidity: Double,
        hueShift: Double,
        opacity: Double
    ): String {
        val ctx = context
        return if (ctx != null) {
            // Utiliser les ressources de traduction
            when (quality) {
                QualityLevel.Bonne -> ctx.getString(com.example.bloom.R.string.advice_good)
                QualityLevel.Moyenne -> {
                    val issues = mutableListOf<String>()
                    if (turbidity > 30) issues.add(ctx.getString(com.example.bloom.R.string.turbidity_moderate))
                    if (hueShift > 30) issues.add(ctx.getString(com.example.bloom.R.string.abnormal_color))
                    if (opacity > 30) issues.add(ctx.getString(com.example.bloom.R.string.high_opacity))
                    
                    ctx.getString(com.example.bloom.R.string.advice_average, issues.joinToString(", "))
                }
                QualityLevel.Mauvaise -> ctx.getString(com.example.bloom.R.string.advice_poor)
            }
        } else {
            // Fallback en anglais si pas de Context
            when (quality) {
                QualityLevel.Bonne -> {
                    "The water appears to be of good visual quality. " +
                    "However, this estimation does not replace a professional laboratory analysis. " +
                    "If in doubt, have the water analyzed by a professional."
                }
                QualityLevel.Moyenne -> {
                    val issues = mutableListOf<String>()
                    if (turbidity > 30) issues.add("moderate turbidity")
                    if (hueShift > 30) issues.add("abnormal color")
                    if (opacity > 30) issues.add("high opacity")
                    
                    "The water shows signs of average quality. " +
                    "Detected: ${issues.joinToString(", ")}. " +
                    "It is recommended to filter the water before consumption. " +
                    "Consult a professional for a complete analysis."
                }
                QualityLevel.Mauvaise -> {
                    "⚠️ WARNING: The water shows visual signs of poor quality. " +
                    "Do NOT drink this water without prior treatment. " +
                    "Filter, boil or use a purification system. " +
                    "Consult a professional immediately for a laboratory analysis."
                }
            }
        }
    }

    /**
     * Calibration : ajuste les seuils basés sur une image de référence
     * (carte blanche ou verre d'eau claire)
     */
    fun calibrateWithReference(referenceBitmap: Bitmap) {
        val processed = ImageProcessor.preprocessImage(referenceBitmap)
        val referenceTurbidity = ImageProcessor.estimateTurbidity(processed)
        val referenceHueShift = ImageProcessor.detectHueShift(processed)
        val referenceOpacity = ImageProcessor.estimateOpacity(processed)

        // Stocker les valeurs de référence pour ajuster les seuils
        // (implémentation simplifiée - pourrait être sauvegardée dans SharedPreferences)
        calibrationOffset = CalibrationOffset(
            turbidityOffset = referenceTurbidity,
            hueShiftOffset = referenceHueShift,
            opacityOffset = referenceOpacity
        )
    }

    private data class CalibrationOffset(
        val turbidityOffset: Double,
        val hueShiftOffset: Double,
        val opacityOffset: Double
    )

    private var calibrationOffset: CalibrationOffset? = null

    /**
     * Applique les offsets de calibration aux mesures
     */
    private fun applyCalibration(
        turbidity: Double,
        hueShift: Double,
        opacity: Double
    ): Triple<Double, Double, Double> {
        val offset = calibrationOffset ?: return Triple(turbidity, hueShift, opacity)
        return Triple(
            max(0.0, turbidity - offset.turbidityOffset),
            max(0.0, hueShift - offset.hueShiftOffset),
            max(0.0, opacity - offset.opacityOffset)
        )
    }
}

