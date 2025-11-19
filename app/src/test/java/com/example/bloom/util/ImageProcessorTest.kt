package com.example.bloom.util

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class ImageProcessorTest {

    @Test
    fun testExtractROI() {
        // Créer une bitmap de test 100x100
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)

        val roi = ImageProcessor.ROI(10, 10, 50, 50)
        val cropped = ImageProcessor.extractROI(bitmap, roi)

        assertEquals(50, cropped.width)
        assertEquals(50, cropped.height)
    }

    @Test
    fun testExtractROIDefault() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        val cropped = ImageProcessor.extractROI(bitmap)

        // ROI par défaut devrait être 80% de la taille originale
        assertTrue(cropped.width <= 80)
        assertTrue(cropped.height <= 80)
    }

    @Test
    fun testRgbToHsv() {
        // Test avec couleur rouge
        val (h, s, v) = ImageProcessor.rgbToHsv(255, 0, 0)
        
        assertTrue(h >= 0f && h <= 360f)
        assertTrue(s >= 0f && s <= 1f)
        assertTrue(v >= 0f && v <= 1f)
    }

    @Test
    fun testRgbToLab() {
        // Test avec couleur blanche
        val (l, a, b) = ImageProcessor.rgbToLab(255, 255, 255)
        
        assertTrue(l >= 0.0 && l <= 100.0)
        assertTrue(a >= -128.0 && a <= 127.0)
        assertTrue(b >= -128.0 && b <= 127.0)
    }

    @Test
    fun testEstimateTurbidity() {
        // Créer une bitmap uniforme (eau claire)
        val clearWater = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        clearWater.eraseColor(Color.argb(255, 200, 220, 255))

        val turbidity = ImageProcessor.estimateTurbidity(clearWater)
        
        assertTrue(turbidity >= 0.0 && turbidity <= 100.0)
        // Eau claire devrait avoir une turbidité faible
        assertTrue(turbidity < 50.0)
    }

    @Test
    fun testDetectHueShift() {
        // Créer une bitmap bleue (eau claire normale)
        val blueWater = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        blueWater.eraseColor(Color.BLUE)

        val hueShift = ImageProcessor.detectHueShift(blueWater)
        
        assertTrue(hueShift >= 0.0 && hueShift <= 100.0)
    }

    @Test
    fun testEstimateOpacity() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)

        val opacity = ImageProcessor.estimateOpacity(bitmap)
        
        assertTrue(opacity >= 0.0 && opacity <= 100.0)
    }

    @Test
    fun testDetectParticles() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)

        val particles = ImageProcessor.detectParticles(bitmap)
        
        assertTrue(particles >= 0.0 && particles <= 100.0)
    }

    @Test
    fun testGenerateColorHistogram() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.RED)

        val histogram = ImageProcessor.generateColorHistogram(bitmap)
        
        assertNotNull(histogram["red"])
        assertNotNull(histogram["green"])
        assertNotNull(histogram["blue"])
        assertEquals(256, histogram["red"]!!.size)
    }

    @Test
    fun testPreprocessImage() {
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)

        val processed = ImageProcessor.preprocessImage(bitmap)
        
        assertNotNull(processed)
        assertNotEquals(bitmap, processed)
    }
}

