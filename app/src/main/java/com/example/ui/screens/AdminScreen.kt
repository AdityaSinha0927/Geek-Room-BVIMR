package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AssignmentInd
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChapterEvent
import com.example.data.ChapterResource
import com.example.data.EventAssignment
import com.example.data.Meeting
import com.example.data.MeetingStatus
import com.example.data.MemberProfile
import com.example.ui.components.BrandedProgressBar
import com.example.ui.components.ContributionBadge
import com.example.ui.components.MeetingStatusBadge
import com.example.ui.components.MonoTag
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TierBadge
import com.example.ui.theme.GeekOrange
import com.example.ui.theme.GeekOrangeContainer
import com.example.ui.theme.GeekTeal
import com.example.ui.theme.TerminalGreen

@Composable
fun AdminScreen(
    isAdmin: Boolean,
    members: List<MemberProfile>,
    meetings: List<Meeting>,
    events: List<ChapterEvent>,
    assignments: List<EventAssignment>,
    resources: List<ChapterResource>,
    onSeedStarterData: () -> Unit,
    onAddMember: () -> Unit,
    onEditMember: (MemberProfile) -> Unit,
    onDeleteMember: (String) -> Unit,
    onAddMeeting: () -> Unit,
    onEditMeeting: (Meeting) -> Unit,
    onToggleMeetingLive: (Meeting) -> Unit,
    onDeleteMeeting: (String) -> Unit,
    onAddEvent: () -> Unit,
    onEditEvent: (ChapterEvent) -> Unit,
    onDeleteEvent: (String) -> Unit,
    onAddAssignment: () -> Unit,
    onEditAssignment: (EventAssignment) -> Unit,
    onDeleteAssignment: (String) -> Unit,
    onAddResource: () -> Unit,
    onEditResource: (ChapterResource) -> Unit,
    onDeleteResource: (String) -> Unit
) {
    if (!isAdmin) {
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = "Restricted", tint = GeekOrange, modifier = Modifier.size(40.dp))
                    Text("Admin Access Required", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Only Geek Room BVIMR verified chapter admins can modify chapter-wide resources, roster roles, and attendance schedules.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        return
    }

    val avgEventProgress = if (events.isNotEmpty()) {
        events.map { it.progressInt }.average().toInt()
    } else 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, GeekOrange.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(GeekOrange.copy(alpha = 0.16f), Color.Transparent, GeekTeal.copy(alpha = 0.12f))
                            )
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusPill("ADMIN CONTROL PANEL", GeekOrange, GeekOrangeContainer, leadingDot = true)
                    Text("Chapter Operations", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        "Full control over roster tiers, meeting codes, event readiness, role mappings & resources.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Overall Event Readiness", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$avgEventProgress%", style = MaterialTheme.typography.labelMedium, color = GeekTeal)
                    }
                    BrandedProgressBar(progress = avgEventProgress / 100f)

                    if (meetings.isEmpty() && events.isEmpty() && resources.isEmpty()) {
                        Spacer(Modifier.height(2.dp))
                        Button(
                            onClick = onSeedStarterData,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GeekTeal, contentColor = Color(0xFF041D21)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("seed_starter_data_button")
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = "Initialize starter", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Initialize Starter Meeting, Event & Docs", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Action Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminQuickTile("Meeting", Icons.Rounded.CalendarMonth, GeekTeal, Modifier.weight(1f), onAddMeeting)
                    AdminQuickTile("Event", Icons.Rounded.Event, GeekOrange, Modifier.weight(1f), onAddEvent)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminQuickTile("Map Role", Icons.Rounded.AssignmentInd, TerminalGreen, Modifier.weight(1f), onAddAssignment)
                    AdminQuickTile("Member", Icons.Rounded.Groups, GeekTeal, Modifier.weight(1f), onAddMember)
                }
                OutlinedButton(
                    onClick = onAddResource,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_resource_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add resource", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Chapter Resource Link / Brand Asset")
                }
            }
        }

        // Meetings Manager
        item { SectionHeader(title = "Meetings (${meetings.size})", codeTag = "//syncs", actionLabel = "+ New", onAction = onAddMeeting) }
        items(meetings, key = { "adm_m_${it.id}" }) { mtg ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        MeetingStatusBadge(mtg.statusEnum)
                        MonoTag("CODE: ${mtg.checkInCode}", accent = GeekOrange)
                    }
                    Text(mtg.title, style = MaterialTheme.typography.titleSmall)
                    Text("${mtg.meetingDateLabel} · ${mtg.venue}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = { onToggleMeetingLive(mtg) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text(if (mtg.statusEnum == MeetingStatus.LIVE) "Close Session" else "Go Live")
                        }
                        IconButton(onClick = { onEditMeeting(mtg) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit meeting")
                        }
                        IconButton(onClick = { onDeleteMeeting(mtg.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete meeting", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // Events Manager
        item { SectionHeader(title = "Events (${events.size})", codeTag = "//events", actionLabel = "+ New", onAction = onAddEvent) }
        items(events, key = { "adm_e_${it.id}" }) { ev ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${ev.eventDateLabel} · ${ev.progressInt}% complete", style = MaterialTheme.typography.bodySmall, color = GeekTeal)
                        }
                        IconButton(onClick = { onEditEvent(ev) }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit event") }
                        IconButton(onClick = { onDeleteEvent(ev.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete event", tint = MaterialTheme.colorScheme.error) }
                    }
                    BrandedProgressBar(progress = ev.progressInt / 100f, height = 6.dp)
                }
            }
        }

        // Role & Task Mappings Manager
        item { SectionHeader(title = "Role Mappings (${assignments.size})", codeTag = "//map", actionLabel = "+ Map", onAction = onAddAssignment) }
        items(assignments, key = { "adm_a_${it.id}" }) { asgn ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${asgn.memberName} · ${asgn.roleTitle}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("${asgn.eventTitle} — ${asgn.taskDescription}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    ContributionBadge(asgn.statusEnum)
                    IconButton(onClick = { onEditAssignment(asgn) }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit mapping") }
                    IconButton(onClick = { onDeleteAssignment(asgn.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete mapping", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        // Roster Manager
        item { SectionHeader(title = "Roster & Roles (${members.size})", codeTag = "//crew", actionLabel = "+ Add", onAction = onAddMember) }
        items(members, key = { "adm_u_${it.id}" }) { member ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(member.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                            TierBadge(member.tierEnum)
                        }
                        Text("${member.chapterRole} · ${member.domainEnum.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onEditMember(member) }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit member") }
                    IconButton(onClick = { onDeleteMember(member.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete member", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        // Resources Manager
        item { SectionHeader(title = "Resources (${resources.size})", codeTag = "//docs", actionLabel = "+ Add", onAction = onAddResource) }
        items(resources, key = { "adm_r_${it.id}" }) { res ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.FolderSpecial, contentDescription = res.title, tint = GeekTeal, modifier = Modifier.size(18.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(res.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(res.categoryEnum.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(onClick = { onEditResource(res) }) { Icon(Icons.Rounded.Edit, contentDescription = "Edit resource") }
                    IconButton(onClick = { onDeleteResource(res.id) }) { Icon(Icons.Rounded.Delete, contentDescription = "Delete resource", tint = MaterialTheme.colorScheme.error) }
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}

@Composable
private fun AdminQuickTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent.copy(alpha = 0.16f),
            contentColor = accent
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
        modifier = modifier.height(52.dp)
    ) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("+ $label", maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
    }
}
