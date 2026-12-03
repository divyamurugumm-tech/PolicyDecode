package com.policydecode.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.policydecode.android.data.model.PolicyPersistedState
import com.policydecode.android.data.model.RecentCheck
import com.policydecode.android.data.model.RiskLevel
import com.policydecode.android.data.model.UpcomingReminder
import com.policydecode.android.ui.components.AppIconBadge
import com.policydecode.android.ui.components.LuxuryIvoryCard
import com.policydecode.android.ui.components.LuxuryWhiteCard
import com.policydecode.android.ui.components.StatusChip
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDimens
import com.policydecode.android.ui.theme.PolicyType
import com.policydecode.android.ui.theme.policyCardShadow
import java.util.Calendar

@Composable
fun HomeScreen(
    state: PolicyPersistedState,
    onToggleProtection: (Boolean) -> Unit,
    onCancelReminder: (UpcomingReminder) -> Unit,
    onOpenCheck: (RecentCheck) -> Unit,
    onOpenHeroPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PolicyColors.Surface)
            .verticalScroll(rememberScrollState())
            .padding(
                start = PolicyDimens.PageMargin,
                end = PolicyDimens.PageMargin,
                top = PolicyDimens.GutterLg,
                bottom = 112.dp
            ),
        verticalArrangement = Arrangement.spacedBy(PolicyDimens.GutterLg)
    ) {
        // Top row: Serif greeting + "Protection on" pill toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timeOfDayGreeting(),
                style = PolicyType.HeadlineLg,
                color = PolicyColors.Ink
            )

            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = PolicyDimens.TapTarget)
                    .policyCardShadow(CircleShape)
                    .clip(CircleShape)
                    .clickable(role = Role.Switch) {
                        onToggleProtection(!state.protectionEnabled)
                    },
                shape = CircleShape,
                color = PolicyColors.SurfaceIvory,
                border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                if (state.protectionEnabled) PolicyColors.Emerald else PolicyColors.LightGrey
                            )
                    )
                    Text(
                        text = if (state.protectionEnabled) "Protection on" else "Protection off",
                        style = PolicyType.LabelMd,
                        color = PolicyColors.Ink
                    )
                }
            }
        }

        // Single large ivory card with two stats separated by a thin gold hairline
        LuxuryIvoryCard(
            contentPadding = PaddingValues(20.dp),
            onClick = onOpenHeroPreview
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = state.termsCheckedCount.toString(),
                        style = PolicyType.DisplayLgMobile,
                        color = PolicyColors.Ink
                    )
                    Text(
                        text = "terms checked",
                        style = PolicyType.BodySm,
                        color = PolicyColors.WarmGrey
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(48.dp)
                        .background(PolicyColors.Gold.copy(alpha = 0.6f))
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = state.risksCaughtCount.toString(),
                        style = PolicyType.DisplayLgMobile,
                        color = PolicyColors.Ink
                    )
                    Text(
                        text = "risks caught",
                        style = PolicyType.BodySm,
                        color = PolicyColors.WarmGrey
                    )
                }
            }
        }

        // Upcoming reminders section
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Upcoming reminders",
                style = PolicyType.HeadlineMd,
                color = PolicyColors.Ink
            )

            if (state.upcomingReminders.isEmpty()) {
                LuxuryIvoryCard(contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "No upcoming trial renewals",
                        style = PolicyType.TitleMd,
                        color = PolicyColors.Ink
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "When Trial Guard catches an auto-renewing trial, your reminder will appear here.",
                        style = PolicyType.BodySm,
                        color = PolicyColors.WarmGrey
                    )
                }
            } else {
                state.upcomingReminders.forEach { reminder ->
                    UpcomingReminderCard(
                        reminder = reminder,
                        onCancelNow = { onCancelReminder(reminder) }
                    )
                }
            }
        }

        // Recent checks section
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Recent checks",
                style = PolicyType.HeadlineMd,
                color = PolicyColors.Ink
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
                state.recentChecks.take(5).forEach { check ->
                    RecentCheckRow(
                        check = check,
                        onClick = { onOpenCheck(check) }
                    )
                    HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
                }
            }
        }
    }
}

@Composable
private fun UpcomingReminderCard(
    reminder: UpcomingReminder,
    onCancelNow: () -> Unit
) {
    LuxuryWhiteCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AppIconBadge(appName = reminder.appName)
                Column {
                    Text(
                        text = reminder.appName,
                        style = PolicyType.TitleMd,
                        color = PolicyColors.Ink
                    )
                    Text(
                        text = "${reminder.amountLabel} on ${reminder.renewalDateLabel}",
                        style = PolicyType.BodySm,
                        color = PolicyColors.WarmGrey
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusChip(
                text = "in ${reminder.daysUntilRenewal} days",
                containerColor = PolicyColors.RiskAmberContainer,
                contentColor = PolicyColors.OnRiskAmberContainer
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
        Spacer(modifier = Modifier.height(4.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = onCancelNow,
                modifier = Modifier.defaultMinSize(minHeight = PolicyDimens.TapTarget),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Cancel now",
                    style = PolicyType.LabelLg,
                    color = PolicyColors.Emerald
                )
            }
        }
    }
}

@Composable
fun RecentCheckRow(
    check: RecentCheck,
    onClick: () -> Unit
) {
    val dotColor = when (check.riskLevel) {
        RiskLevel.RED -> PolicyColors.RiskRed
        RiskLevel.YELLOW -> PolicyColors.RiskAmber
        RiskLevel.GREEN -> PolicyColors.RiskGreen
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PolicyDimens.TapTarget)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = check.appName,
                style = PolicyType.TitleMd,
                color = PolicyColors.Ink
            )
            Text(
                text = check.summary,
                style = PolicyType.BodySm,
                color = PolicyColors.WarmGrey
            )
        }
    }
}

private fun timeOfDayGreeting(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String =
    when (hourOfDay) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }
