package com.example.bloom.util

import android.graphics.Bitmap
import org.json.JSONObject
import kotlin.math.*

/**
 * Analyseur de qualité d'eau qui combine plusieurs mesures heuristiques
 * pour classifier l'eau en 3 niveaux : Bonne / Moyenne / Mauvaise
 */
class WaterQualityAnalyzer {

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
        return when (quality) {
            QualityLevel.Bonne -> {
                "L'eau semble de bonne qualité visuellement. " +
                "Cependant, cette estimation ne remplace pas une analyse de laboratoire. " +
                "En cas de doute, faites analyser l'eau par un professionnel."
            }
            QualityLevel.Moyenne -> {
                val issues = mutableListOf<String>()
                if (turbidity > 30) issues.add("turbidité modérée")
                if (hueShift > 30) issues.add("couleur anormale")
                if (opacity > 30) issues.add("opacité élevée")
                
                "L'eau présente des signes de qualité moyenne. " +
                "Détecté: ${issues.joinToString(", ")}. " +
                "Il est recommandé de filtrer l'eau avant consommation. " +
                "Consultez un professionnel pour une analyse complète."
            }
            QualityLevel.Mauvaise -> {
                "⚠️ ATTENTION : L'eau présente des signes visuels de mauvaise qualité. " +
                "Ne buvez PAS cette eau sans traitement préalable. " +
                "Filtrez, bouillez ou utilisez un système de purification. " +
                "Consultez immédiatement un professionnel pour une analyse de laboratoire."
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

