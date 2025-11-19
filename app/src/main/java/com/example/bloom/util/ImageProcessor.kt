package com.example.bloom.util

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.*

/**
 * Utilitaire pour le prétraitement et l'analyse d'images d'eau
 * Traite les images localement sans envoi de données
 */
object ImageProcessor {

    /**
     * Représente une région d'intérêt (ROI) pour recadrer l'image
     */
    data class ROI(
        val x: Int,
        val y: Int,
        val width: Int,
        val height: Int
    )

    /**
     * Recadre l'image pour extraire la région d'intérêt (verre/bouteille)
     * Par défaut, prend le centre de l'image (80% de la taille)
     */
    fun extractROI(bitmap: Bitmap, roi: ROI? = null): Bitmap {
        val actualROI = roi ?: run {
            val centerX = bitmap.width / 2
            val centerY = bitmap.height / 2
            val roiWidth = (bitmap.width * 0.8).toInt()
            val roiHeight = (bitmap.height * 0.8).toInt()
            ROI(
                x = max(0, centerX - roiWidth / 2),
                y = max(0, centerY - roiHeight / 2),
                width = min(roiWidth, bitmap.width),
                height = min(roiHeight, bitmap.height)
            )
        }

        return Bitmap.createBitmap(
            bitmap,
            actualROI.x,
            actualROI.y,
            actualROI.width,
            actualROI.height
        )
    }

    /**
     * Applique une correction de balance des blancs simple
     * Utilise la méthode Grey World Algorithm
     */
    fun correctWhiteBalance(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // Calculer les moyennes des canaux RGB
        var sumR = 0.0
        var sumG = 0.0
        var sumB = 0.0
        var count = 0

        for (i in pixels.indices step 10) { // Échantillonnage pour performance
            val pixel = pixels[i]
            sumR += Color.red(pixel)
            sumG += Color.green(pixel)
            sumB += Color.blue(pixel)
            count++
        }

        val avgR = sumR / count
        val avgG = sumG / count
        val avgB = sumB / count
        val avgGray = (avgR + avgG + avgB) / 3.0

        // Facteurs de correction
        val factorR = avgGray / avgR
        val factorG = avgGray / avgG
        val factorB = avgGray / avgB

        // Appliquer la correction
        val correctedPixels = IntArray(pixels.size)
        for (i in pixels.indices) {
            val pixel = pixels[i]
            val r = (Color.red(pixel) * factorR).coerceIn(0.0, 255.0).toInt()
            val g = (Color.green(pixel) * factorG).coerceIn(0.0, 255.0).toInt()
            val b = (Color.blue(pixel) * factorB).coerceIn(0.0, 255.0).toInt()
            correctedPixels[i] = Color.rgb(r, g, b)
        }

        val correctedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        correctedBitmap.setPixels(correctedPixels, 0, width, 0, 0, width, height)
        return correctedBitmap
    }

