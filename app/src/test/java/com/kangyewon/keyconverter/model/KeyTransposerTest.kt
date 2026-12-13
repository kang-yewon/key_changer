package com.kangyewon.keyconverter.model

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class KeyTransposerTest {

    @Test
    fun calculateDifference_andRotationAngle_matchesSpecExamples() {
        // C (0) -> G (7) => diff = 7, angle = 210
        assertEquals(7, KeyTransposer.calculateDifference(0, 7))
        assertEquals(210f, KeyTransposer.calculateRotationAngle(0, 7), 0.001f)

        // G (7) -> C (0) => diff = 5, angle = 150
        assertEquals(5, KeyTransposer.calculateDifference(7, 0))
        assertEquals(150f, KeyTransposer.calculateRotationAngle(7, 0), 0.001f)

        // Same key => diff = 0, angle = 0
        assertEquals(0, KeyTransposer.calculateDifference(4, 4))
        assertEquals(0f, KeyTransposer.calculateRotationAngle(4, 4), 0.001f)

        // B (11) -> C (0) => diff = 1, angle = 30
        assertEquals(1, KeyTransposer.calculateDifference(11, 0))
        assertEquals(30f, KeyTransposer.calculateRotationAngle(11, 0), 0.001f)

        // C (0) -> B (11) => diff = 11, angle = 330
        assertEquals(11, KeyTransposer.calculateDifference(0, 11))
        assertEquals(330f, KeyTransposer.calculateRotationAngle(0, 11), 0.001f)
    }

    @Test
    fun labelFor_sharpAndFlat_matchesSpecTable() {
        val expectedSharps = listOf("C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B")
        val expectedFlats = listOf("C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B")

        for (i in 0 until 12) {
            assertEquals(expectedSharps[i], KeyTransposer.labelFor(i, NotationMode.SHARP))
            assertEquals(expectedFlats[i], KeyTransposer.labelFor(i, NotationMode.FLAT))
        }
    }

    @Test
    fun noteIndexFromTouch_allTwelveSectorCenters_mapAccurately() {
        for (i in 0 until 12) {
            val angleRad = Math.toRadians(KeyTransposer.sectorCenterDegrees(i, 0f))
            val dx = (100.0 * cos(angleRad)).toFloat()
            val dy = (100.0 * sin(angleRad)).toFloat()
            assertEquals(i, KeyTransposer.noteIndexFromTouch(dx, dy))
        }
    }

    @Test
    fun normalizeAngleDelta_andSnapAngleToSector_handleWrapAround() {
        assertEquals(20f, KeyTransposer.normalizeAngleDelta(-340f), 0.001f)
        assertEquals(-20f, KeyTransposer.normalizeAngleDelta(340f), 0.001f)
        assertEquals(7, KeyTransposer.snapAngleToSector(208f))
        assertEquals(0, KeyTransposer.snapAngleToSector(355f))
        assertEquals(11, KeyTransposer.snapAngleToSector(-25f))
    }
}
