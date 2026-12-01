package com.zaneschepke.wireguardautotunnel.ui.screens.tunnels.splittunnel.components

import com.zaneschepke.wireguardautotunnel.domain.model.InstalledPackage
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitPackageListTest {

    private val updater = "org.lineageos.updater"
    private val ownPackage = "com.zaneschepke.wireguardautotunnel"
    private val browser = InstalledPackage("Browser", "org.example.browser", 10001)
    private val system = InstalledPackage("Settings", "com.android.settings", 1000, isSystem = true)
    private val installed = listOf(browser, system)

    private fun rows(
        packages: List<InstalledPackage> = installed,
        selected: Set<String> = emptySet(),
        pinned: Set<String> = emptySet(),
        query: String = "",
        showSystem: Boolean = false,
    ) = filterAndSortPackages(packages, query, pinned, selected, showSystem, Locale.ROOT)

    @Test
    fun selectedInvisiblePackageIsShownWithoutInventingAnInstalledPackage() {
        val entries = rows(selected = setOf(updater))
        assertEquals(listOf(updater, browser.packageName), entries.map { it.packageName })
        assertNull(entries.first().installedPackage)
        assertEquals(updater, entries.first().name)
    }

    @Test
    fun invisiblePackageMatchesPackageSearchIgnoringCase() {
        val entries = rows(selected = setOf(updater), query = "LINEAGEOS.UPDATER")
        assertEquals(listOf(updater), entries.map { it.packageName })
    }

    @Test
    fun deselectingInvisiblePackageRemovesItsRowEvenIfPreviouslyPinned() {
        val entries = rows(pinned = setOf(updater))
        assertFalse(entries.any { it.packageName == updater })
    }

    @Test
    fun newlyVisiblePackageReplacesPlaceholderWithoutDuplicates() {
        val visibleUpdater = InstalledPackage("Updater", updater, 10341, isSystem = true)
        val entries = rows(packages = installed + visibleUpdater, selected = setOf(updater))
        val entry = entries.single { it.packageName == updater }
        assertSame(visibleUpdater, entry.installedPackage)
        assertEquals("Updater", entry.name)
    }

    @Test
    fun normalSystemAppFilteringAndPinningRemainUnchanged() {
        assertEquals(listOf(browser.packageName), rows().map { it.packageName })
        assertTrue(rows(showSystem = true).any { it.packageName == system.packageName })
        assertEquals(
            listOf(system.packageName, browser.packageName),
            rows(selected = setOf(system.packageName), pinned = setOf(system.packageName)).map {
                it.packageName
            },
        )
    }

    @Test
    fun selectedInvisiblePackagesRemainVisibleWithSystemAppsEnabled() {
        assertTrue(
            rows(selected = setOf(updater), showSystem = true).any { it.packageName == updater }
        )
        assertEquals(
            listOf(updater),
            rows(packages = emptyList(), selected = setOf(updater)).map { it.packageName },
        )
    }

    @Test
    fun acceptsValidPackageNamesIncludingPastedWhitespace() {
        for (name in listOf(updater, "  $updater  ", "com.Example_app.App2", "android")) {
            assertEquals(
                ManualPackageValidation.VALID,
                validateManualPackageName(name, ownPackage, emptySet()),
            )
        }
    }

    @Test
    fun rejectsInvalidNamesAndConfigInjection() {
        for (name in
            listOf(
                "foo",
                ".com.foo",
                "com..foo",
                "com.1foo",
                "com.foo-",
                "com.foo,com.bar",
                "com.foo bar",
                "com.foo\nExcludedApplications = com.bar",
            )) {
            assertEquals(
                ManualPackageValidation.INVALID,
                validateManualPackageName(name, ownPackage, emptySet()),
            )
        }
        assertEquals(
            ManualPackageValidation.INVALID,
            validateManualPackageName("com." + "a".repeat(252), ownPackage, emptySet()),
        )
        assertEquals(
            ManualPackageValidation.EMPTY,
            validateManualPackageName("  ", ownPackage, emptySet()),
        )
    }

    @Test
    fun rejectsOwnPackageAndDuplicateButAllowsSelectionInAnotherMode() {
        assertEquals(
            ManualPackageValidation.SELF,
            validateManualPackageName(ownPackage, ownPackage, emptySet()),
        )
        assertEquals(
            ManualPackageValidation.ALREADY_SELECTED,
            validateManualPackageName(updater, ownPackage, setOf(updater)),
        )
        assertEquals(
            ManualPackageValidation.VALID,
            validateManualPackageName(updater, ownPackage, setOf(browser.packageName)),
        )
    }
}
