package com.example.ui.components

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PointMode
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AttendanceStatus
import com.example.data.ContributionStatus
import com.example.data.EventStatus
import com.example.data.MeetingStatus
import com.example.data.MemberTier
import com.example.data.ProjectStatus
import com.example.ui.theme.GeekOrange
import com.example.ui.theme.GeekOrangeContainer
import com.example.ui.theme.GeekTeal
import com.example.ui.theme.GeekTealContainer
import com.example.ui.theme.InfoIndigo
import com.example.ui.theme.InfoIndigoContainer
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusRedContainer
import com.example.ui.theme.TerminalGreen
import com.example.ui.theme.TerminalGreenContainer
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun GeekRoomLogoBadge(
    modifier: Modifier = Modifier,
    useLightCardLogo: Boolean = false
) {
    if (useLightCardLogo) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = BorderStroke(1.dp, GeekTeal.copy(alpha = 0.25f))
        ) {
            Image(
                painter = painterResource(R.drawable.geek_room_logo),
                contentDescription = "Geek Room BVIMR Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }
    } else {
        Image(
            painter = painterResource(R.drawable.ic_geek_room_mark),
            contentDescription = "Geek Room BVIMR Emblem",
            contentScale = ContentScale.Fit,
            modifier = modifier
        )
    }
}

fun Modifier.techBlueprintBackground(
    dotColor: Color = GeekTeal.copy(alpha = 0.14f),
    glowTeal: Color = GeekTeal.copy(alpha = 0.12f),
    glowOrange: Color = GeekOrange.copy(alpha = 0.10f)
): Modifier = drawWithCache {
    val tealBrush = Brush.radialGradient(
        colors = listOf(glowTeal, Color.Transparent),
        center = Offset(size.width * 0.1f, size.height * 0.05f),
        radius = size.maxDimension * 0.85f
    )
    val orangeBrush = Brush.radialGradient(
        colors = listOf(glowOrange, Color.Transparent),
        center = Offset(size.width * 0.92f, size.height * 0.88f),
        radius = size.maxDimension * 0.72f
    )
    val step = 36.dp.toPx()
    val dotDiameter = 2.4.dp.toPx()
    val points = ArrayList<Offset>()
    var y = step / 2f
    while (y < size.height) {
        var x = step / 2f
        while (x < size.width) {
            points.add(Offset(x, y))
            x += step
        }
        y += step
    }
    onDrawBehind {
        drawRect(brush = tealBrush)
        drawRect(brush = orangeBrush)
        if (points.isNotEmpty()) {
            drawPoints(
                points = points,
                pointMode = PointMode.Points,
                color = dotColor,
                strokeWidth = dotDiameter,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    accent: Color,
    container: Color,
    modifier: Modifier = Modifier,
    leadingDot: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (leadingDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold
                ),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TierBadge(tier: MemberTier, modifier: Modifier = Modifier) {
    when (tier) {
        MemberTier.CORE -> StatusPill("CORE", GeekOrange, GeekOrangeContainer, modifier, leadingDot = true)
        MemberTier.CREW -> StatusPill("CREW", GeekTeal, GeekTealContainer, modifier)
        MemberTier.MEMBER -> StatusPill("MEMBER", InfoIndigo, InfoIndigoContainer, modifier)
    }
}

@Composable
fun MeetingStatusBadge(status: MeetingStatus, modifier: Modifier = Modifier) {
    when (status) {
        MeetingStatus.LIVE -> StatusPill("LIVE NOW", TerminalGreen, TerminalGreenContainer, modifier, leadingDot = true)
        MeetingStatus.SCHEDULED -> StatusPill("SCHEDULED", GeekTeal, GeekTealContainer, modifier)
        MeetingStatus.CLOSED -> StatusPill("CLOSED", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceContainerHigh, modifier)
    }
}

@Composable
fun AttendanceBadge(status: AttendanceStatus, modifier: Modifier = Modifier) {
    when (status) {
        AttendanceStatus.PRESENT -> StatusPill("PRESENT", TerminalGreen, TerminalGreenContainer, modifier)
        AttendanceStatus.LATE -> StatusPill("LATE", WarningAmber, WarningAmberContainer, modifier)
        AttendanceStatus.EXCUSED -> StatusPill("EXCUSED", InfoIndigo, InfoIndigoContainer, modifier)
        AttendanceStatus.ABSENT -> StatusPill("ABSENT", StatusRed, StatusRedContainer, modifier)
    }
}

@Composable
fun EventStatusBadge(status: EventStatus, modifier: Modifier = Modifier) {
    when (status) {
        EventStatus.ONGOING -> StatusPill("ONGOING", TerminalGreen, TerminalGreenContainer, modifier, leadingDot = true)
        EventStatus.UPCOMING -> StatusPill("UPCOMING", GeekOrange, GeekOrangeContainer, modifier)
        EventStatus.PLANNING -> StatusPill("PLANNING", GeekTeal, GeekTealContainer, modifier)
        EventStatus.COMPLETED -> StatusPill("COMPLETED", InfoIndigo, InfoIndigoContainer, modifier)
    }
}

@Composable
fun ContributionBadge(status: ContributionStatus, modifier: Modifier = Modifier) {
    when (status) {
        ContributionStatus.ASSIGNED -> StatusPill("ASSIGNED", InfoIndigo, InfoIndigoContainer, modifier)
        ContributionStatus.IN_PROGRESS -> StatusPill("IN PROGRESS", GeekOrange, GeekOrangeContainer, modifier, leadingDot = true)
        ContributionStatus.COMPLETED -> StatusPill("COMPLETED", TerminalGreen, TerminalGreenContainer, modifier)
        ContributionStatus.BLOCKED -> StatusPill("BLOCKED", StatusRed, StatusRedContainer, modifier)
    }
}

@Composable
fun ProjectStatusBadge(status: ProjectStatus, modifier: Modifier = Modifier) {
    when (status) {
        ProjectStatus.SHIPPED -> StatusPill("SHIPPED", TerminalGreen, TerminalGreenContainer, modifier)
        ProjectStatus.IN_PROGRESS -> StatusPill("BUILDING", GeekTeal, GeekTealContainer, modifier, leadingDot = true)
        ProjectStatus.PLANNING -> StatusPill("PLANNING", WarningAmber, WarningAmberContainer, modifier)
        ProjectStatus.ARCHIVED -> StatusPill("ARCHIVED", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceContainerHigh, modifier)
    }
}

@Composable
fun MonoTag(
    text: String,
    modifier: Modifier = Modifier,
    accent: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MemberAvatar(
    name: String,
    photoUrl: String = "",
    size: Dp = 44.dp,
    accentColor: Color = GeekTeal
) {
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "GR" }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(accentColor.copy(alpha = 0.85f), GeekOrange.copy(alpha = 0.72f))
                )
            )
            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (photoUrl.isNotBlank() && photoUrl.startsWith("http")) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF061116)
            )
        }
    }
}

@Composable
fun AnimatedKpiCard(
    title: String,
    value: Int,
    suffix: String = "",
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val animatedVal by animateIntAsState(
        targetValue = value,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 240f),
        label = "kpi_$title"
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "$animatedVal$suffix",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    codeTag: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (codeTag != null) {
                Text(
                    text = codeTag,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onAction != null) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.Transparent,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onAction)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(2.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onAction)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 13.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BrandedProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(height)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.horizontalGradient(listOf(GeekTeal, GeekOrange))
                )
        )
    }
}

@Composable
fun DetailInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
    accent: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
