package com.ctech.enter2send

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrowserContextMatcherTest {
    @Test
    fun identifiesGenericBrowserPackagesOnly() {
        assertTrue(BrowserContextMatcher.isGenericBrowserPackage("com.sec.android.app.sbrowser"))
        assertTrue(BrowserContextMatcher.isGenericBrowserPackage("COM.ANDROID.CHROME"))
        assertTrue(BrowserContextMatcher.isGenericBrowserPackage("org.mozilla.firefox"))
        assertFalse(BrowserContextMatcher.isGenericBrowserPackage("com.google.android.apps.antigravity"))
        assertFalse(BrowserContextMatcher.isGenericBrowserPackage("org.chromium.webapk.a1b2c3d4"))
        assertFalse(BrowserContextMatcher.isGenericBrowserPackage("com.openai.chatgpt"))
        assertFalse(BrowserContextMatcher.isGenericBrowserPackage(null))
    }

    @Test
    fun allowsSamsungInternetWhenAntigravityTitleOrUrlMatches() {
        val windowMatch = BrowserContext(windowTitle = "Antigravity")
        val webViewMatch = BrowserContext(webViewTitles = listOf("Antigravity - Agent Chat"))
        val urlMatch = BrowserContext(urlBar = "https://antigravity.google/chat")
        val headerMatch = BrowserContext(headerTitles = listOf("Jetski Workspace"))

        assertTrue(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = windowMatch,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
        assertTrue(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = webViewMatch,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
        assertTrue(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = urlMatch,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
        assertTrue(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = headerMatch,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
    }

    @Test
    fun blocksWebmailAndGenericSitesInSamsungInternet() {
        val gmail = BrowserContext(
            windowTitle = "Inbox - Gmail",
            urlBar = "https://mail.google.com/mail/u/0/#inbox"
        )
        val outlook = BrowserContext(
            windowTitle = "Mail - Outlook",
            urlBar = "https://outlook.live.com/mail/0/"
        )
        val superhuman = BrowserContext(
            windowTitle = "Superhuman",
            webViewTitles = listOf("Inbox - Superhuman")
        )
        val genericSite = BrowserContext(
            windowTitle = "News",
            urlBar = "https://example.com"
        )

        listOf(gmail, outlook, superhuman, genericSite).forEach { context ->
            assertFalse(
                BrowserContextMatcher.shouldAllowProfileInPackage(
                    packageName = "com.sec.android.app.sbrowser",
                    profile = SupportedAppProfiles.antigravity,
                    browserContext = context,
                    allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
                )
            )
        }
    }

    @Test
    fun blocksGenericBrowserWhenContextIsEmptyOrNull() {
        assertFalse(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = BrowserContext(),
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
        assertFalse(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = null,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
    }

    @Test
    fun leavesNativeAndDedicatedWebApkPackagesUnaffected() {
        assertTrue(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.google.android.apps.antigravity",
                profile = SupportedAppProfiles.antigravity,
                browserContext = null,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
        assertTrue(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "org.chromium.webapk.a1b2c3d4",
                profile = SupportedAppProfiles.antigravity,
                browserContext = null,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )
    }

    @Test
    fun supportsCustomUserBrowserKeywords() {
        val customContext = BrowserContext(
            windowTitle = "My Agent Portal",
            urlBar = "https://agent.internal.local/session"
        )

        assertFalse(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = customContext,
                allowedBrowserKeywords = BrowserContextMatcher.DEFAULT_ALLOWED_BROWSER_KEYWORDS
            )
        )

        val customKeywords = BrowserContextMatcher.parseKeywords("antigravity, agent.internal.local; jetski, ANTIGRAVITY")
        assertEquals(listOf("antigravity", "agent.internal.local", "jetski"), customKeywords)
        assertTrue(
            BrowserContextMatcher.shouldAllowProfileInPackage(
                packageName = "com.sec.android.app.sbrowser",
                profile = SupportedAppProfiles.antigravity,
                browserContext = customContext,
                allowedBrowserKeywords = customKeywords
            )
        )
    }
}
