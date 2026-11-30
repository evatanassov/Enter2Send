package com.ctech.enter2send

import java.util.Locale

internal object EnterKeyPolicy {
    fun shouldPassThroughModifiedEnter(
        isShiftPressed: Boolean,
        isCtrlPressed: Boolean,
        isAltPressed: Boolean,
        isMetaPressed: Boolean
    ): Boolean = isShiftPressed || isCtrlPressed || isAltPressed || isMetaPressed

    fun normalizePackageName(packageName: String?): String? =
        packageName?.trim()?.takeIf { it.isNotEmpty() }

    fun canonicalPackageKey(packageName: String?): String? =
        normalizePackageName(packageName)?.lowercase(Locale.ROOT)

    fun isPackageExcluded(
        packageName: String?,
        excludedPackages: Set<String>
    ): Boolean {
        val target = canonicalPackageKey(packageName) ?: return false
        return excludedPackages.any { canonicalPackageKey(it) == target }
    }

    fun updateExcludedPackages(
        current: Set<String>,
        packageName: String?,
        excluded: Boolean
    ): Set<String> {
        val normalized = normalizePackageName(packageName) ?: return current.toSet()
        val targetKey = canonicalPackageKey(normalized)
        val filtered = current
            .mapNotNull(::normalizePackageName)
            .filterTo(LinkedHashSet()) { canonicalPackageKey(it) != targetKey }
        if (excluded) {
            filtered.add(normalized)
        }
        return filtered
    }

    fun resolveActiveProfile(
        packageName: String?,
        excludedPackages: Set<String>,
        isProfileEnabled: (SupportedAppProfile) -> Boolean
    ): SupportedAppProfile? {
        val normalized = normalizePackageName(packageName) ?: return null
        if (isPackageExcluded(normalized, excludedPackages)) return null
        val profile = SupportedAppProfiles.forPackage(normalized) ?: return null
        return profile.takeIf(isProfileEnabled)
    }
}
