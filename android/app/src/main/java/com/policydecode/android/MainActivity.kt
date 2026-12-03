package com.policydecode.android

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.policydecode.android.ui.MainViewModel
import com.policydecode.android.ui.components.BottomNavTab
import com.policydecode.android.ui.components.FloatingBottomNavBar
import com.policydecode.android.ui.screens.AlertPreviewOverlayScreen
import com.policydecode.android.ui.screens.HistoryScreen
import com.policydecode.android.ui.screens.HomeScreen
import com.policydecode.android.ui.screens.NotificationPreviewScreen
import com.policydecode.android.ui.screens.SettingsScreen
import com.policydecode.android.ui.screens.WelcomeScreen
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDecodeTheme
import com.policydecode.android.util.PermissionChecker

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                PolicyColors.Surface.toArgb(),
                PolicyColors.Surface.toArgb()
            ),
            navigationBarStyle = SystemBarStyle.light(
                PolicyColors.Surface.toArgb(),
                PolicyColors.Surface.toArgb()
            )
        )

        setContent {
            PolicyDecodeTheme {
                PolicyDecodeRoot(viewModel = viewModel)
            }
        }
    }
}

private enum class AppDestination {
    Welcome,
    Main,
    NotificationPreview
}

@Composable
private fun PolicyDecodeRoot(viewModel: MainViewModel) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val state by viewModel.persistedState.collectAsStateWithLifecycle()
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val activeAlert by viewModel.activeAlert.collectAsStateWithLifecycle()
    val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
    val analyzeError by viewModel.analyzeError.collectAsStateWithLifecycle()

    var destination by remember(state.onboardingCompleted) {
        mutableStateOf(if (state.onboardingCompleted) AppDestination.Main else AppDestination.Welcome)
    }
    var selectedTab by remember { mutableStateOf(BottomNavTab.Home) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        viewModel.refreshPermissions()
    }

    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !PermissionChecker.areNotificationsEnabled(context)
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            PermissionChecker.openNotificationSettings(context)
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (destination) {
            AppDestination.Welcome -> {
                WelcomeScreen(
                    permissions = permissions,
                    onEnableAccessibility = { PermissionChecker.openAccessibilitySettings(context) },
                    onEnableOverlay = { PermissionChecker.openOverlaySettings(context) },
                    onEnableNotifications = requestNotifications,
                    onStartProtection = {
                        viewModel.completeOnboarding()
                        destination = AppDestination.Main
                    }
                )
            }

            AppDestination.Main -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    when (selectedTab) {
                        BottomNavTab.Home -> HomeScreen(
                            state = state,
                            onToggleProtection = viewModel::setProtectionEnabled,
                            onCancelReminder = viewModel::cancelReminder,
                            onOpenCheck = viewModel::openRecentCheck,
                            onOpenHeroPreview = viewModel::openHeroSampleAlert
                        )

                        BottomNavTab.History -> HistoryScreen(
                            state = state,
                            isAnalyzing = isAnalyzing,
                            analyzeError = analyzeError,
                            onAnalyzePolicy = viewModel::analyzePolicyInput,
                            onOpenCheck = viewModel::openRecentCheck
                        )

                        BottomNavTab.Settings -> SettingsScreen(
                            state = state,
                            permissions = permissions,
                            onToggleProtection = viewModel::setProtectionEnabled,
                            onEnableAccessibility = { PermissionChecker.openAccessibilitySettings(context) },
                            onEnableOverlay = { PermissionChecker.openOverlaySettings(context) },
                            onEnableNotifications = requestNotifications,
                            onOpenHeroPreview = viewModel::openHeroSampleAlert,
                            onOpenNotificationPreview = { destination = AppDestination.NotificationPreview },
                            onOpenSetup = { destination = AppDestination.Welcome }
                        )
                    }

                    FloatingBottomNavBar(
                        selectedTab = selectedTab,
                        onSelectTab = { selectedTab = it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }
            }

            AppDestination.NotificationPreview -> {
                NotificationPreviewScreen(
                    onOpenToCancel = {
                        PermissionChecker.openSubscriptionCancelDestination(context, "in.startv.hotstar")
                    },
                    onSnooze = viewModel::snoozePreviewReminder,
                    onSendLiveNotification = viewModel::triggerLiveNotificationPreview,
                    onBack = { destination = AppDestination.Main }
                )
            }
        }

        // Screen 3 (Hero): Frosted White Alert Bottom Sheet over softly blurred checkout
        val currentAlert = activeAlert
        AnimatedVisibility(
            visible = currentAlert != null,
            enter = fadeIn(tween(220)) + slideInVertically(
                animationSpec = tween(260, easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)),
                initialOffsetY = { it / 2 }
            ),
            exit = fadeOut(tween(160)) + slideOutVertically(
                animationSpec = tween(160),
                targetOffsetY = { it / 2 }
            )
        ) {
            if (currentAlert != null) {
                AlertPreviewOverlayScreen(
                    alert = currentAlert,
                    onSetReminderAndContinue = { enabled, days ->
                        viewModel.setReminderFromAlert(currentAlert, enabled, days)
                    },
                    onDismiss = viewModel::dismissActiveAlert
                )
            }
        }
    }
}
