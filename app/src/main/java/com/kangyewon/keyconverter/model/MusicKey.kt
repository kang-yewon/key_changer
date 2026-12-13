package com.kangyewon.keyconverter.model

import kotlin.math.atan2
import kotlin.math.roundToInt

enum class NotationMode {
    SHARP,
    FLAT
}

enum class KeySelectionTarget {
    SOURCE,
    TARGET
}

object KeyTransposer {
    const val NOTE_COUNT = 12
    const val SECTOR_DEGREES = 30f
    const val DEFAULT_SOURCE_INDEX = 0 // C
    const val DEFAULT_TARGET_INDEX = 7 // G

    private val SHARP_LABELS = listOf(
        "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"
    )

    private val FLAT_LABELS = listOf(
        "C", "Db", "D", "Eb", "E", "F", "Gb", "G", "Ab", "A", "Bb", "B"
    )

    fun normalizeIndex(index: Int): Int {
        return ((index % NOTE_COUNT) + NOTE_COUNT) % NOTE_COUNT
    }

    fun labelFor(index: Int, notation: NotationMode): String {
        val normalized = normalizeIndex(index)
        return when (notation) {
            NotationMode.SHARP -> SHARP_LABELS[normalized]
            NotationMode.FLAT -> FLAT_LABELS[normalized]
        }
    }

    fun calculateDifference(sourceIndex: Int, targetIndex: Int): Int {
        return normalizeIndex(targetIndex - sourceIndex)
    }

    fun calculateRotationAngle(sourceIndex: Int, targetIndex: Int): Float {
        return calculateDifference(sourceIndex, targetIndex) * SECTOR_DEGREES
    }

    fun normalizeAngle(degrees: Float): Float {
        return ((degrees % 360f) + 360f) % 360f
    }

    fun normalizeAngleDelta(deltaDegrees: Float): Float {
        var d = deltaDegrees % 360f
        if (d > 180f) d -= 360f
        if (d < -180f) d += 360f
        return d
    }

    fun snapAngleToSector(degrees: Float): Int {
        val normalized = normalizeAngle(degrees)
        return normalizeIndex((normalized / SECTOR_DEGREES).roundToInt())
    }

    /**
     * Sector 0 (C) is centered at -90 degrees (12 o'clock) and spans [-105, -75].
     */
    fun sectorStartDegrees(noteIndex: Int, rotationDegrees: Float = 0f): Float {
        return -105f + normalizeIndex(noteIndex) * SECTOR_DEGREES + rotationDegrees
    }

    /**
     * Center angle in degrees for a given note index with optional wheel rotation.
     */
    fun sectorCenterDegrees(noteIndex: Int, rotationDegrees: Float = 0f): Double {
        return -90.0 + normalizeIndex(noteIndex) * SECTOR_DEGREES.toDouble() + rotationDegrees.toDouble()
    }

    /**
     * Maps a touch offset (dx, dy) from the wheel center to a note index (0..11).
     * Positive x is right (0 deg), positive y is down (90 deg), -90 deg is 12 o'clock (C).
     */
    fun noteIndexFromTouch(dx: Float, dy: Float): Int {
        val rawDegrees = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble()))
        val shifted = ((rawDegrees + 105.0) % 360.0 + 360.0) % 360.0
        return (shifted / SECTOR_DEGREES.toDouble()).toInt() % NOTE_COUNT
    }
}
