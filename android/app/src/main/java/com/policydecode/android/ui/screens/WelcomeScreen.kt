package com.policydecode.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.policydecode.android.data.model.PermissionStatus
import com.policydecode.android.ui.components.EmeraldPillButton
import com.policydecode.android.ui.components.LuxuryIvoryCard
import com.policydecode.android.ui.components.PolicyIcons
import com.policydecode.android.ui.components.StatusChip
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDimens
import com.policydecode.android.ui.theme.PolicyType

@Composable
fun WelcomeScreen(
    permissions: PermissionStatus,
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onEnableNotifications: () -> Unit,
    onStartProtection: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PolicyColors.Surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = PolicyDimens.PageMargin, vertical = PolicyDimens.GutterLg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PolicyDimens.GutterLg)) {
            // Brand lockup + editorial serif headline
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PolicyColors.EmeraldContainer)
                            .border(BorderStroke(1.dp, PolicyColors.EmeraldBorder), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = PolicyIcons.ShieldCheck,
                            contentDescription = "PolicyDecode Shield",
                            tint = PolicyColors.Emerald,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "PolicyDecode",
                            style = PolicyType.TitleMd,
                            color = PolicyColors.Ink
                        )
                        Text(
                            text = "KNOW BEFORE YOU AGREE",
                            style = PolicyType.LabelSm,
                            color = PolicyColors.WarmGrey
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Read less.\nKnow more.",
                        style = PolicyType.DisplayLgMobile,
                        color = PolicyColors.Ink
                    )
                    Text(
                        text = "PolicyDecode quietly checks the terms before you agree.",
                        style = PolicyType.BodyMd,
                        color = PolicyColors.WarmGrey
                    )
                }
            }

            // Three step rows on warm ivory cards
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                PermissionStepCard(
                    icon = PolicyIcons.AccessibilityFigure,
                    title = "Accessibility access",
                    reason = "Reads policy text on checkout screens",
                    isDone = permissions.accessibilityEnabled,
                    onEnableClick = onEnableAccessibility
                )

                PermissionStepCard(
                    icon = PolicyIcons.Layers,
                    title = "Display over other apps",
                    reason = "Shows alert sheet before you pay",
                    isDone = permissions.overlayEnabled,
                    onEnableClick = onEnableOverlay
                )

                PermissionStepCard(
                    icon = PolicyIcons.Bell,
                    title = "Notifications",
                    reason = "Alerts before trials renew",
                    isDone = permissions.notificationsEnabled,
                    onEnableClick = onEnableNotifications
                )
            }
        }

        Spacer(modifier = Modifier.height(PolicyDimens.GutterLg))

        // Footnote & full-width emerald pill CTA
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "We read only terms and payment screens. Nothing is stored.",
                style = PolicyType.BodySm,
                color = PolicyColors.LightGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            EmeraldPillButton(
                text = "Start protection",
                onClick = onStartProtection
            )
        }
    }
}

@Composable
private fun PermissionStepCard(
    icon: ImageVector,
    title: String,
    reason: String,
    isDone: Boolean,
    onEnableClick: () -> Unit
) {
    LuxuryIvoryCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PolicyColors.Surface)
                        .border(1.dp, PolicyColors.OutlineVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isDone) PolicyColors.Emerald else PolicyColors.Ink,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = title,
                        style = PolicyType.TitleMd,
                        color = PolicyColors.Ink
                    )
                    Text(
                        text = reason,
                        style = PolicyType.BodySm,
                        color = PolicyColors.WarmGrey
                    )
                }
            }

            Spacer(modifier = Modifier.size(8.dp))

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                StatusChip(
                    text = if (isDone) "Done" else "Pending",
                    containerColor = if (isDone) {
                        PolicyColors.RiskGreenContainer
                    } else {
                        PolicyColors.SurfaceContainer
                    },
                    contentColor = if (isDone) {
                        PolicyColors.OnRiskGreenContainer
                    } else {
                        PolicyColors.WarmGrey
                    }
                )

                if (!isDone) {
                    TextButton(
                        onClick = onEnableClick,
                        modifier = Modifier.defaultMinSize(minHeight = PolicyDimens.TapTarget),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Enable",
                            style = PolicyType.LabelMd,
                            color = PolicyColors.Emerald
                        )
                    }
                }
            }
        }
    }
}
