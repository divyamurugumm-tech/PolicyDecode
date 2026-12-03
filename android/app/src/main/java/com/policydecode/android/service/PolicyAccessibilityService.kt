package com.policydecode.android.service

import android.accessibilityservice.AccessibilityService
import android.content.pm.PackageManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.policydecode.android.PolicyDecodeApp
import com.policydecode.android.overlay.OverlayAlertService
import com.policydecode.android.util.PermissionChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PolicyAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var debounceJob: Job? = null
    private var lastAnalyzedHash: String? = null

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return
        if (packageName == this.packageName || packageName in IGNORED_PACKAGES) return

        val app = applicationContext as? PolicyDecodeApp ?: return
        if (!app.repository.state.value.protectionEnabled) return

        val root = rootInActiveWindow ?: return
        val extracted = collectWindowText(root)
        if (!PolicyTextExtractor.isRelevantCheckoutOrPolicyScreen(extracted)) return

        val contentHash = PolicyTextExtractor.hashContent("$packageName|$extracted")
        if (contentHash == lastAnalyzedHash) return

        debounceJob?.cancel()
        debounceJob = serviceScope.launch {
            delay(1200L)
            if (contentHash == lastAnalyzedHash) return@launch
            lastAnalyzedHash = contentHash

            val appName = resolveAppName(packageName)
            val amountLabel = PolicyTextExtractor.extractCheckoutAmount(extracted)
            val result = app.apiClient.analyzeText(text = extracted, appName = appName)

            result.onSuccess { response ->
                val alert = app.apiClient.toAlert(
                    response = response,
                    appName = appName,
                    packageName = packageName,
                    checkoutAmountLabel = amountLabel
                )
                app.repository.recordAnalysis(alert)
                app.repository.openAlert(alert)

                if (PermissionChecker.isOverlayPermissionGranted(this@PolicyAccessibilityService)) {
                    OverlayAlertService.show(this@PolicyAccessibilityService, alert)
                }
            }
        }
    }

    override fun onInterrupt() {
        debounceJob?.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun resolveAppName(packageName: String): String = try {
        val info = packageManager.getApplicationInfo(packageName, 0)
        packageManager.getApplicationLabel(info).toString()
    } catch (_: PackageManager.NameNotFoundException) {
        packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }

    private fun collectWindowText(root: AccessibilityNodeInfo): String {
        val builder = StringBuilder()
        val stack = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
        stack.add(root to 0)
        var visited = 0

        while (stack.isNotEmpty() && visited < MAX_NODES) {
            val (node, depth) = stack.removeFirst()
            visited++

            val text = node.text?.toString()?.trim()
            if (!text.isNullOrEmpty()) {
                builder.append(text).append('\n')
            }
            val desc = node.contentDescription?.toString()?.trim()
            if (!desc.isNullOrEmpty() && desc != text) {
                builder.append(desc).append('\n')
            }

            if (depth < MAX_DEPTH) {
                for (i in 0 until node.childCount) {
                    node.getChild(i)?.let { child ->
                        stack.add(child to (depth + 1))
                    }
                }
            }
        }
        return builder.toString()
    }

    companion object {
        private const val MAX_NODES = 250
        private const val MAX_DEPTH = 18
        private val IGNORED_PACKAGES = setOf(
            "com.android.systemui",
            "com.google.android.inputmethod.latin",
            "com.android.launcher",
            "com.google.android.apps.nexuslauncher"
        )
    }
}