    /**
     * Applique un flou gaussien léger pour réduire le bruit
     * Implémentation simple avec noyau 3x3
     */
    fun applyGaussianBlur(bitmap: Bitmap, radius: Int = 1): Bitmap {
        if (radius <= 0) return bitmap

        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        val blurredPixels = IntArray(pixels.size)

        // Noyau gaussien 3x3 simplifié
        val kernel = arrayOf(
            floatArrayOf(0.0625f, 0.125f, 0.0625f),
            floatArrayOf(0.125f, 0.25f, 0.125f),
            floatArrayOf(0.0625f, 0.125f, 0.0625f)
        )

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                var sumR = 0f
                var sumG = 0f
                var sumB = 0f

                for (ky in -1..1) {
                    for (kx in -1..1) {
                        val idx = (y + ky) * width + (x + kx)
                        val pixel = pixels[idx]
                        val weight = kernel[ky + 1][kx + 1]
                        sumR += Color.red(pixel) * weight
                        sumG += Color.green(pixel) * weight
                        sumB += Color.blue(pixel) * weight
                    }
                }

                blurredPixels[y * width + x] = Color.rgb(
                    sumR.toInt().coerceIn(0, 255),
                    sumG.toInt().coerceIn(0, 255),
                    sumB.toInt().coerceIn(0, 255)
                )
            }
        }

        // Copier les bords
        for (y in 0 until height) {
            for (x in 0 until width) {
                if (y == 0 || y == height - 1 || x == 0 || x == width - 1) {
                    blurredPixels[y * width + x] = pixels[y * width + x]
                }
            }
        }

        val blurredBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        blurredBitmap.setPixels(blurredPixels, 0, width, 0, 0, width, height)
        return blurredBitmap
    }

    /**
     * Convertit RGB en espace de couleur LAB
     */
    fun rgbToLab(r: Int, g: Int, b: Int): Triple<Double, Double, Double> {
        // Normaliser RGB
        var rNorm = r / 255.0
        var gNorm = g / 255.0
        var bNorm = b / 255.0

        // Conversion vers XYZ
        rNorm = if (rNorm > 0.04045) {
            ((rNorm + 0.055) / 1.055).pow(2.4)
        } else {
            rNorm / 12.92
        }
        gNorm = if (gNorm > 0.04045) {
            ((gNorm + 0.055) / 1.055).pow(2.4)
        } else {
            gNorm / 12.92
        }
        bNorm = if (bNorm > 0.04045) {
            ((bNorm + 0.055) / 1.055).pow(2.4)
        } else {
            bNorm / 12.92
        }

        rNorm *= 100.0
        gNorm *= 100.0
        bNorm *= 100.0

        val x = rNorm * 0.4124 + gNorm * 0.3576 + bNorm * 0.1805
        val y = rNorm * 0.2126 + gNorm * 0.7152 + bNorm * 0.0722
        val z = rNorm * 0.0193 + gNorm * 0.1192 + bNorm * 0.9505

        // Conversion vers LAB
        val xn = x / 95.047
        val yn = y / 100.0
        val zn = z / 108.883

        val fx = if (xn > 0.008856) xn.pow(1.0 / 3.0) else (7.787 * xn + 16.0 / 116.0)
        val fy = if (yn > 0.008856) yn.pow(1.0 / 3.0) else (7.787 * yn + 16.0 / 116.0)
        val fz = if (zn > 0.008856) zn.pow(1.0 / 3.0) else (7.787 * zn + 16.0 / 116.0)

        val l = 116 * fy - 16
        val a = 500 * (fx - fy)
        val b = 200 * (fy - fz)

        return Triple(l, a, b)
    }

    /**
     * Convertit RGB en HSV
     */
    fun rgbToHsv(r: Int, g: Int, b: Int): Triple<Float, Float, Float> {
        val rNorm = r / 255f
        val gNorm = g / 255f
        val bNorm = b / 255f

        val max = maxOf(rNorm, gNorm, bNorm)
        val min = minOf(rNorm, gNorm, bNorm)
        val delta = max - min

        val h = when {
            delta == 0f -> 0f
            max == rNorm -> ((gNorm - bNorm) / delta) % 6f
            max == gNorm -> (bNorm - rNorm) / delta + 2f
            else -> (rNorm - gNorm) / delta + 4f
        } * 60f

        val s = if (max == 0f) 0f else delta / max
        val v = max

        return Triple(
            if (h < 0) h + 360f else h,
            s,
            v
        )
    }

    /**
     * Calcule la variance locale de luminosité pour estimer la turbidité (optimisé)
     * Plus la variance est élevée, plus l'eau est turbide
     */
    fun estimateTurbidity(bitmap: Bitmap): Double {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // Échantillonnage pour performance (1 pixel sur 4)
        val step = 4
        val luminances = mutableListOf<Float>()
        
        for (y in 0 until height step step) {
            for (x in 0 until width step step) {
                val idx = y * width + x
                if (idx < pixels.size) {
                    val pixel = pixels[idx]
                    val r = Color.red(pixel)
                    val g = Color.green(pixel)
                    val b = Color.blue(pixel)
                    luminances.add(0.299f * r + 0.587f * g + 0.114f * b)
                }
            }
        }

        if (luminances.isEmpty()) return 0.0

        // Calculer la variance globale (plus rapide que variance locale)
        val mean = luminances.average().toFloat()
        val variance = luminances.map { (it - mean).pow(2) }.average().toFloat()

        // Retourner la variance normalisée (0-100)
        return (variance / 100.0).coerceIn(0.0, 100.0)
    }

    /**
     * Détecte le décalage de teinte (hue shift) pour identifier les couleurs anormales
     * Retourne un angle de décalage en degrés (0-180)
     */
    fun detectHueShift(bitmap: Bitmap): Double {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val hues = mutableListOf<Float>()
        for (i in pixels.indices step 5) { // Échantillonnage
            val pixel = pixels[i]
            val (h, _, _) = rgbToHsv(Color.red(pixel), Color.green(pixel), Color.blue(pixel))
            hues.add(h)
        }

        // Calculer la moyenne des teintes
        val avgHue = hues.average().toFloat()

        // Eau claire devrait être autour de 180-240 (bleu/cyan)
        // Eau jaunâtre/verdâtre sera autour de 60-120 (jaune/vert)
        val referenceHue = 210f // Bleu-cyan de référence
        val shift = abs(avgHue - referenceHue)

        // Normaliser entre 0-100
        return (min(shift, 180f) / 180f * 100.0).coerceIn(0.0, 100.0)
    }

    /**
     * Calcule l'opacité estimée basée sur la valeur V (HSV)
     * Plus V est bas, plus l'eau est opaque
     */
    fun estimateOpacity(bitmap: Bitmap): Double {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val values = mutableListOf<Float>()
        for (i in pixels.indices step 10) { // Échantillonnage
            val pixel = pixels[i]
            val (_, _, v) = rgbToHsv(Color.red(pixel), Color.green(pixel), Color.blue(pixel))
            values.add(v)
        }

        val avgValue = values.average().toFloat()
        // Inverser : plus V est bas, plus l'opacité est élevée
        return ((1.0 - avgValue) * 100.0).coerceIn(0.0, 100.0)
    }

    /**
     * Détecte les particules via détection de contours simplifiée (optimisé)
     * Compte les variations importantes de luminosité
     */
    fun detectParticles(bitmap: Bitmap): Double {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        var edgeCount = 0
        val threshold = 30 // Seuil de détection de contour
        
        // Échantillonnage pour performance (1 pixel sur 3)
        val step = 3

        for (y in 1 until height - 1 step step) {
            for (x in 1 until width - 1 step step) {
                val center = pixels[y * width + x]
                val centerLum = 0.299f * Color.red(center) + 0.587f * Color.green(center) + 0.114f * Color.blue(center)

                val rightIdx = y * width + min(x + 1, width - 1)
                val right = pixels[rightIdx]
                val rightLum = 0.299f * Color.red(right) + 0.587f * Color.green(right) + 0.114f * Color.blue(right)

                val bottomIdx = min(y + 1, height - 1) * width + x
                val bottom = pixels[bottomIdx]
                val bottomLum = 0.299f * Color.red(bottom) + 0.587f * Color.green(bottom) + 0.114f * Color.blue(bottom)

                if (abs(centerLum - rightLum) > threshold || abs(centerLum - bottomLum) > threshold) {
                    edgeCount++
                }
            }
        }

        // Normaliser par rapport au nombre de pixels échantillonnés
        val sampledPixels = ((width - 2) / step) * ((height - 2) / step)
        return if (sampledPixels > 0) {
            (edgeCount.toDouble() / sampledPixels * 100.0).coerceIn(0.0, 100.0)
        } else {
            0.0
        }
    }

    /**
     * Génère un histogramme de couleur simple pour visualisation
     */
    fun generateColorHistogram(bitmap: Bitmap): Map<String, IntArray> {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val rHist = IntArray(256)
        val gHist = IntArray(256)
        val bHist = IntArray(256)

        for (pixel in pixels) {
            rHist[Color.red(pixel)]++
            gHist[Color.green(pixel)]++
            bHist[Color.blue(pixel)]++
        }

        return mapOf(
            "red" to rHist,
            "green" to gHist,
            "blue" to bHist
        )
    }

    /**
     * Redimensionne l'image pour optimiser les performances
     * Garde le ratio d'aspect
     */
    fun resizeForProcessing(bitmap: Bitmap, maxSize: Int = 512): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        
        if (width <= maxSize && height <= maxSize) {
            return bitmap
        }
        
        val ratio = min(maxSize.toFloat() / width, maxSize.toFloat() / height)
        val newWidth = (width * ratio).toInt()
        val newHeight = (height * ratio).toInt()
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Prétraitement complet de l'image (optimisé)
     */
    fun preprocessImage(bitmap: Bitmap, roi: ROI? = null, fastMode: Boolean = true): Bitmap {
        // Redimensionner d'abord pour améliorer les performances
        var processed = resizeForProcessing(bitmap, maxSize = 512)
        processed = extractROI(processed, roi)
        
        if (!fastMode) {
            processed = correctWhiteBalance(processed)
            processed = applyGaussianBlur(processed, radius = 1)
        } else {
            // Mode rapide : correction balance des blancs simplifiée
            processed = correctWhiteBalanceFast(processed)
        }
        
        return processed
    }

    /**
     * Correction de balance des blancs rapide (version simplifiée)
     */
    private fun correctWhiteBalanceFast(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        // Échantillonnage pour performance (1 pixel sur 20)
        var sumR = 0.0
        var sumG = 0.0
        var sumB = 0.0
        var count = 0

        for (i in pixels.indices step 20) {
            val pixel = pixels[i]
            sumR += Color.red(pixel)
            sumG += Color.green(pixel)
            sumB += Color.blue(pixel)
            count++
        }

        if (count == 0) return bitmap

        val avgR = sumR / count
        val avgG = sumG / count
        val avgB = sumB / count
        val avgGray = (avgR + avgG + avgB) / 3.0

        // Facteurs de correction
        val factorR = (avgGray / avgR).coerceIn(0.5, 2.0)
        val factorG = (avgGray / avgG).coerceIn(0.5, 2.0)
        val factorB = (avgGray / avgB).coerceIn(0.5, 2.0)

        // Appliquer la correction (échantillonnage pour performance)
        val correctedPixels = IntArray(pixels.size)
        for (i in pixels.indices) {
            val pixel = pixels[i]
            val r = (Color.red(pixel) * factorR).coerceIn(0.0, 255.0).toInt()
            val g = (Color.green(pixel) * factorG).coerceIn(0.0, 255.0).toInt()
            val b = (Color.blue(pixel) * factorB).coerceIn(0.0, 255.0).toInt()
            correctedPixels[i] = Color.rgb(r, g, b)
        }

        val correctedBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        correctedBitmap.setPixels(correctedPixels, 0, width, 0, 0, width, height)
        return correctedBitmap
    }
}

