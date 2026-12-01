package com.zaneschepke.wireguardautotunnel.ui.screens.tunnels.splittunnel.components

import com.zaneschepke.wireguardautotunnel.domain.model.InstalledPackage
import java.util.Locale

internal data class SplitPackageEntry(
    val packageName: String,
    val installedPackage: InstalledPackage?,
) {
    val name: String
        get() = installedPackage?.name ?: packageName
}

internal enum class ManualPackageValidation {
    EMPTY,
    INVALID,
    SELF,
    ALREADY_SELECTED,
    VALID,
}

private val applicationIdPattern = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

internal fun validateManualPackageName(
    input: String,
    ownPackageName: String,
    selectedPackages: Set<String>,
): ManualPackageValidation {
    val packageName = input.trim()
    return when {
        packageName.isEmpty() -> ManualPackageValidation.EMPTY
        packageName.length > 255 ||
            (packageName != "android" && !applicationIdPattern.matches(packageName)) ->
            ManualPackageValidation.INVALID
        packageName == ownPackageName -> ManualPackageValidation.SELF
        packageName in selectedPackages -> ManualPackageValidation.ALREADY_SELECTED
        else -> ManualPackageValidation.VALID
    }
}

internal fun filterAndSortPackages(
    installedPackages: List<InstalledPackage>,
    query: String,
    pinnedPackages: Set<String>,
    selectedPackages: Set<String>,
    showSystemApps: Boolean,
    locale: Locale,
): List<SplitPackageEntry> {
    val installedNames = installedPackages.mapTo(hashSetOf()) { it.packageName }
    // Preserve selected package IDs even if PackageManager cannot see them.
    val entries =
        installedPackages.map { SplitPackageEntry(it.packageName, it) } +
            selectedPackages.filterNot { it in installedNames }.map { SplitPackageEntry(it, null) }
    return entries
        .filter { entry ->
            val matchesQuery =
                query.isBlank() ||
                    entry.name.contains(query, ignoreCase = true) ||
                    entry.packageName.contains(query, ignoreCase = true)
            val showPackage =
                showSystemApps ||
                    entry.installedPackage?.isSystem == false ||
                    entry.packageName in selectedPackages
            matchesQuery && showPackage
        }
        .sortedWith(
            compareByDescending<SplitPackageEntry> {
                    it.packageName in pinnedPackages || it.installedPackage == null
                }
                .thenBy { it.name.lowercase(locale) }
        )
}
