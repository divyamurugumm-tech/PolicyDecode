package com.policydecode.android.overlay

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.policydecode.android.PolicyDecodeApp
import com.policydecode.android.data.model.PolicyAnalysisAlert
import com.policydecode.android.notification.ReminderScheduler
import com.policydecode.android.ui.screens.AlertBottomSheetContent
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDecodeTheme
import kotlinx.serialization.json.Json

class OverlayAlertService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayView: ComposeView? = null
    private var lifecycleOwner: OverlayLifecycleOwner? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val rawAlert = intent?.getStringExtra(EXTRA_ALERT_JSON)
        val alert = rawAlert?.let {
            runCatching { Json.decodeFromString(PolicyAnalysisAlert.serializer(), it) }.getOrNull()
        } ?: (applicationContext as? PolicyDecodeApp)?.repository?.activeAlert?.value

        if (alert != null) {
            showOverlay(alert)
        } else {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    private fun showOverlay(alert: PolicyAnalysisAlert) {
        removeOverlay()

        val owner = OverlayLifecycleOwner().apply {
            performRestore()
            handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
            handleLifecycleEvent(Lifecycle.Event.ON_START)
            handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        lifecycleOwner = owner

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeViewModelStoreOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent {
                PolicyDecodeTheme {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PolicyColors.ScrimInk)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { dismissAndStop() }
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        AlertBottomSheetContent(
                            alert = alert,
                            onSetReminderAndContinue = { enabled, days ->
                                val app = applicationContext as? PolicyDecodeApp
                                if (enabled && app != null) {
                                    val reminder = app.repository.scheduleTrialGuardReminder(alert, days)
                                    ReminderScheduler.schedule(this@OverlayAlertService, reminder)
                                }
                                dismissAndStop()
                            },
                            onDismiss = { dismissAndStop() }
                        )
                    }
                }
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM
        }

        overlayView = composeView
        windowManager.addView(composeView, params)
    }

    private fun dismissAndStop() {
        removeOverlay()
        stopSelf()
    }

    private fun removeOverlay() {
        overlayView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: IllegalArgumentException) {
                // View was already detached from WindowManager
            }
        }
        overlayView = null
        lifecycleOwner?.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleOwner?.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        lifecycleOwner?.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        lifecycleOwner?.viewModelStore?.clear()
        lifecycleOwner = null
    }

    override fun onDestroy() {
        super.onDestroy()
        removeOverlay()
    }

    private class OverlayLifecycleOwner :
        LifecycleOwner,
        ViewModelStoreOwner,
        SavedStateRegistryOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)
        private val store = ViewModelStore()
        private val savedStateController = SavedStateRegistryController.create(this)

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val viewModelStore: ViewModelStore get() = store
        override val savedStateRegistry: SavedStateRegistry
            get() = savedStateController.savedStateRegistry

        fun performRestore() {
            savedStateController.performRestore(null)
        }

        fun handleLifecycleEvent(event: Lifecycle.Event) {
            lifecycleRegistry.handleLifecycleEvent(event)
        }
    }

    companion object {
        private const val EXTRA_ALERT_JSON = "extra_alert_json"

        fun show(context: Context, alert: PolicyAnalysisAlert) {
            val intent = Intent(context, OverlayAlertService::class.java).apply {
                putExtra(EXTRA_ALERT_JSON, Json.encodeToString(PolicyAnalysisAlert.serializer(), alert))
            }
            context.startService(intent)
        }
    }
}
