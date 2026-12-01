package com.ctech.enter2send

import java.util.Locale

internal data class BrowserContext(
    val windowTitle: String? = null,
    val paneTitle: String? = null,
    val urlBar: String? = null,
    val webViewTitles: List<String> = emptyList(),
    val headerTitles: List<String> = emptyList()
) {
    fun allSignals(): List<String> {
        val seen = LinkedHashSet<String>()
        fun add(value: String?) {
            val cleaned = value?.trim()?.takeIf { it.isNotEmpty() } ?: return
            seen.add(cleaned)
        }
        add(windowTitle)
        add(paneTitle)
        add(urlBar)
        webViewTitles.forEach(::add)
        headerTitles.forEach(::add)
        return seen.toList()
    }

    fun formatForDiagnostics(): String {
        val parts = mutableListOf<String>()
        windowTitle?.trim()?.takeIf { it.isNotEmpty() }?.let {
            parts += "WindowTitle=\"${it.take(60)}\""
        }
        paneTitle?.trim()?.takeIf { it.isNotEmpty() }?.let {
            parts += "PaneTitle=\"${it.take(60)}\""
        }
        urlBar?.trim()?.takeIf { it.isNotEmpty() }?.let {
            parts += "UrlBar=\"${it.take(80)}\""
        }
        val wv = webViewTitles.mapNotNull { it.trim().takeIf(String::isNotEmpty) }.distinct()
        if (wv.isNotEmpty()) {
            parts += "WebViewTitle=\"${wv.joinToString(" | ").take(80)}\""
        }
        val headers = headerTitles.mapNotNull { it.trim().takeIf(String::isNotEmpty) }.distinct()
        if (headers.isNotEmpty()) {
            parts += "HeaderTitle=\"${headers.joinToString(" | ").take(80)}\""
        }
        return if (parts.isEmpty()) "(none)" else parts.joinToString(" | ")
    }
}

internal object BrowserContextMatcher {
    val GENERIC_BROWSER_PACKAGES: Set<String> = setOf(
        "com.sec.android.app.sbrowser",
        "com.android.chrome",
        "com.chrome.beta",
        "com.chrome.dev",
        "com.brave.browser",
        "com.microsoft.emmx",
        "org.mozilla.firefox"
    )

    val DEFAULT_ALLOWED_BROWSER_KEYWORDS: List<String> = listOf(
        "antigravity",
        "jetski"
    )

    private val URL_BAR_ID_TOKENS = listOf(
        "url_bar",
        "location_bar",
        "location_bar_edit_text",
        "url_field",
        "mozac_browser_toolbar_url_view",
        "omnibox"
    )

    private val HEADER_TITLE_ID_TOKENS = listOf(
        "tab_title",
        "toolbar_title",
        "pwa_title",
        "page_title",
        "action_bar_title",
        "title",
        "toolbar"
    )

    fun isGenericBrowserPackage(packageName: String?): Boolean {
        val key = EnterKeyPolicy.canonicalPackageKey(packageName) ?: return false
        return GENERIC_BROWSER_PACKAGES.contains(key)
    }

    fun isUrlBarViewId(viewIdResourceName: String?): Boolean {
        val viewId = viewIdResourceName?.lowercase(Locale.ROOT) ?: return false
        return URL_BAR_ID_TOKENS.any { viewId.contains(it) }
    }

    fun isHeaderTitleViewId(viewIdResourceName: String?): Boolean {
        val viewId = viewIdResourceName?.lowercase(Locale.ROOT) ?: return false
        if (isUrlBarViewId(viewId)) return false
        return HEADER_TITLE_ID_TOKENS.any { viewId.contains(it) }
    }

    fun parseKeywords(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val seenLower = HashSet<String>()
        val result = mutableListOf<String>()
        raw.split(',', '\n', ';').forEach { part ->
            val cleaned = part.trim()
            if (cleaned.isNotEmpty()) {
                val lower = cleaned.lowercase(Locale.ROOT)
                if (seenLower.add(lower)) {
                    result.add(cleaned)
                }
            }
        }
        return result
    }

    fun formatKeywords(keywords: List<String>): String =
        keywords.joinToString(", ")

    fun matchesBrowserAllowlist(
        context: BrowserContext,
        allowedKeywords: List<String>
    ): Boolean {
        val normalizedKeywords = allowedKeywords
            .mapNotNull { it.trim().takeIf(String::isNotEmpty) }
        if (normalizedKeywords.isEmpty()) return false

        val signals = context.allSignals()
        if (signals.isEmpty()) return false

        return signals.any { signal ->
            normalizedKeywords.any { keyword ->
                signal.contains(keyword, ignoreCase = true)
            }
        }
    }

    fun shouldAllowProfileInPackage(
        packageName: String?,
        profile: SupportedAppProfile,
        browserContext: BrowserContext?,
        allowedBrowserKeywords: List<String>
    ): Boolean {
        if (!isGenericBrowserPackage(packageName)) return true
        val context = browserContext ?: return false
        return matchesBrowserAllowlist(context, allowedBrowserKeywords)
    }
}
