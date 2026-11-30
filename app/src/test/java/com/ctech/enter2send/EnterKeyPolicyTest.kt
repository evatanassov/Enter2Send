package com.ctech.enter2send

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class EnterKeyPolicyTest {
    @Test
    fun passesThroughModifiedEnterAndAllowsPlainEnter() {
        assertFalse(
            EnterKeyPolicy.shouldPassThroughModifiedEnter(
                isShiftPressed = false,
                isCtrlPressed = false,
                isAltPressed = false,
                isMetaPressed = false
            )
        )
        assertTrue(
            EnterKeyPolicy.shouldPassThroughModifiedEnter(
                isShiftPressed = true,
                isCtrlPressed = false,
                isAltPressed = false,
                isMetaPressed = false
            )
        )
        assertTrue(
            EnterKeyPolicy.shouldPassThroughModifiedEnter(
                isShiftPressed = false,
                isCtrlPressed = true,
                isAltPressed = false,
                isMetaPressed = false
            )
        )
        assertTrue(
            EnterKeyPolicy.shouldPassThroughModifiedEnter(
                isShiftPressed = false,
                isCtrlPressed = false,
                isAltPressed = true,
                isMetaPressed = false
            )
        )
        assertTrue(
            EnterKeyPolicy.shouldPassThroughModifiedEnter(
                isShiftPressed = false,
                isCtrlPressed = false,
                isAltPressed = false,
                isMetaPressed = true
            )
        )
        assertTrue(
            EnterKeyPolicy.shouldPassThroughModifiedEnter(
                isShiftPressed = true,
                isCtrlPressed = true,
                isAltPressed = false,
                isMetaPressed = false
            )
        )
    }

    @Test
    fun normalizesAndMatchesExcludedPackagesSafely() {
        assertNull(EnterKeyPolicy.normalizePackageName(null))
        assertNull(EnterKeyPolicy.normalizePackageName("   "))
        assertEquals("com.google.android.gm", EnterKeyPolicy.normalizePackageName("  com.google.android.gm  "))

        val excluded = setOf("com.google.android.gm", "  com.Slack ")
        assertTrue(EnterKeyPolicy.isPackageExcluded("com.google.android.gm", excluded))
        assertTrue(EnterKeyPolicy.isPackageExcluded("COM.GOOGLE.ANDROID.GM", excluded))
        assertTrue(EnterKeyPolicy.isPackageExcluded(" com.slack ", excluded))
        assertTrue(EnterKeyPolicy.isPackageExcluded("com.Slack", excluded))
        assertFalse(EnterKeyPolicy.isPackageExcluded("com.openai.chatgpt", excluded))
        assertFalse(EnterKeyPolicy.isPackageExcluded(null, excluded))
        assertFalse(EnterKeyPolicy.isPackageExcluded("   ", excluded))
    }

    @Test
    fun updatesExcludedPackageSetWithoutCaseDuplicates() {
        val initial = setOf("com.Slack", "com.google.android.gm")

        val addedDuplicate = EnterKeyPolicy.updateExcludedPackages(initial, " com.slack ", excluded = true)
        assertEquals(2, addedDuplicate.size)
        assertTrue(EnterKeyPolicy.isPackageExcluded("com.Slack", addedDuplicate))

        val removed = EnterKeyPolicy.updateExcludedPackages(initial, "COM.SLACK", excluded = false)
        assertEquals(setOf("com.google.android.gm"), removed)

        val addedNew = EnterKeyPolicy.updateExcludedPackages(removed, "  com.microsoft.office.outlook ", excluded = true)
        assertEquals(setOf("com.google.android.gm", "com.microsoft.office.outlook"), addedNew)
    }

    @Test
    fun excludedPackageOverridesEnabledProfile() {
        val excluded = setOf("com.android.chrome", "com.openai.chatgpt", "com.slack")

        assertNull(
            EnterKeyPolicy.resolveActiveProfile(
                packageName = "com.openai.chatgpt",
                excludedPackages = excluded,
                isProfileEnabled = { true }
            )
        )
        assertNull(
            EnterKeyPolicy.resolveActiveProfile(
                packageName = "com.android.chrome",
                excludedPackages = excluded,
                isProfileEnabled = { true }
            )
        )
        assertNull(
            EnterKeyPolicy.resolveActiveProfile(
                packageName = "com.Slack",
                excludedPackages = excluded,
                isProfileEnabled = { true }
            )
        )
        assertSame(
            SupportedAppProfiles.whatsApp,
            EnterKeyPolicy.resolveActiveProfile(
                packageName = "com.whatsapp",
                excludedPackages = excluded,
                isProfileEnabled = { it == SupportedAppProfiles.whatsApp }
            )
        )
        assertNull(
            EnterKeyPolicy.resolveActiveProfile(
                packageName = "com.whatsapp",
                excludedPackages = excluded,
                isProfileEnabled = { false }
            )
        )
    }
}
