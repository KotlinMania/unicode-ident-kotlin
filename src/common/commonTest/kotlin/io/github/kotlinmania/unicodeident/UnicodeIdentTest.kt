// port-lint: tests tests/compare.rs
package io.github.kotlinmania.unicodeident

import io.github.kotlinmania.rustlang.core.char.RustChar
import io.github.kotlinmania.unicodeident.tables.UNICODE_VERSION
import io.github.kotlinmania.unicodeident.tests.tables.byName
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UnicodeIdentTest {
    private fun rustChar(ch: Char): RustChar = RustChar.fromU32Unchecked(ch.code.toUInt())

    private fun rustChar(cp: Int): RustChar = RustChar.fromU32Unchecked(cp.toUInt())

    // Sanity checks over ASCII: verify that ASCII letters, digits, and
    // underscore behave according to Unicode Standard Annex #31.

    @Test
    fun asciiLettersAreXidStart() {
        for (ch in 'A'..'Z') assertTrue(isXidStart(rustChar(ch)), "Expected $ch to be XID_Start")
        for (ch in 'a'..'z') assertTrue(isXidStart(rustChar(ch)), "Expected $ch to be XID_Start")
    }

    @Test
    fun asciiLettersAreXidContinue() {
        for (ch in 'A'..'Z') assertTrue(isXidContinue(rustChar(ch)), "Expected $ch to be XID_Continue")
        for (ch in 'a'..'z') assertTrue(isXidContinue(rustChar(ch)), "Expected $ch to be XID_Continue")
    }

    @Test
    fun asciiDigitsAreNotXidStart() {
        for (ch in '0'..'9') assertFalse(isXidStart(rustChar(ch)), "Expected $ch to not be XID_Start")
    }

    @Test
    fun asciiDigitsAreXidContinue() {
        for (ch in '0'..'9') assertTrue(isXidContinue(rustChar(ch)), "Expected $ch to be XID_Continue")
    }

    @Test
    fun underscoreIsNotXidStart() {
        assertFalse(isXidStart(rustChar('_')))
    }

    @Test
    fun underscoreIsXidContinue() {
        assertTrue(isXidContinue(rustChar('_')))
    }

    @Test
    fun punctuationIsNotXidStartOrContinue() {
        for (ch in listOf(' ', '!', '@', '#', '$', '%', '^', '&', '*', '(', ')', '-', '+', '=')) {
            assertFalse(isXidStart(rustChar(ch)), "Expected $ch to not be XID_Start")
            assertFalse(isXidContinue(rustChar(ch)), "Expected $ch to not be XID_Continue")
        }
    }

    @Test
    fun selectedNonAsciiCharsAreXidStart() {
        // Greek small letter alpha U+03B1
        assertTrue(isXidStart(rustChar('\u03B1')))
        // CJK Unified Ideograph U+4E2D
        assertTrue(isXidStart(rustChar('\u4E2D')))
        // Latin small letter e with acute U+00E9
        assertTrue(isXidStart(rustChar('\u00E9')))
    }

    @Test
    fun unicodeVersionIsPopulated() {
        val (major, minor, patch) = UNICODE_VERSION
        assertTrue(major > 0u, "Major version should be positive, got $major")
        assertEquals(0, minor.toInt())
        assertEquals(0, patch.toInt())
    }

    @Test
    fun scalarApiUsesTheExistingTablesBeyondUtf16Char() {
        assertTrue(isXidStart(rustChar(0x10400))) // Deseret capital letter long I
        assertTrue(isXidContinue(rustChar(0x10400)))
        assertFalse(isXidStart(rustChar(0x1D7CE))) // Mathematical bold digit zero
        assertTrue(isXidContinue(rustChar(0x1D7CE)))
        assertFalse(isXidStart(rustChar(0x1F600))) // Grinning face
        assertFalse(isXidContinue(rustChar(0x1F600)))
        assertFalse(isXidStart(rustChar(0xE0100))) // Variation selector
        assertTrue(isXidContinue(rustChar(0xE0100)))
    }

    @Test
    fun invalidScalarValuesAreRejectedByRustChar() {
        for (cp in listOf(0xD800u, 0xDBFFu, 0xDC00u, 0xDFFFu, 0x110000u, UInt.MAX_VALUE)) {
            assertNull(RustChar.fromU32(cp), cp.toString())
        }
    }

    @Test
    fun compareAllImplementations() {
        val xidStartRanges = byName.single { it.first == "XID_Start" }.second
        val xidContinueRanges = byName.single { it.first == "XID_Continue" }.second
        var startRangeIndex = 0
        var continueRangeIndex = 0
        var scalarCount = 0

        // Character iteration covers every Unicode scalar and excludes UTF-16 surrogates.
        // The independent Unicode 17 range tables supply the expected classifications.
        for (cp in 0..0x10FFFF) {
            if (cp in 0xD800..0xDFFF) continue

            while (startRangeIndex < xidStartRanges.size && cp > xidStartRanges[startRangeIndex].last) {
                startRangeIndex++
            }
            while (continueRangeIndex < xidContinueRanges.size && cp > xidContinueRanges[continueRangeIndex].last) {
                continueRangeIndex++
            }
            val expectedStart = startRangeIndex < xidStartRanges.size && cp >= xidStartRanges[startRangeIndex].first
            val expectedContinue =
                continueRangeIndex < xidContinueRanges.size && cp >= xidContinueRanges[continueRangeIndex].first
            val ch = rustChar(cp)
            val thoughtToBeStart = isXidStart(ch)
            val thoughtToBeContinue = isXidContinue(ch)

            assertEquals(expectedStart, thoughtToBeStart, "XID Start at U+${cp.toString(16)}")
            assertEquals(expectedContinue, thoughtToBeContinue, "XID Continue at U+${cp.toString(16)}")
            scalarCount++

            // unicode-xid: its external comparator requires a Kotlin sibling port.
            // ucd-trie: its external comparator requires a Kotlin sibling port.
            // fst: its external comparator requires a Kotlin sibling port.
            // roaring: its external comparator requires a Kotlin sibling port.
        }
        assertEquals(1_112_064, scalarCount)
    }

    // compare.rs also cross-validates isXidStart/isXidContinue against the
    // fst, roaring, ucd-trie, and unicode-xid Rust crates; those crates have
    // no Kotlin sibling ports, so the cross-validation subset is not ported.
}
