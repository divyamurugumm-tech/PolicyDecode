package com.policydecode.android.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.policydecode.android.data.model.FlagSeverity
import com.policydecode.android.data.model.PolicyAnalysisAlert
import com.policydecode.android.data.model.PolicyFlag
import com.policydecode.android.data.model.RiskLevel
import com.policydecode.android.ui.components.EmeraldPillButton
import com.policydecode.android.ui.components.GoldVerifiedBadge
import com.policydecode.android.ui.components.LuxuryToggle
import com.policydecode.android.ui.components.PolicyIcons
import com.policydecode.android.ui.components.QuietTextButton
import com.policydecode.android.ui.components.StatusChip
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDimens
import com.policydecode.android.ui.theme.PolicyType
import com.policydecode.android.ui.theme.policyCardShadow

/**
 * Screen 3 (Hero): Frosted white bottom sheet rising over a softly blurred "Pay Rs 1" checkout backdrop.
 */
@Composable
fun AlertPreviewOverlayScreen(
    alert: PolicyAnalysisAlert,
    onSetReminderAndContinue: (trialGuardEnabled: Boolean, reminderDays: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PolicyColors.SurfaceContainer)
    ) {
        // Softly blurred subscription "Pay Rs 1" checkout behind the sheet
        BlurredCheckoutBackdrop(
            appName = alert.appName,
            amountLabel = alert.checkoutAmountLabel,
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .blur(6.dp)
                .alpha(0.88f)
        )

        // Soft warm ink scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PolicyColors.ScrimInk)
                .clickable(onClick = onDismiss)
        )

        // Frosted white bottom sheet
        AlertBottomSheetContent(
            alert = alert,
            onSetReminderAndContinue = onSetReminderAndContinue,
            onDismiss = onDismiss,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/**
 * Reusable frosted white Alert Bottom Sheet shared between the in-app Hero screen and the
 * system-wide TYPE_APPLICATION_OVERLAY window.
 */
@Composable
fun AlertBottomSheetContent(
    alert: PolicyAnalysisAlert,
    onSetReminderAndContinue: (trialGuardEnabled: Boolean, reminderDays: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val defaultDays = (alert.trialDays - alert.remindDaysBefore).coerceIn(1, 89)
    var reminderDays by remember(alert.id) { mutableIntStateOf(defaultDays) }
    var trialGuardEnabled by remember(alert.id) { mutableStateOf(true) }
    val expandedMap = remember(alert.id) {
        mutableStateMapOf<Int, Boolean>().apply {
            if (alert.flags.isNotEmpty()) put(0, true)
        }
    }

    val sheetShape = RoundedCornerShape(topStart = PolicyDimens.SheetRadius, topEnd = PolicyDimens.SheetRadius)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .policyCardShadow(sheetShape),
        shape = sheetShape,
        color = PolicyColors.Surface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = PolicyDimens.PageMargin,
                    end = PolicyDimens.PageMargin,
                    top = 12.dp,
                    bottom = PolicyDimens.GutterLg
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Grab handle
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(PolicyColors.Outline)
            )

            // Top row: risk chip + app name + serif title
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val (chipBg, chipFg, dotColor) = when (alert.riskLevel) {
                        RiskLevel.RED -> Triple(
                            PolicyColors.RiskRedContainer,
                            PolicyColors.RiskRed,
                            PolicyColors.RiskRed
                        )
                        RiskLevel.YELLOW -> Triple(
                            PolicyColors.RiskAmberContainer,
                            PolicyColors.OnRiskAmberContainer,
                            PolicyColors.RiskAmber
                        )
                        RiskLevel.GREEN -> Triple(
                            PolicyColors.RiskGreenContainer,
                            PolicyColors.OnRiskGreenContainer,
                            PolicyColors.RiskGreen
                        )
                    }

                    StatusChip(
                        text = alert.riskLevel.badgeLabel,
                        containerColor = chipBg,
                        contentColor = chipFg,
                        dotColor = dotColor,
                        uppercase = true
                    )

                    Text(
                        text = alert.appName,
                        style = PolicyType.TitleMd,
                        color = PolicyColors.Ink
                    )
                }

                Text(
                    text = alert.headlineTitle,
                    style = PolicyType.HeadlineLg,
                    color = PolicyColors.Ink
                )
            }

            // Flag rows on ivory cards with thin colored left borders
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                alert.flags.forEachIndexed { index, flag ->
                    FlagRowCard(
                        flag = flag,
                        expanded = expandedMap[index] == true,
                        onToggleExpand = {
                            expandedMap[index] = !(expandedMap[index] == true)
                        }
                    )
                }
            }

            // Emerald-tinted Trial Guard panel
            TrialGuardPanel(
                enabled = trialGuardEnabled,
                onToggleEnabled = { trialGuardEnabled = it },
                remindDaysBefore = alert.remindDaysBefore,
                reminderDays = reminderDays,
                onStepDays = { delta ->
                    reminderDays = (reminderDays + delta).coerceIn(1, 89)
                }
            )

            // Bottom CTA + Dismiss
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EmeraldPillButton(
                    text = if (trialGuardEnabled) "Set reminder and continue" else "Continue without reminder",
                    onClick = { onSetReminderAndContinue(trialGuardEnabled, reminderDays) }
                )

                QuietTextButton(
                    text = "Dismiss",
                    onClick = onDismiss,
                    color = PolicyColors.WarmGrey,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FlagRowCard(
    flag: PolicyFlag,
    expanded: Boolean,
    onToggleExpand: () -> Unit
) {
    val accentColor = when (flag.severity) {
        FlagSeverity.HIGH -> PolicyColors.RiskRed
        FlagSeverity.MEDIUM -> PolicyColors.RiskAmber
        FlagSeverity.LOW -> PolicyColors.RiskGreen
    }
    val icon = when {
        flag.category.contains("refund", ignoreCase = true) || flag.severity == FlagSeverity.HIGH ->
            PolicyIcons.XCircle
        flag.category.contains("cancel", ignoreCase = true) -> PolicyIcons.Clock
        else -> PolicyIcons.RefreshCycle
    }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "quoteChevron"
    )

    val cardShape = RoundedCornerShape(PolicyDimens.CardRadius)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = cardShape,
        color = PolicyColors.SurfaceIvory,
        border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Thin colored left accent line clipped by cardShape
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(16.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = flag.title,
                            style = PolicyType.TitleMd,
                            color = PolicyColors.Ink,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (flag.verified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            GoldVerifiedBadge()
                        }
                    }

                    if (flag.explanation.isNotBlank()) {
                        Text(
                            text = flag.explanation,
                            style = PolicyType.BodySm,
                            color = PolicyColors.WarmGrey
                        )
                    }

                    if (flag.quote.isNotBlank()) {
                        Row(
                            modifier = Modifier
                                .defaultMinSize(minHeight = 36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onToggleExpand)
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "See exact quote",
                                style = PolicyType.LabelMd,
                                color = PolicyColors.WarmGrey
                            )
                            Icon(
                                imageVector = PolicyIcons.ChevronDown,
                                contentDescription = if (expanded) "Collapse quote" else "Expand quote",
                                tint = PolicyColors.WarmGrey,
                                modifier = Modifier
                                    .size(14.dp)
                                    .rotate(chevronRotation)
                            )
                        }

                        AnimatedVisibility(
                            visible = expanded,
                            enter = fadeIn(tween(160)) + expandVertically(tween(160)),
                            exit = fadeOut(tween(140)) + shrinkVertically(tween(140))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PolicyColors.Surface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .fillMaxHeight()
                                        .background(PolicyColors.Gold)
                                )
                                Text(
                                    text = "\"${flag.quote}\"",
                                    style = PolicyType.QuoteSerif,
                                    color = PolicyColors.Ink,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrialGuardPanel(
    enabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    remindDaysBefore: Int,
    reminderDays: Int,
    onStepDays: (Int) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(PolicyDimens.CardRadius),
        color = PolicyColors.EmeraldContainer,
        border = BorderStroke(1.dp, PolicyColors.EmeraldBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = PolicyIcons.ShieldCheck,
                        contentDescription = null,
                        tint = PolicyColors.Emerald,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = "TRIAL GUARD",
                            style = PolicyType.LabelSm,
                            color = PolicyColors.OnEmeraldContainer
                        )
                        Text(
                            text = "Remind me $remindDaysBefore days before it renews",
                            style = PolicyType.BodySm,
                            color = PolicyColors.OnEmeraldContainer
                        )
                    }
                }

                LuxuryToggle(
                    checked = enabled,
                    onCheckedChange = onToggleEnabled,
                    contentDescription = "Enable Trial Guard"
                )
            }

            HorizontalDivider(thickness = 1.dp, color = PolicyColors.EmeraldBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reminder timing",
                    style = PolicyType.BodySm,
                    color = PolicyColors.OnEmeraldContainer
                )

                Surface(
                    shape = CircleShape,
                    color = PolicyColors.Surface,
                    border = BorderStroke(1.dp, PolicyColors.EmeraldBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(PolicyDimens.TapTarget)
                                .clip(CircleShape)
                                .clickable(enabled = enabled) { onStepDays(-1) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PolicyIcons.Minus,
                                contentDescription = "Decrease days",
                                tint = if (enabled) PolicyColors.Ink else PolicyColors.LightGrey,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Text(
                            text = if (reminderDays == 1) "1 day" else "$reminderDays days",
                            style = PolicyType.LabelLg,
                            color = if (enabled) PolicyColors.Ink else PolicyColors.LightGrey,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Box(
                            modifier = Modifier
                                .size(PolicyDimens.TapTarget)
                                .clip(CircleShape)
                                .clickable(enabled = enabled) { onStepDays(1) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PolicyIcons.Plus,
                                contentDescription = "Increase days",
                                tint = if (enabled) PolicyColors.Ink else PolicyColors.LightGrey,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BlurredCheckoutBackdrop(
    appName: String,
    amountLabel: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(PolicyColors.Surface)
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = appName, style = PolicyType.TitleMd, color = PolicyColors.Ink)
            Text(text = "CHECKOUT", style = PolicyType.LabelSm, color = PolicyColors.WarmGrey)
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = PolicyColors.SurfaceIvory,
            border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(text = "SUPER PLAN TRIAL", style = PolicyType.LabelSm, color = PolicyColors.WarmGrey)
                Text(text = "Pay $amountLabel", style = PolicyType.DisplayLgMobile, color = PolicyColors.Ink)
                Text(text = "30-day introductory access", style = PolicyType.BodySm, color = PolicyColors.WarmGrey)
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = PolicyColors.SurfaceIvory,
            border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "UPI Autopay", style = PolicyType.TitleMd, color = PolicyColors.Ink)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(PolicyColors.Surface)
                        .border(1.dp, PolicyColors.OutlineVariant, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(text = "aarav@okicici", style = PolicyType.BodySm, color = PolicyColors.WarmGrey)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(CircleShape)
                        .background(PolicyColors.SurfaceContainer)
                        .border(1.dp, PolicyColors.Outline, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Pay $amountLabel via UPI", style = PolicyType.LabelLg, color = PolicyColors.Ink)
                }
            }
        }
    }
}
