package com.policydecode.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.policydecode.android.ui.theme.PolicyColors
import com.policydecode.android.ui.theme.PolicyDimens
import com.policydecode.android.ui.theme.PolicyType
import com.policydecode.android.ui.theme.policyCardShadow

@Composable
fun LuxuryIvoryCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(PolicyDimens.CardRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .policyCardShadow(shape)
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = PolicyColors.SurfaceIvory,
        border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun LuxuryWhiteCard(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(PolicyDimens.CardRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .policyCardShadow(shape)
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = PolicyColors.Surface,
        border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun EmeraldPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .policyCardShadow(CircleShape),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = PolicyColors.Emerald,
            contentColor = PolicyColors.OnEmerald,
            disabledContainerColor = PolicyColors.Outline,
            disabledContentColor = PolicyColors.WarmGrey
        ),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
    ) {
        Text(
            text = text,
            style = PolicyType.LabelLg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun QuietTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = PolicyColors.WarmGrey
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = PolicyDimens.TapTarget),
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = PolicyType.LabelLg,
            color = color
        )
    }
}

@Composable
fun StatusChip(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    dotColor: Color? = null,
    uppercase: Boolean = false
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        }
        Text(
            text = if (uppercase) text.uppercase() else text,
            style = PolicyType.LabelSm,
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun GoldVerifiedBadge(
    modifier: Modifier = Modifier,
    label: String = "Verified from policy"
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(PolicyColors.GoldContainer)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = PolicyIcons.Check,
            contentDescription = null,
            tint = PolicyColors.Gold,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = label,
            style = PolicyType.LabelSm,
            color = PolicyColors.OnGoldContainer,
            maxLines = 1
        )
    }
}

@Composable
fun LuxuryToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Toggle"
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) PolicyColors.Emerald else PolicyColors.Outline,
        animationSpec = tween(durationMillis = 160),
        label = "toggleTrack"
    )

    Box(
        modifier = modifier
            .defaultMinSize(minWidth = PolicyDimens.TapTarget, minHeight = PolicyDimens.TapTarget)
            .clip(CircleShape)
            .clickable(role = Role.Switch) { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(24.dp)
                .clip(CircleShape)
                .background(trackColor)
                .padding(2.dp),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(PolicyColors.Surface)
            )
        }
    }
}

enum class BottomNavTab(val label: String, val icon: ImageVector) {
    Home("Home", PolicyIcons.Home),
    History("History", PolicyIcons.Clock),
    Settings("Settings", PolicyIcons.SettingsGear)
}

@Composable
fun FloatingBottomNavBar(
    selectedTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PolicyDimens.PageMargin, vertical = 16.dp)
            .policyCardShadow(CircleShape),
        shape = CircleShape,
        color = PolicyColors.Surface,
        border = BorderStroke(1.dp, PolicyColors.OutlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val contentColor = if (isSelected) PolicyColors.Emerald else PolicyColors.WarmGrey
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = PolicyDimens.TapTarget)
                        .clip(CircleShape)
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = tab.label,
                        style = PolicyType.LabelSm,
                        color = contentColor,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(2.dp)
                                .clip(CircleShape)
                                .background(PolicyColors.Gold)
                        )
                    } else {
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun AppIconBadge(
    appName: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 40
) {
    val icon = when {
        appName.contains("hotstar", ignoreCase = true) ||
            appName.contains("netflix", ignoreCase = true) ||
            appName.contains("prime", ignoreCase = true) -> PolicyIcons.PlayTriangle
        appName.contains("spotify", ignoreCase = true) ||
            appName.contains("music", ignoreCase = true) -> PolicyIcons.MusicNote
        else -> PolicyIcons.Globe
    }
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(PolicyColors.SurfaceIvory)
            .border(1.dp, PolicyColors.OutlineVariant, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PolicyColors.Ink,
            modifier = Modifier.size((sizeDp / 2).dp)
        )
    }
}
