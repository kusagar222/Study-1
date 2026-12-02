package com.example.browser

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsClient
import androidx.browser.customtabs.CustomTabsIntent
import androidx.browser.customtabs.CustomTabsService
import androidx.browser.customtabs.CustomTabsServiceConnection
import androidx.browser.customtabs.CustomTabsSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ChromeStudyLauncher {
    private const val TAG = "ChromeStudyLauncher"
    private const val CHROME_PACKAGE = "com.android.chrome"
    private val CHROME_PACKAGES = listOf(
        CHROME_PACKAGE,
        "com.chrome.beta",
        "com.chrome.dev",
        "com.chrome.canary",
    )

    private var serviceConnection: CustomTabsServiceConnection? = null
    private var customTabsClient: CustomTabsClient? = null
    private var customTabsSession: CustomTabsSession? = null
    private var boundPackage: String? = null

    private val _chromeSessionReady = MutableStateFlow(false)
    val chromeSessionReady: StateFlow<Boolean> = _chromeSessionReady.asStateFlow()

    fun isSafeWebUrl(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.length < 8 || trimmed.length > 1000) return false
        val uri = try {
            Uri.parse(trimmed)
        } catch (_: Exception) {
            return false
        }
        val scheme = uri.scheme?.lowercase()
        return (scheme == "https" || scheme == "http") && !uri.host.isNullOrBlank()
    }

    fun isChromeInstalled(context: Context): Boolean {
        return CHROME_PACKAGES.any { pkg -> isPackageInstalled(context, pkg) }
    }

    private fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: PackageManager.NameNotFoundException) {
            false
        }
    }

    /**
     * Binds directly to the phone's original Google Chrome CustomTabsService and warms up
     * a persistent Chrome session so cookies, localStorage, login tokens, and generated keys
     * stay 100% shared and synced with Chrome.
     */
    fun bindChromeService(context: Context) {
        if (serviceConnection != null) return
        val appContext = context.applicationContext
        val targetPackage = resolvePreferredCustomTabsPackage(appContext) ?: return

        val connection = object : CustomTabsServiceConnection() {
            override fun onCustomTabsServiceConnected(
                name: ComponentName,
                client: CustomTabsClient,
            ) {
                customTabsClient = client
                boundPackage = name.packageName
                client.warmup(0L)
                customTabsSession = client.newSession(null)
                _chromeSessionReady.value = true
                Log.d(TAG, "Bound to original Chrome CustomTabsService: ${name.packageName}")
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                customTabsClient = null
                customTabsSession = null
                boundPackage = null
                _chromeSessionReady.value = false
            }
        }

        val bound = try {
            CustomTabsClient.bindCustomTabsService(appContext, targetPackage, connection)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to bind Chrome CustomTabsService", e)
            false
        }
        if (bound) {
            serviceConnection = connection
        }
    }

    fun unbindChromeService(context: Context) {
        val connection = serviceConnection ?: return
        try {
            context.applicationContext.unbindService(connection)
        } catch (_: Exception) {
            // Already unbound
        } finally {
            serviceConnection = null
            customTabsClient = null
            customTabsSession = null
            boundPackage = null
            _chromeSessionReady.value = false
        }
    }

    fun prefetchStudyUrls(urls: List<String>) {
        val session = customTabsSession ?: return
        val safeUris = urls
            .asSequence()
            .filter { isSafeWebUrl(it) }
            .map { Uri.parse(it.trim()) }
            .distinct()
            .take(5)
            .toList()
        if (safeUris.isEmpty()) return

        val primary = safeUris.first()
        val extras = safeUris.drop(1).map { uri ->
            Bundle().apply { putParcelable(CustomTabsService.KEY_URL, uri) }
        }
        try {
            session.mayLaunchUrl(primary, null, extras)
        } catch (e: Exception) {
            Log.w(TAG, "Prefetching Chrome Custom Tab URLs skipped", e)
        }
    }

    /**
     * Launches the study module URL directly inside the phone's original Google Chrome
     * using the persistent CustomTabsSession so all Chrome cookies, localStorage,
     * site data, sessions, and generated keys sync seamlessly with Chrome.
     */
    fun openInOriginalChrome(context: Context, rawUrl: String): Boolean {
        if (!isSafeWebUrl(rawUrl)) {
            Log.w(TAG, "Blocked unsafe URL scheme: $rawUrl")
            return false
        }

        val uri = Uri.parse(rawUrl.trim())
        val darkToolbarParams = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(Color.parseColor("#081124"))
            .setNavigationBarColor(Color.parseColor("#050A14"))
            .setSecondaryToolbarColor(Color.parseColor("#0F1D36"))
            .build()

        val builder = CustomTabsIntent.Builder(customTabsSession)
            .setColorScheme(CustomTabsIntent.COLOR_SCHEME_DARK)
            .setDefaultColorSchemeParams(darkToolbarParams)
            .setShowTitle(true)
            .setUrlBarHidingEnabled(true)
            .setShareState(CustomTabsIntent.SHARE_STATE_ON)

        val customTabsIntent = builder.build()
        customTabsIntent.intent.putExtra(
            Intent.EXTRA_REFERRER,
            Uri.parse("android-app://${context.packageName}"),
        )

        val preferredPackage = boundPackage ?: resolvePreferredCustomTabsPackage(context)
        if (preferredPackage != null) {
            customTabsIntent.intent.setPackage(preferredPackage)
        }

        return try {
            customTabsIntent.launchUrl(context, uri)
            true
        } catch (e: ActivityNotFoundException) {
            Log.w(TAG, "Custom Tabs provider unavailable, falling back to browser intent", e)
            try {
                val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                }
                context.startActivity(fallback)
                true
            } catch (ex: Exception) {
                Log.e(TAG, "No browser available to open URL", ex)
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to launch Chrome Custom Tab", e)
            false
        }
    }

    private fun resolvePreferredCustomTabsPackage(context: Context): String? {
        val exactChrome = CHROME_PACKAGES.firstOrNull { isPackageInstalled(context, it) }
        if (exactChrome != null) return exactChrome
        return try {
            CustomTabsClient.getPackageName(context, CHROME_PACKAGES, false)
        } catch (_: Exception) {
            null
        }
    }
}
