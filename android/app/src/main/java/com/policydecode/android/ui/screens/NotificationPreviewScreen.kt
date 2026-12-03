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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.policydecode.android.ui.components.LuxuryWhiteCard
import com.policydecode.android.ui.components.PolicyIcons
import com.policydecode.android.ui.components.QuietTextButton
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDimens
import com.policydecode.android.ui.theme.PolicyType

/**
 * Screen 4: Android-style notification card on a soft ivory lock screen.
 */
@Composable
fun NotificationPreviewScreen(
    appName: String = "Jio Hotstar",
    amountLabel: String = "Rs 299",
    onOpenToCancel: () -> Unit,
    onSnooze: () -> Unit,
    onSendLiveNotification: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var snoozed by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PolicyColors.SurfaceIvory)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = PolicyDimens.PageMargin, vertical = PolicyDimens.GutterLg),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(PolicyDimens.GutterXl)) {
            // Top minimal header with back link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuietTextButton(
                    text = "Back",
                    onClick = onBack,
                    color = PolicyColors.WarmGrey
                )
                Text(
                    text = "LOCK SCREEN PREVIEW",
                    style = PolicyType.LabelSm,
                    color = PolicyColors.LightGrey
                )
            }

            // Editorial lock screen clock
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "9:41",
                    style = PolicyType.DisplayLg,
                    color = PolicyColors.Ink
                )
                Text(
                    text = "Sunday, 14 December",
                    style = PolicyType.BodyMd,
                    color = PolicyColors.WarmGrey
                )
            }

            // Android-style notification card
            LuxuryWhiteCard(contentPadding = PaddingValues(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(PolicyColors.EmeraldContainer)
                                .border(1.dp, PolicyColors.EmeraldBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = PolicyIcons.ShieldCheck,
                                contentDescription = null,
                                tint = PolicyColors.Emerald,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = "PolicyDecode",
                            style = PolicyType.LabelMd,
                            color = PolicyColors.Emerald
                        )
                    }

                    Text(
                        text = "now",
                        style = PolicyType.BodySm,
                        color = PolicyColors.WarmGrey
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "$appName renews tomorrow",
                        style = PolicyType.TitleMd,
                        color = PolicyColors.Ink
                    )
                    Text(
                        text = "$amountLabel will be charged. Cancel now?",
                        style = PolicyType.BodyMd,
                        color = PolicyColors.WarmGrey
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(thickness = 1.dp, color = PolicyColors.OutlineVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenToCancel,
                        modifier = Modifier.defaultMinSize(minHeight = PolicyDimens.TapTarget),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PolicyColors.EmeraldContainer,
                            contentColor = PolicyColors.OnEmeraldContainer
                        ),
                        elevation = null,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(text = "Open to cancel", style = PolicyType.LabelMd)
                    }

                    OutlinedButton(
                        onClick = {
                            snoozed = true
                            onSnooze()
                        },
                        modifier = Modifier.defaultMinSize(minHeight = PolicyDimens.TapTarget),
                        shape = CircleShape,
                        border = BorderStroke(
                            1.dp,
                            if (snoozed) PolicyColors.OutlineVariant else PolicyColors.Outline
                        ),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (snoozed) PolicyColors.SurfaceContainer else PolicyColors.Surface,
                            contentColor = PolicyColors.WarmGrey
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = if (snoozed) "Snoozed 2h" else "Snooze",
                            style = PolicyType.LabelMd
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            QuietTextButton(
                text = "Send live Android notification",
                onClick = onSendLiveNotification,
                color = PolicyColors.Emerald
            )

            Box(
                modifier = Modifier
                    .width(112.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(PolicyColors.Outline)
            )
        }
    }
}
