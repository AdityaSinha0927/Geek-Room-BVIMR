package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChapterDomain
import com.example.data.EventAssignment
import com.example.data.MemberContact
import com.example.data.MemberProfile
import com.example.data.MemberProject
import com.example.data.MemberTier
import com.example.ui.components.ContributionBadge
import com.example.ui.components.DetailInfoRow
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MemberAvatar
import com.example.ui.components.MonoTag
import com.example.ui.components.ProjectStatusBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TierBadge
import com.example.ui.theme.GeekOrange
import com.example.ui.theme.GeekTeal

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PeopleScreen(
    currentUserId: String,
    isAdmin: Boolean,
    members: List<MemberProfile>,
    ownContact: MemberContact?,
    adminContactsMap: Map<String, MemberContact>,
    assignments: List<EventAssignment>,
    projects: List<MemberProject>,
    onAddMemberByAdmin: () -> Unit,
    onEditMemberByAdmin: (MemberProfile) -> Unit,
    onEditOwnProfile: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf<MemberTier?>(null) }
    var selectedDomain by remember { mutableStateOf<ChapterDomain?>(null) }
    var selectedMember by remember { mutableStateOf<MemberProfile?>(null) }

    val filtered = remember(members, query, selectedTier, selectedDomain) {
        members.filter { m ->
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                m.displayName.lowercase().contains(q) ||
                m.chapterRole.lowercase().contains(q) ||
                m.domainEnum.label.lowercase().contains(q) ||
                m.skills.any { it.lowercase().contains(q) }
            val matchesTier = selectedTier == null || m.tierEnum == selectedTier
            val matchesDomain = selectedDomain == null || m.domainEnum == selectedDomain
            matchesQuery && matchesTier && matchesDomain
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(
                    onClick = onAddMemberByAdmin,
                    containerColor = GeekOrange,
                    contentColor = Color(0xFF280E00),
                    modifier = Modifier.testTag("add_member_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add member to roster")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = "Core, Crew & Members",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Directory of roles, contacts, event contributions & projects.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search name, role, skill or domain...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Search") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("member_search_input")
            )

            // Tier filter chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTier == null,
                    onClick = { selectedTier = null },
                    label = { Text("All (${members.size})") }
                )
                MemberTier.entries.forEach { tier ->
                    val count = members.count { it.tierEnum == tier }
                    FilterChip(
                        selected = selectedTier == tier,
                        onClick = { selectedTier = if (selectedTier == tier) null else tier },
                        label = { Text("${tier.label} ($count)") }
                    )
                }
            }

            // Domain filter chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChapterDomain.entries.forEach { domain ->
                    FilterChip(
                        selected = selectedDomain == domain,
                        onClick = { selectedDomain = if (selectedDomain == domain) null else domain },
                        label = { Text(domain.label) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Rounded.Groups,
                    title = "No matching members",
                    message = "Try clearing your search or filter chips, or add crew members from the Admin panel."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { member ->
                        val taskCount = assignments.count { it.memberUid == member.id }
                        val projectCount = projects.count { it.ownerUid == member.id }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { selectedMember = member }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    MemberAvatar(member.displayName, member.photoUrl, size = 48.dp)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                member.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            TierBadge(member.tierEnum)
                                        }
                                        Text(
                                            member.chapterRole,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = GeekTeal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (member.yearBranch.isNotBlank()) {
                                            Text(
                                                member.yearBranch,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MonoTag(member.domainEnum.shortCode, accent = GeekOrange)
                                    MonoTag("$taskCount event roles", accent = MaterialTheme.colorScheme.onSurface)
                                    MonoTag("$projectCount projects", accent = MaterialTheme.colorScheme.primary)
                                    member.skills.take(3).forEach { skill ->
                                        MonoTag(skill, accent = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedMember?.let { clicked ->
        val member = members.firstOrNull { it.id == clicked.id } ?: clicked
        val memberTasks = assignments.filter { it.memberUid == member.id }
        val memberProjects = projects.filter { it.ownerUid == member.id }
        val contact = if (member.id == currentUserId) ownContact ?: adminContactsMap[member.id]
        else if (isAdmin) adminContactsMap[member.id] else null
        val uriHandler = LocalUriHandler.current
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        ModalBottomSheet(
            onDismissRequest = { selectedMember = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        MemberAvatar(member.displayName, member.photoUrl, size = 60.dp)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(member.displayName, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onSurface)
                            Text(member.chapterRole, style = MaterialTheme.typography.titleSmall, color = GeekTeal)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                TierBadge(member.tierEnum)
                                MonoTag(member.domainEnum.label, accent = GeekOrange)
                            }
                        }
                        if (isAdmin || member.id == currentUserId) {
                            IconButton(
                                onClick = {
                                    selectedMember = null
                                    if (isAdmin) onEditMemberByAdmin(member) else onEditOwnProfile()
                                }
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit member")
                            }
                        }
                    }
                }

                if (member.bio.isNotBlank()) {
                    item {
                        Text(member.bio, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                if (member.skills.isNotEmpty()) {
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            member.skills.forEach { skill -> MonoTag(skill) }
                        }
                    }
                }

                // Contact Information (Strict PII split)
                item {
                    SectionHeader(title = "Contact & Socials", codeTag = "//info")
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (contact != null) {
                                DetailInfoRow(Icons.Rounded.Email, "Email (Private)", contact.email, GeekTeal)
                                if (contact.phone.isNotBlank()) {
                                    DetailInfoRow(Icons.Rounded.Phone, "Phone (Private)", contact.phone, GeekOrange)
                                }
                            } else {
                                DetailInfoRow(
                                    Icons.Rounded.Lock,
                                    "Email & Phone",
                                    "Protected · Visible to Admin & member only",
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (member.discordHandle.isNotBlank()) {
                                DetailInfoRow(Icons.Rounded.Tag, "Discord / Handle", member.discordHandle, GeekTeal)
                            }
                            if (member.githubUrl.isNotBlank()) {
                                DetailInfoRow(
                                    Icons.Rounded.Code,
                                    "GitHub",
                                    member.githubUrl,
                                    GeekOrange,
                                    onClick = {
                                        runCatching {
                                            val url = if (member.githubUrl.startsWith("http")) member.githubUrl else "https://${member.githubUrl}"
                                            uriHandler.openUri(url)
                                        }
                                    }
                                )
                            }
                            if (member.linkedinUrl.isNotBlank()) {
                                DetailInfoRow(
                                    Icons.Rounded.Link,
                                    "LinkedIn",
                                    member.linkedinUrl,
                                    GeekTeal,
                                    onClick = {
                                        runCatching {
                                            val url = if (member.linkedinUrl.startsWith("http")) member.linkedinUrl else "https://${member.linkedinUrl}"
                                            uriHandler.openUri(url)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                // Event Roles & Task Explanations
                item {
                    SectionHeader(title = "Event Contributions (${memberTasks.size})", codeTag = "//tasks")
                }
                if (memberTasks.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Rounded.WorkOutline,
                            title = "No event roles logged yet",
                            message = "Admins can map this member to events and describe their exact responsibilities."
                        )
                    }
                } else {
                    items(memberTasks, key = { it.id }) { task ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(task.roleTitle, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    ContributionBadge(task.statusEnum)
                                }
                                MonoTag(task.eventTitle, accent = GeekOrange)
                                Text(task.taskDescription, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Member's Projects
                item {
                    SectionHeader(title = "Projects (${memberProjects.size})", codeTag = "//builds")
                }
                if (memberProjects.isEmpty()) {
                    item {
                        Text(
                            "No projects published by this member yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(memberProjects, key = { it.id }) { proj ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(proj.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    ProjectStatusBadge(proj.statusEnum)
                                }
                                Text(proj.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    proj.techStack.forEach { tech -> MonoTag(tech) }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(10.dp)) }
            }
        }
    }
}
