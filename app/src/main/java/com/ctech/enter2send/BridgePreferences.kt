package com.ctech.enter2send

import android.content.Context

object BridgePreferences {
    private const val FILE_NAME = "bridge_preferences"
    private const val KEY_ENABLED = "master_enabled"

    fun isMasterEnabled(context: Context): Boolean =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)

    fun setMasterEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .apply()
    }

    private const val KEY_LAST_DIAGNOSTIC = "last_diagnostic"
    private const val KEY_EXCLUDED_PACKAGES = "excluded_packages"

    fun isAppEnabled(context: Context, profile: SupportedAppProfile): Boolean =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .getBoolean(profile.preferenceKey, profile.enabledByDefault)

    fun setAppEnabled(
        context: Context,
        profile: SupportedAppProfile,
        enabled: Boolean
    ) {
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(profile.preferenceKey, enabled)
            .apply()
    }

    fun getExcludedPackages(context: Context): Set<String> {
        val stored = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_EXCLUDED_PACKAGES, emptySet())
            ?: emptySet()
        return stored.mapNotNull(EnterKeyPolicy::normalizePackageName).toSet()
    }

    fun isPackageExcluded(context: Context, packageName: String?): Boolean =
        EnterKeyPolicy.isPackageExcluded(packageName, getExcludedPackages(context))

    fun setPackageExcluded(
        context: Context,
        packageName: String,
        excluded: Boolean
    ) {
        val updated = EnterKeyPolicy.updateExcludedPackages(
            current = getExcludedPackages(context),
            packageName = packageName,
            excluded = excluded
        )
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .putStringSet(KEY_EXCLUDED_PACKAGES, updated)
            .apply()
    }

    fun getLastDiagnostic(context: Context): String =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_DIAGNOSTIC, "No Enter key press recorded yet.")
            ?: "No Enter key press recorded yet."

    fun setLastDiagnostic(context: Context, diagnostic: String) {
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_DIAGNOSTIC, diagnostic)
            .apply()
    }
}
