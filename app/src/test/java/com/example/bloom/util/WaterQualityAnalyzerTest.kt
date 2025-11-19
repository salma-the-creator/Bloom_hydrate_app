package com.example.bloom.util

import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.*
import org.junit.Test

class WaterQualityAnalyzerTest {

    @Test
    fun testAnalyzeWater() {
        val analyzer = WaterQualityAnalyzer()
        
        // Créer une bitmap de test (eau claire)
        val bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.argb(255, 200, 220, 255))

        val result = analyzer.analyzeWater(bitmap)

        assertNotNull(result)
        assertTrue(result.quality in WaterQualityAnalyzer.QualityLevel.values())
        assertTrue(result.confidence >= 0 && result.confidence <= 100)
        assertTrue(result.turbidityEst >= 0.0 && result.turbidityEst <= 100.0)
        assertTrue(result.hueShift >= 0.0 && result.hueShift <= 100.0)
        assertTrue(result.opacityEst >= 0.0 && result.opacityEst <= 100.0)
        assertTrue(result.advice.isNotEmpty())
    }

    @Test
    fun testAnalyzeMultipleSamples() {
        val analyzer = WaterQualityAnalyzer()
        
        val bitmaps = listOf(
            Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.argb(255, 200, 220, 255))
            },
            Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.argb(255, 210, 230, 250))
            },
            Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888).apply {
                eraseColor(Color.argb(255, 190, 210, 240))
            }
        )

        val result = analyzer.analyzeMultipleSamples(bitmaps)

        assertNotNull(result)
        assertTrue(result.quality in WaterQualityAnalyzer.QualityLevel.values())
        assertTrue(result.confidence >= 0 && result.confidence <= 100)
    }

    @Test(expected = IllegalArgumentException::class)
    fun testAnalyzeMultipleSamplesEmpty() {
        val analyzer = WaterQualityAnalyzer()
        analyzer.analyzeMultipleSamples(emptyList())
    }

    @Test
    fun testQualityResultToJson() {
        val result = WaterQualityAnalyzer.QualityResult(
            quality = WaterQualityAnalyzer.QualityLevel.Bonne,
            confidence = 85,
            turbidityEst = 15.5,
            hueShift = 10.2,
            opacityEst = 8.3,
            particleDensity = 12.1,
            advice = "Test advice"
        )

        val json = result.toJson()

        assertEquals("Bonne", json.getString("quality"))
        assertEquals(85, json.getInt("confidence"))
        assertEquals(15.5, json.getDouble("turbidity_est"), 0.1)
        assertEquals(10.2, json.getDouble("hue_shift"), 0.1)
        assertEquals(8.3, json.getDouble("opacity_est"), 0.1)
        assertEquals(12.1, json.getDouble("particle_density"), 0.1)
        assertEquals("Test advice", json.getString("advice"))
    }

    @Test
    fun testCalibrateWithReference() {
        val analyzer = WaterQualityAnalyzer()
        
        // Carte blanche de référence
        val referenceBitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888)
        referenceBitmap.eraseColor(Color.WHITE)

        // Ne devrait pas lever d'exception
        analyzer.calibrateWithReference(referenceBitmap)
    }
}

