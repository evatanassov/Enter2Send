package com.ctech.enter2send

import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.accessibility.AccessibilityManager
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var serviceStatus: TextView
    private lateinit var serviceSummary: TextView
    private lateinit var masterSwitch: Switch
    private lateinit var excludedAppsContainer: LinearLayout
    private lateinit var browserKeywordsText: TextView
    private lateinit var diagnosticText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(28), dp(24), dp(32))
        }

        content.addView(ImageView(this).apply {
            setImageResource(R.drawable.ic_launcher)
            contentDescription = null
            layoutParams = LinearLayout.LayoutParams(dp(72), dp(72))
        })
        content.addView(textView(getString(R.string.app_name), 30f, COLOR_INK, true).apply {
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, 0)
        })
        content.addView(textView(getString(R.string.app_tagline), 17f, COLOR_MUTED).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), 0)
        })
        content.addView(textView(getString(R.string.privacy_summary), 14f, COLOR_MUTED).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(8), dp(8), dp(24))
        })

        content.addView(sectionCard().apply {
            serviceStatus = textView("", 19f, COLOR_INK, true)
            addView(serviceStatus)

            serviceSummary = textView("", 14f, COLOR_MUTED).apply {
                setPadding(0, dp(6), 0, dp(14))
            }
            addView(serviceSummary)

            addView(Button(this@MainActivity).apply {
                text = getString(R.string.open_accessibility_settings)
                isAllCaps = false
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(COLOR_PRIMARY)
                setOnClickListener {
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })

        content.addView(sectionCard().apply {
            masterSwitch = Switch(this@MainActivity).apply {
                text = getString(R.string.master_switch_label)
                textSize = 17f
                setTextColor(COLOR_INK)
                isChecked = BridgePreferences.isMasterEnabled(this@MainActivity)
                setOnCheckedChangeListener { _, enabled ->
                    BridgePreferences.setMasterEnabled(this@MainActivity, enabled)
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            addView(masterSwitch)
            addView(textView(getString(R.string.master_switch_summary), 14f, COLOR_MUTED).apply {
                setPadding(0, dp(6), 0, 0)
            })
        })

        content.addView(sectionHeading(getString(R.string.supported_apps_label)))
        SupportedAppProfiles.all.forEach { profile ->
            content.addView(appCard(profile))
        }

        content.addView(sectionHeading(getString(R.string.excluded_apps_label)))
        content.addView(sectionCard().apply {
            addView(textView(getString(R.string.excluded_apps_summary), 14f, COLOR_MUTED).apply {
                setPadding(0, 0, 0, dp(12))
            })
            excludedAppsContainer = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(12)
                }
            }
            addView(excludedAppsContainer)
            addView(Button(this@MainActivity).apply {
                text = getString(R.string.manage_excluded_apps)
                isAllCaps = false
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(COLOR_PRIMARY)
                setOnClickListener { showExcludedAppsDialog() }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })

        content.addView(sectionHeading(getString(R.string.browser_filter_label)))
        content.addView(sectionCard().apply {
            addView(textView(getString(R.string.browser_filter_summary), 14f, COLOR_MUTED).apply {
                setPadding(0, 0, 0, dp(10))
            })
            browserKeywordsText = textView("", 13f, COLOR_INK, true).apply {
                typeface = Typeface.MONOSPACE
                setPadding(0, 0, 0, dp(12))
            }
            addView(browserKeywordsText)
            addView(Button(this@MainActivity).apply {
                text = getString(R.string.edit_browser_keywords)
                isAllCaps = false
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(COLOR_PRIMARY)
                setOnClickListener { showBrowserKeywordsDialog() }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })

        content.addView(sectionHeading(getString(R.string.keyboard_controls_label)))
        content.addView(sectionCard().apply {
            addView(textView(getString(R.string.key_help), 15f, COLOR_INK))
        })

        content.addView(sectionHeading(getString(R.string.safety_label)))
        content.addView(sectionCard().apply {
            addView(textView(getString(R.string.safety_summary), 14f, COLOR_MUTED))
            addView(textView(getString(R.string.native_setting_note), 14f, COLOR_PRIMARY, true).apply {
                setPadding(0, dp(12), 0, 0)
            })
        })

        content.addView(sectionHeading("Diagnostics (Last Enter Press)"))
        content.addView(sectionCard().apply {
            diagnosticText = textView("", 12f, COLOR_MUTED).apply {
                typeface = Typeface.MONOSPACE
                setTextIsSelectable(true)
                setPadding(0, 0, 0, dp(12))
            }
            addView(diagnosticText)
            addView(Button(this@MainActivity).apply {
                text = "Copy diagnostics"
                isAllCaps = false
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(COLOR_PRIMARY)
                setOnClickListener {
                    val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                    clipboard.setPrimaryClip(
                        android.content.ClipData.newPlainText(
                            "Enter2Send Diagnostics",
                            BridgePreferences.getLastDiagnostic(this@MainActivity)
                        )
                    )
                }
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            })
        })

        val scrollView = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(COLOR_BACKGROUND)
            addView(
                content,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }
        setContentView(scrollView)
    }

    override fun onResume() {
        super.onResume()
        val enabled = isBridgeServiceEnabled()
        serviceStatus.text = getString(if (enabled) R.string.service_on else R.string.service_off)
        serviceStatus.setTextColor(if (enabled) COLOR_SUCCESS else COLOR_ERROR)
        serviceSummary.text = getString(
            if (enabled) R.string.service_on_summary else R.string.service_off_summary
        )
        refreshExcludedAppsList()
        refreshBrowserKeywords()
        diagnosticText.text = BridgePreferences.getLastDiagnostic(this)
    }

    private fun refreshBrowserKeywords() {
        val keywords = BridgePreferences.getBrowserAllowedKeywords(this)
        val formatted = if (keywords.isEmpty()) {
            getString(R.string.browser_filter_empty)
        } else {
            BrowserContextMatcher.formatKeywords(keywords)
        }
        browserKeywordsText.text = getString(R.string.browser_filter_active_prefix) + formatted
    }

    private fun showBrowserKeywordsDialog() {
        val current = BrowserContextMatcher.formatKeywords(
            BridgePreferences.getBrowserAllowedKeywords(this)
        )
        val input = EditText(this).apply {
            hint = getString(R.string.edit_browser_keywords_hint)
            setText(current)
            setSelection(current.length)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(4))
            addView(
                input,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            )
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.edit_browser_keywords_title))
            .setView(container)
            .setPositiveButton(getString(R.string.save)) { _, _ ->
                BridgePreferences.setBrowserAllowedKeywords(this, input.text?.toString().orEmpty())
                refreshBrowserKeywords()
            }
            .setNeutralButton(getString(R.string.reset_defaults)) { _, _ ->
                BridgePreferences.resetBrowserAllowedKeywords(this)
                refreshBrowserKeywords()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun refreshExcludedAppsList() {
        excludedAppsContainer.removeAllViews()
        val excludedPackages = BridgePreferences.getExcludedPackages(this)
        if (excludedPackages.isEmpty()) {
            excludedAppsContainer.addView(
                textView(getString(R.string.excluded_apps_empty), 14f, COLOR_MUTED)
            )
            return
        }

        val items = excludedPackages
            .map { pkg -> InstalledAppItem(label = resolveAppLabel(pkg), packageName = pkg) }
            .sortedWith(
                compareBy<InstalledAppItem> { it.label.lowercase(Locale.ROOT) }
                    .thenBy { it.packageName.lowercase(Locale.ROOT) }
            )

        items.forEachIndexed { index, item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, dp(if (index == 0) 2 else 8), 0, dp(8))
            }
            val labels = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
            }
            labels.addView(textView(item.label, 15f, COLOR_INK, true))
            labels.addView(textView(item.packageName, 12f, COLOR_MUTED).apply {
                typeface = Typeface.MONOSPACE
            })
            row.addView(
                labels,
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            row.addView(Button(this).apply {
                text = getString(R.string.remove_excluded_app)
                isAllCaps = false
                textSize = 13f
                setTextColor(COLOR_ERROR)
                backgroundTintList = ColorStateList.valueOf(COLOR_BACKGROUND)
                setOnClickListener {
                    BridgePreferences.setPackageExcluded(this@MainActivity, item.packageName, false)
                    refreshExcludedAppsList()
                }
            })
            excludedAppsContainer.addView(row)
        }
    }

    private fun showExcludedAppsDialog() {
        val initialExcluded = BridgePreferences.getExcludedPackages(this)
        val selected = initialExcluded.toMutableSet()
        val allApps = loadSelectableApps(initialExcluded)
        val filteredApps = allApps.toMutableList()

        val listView = ListView(this).apply {
            dividerHeight = dp(1)
        }

        val adapter = object : BaseAdapter() {
            override fun getCount(): Int = filteredApps.size
            override fun getItem(position: Int): InstalledAppItem = filteredApps[position]
            override fun getItemId(position: Int): Long = position.toLong()

            override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
                val item = filteredApps[position]
                val isChecked = EnterKeyPolicy.isPackageExcluded(item.packageName, selected)

                val row = (convertView as? LinearLayout) ?: LinearLayout(this@MainActivity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(12), dp(10), dp(12), dp(10))

                    val checkBox = CheckBox(this@MainActivity).apply {
                        isFocusable = false
                        isClickable = false
                    }
                    addView(checkBox)

                    val textCol = LinearLayout(this@MainActivity).apply {
                        orientation = LinearLayout.VERTICAL
                        setPadding(dp(10), 0, 0, 0)
                    }
                    textCol.addView(textView("", 15f, COLOR_INK, true))
                    textCol.addView(textView("", 12f, COLOR_MUTED).apply {
                        typeface = Typeface.MONOSPACE
                    })
                    addView(
                        textCol,
                        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    )
                }

                val checkBox = row.getChildAt(0) as CheckBox
                val textCol = row.getChildAt(1) as LinearLayout
                val titleView = textCol.getChildAt(0) as TextView
                val pkgView = textCol.getChildAt(1) as TextView

                checkBox.isChecked = isChecked
                titleView.text = item.label
                pkgView.text = item.packageName
                return row
            }
        }
        listView.adapter = adapter
        listView.setOnItemClickListener { _, _, position, _ ->
            val item = filteredApps[position]
            val nowExcluded = !EnterKeyPolicy.isPackageExcluded(item.packageName, selected)
            BridgePreferences.setPackageExcluded(this, item.packageName, nowExcluded)
            val updated = EnterKeyPolicy.updateExcludedPackages(selected, item.packageName, nowExcluded)
            selected.clear()
            selected.addAll(updated)
            adapter.notifyDataSetChanged()
            refreshExcludedAppsList()
        }

        val searchInput = EditText(this).apply {
            hint = getString(R.string.search_apps_hint)
            isSingleLine = true
            setPadding(dp(14), dp(12), dp(14), dp(12))
            addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    val query = s?.toString()?.trim()?.lowercase(Locale.ROOT).orEmpty()
                    filteredApps.clear()
                    if (query.isEmpty()) {
                        filteredApps.addAll(allApps)
                    } else {
                        allApps.filterTo(filteredApps) {
                            it.label.lowercase(Locale.ROOT).contains(query) ||
                                it.packageName.lowercase(Locale.ROOT).contains(query)
                        }
                    }
                    adapter.notifyDataSetChanged()
                }
            })
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), 0)
            addView(
                searchInput,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    bottomMargin = dp(8)
                }
            )
            addView(
                listView,
                LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    dp(360)
                )
            )
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.manage_excluded_apps_title))
            .setView(container)
            .setPositiveButton(getString(R.string.done), null)
            .setOnDismissListener { refreshExcludedAppsList() }
            .show()
    }

    private fun loadSelectableApps(initialExcluded: Set<String>): List<InstalledAppItem> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(0L)
            )
        } else {
            @Suppress("DEPRECATION")
            packageManager.queryIntentActivities(launcherIntent, 0)
        }

        val appsByPackage = LinkedHashMap<String, InstalledAppItem>()
        resolved.forEach { info ->
            val pkg = info.activityInfo?.packageName ?: return@forEach
            if (pkg == packageName) return@forEach
            if (!appsByPackage.containsKey(pkg)) {
                val label = info.loadLabel(packageManager)?.toString()?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: pkg
                appsByPackage[pkg] = InstalledAppItem(label = label, packageName = pkg)
            }
        }

        initialExcluded.forEach { pkg ->
            if (!appsByPackage.containsKey(pkg)) {
                appsByPackage[pkg] = InstalledAppItem(
                    label = resolveAppLabel(pkg),
                    packageName = pkg
                )
            }
        }

        return appsByPackage.values.sortedWith(
            compareBy<InstalledAppItem> { !EnterKeyPolicy.isPackageExcluded(it.packageName, initialExcluded) }
                .thenBy { it.label.lowercase(Locale.ROOT) }
                .thenBy { it.packageName.lowercase(Locale.ROOT) }
        )
    }

    private fun resolveAppLabel(pkg: String): String =
        try {
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(pkg, 0)
            }
            packageManager.getApplicationLabel(appInfo)?.toString()?.trim()
                ?.takeIf { it.isNotEmpty() } ?: pkg
        } catch (_: PackageManager.NameNotFoundException) {
            pkg
        }

    private data class InstalledAppItem(
        val label: String,
        val packageName: String
    )

    private fun appCard(profile: SupportedAppProfile): View =
        sectionCard(compact = true).apply {
            val header = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            header.addView(
                textView(profile.displayName, 17f, COLOR_INK, true),
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            )
            header.addView(Switch(this@MainActivity).apply {
                contentDescription = profile.displayName
                isChecked = BridgePreferences.isAppEnabled(this@MainActivity, profile)
                setOnCheckedChangeListener { _, enabled ->
                    BridgePreferences.setAppEnabled(this@MainActivity, profile, enabled)
                }
            })
            addView(header)
            addView(textView(getString(profile.summaryResId), 14f, COLOR_MUTED).apply {
                setPadding(0, dp(4), 0, 0)
            })
        }

    private fun sectionHeading(text: String): TextView =
        textView(text, 16f, COLOR_INK, true).apply {
            setPadding(dp(2), dp(18), 0, dp(8))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

    private fun sectionCard(compact: Boolean = false): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(if (compact) 14 else 18), dp(18), dp(if (compact) 14 else 18))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(18).toFloat()
                setColor(Color.WHITE)
                setStroke(dp(1), COLOR_BORDER)
            }
            elevation = dp(2).toFloat()
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }
        }

    private fun textView(
        text: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView = TextView(this).apply {
        this.text = text
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        setLineSpacing(0f, 1.12f)
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun isBridgeServiceEnabled(): Boolean {
        val manager = getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { info ->
                info.resolveInfo.serviceInfo.packageName == packageName &&
                    info.resolveInfo.serviceInfo.name ==
                    ChatGptKeyAccessibilityService::class.java.name
            }
    }

    companion object {
        private val COLOR_BACKGROUND = Color.rgb(246, 247, 251)
        private val COLOR_INK = Color.rgb(24, 32, 52)
        private val COLOR_MUTED = Color.rgb(89, 98, 119)
        private val COLOR_PRIMARY = Color.rgb(79, 70, 229)
        private val COLOR_SUCCESS = Color.rgb(0, 128, 88)
        private val COLOR_ERROR = Color.rgb(190, 45, 55)
        private val COLOR_BORDER = Color.rgb(226, 229, 238)
    }
}
