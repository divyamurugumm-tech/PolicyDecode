package com.policydecode.android.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.policydecode.android.data.model.PermissionStatus
import com.policydecode.android.data.model.PolicyPersistedState
import com.policydecode.android.data.model.RecentCheck
import com.policydecode.android.data.model.RiskLevel
import com.policydecode.android.ui.components.EmeraldPillButton
import com.policydecode.android.ui.components.LuxuryIvoryCard
import com.policydecode.android.ui.components.LuxuryToggle
import com.policydecode.android.ui.components.LuxuryWhiteCard
import com.policydecode.android.ui.components.QuietTextButton
import com.policydecode.android.ui.components.StatusChip
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDimens
import com.policydecode.android.ui.theme.PolicyType

@Composable
fun HistoryScreen(
    state: PolicyPersistedState,
    isAnalyzing: Boolean,
    analyzeError: String?,
    onAnalyzePolicy: (appName: String, input: String) -> Unit,
    onOpenCheck: (RecentCheck) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf<RiskLevel?>(null) }
    var appNameInput by remember { mutableStateOf("Jio Hotstar") }
    var policyInput by remember { mutableStateOf("") }

    val filteredChecks = remember(state.recentChecks, selectedFilter) {
        if (selectedFilter == null) state.recentChecks
        else state.recentChecks.filter { it.riskLevel == selectedFilter }
    }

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
        Text(
            text = "History",
            style = PolicyType.HeadlineLg,
            color = PolicyColors.Ink
        )

        // Manual policy / URL decoder powered by POST /analyze
        LuxuryIvoryCard(contentPadding = PaddingValues(16.dp)) {
            Text(
                text = "Decode a policy now",
                style = PolicyType.TitleMd,
                color = PolicyColors.Ink
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Paste terms text (200+ chars) or a policy URL to check live.",
                style = PolicyType.BodySm,
                color = PolicyColors.WarmGrey
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = appNameInput,
                onValueChange = { appNameInput = it },
                label = { Text("App or service", style = PolicyType.LabelMd) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PolicyColors.Emerald,
                    unfocusedBorderColor = PolicyColors.OutlineVariant,
                    focusedContainerColor = PolicyColors.Surface,
                    unfocusedContainerColor = PolicyColors.Surface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = policyInput,
                onValueChange = { policyInput = it },
                label = { Text("Policy URL or terms text", style = PolicyType.LabelMd) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PolicyColors.Emerald,
                    unfocusedBorderColor = PolicyColors.OutlineVariant,
                    focusedContainerColor = PolicyColors.Surface,
                    unfocusedContainerColor = PolicyColors.Surface
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (!analyzeError.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = analyzeError,
                    style = PolicyType.BodySm,
                    color = PolicyColors.RiskRed
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            EmeraldPillButton(
                text = if (isAnalyzing) "Analyzing terms..." else "Decode terms",
                enabled = !isAnalyzing && policyInput.trim().isNotEmpty(),
                onClick = { onAnalyzePolicy(appNameInput.trim(), policyInput.trim()) }
            )
        }

        // Risk filters
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterPill("All", selected = selectedFilter == null) { selectedFilter = null }
            FilterPill("High", selected = selectedFilter == RiskLevel.RED) { selectedFilter = RiskLevel.RED }
            FilterPill("Medium", selected = selectedFilter == RiskLevel.YELLOW) { selectedFilter = RiskLevel.YELLOW }
            FilterPill("Low", selected = selectedFilter == RiskLevel.GREEN) { selectedFilter = RiskLevel.GREEN }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
            filteredChecks.forEach { check ->
                RecentCheckRow(check = check, onClick = { onOpenCheck(check) })
                HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
            }
        }
    }
}

@Composable
private fun FilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.defaultMinSize(minHeight = 40.dp),
        shape = CircleShape,
        border = BorderStroke(
            1.dp,
            if (selected) PolicyColors.EmeraldBorder else PolicyColors.OutlineVariant
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = PolicyType.LabelMd,
            color = if (selected) PolicyColors.Emerald else PolicyColors.WarmGrey
        )
    }
}

@Composable
fun SettingsScreen(
    state: PolicyPersistedState,
    permissions: PermissionStatus,
    onToggleProtection: (Boolean) -> Unit,
    onEnableAccessibility: () -> Unit,
    onEnableOverlay: () -> Unit,
    onEnableNotifications: () -> Unit,
    onOpenHeroPreview: () -> Unit,
    onOpenNotificationPreview: () -> Unit,
    onOpenSetup: () -> Unit,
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
        Text(
            text = "Settings",
            style = PolicyType.HeadlineLg,
            color = PolicyColors.Ink
        )

        LuxuryIvoryCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Quiet protection",
                        style = PolicyType.TitleMd,
                        color = PolicyColors.Ink
                    )
                    Text(
                        text = "Inspect checkout & policy screens automatically",
                        style = PolicyType.BodySm,
                        color = PolicyColors.WarmGrey
                    )
                }
                LuxuryToggle(
                    checked = state.protectionEnabled,
                    onCheckedChange = onToggleProtection
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Permissions",
                style = PolicyType.HeadlineMd,
                color = PolicyColors.Ink
            )

            LuxuryWhiteCard(contentPadding = PaddingValues(16.dp)) {
                PermissionRow("Accessibility access", permissions.accessibilityEnabled, onEnableAccessibility)
                HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
                PermissionRow("Display over other apps", permissions.overlayEnabled, onEnableOverlay)
                HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
                PermissionRow("Notifications", permissions.notificationsEnabled, onEnableNotifications)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Previews & Setup",
                style = PolicyType.HeadlineMd,
                color = PolicyColors.Ink
            )

            LuxuryIvoryCard(contentPadding = PaddingValues(16.dp)) {
                QuietTextButton(
                    text = "Preview Alert Bottom Sheet",
                    onClick = onOpenHeroPreview,
                    color = PolicyColors.Emerald
                )
                HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
                QuietTextButton(
                    text = "Preview Lock-Screen Notification",
                    onClick = onOpenNotificationPreview,
                    color = PolicyColors.Emerald
                )
                HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
                QuietTextButton(
                    text = "Open Welcome & Setup",
                    onClick = onOpenSetup,
                    color = PolicyColors.WarmGrey
                )
            }
        }

        Text(
            text = "We read only terms and payment screens. Nothing is stored.",
            style = PolicyType.BodySm,
            color = PolicyColors.LightGrey
        )
    }
}

@Composable
private fun PermissionRow(
    label: String,
    granted: Boolean,
    onEnable: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = PolicyDimens.TapTarget)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = PolicyType.TitleMd, color = PolicyColors.Ink)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusChip(
                text = if (granted) "Done" else "Pending",
                containerColor = if (granted) PolicyColors.RiskGreenContainer else PolicyColors.SurfaceContainer,
                contentColor = if (granted) PolicyColors.OnRiskGreenContainer else PolicyColors.WarmGrey
            )
            if (!granted) {
                TextButton(
                    onClick = onEnable,
                    modifier = Modifier.defaultMinSize(minHeight = PolicyDimens.TapTarget)
                ) {
                    Text(text = "Enable", style = PolicyType.LabelMd, color = PolicyColors.Emerald)
                }
            }
        }
    }
}
