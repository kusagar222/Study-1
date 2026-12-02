package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AdminRoleEntry
import com.example.data.AppConfig
import com.example.data.AppConfigInput
import com.example.data.BOOTSTRAPPED_OWNER_EMAIL
import com.example.data.StudyModule
import com.example.data.StudyModuleInput
import com.example.data.UserAccessTier
import com.example.ui.UiState
import com.example.ui.components.GlassStatusBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassTextField
import com.example.ui.components.ModuleIconBadge
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.GlassAccentPalette
import com.example.ui.theme.IceMist
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.MidnightDepth
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StatusError

private enum class AdminSection(val label: String) {
    MODULES("Modules"),
    APP_CONTROL("App Control"),
    ROLES("Admins & Owners"),
}

@Composable
fun AdminConsoleScreen(
    accessTier: UserAccessTier,
    adminModulesState: UiState<List<StudyModule>>,
    adminRolesState: UiState<List<AdminRoleEntry>>,
    appConfig: AppConfig,
    busyAction: Boolean,
    onSaveModule: (StudyModuleInput, () -> Unit) -> Unit,
    onTogglePublished: (String, Boolean) -> Unit,
    onToggleFeatured: (String, Boolean) -> Unit,
    onDeleteModule: (String) -> Unit,
    onSeedStarterModules: () -> Unit,
    onLaunchModule: (StudyModule) -> Unit,
    onSaveAppConfig: (AppConfigInput) -> Unit,
    onUpsertAdminEmail: (String, UserAccessTier, String, () -> Unit) -> Unit,
    onRemoveAdminEmail: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    var activeSection by rememberSaveable { mutableStateOf(AdminSection.MODULES) }
    var editingModule by remember { mutableStateOf<StudyModule?>(null) }
    var showCreateEditor by remember { mutableStateOf(false) }
    var modulePendingDelete by remember { mutableStateOf<StudyModule?>(null) }

    if (showCreateEditor || editingModule != null) {
        AdminModuleEditorDialog(
            initialModule = editingModule,
            busy = busyAction,
            onDismiss = {
                showCreateEditor = false
                editingModule = null
            },
            onSave = { input ->
                onSaveModule(input) {
                    showCreateEditor = false
                    editingModule = null
                }
            },
        )
    }

    if (modulePendingDelete != null) {
        val target = modulePendingDelete!!
        AlertDialog(
            onDismissRequest = { modulePendingDelete = null },
            containerColor = MidnightDepth,
            titleContentColor = CrystalWhite,
            textContentColor = IceMist,
            title = { Text("Delete study module?") },
            text = { Text("“${target.title}” will be removed immediately for all app users.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteModule(target.id)
                        modulePendingDelete = null
                    },
                ) {
                    Text("Delete", color = StatusError)
                }
            },
            dismissButton = {
                TextButton(onClick = { modulePendingDelete = null }) {
                    Text("Cancel", color = IceMist)
                }
            },
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.admin_console_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrystalWhite,
                    )
                    Text(
                        text = stringResource(R.string.admin_console_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = IceMist,
                    )
                }
                GlassStatusBadge(
                    text = accessTier.name,
                    accentColor = if (accessTier == UserAccessTier.OWNER) SolarAmber else NebulaViolet,
                )
            }
        }

        // Sub-navigation Pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LiquidGlassChip(
                    label = AdminSection.MODULES.label,
                    selected = activeSection == AdminSection.MODULES,
                    leadingIcon = Icons.Rounded.AutoAwesome,
                    onClick = { activeSection = AdminSection.MODULES },
                    modifier = Modifier.testTag("admin_tab_modules"),
                )
                LiquidGlassChip(
                    label = AdminSection.APP_CONTROL.label,
                    selected = activeSection == AdminSection.APP_CONTROL,
                    leadingIcon = Icons.Rounded.Settings,
                    onClick = { activeSection = AdminSection.APP_CONTROL },
                    modifier = Modifier.testTag("admin_tab_config"),
                )
                LiquidGlassChip(
                    label = AdminSection.ROLES.label,
                    selected = activeSection == AdminSection.ROLES,
                    leadingIcon = Icons.Rounded.Shield,
                    accentColor = SolarAmber,
                    onClick = { activeSection = AdminSection.ROLES },
                    modifier = Modifier.testTag("admin_tab_roles"),
                )
            }
        }

        when (activeSection) {
            AdminSection.MODULES -> {
                item {
                    val modules = (adminModulesState as? UiState.Success)?.data.orEmpty()
                    val liveCount = modules.count { it.published }
                    val draftCount = modules.size - liveCount

                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        accentColor = LiquidCyan,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                AdminCountTile("Total", "${modules.size}", LiquidCyan)
                                AdminCountTile("Live", "$liveCount", AuroraEmerald)
                                AdminCountTile("Drafts", "$draftCount", SolarAmber)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                LiquidGlassPrimaryButton(
                                    text = "New Module",
                                    icon = Icons.Rounded.Add,
                                    enabled = !busyAction,
                                    onClick = { showCreateEditor = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("admin_new_module_button"),
                                )
                                if (modules.isEmpty()) {
                                    LiquidGlassPrimaryButton(
                                        text = "Seed 8 Pack",
                                        icon = Icons.Rounded.AutoAwesome,
                                        enabled = !busyAction,
                                        accentColor = AuroraEmerald,
                                        onClick = onSeedStarterModules,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_seed_pack_button"),
                                    )
                                }
                            }
                        }
                    }
                }

                when (adminModulesState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = LiquidCyan)
                            }
                        }
                    }
                    is UiState.Error -> {
                        item {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                accentColor = StatusError,
                            ) {
                                Text(adminModulesState.message, color = CrystalWhite)
                            }
                        }
                    }
                    is UiState.Success -> {
                        items(adminModulesState.data, key = { "adm_${it.id}" }) { module ->
                            AdminModuleRowCard(
                                module = module,
                                onEdit = { editingModule = module },
                                onOpen = { onLaunchModule(module) },
                                onTogglePublished = { onTogglePublished(module.id, !module.published) },
                                onToggleFeatured = { onToggleFeatured(module.id, !module.featured) },
                                onDelete = { modulePendingDelete = module },
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }

            AdminSection.APP_CONTROL -> {
                item {
                    GlobalAppControlPanel(
                        appConfig = appConfig,
                        busy = busyAction,
                        onSave = onSaveAppConfig,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }

            AdminSection.ROLES -> {
                item {
                    AdminRolesPanel(
                        accessTier = accessTier,
                        rolesState = adminRolesState,
                        busy = busyAction,
                        onUpsertAdminEmail = onUpsertAdminEmail,
                        onRemoveAdminEmail = onRemoveAdminEmail,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminCountTile(label: String, value: String, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.headlineSmall, color = accent)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = IceMist)
    }
}

@Composable
private fun AdminModuleRowCard(
    module: StudyModule,
    onEdit: () -> Unit,
    onOpen: () -> Unit,
    onTogglePublished: () -> Unit,
    onToggleFeatured: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = GlassAccentPalette.colorForKey(module.accentColorKey)
    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = accent,
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ModuleIconBadge(iconKey = module.iconKey, accentColor = accent, size = 44.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = module.title,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = CrystalWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        GlassStatusBadge(
                            text = if (module.published) "LIVE" else "DRAFT",
                            accentColor = if (module.published) AuroraEmerald else SolarAmber,
                        )
                    }
                    Text(
                        text = "${module.category} • #${module.sortOrder}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IceMist,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onTogglePublished) {
                        Icon(
                            imageVector = if (module.published) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle Published",
                            tint = if (module.published) AuroraEmerald else SolarAmber,
                        )
                    }
                    IconButton(onClick = onToggleFeatured) {
                        Icon(
                            imageVector = if (module.featured) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Toggle Featured",
                            tint = if (module.featured) SolarAmber else IceMist,
                        )
                    }
                    IconButton(onClick = onOpen) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Preview in Chrome",
                            tint = LiquidCyan,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("admin_edit_${module.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit Module",
                            tint = CrystalWhite,
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("admin_delete_${module.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Delete Module",
                            tint = StatusError,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobalAppControlPanel(
    appConfig: AppConfig,
    busy: Boolean,
    onSave: (AppConfigInput) -> Unit,
    modifier: Modifier = Modifier,
) {
    var appTitle by remember(appConfig.appTitle) { mutableStateOf(appConfig.appTitle) }
    var welcomeHeadline by remember(appConfig.welcomeHeadline) { mutableStateOf(appConfig.welcomeHeadline) }
    var announcementText by remember(appConfig.announcementText) { mutableStateOf(appConfig.announcementText) }
    var announcementActive by remember(appConfig.announcementActive) { mutableStateOf(appConfig.announcementActive) }
    var maintenanceMode by remember(appConfig.maintenanceMode) { mutableStateOf(appConfig.maintenanceMode) }
    var defaultPortalUrl by remember(appConfig.defaultPortalUrl) { mutableStateOf(appConfig.defaultPortalUrl) }

    LiquidGlassCard(
        modifier = modifier.fillMaxWidth(),
        accentColor = LiquidCyan,
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Live Global App Control",
                style = MaterialTheme.typography.titleLarge,
                color = CrystalWhite,
            )
            Text(
                text = "Changes pushed here update in real time for every learner using the app.",
                style = MaterialTheme.typography.bodySmall,
                color = IceMist,
            )

            LiquidGlassTextField(
                value = appTitle,
                onValueChange = { appTitle = it.take(40) },
                label = "In-App Brand Title",
                modifier = Modifier.testTag("config_app_title_input"),
            )
            LiquidGlassTextField(
                value = welcomeHeadline,
                onValueChange = { welcomeHeadline = it.take(100) },
                label = "Hero Headline",
            )
            LiquidGlassTextField(
                value = defaultPortalUrl,
                onValueChange = { defaultPortalUrl = it.take(1000) },
                label = "Main Study Portal URL (Chrome)",
                leadingIcon = Icons.Rounded.Public,
            )
            LiquidGlassTextField(
                value = announcementText,
                onValueChange = { announcementText = it.take(280) },
                label = "Live Announcement Banner Text",
                singleLine = false,
                minLines = 2,
                maxLines = 4,
            )

            AdminConfigSwitch(
                label = "Show Announcement Banner to All Users",
                checked = announcementActive,
                onCheckedChange = { announcementActive = it },
            )
            AdminConfigSwitch(
                label = "Show Maintenance Notice Banner",
                checked = maintenanceMode,
                onCheckedChange = { maintenanceMode = it },
            )

            Spacer(modifier = Modifier.height(4.dp))

            LiquidGlassPrimaryButton(
                text = "Push Global Settings Live",
                icon = Icons.Rounded.Save,
                enabled = !busy,
                onClick = {
                    onSave(
                        AppConfigInput(
                            appTitle = appTitle,
                            welcomeHeadline = welcomeHeadline,
                            announcementText = announcementText,
                            announcementActive = announcementActive,
                            maintenanceMode = maintenanceMode,
                            defaultPortalUrl = defaultPortalUrl,
                        ),
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("config_save_button"),
            )
        }
    }
}

@Composable
private fun AdminConfigSwitch(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = CrystalWhite,
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = LiquidCyan,
            ),
        )
    }
}

@Composable
private fun AdminRolesPanel(
    accessTier: UserAccessTier,
    rolesState: UiState<List<AdminRoleEntry>>,
    busy: Boolean,
    onUpsertAdminEmail: (String, UserAccessTier, String, () -> Unit) -> Unit,
    onRemoveAdminEmail: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var emailInput by remember { mutableStateOf("") }
    var labelInput by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserAccessTier.ADMIN) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Primary Owner Protected Card
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            accentColor = SolarAmber,
            contentPadding = PaddingValues(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = SolarAmber,
                    modifier = Modifier.size(28.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = BOOTSTRAPPED_OWNER_EMAIL,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = CrystalWhite,
                    )
                    Text(
                        text = "Primary Owner • Protected Root Access",
                        style = MaterialTheme.typography.labelSmall,
                        color = SolarAmber,
                    )
                }
            }
        }

        // Owner-Only Add Admin/Owner Email Form
        if (accessTier.canManageRoles) {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NebulaViolet,
                contentPadding = PaddingValues(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Grant Admin or Owner Access",
                        style = MaterialTheme.typography.titleMedium,
                        color = CrystalWhite,
                    )
                    Text(
                        text = "Anyone who signs in with Google using an email below automatically unlocks full module control.",
                        style = MaterialTheme.typography.bodySmall,
                        color = IceMist,
                    )

                    LiquidGlassTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it.take(128) },
                        label = "Google Email Address",
                        placeholder = "faculty@gmail.com",
                        leadingIcon = Icons.Rounded.Email,
                        modifier = Modifier.testTag("admin_email_input"),
                    )

                    LiquidGlassTextField(
                        value = labelInput,
                        onValueChange = { labelInput = it.take(60) },
                        label = "Role Note (optional)",
                        placeholder = "e.g., Physics Coordinator",
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassChip(
                            label = "ADMIN",
                            selected = selectedRole == UserAccessTier.ADMIN,
                            accentColor = NebulaViolet,
                            onClick = { selectedRole = UserAccessTier.ADMIN },
                        )
                        LiquidGlassChip(
                            label = "OWNER",
                            selected = selectedRole == UserAccessTier.OWNER,
                            accentColor = SolarAmber,
                            onClick = { selectedRole = UserAccessTier.OWNER },
                        )
                    }

                    LiquidGlassPrimaryButton(
                        text = "Grant ${selectedRole.name} Access",
                        icon = Icons.Rounded.PersonAdd,
                        enabled = !busy && emailInput.contains("@"),
                        accentColor = SolarAmber,
                        onClick = {
                            onUpsertAdminEmail(emailInput, selectedRole, labelInput) {
                                emailInput = ""
                                labelInput = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("grant_admin_role_button"),
                    )
                }
            }
        } else {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                accentColor = NebulaViolet,
            ) {
                Text(
                    text = "You have Admin privileges to manage study modules and global announcements. Only Owners can add or revoke Admin/Owner emails.",
                    style = MaterialTheme.typography.bodySmall,
                    color = IceMist,
                )
            }
        }

        // Delegated Admin & Owner Directory
        when (rolesState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LiquidCyan)
                }
            }
            is UiState.Error -> {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = StatusError) {
                    Text(rolesState.message, color = CrystalWhite)
                }
            }
            is UiState.Success -> {
                val entries = rolesState.data
                if (entries.isEmpty()) {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), accentColor = LiquidCyan) {
                        Text(
                            text = "No additional admin emails added yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = IceMist,
                        )
                    }
                } else {
                    entries.forEach { entry ->
                        LiquidGlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            accentColor = if (entry.accessTier == UserAccessTier.OWNER) SolarAmber else NebulaViolet,
                            contentPadding = PaddingValues(14.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.email,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrystalWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (entry.label.isNotBlank()) {
                                        Text(
                                            text = entry.label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = IceMist,
                                        )
                                    }
                                }
                                GlassStatusBadge(
                                    text = entry.role,
                                    accentColor = if (entry.accessTier == UserAccessTier.OWNER) SolarAmber else NebulaViolet,
                                )
                                if (accessTier.canManageRoles &&
                                    !entry.email.equals(BOOTSTRAPPED_OWNER_EMAIL, ignoreCase = true)
                                ) {
                                    IconButton(
                                        onClick = { onRemoveAdminEmail(entry.email) },
                                        modifier = Modifier.testTag("revoke_admin_${entry.email}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Revoke Access",
                                            tint = StatusError,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
