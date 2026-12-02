package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.ChromeStudyLauncher
import com.example.data.AppConfig
import com.example.data.BrowserMode
import com.example.data.ModuleBookmark
import com.example.data.StudyModule
import com.example.data.UserAccessTier
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.components.GlassStatusBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassTextField
import com.example.ui.components.ModuleIconBadge
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.CobaltPulse
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.GlassAccentPalette
import com.example.ui.theme.IceMist
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StatusError

@Composable
fun StudyHubScreen(
    modulesState: UiState<List<StudyModule>>,
    appConfig: AppConfig,
    accessTier: UserAccessTier,
    userProfile: UserProfile?,
    bookmarks: Map<String, ModuleBookmark>,
    busyAction: Boolean,
    onLaunchModule: (StudyModule) -> Unit,
    onLaunchPortalUrl: (String) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleCompleted: (String) -> Unit,
    onSeedStarterModules: () -> Unit,
    onOpenAdminTab: () -> Unit,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val chromeInstalled = remember(context) { ChromeStudyLauncher.isChromeInstalled(context) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    val modules = (modulesState as? UiState.Success)?.data.orEmpty()
    val categories = remember(modules) {
        val dynamic = modules.map { it.category }.filter { it.isNotBlank() }.distinct()
        listOf("All") + dynamic
    }
    val featuredModules = remember(modules) { modules.filter { it.featured } }
    val filteredModules = remember(modules, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        modules.filter { mod ->
            val matchesCategory = selectedCategory == "All" ||
                mod.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                mod.title.lowercase().contains(q) ||
                mod.subtitle.lowercase().contains(q) ||
                mod.category.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    val bookmarkedCount = remember(bookmarks) { bookmarks.values.count { it.bookmarked } }
    val completedCount = remember(bookmarks) { bookmarks.values.count { it.completed } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Top Liquid Glass Brand Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_app_logo_1796215977590),
                        contentDescription = appConfig.appTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    )
                    Column {
                        Text(
                            text = appConfig.appTitle.ifBlank { stringResource(R.string.app_name) },
                            style = MaterialTheme.typography.headlineSmall,
                            color = CrystalWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (chromeInstalled) {
                                stringResource(R.string.chrome_engine_active)
                            } else {
                                stringResource(R.string.system_browser_ready)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = LiquidCyan,
                        )
                    }
                }

                if (accessTier.canManageModules) {
                    GlassStatusBadge(
                        text = if (accessTier == UserAccessTier.OWNER) "OWNER" else "ADMIN",
                        accentColor = if (accessTier == UserAccessTier.OWNER) SolarAmber else NebulaViolet,
                        modifier = Modifier
                            .clickable(onClick = onOpenAdminTab)
                            .testTag("header_role_badge"),
                    )
                }
            }
        }

        // 2. Live Admin Announcement or Maintenance Banner
        if (appConfig.maintenanceMode) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    accentColor = SolarAmber,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Construction,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(R.string.maintenance_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = CrystalWhite,
                        )
                    }
                }
            }
        }

        if (appConfig.announcementActive && appConfig.announcementText.isNotBlank()) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    accentColor = LiquidCyan,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(LiquidCyan.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = LiquidCyan,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Text(
                            text = appConfig.announcementText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CrystalWhite,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 3. Hero Liquid Glass Portal Card + Progress Stats
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(28.dp),
                accentColor = LiquidCyan,
                contentPadding = PaddingValues(0.dp),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_study_hero_1796215978564),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .matchParentSize(),
                        alpha = 0.55f,
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianVoid.copy(alpha = 0.42f),
                                        ObsidianVoid.copy(alpha = 0.86f),
                                    ),
                                ),
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Text(
                            text = appConfig.welcomeHeadline.ifBlank { "Focus in Liquid Clarity" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = CrystalWhite,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MiniStatPill(
                                label = "Modules",
                                value = "${modules.size}",
                                accent = LiquidCyan,
                                modifier = Modifier.weight(1f),
                            )
                            MiniStatPill(
                                label = "Saved",
                                value = "$bookmarkedCount",
                                accent = SolarAmber,
                                modifier = Modifier.weight(1f),
                            )
                            MiniStatPill(
                                label = "Done",
                                value = "$completedCount",
                                accent = AuroraEmerald,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LiquidGlassPrimaryButton(
                                text = stringResource(R.string.btn_launch_chrome_portal),
                                icon = Icons.Rounded.Public,
                                onClick = { onLaunchPortalUrl(appConfig.defaultPortalUrl) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("launch_default_portal_button"),
                            )
                            if (accessTier.canManageModules) {
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(Color.White.copy(alpha = 0.14f))
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.4f),
                                            RoundedCornerShape(18.dp),
                                        )
                                        .clickable(onClick = onOpenAdminTab)
                                        .testTag("quick_admin_console_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Shield,
                                        contentDescription = stringResource(R.string.cd_open_admin_console),
                                        tint = SolarAmber,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Search Input
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                LiquidGlassTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = stringResource(R.string.search_modules_hint),
                    leadingIcon = Icons.Rounded.Search,
                    modifier = Modifier.testTag("module_search_input"),
                )
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_clear_search),
                            tint = IceMist,
                        )
                    }
                }
            }
        }

        // 5. Featured Spotlight Carousel
        if (featuredModules.isNotEmpty() && searchQuery.isBlank() && selectedCategory == "All") {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = LiquidCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.section_featured_spotlight),
                            style = MaterialTheme.typography.titleMedium,
                            color = CrystalWhite,
                        )
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(featuredModules, key = { "feat_${it.id}" }) { module ->
                            FeaturedModuleGlassCard(
                                module = module,
                                onClick = { onLaunchModule(module) },
                            )
                        }
                    }
                }
            }
        }

        // 6. Category Pills
        if (categories.size > 1) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(categories, key = { it }) { cat ->
                        LiquidGlassChip(
                            label = cat,
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            modifier = Modifier.testTag("category_chip_${cat.lowercase().replace(" ", "_")}"),
                        )
                    }
                }
            }
        }

        // 7. Module Feed Body
        when (modulesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = LiquidCyan)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        accentColor = StatusError,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = stringResource(R.string.error_loading_modules),
                                style = MaterialTheme.typography.titleMedium,
                                color = CrystalWhite,
                            )
                            Text(
                                text = modulesState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = IceMist,
                            )
                        }
                    }
                }
            }

            is UiState.Success -> {
                if (modules.isEmpty()) {
                    item {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            accentColor = LiquidCyan,
                            contentPadding = PaddingValues(22.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = stringResource(R.string.empty_catalog_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = CrystalWhite,
                                )
                                Text(
                                    text = if (accessTier.canManageModules) {
                                        stringResource(R.string.empty_catalog_admin_desc)
                                    } else {
                                        stringResource(R.string.empty_catalog_student_desc)
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IceMist,
                                )
                                if (accessTier.canManageModules) {
                                    LiquidGlassPrimaryButton(
                                        text = stringResource(R.string.btn_seed_starter_modules),
                                        icon = Icons.Rounded.AutoAwesome,
                                        enabled = !busyAction,
                                        onClick = onSeedStarterModules,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("seed_starter_modules_button"),
                                    )
                                }
                            }
                        }
                    }
                } else if (filteredModules.isEmpty()) {
                    item {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            accentColor = CobaltPulse,
                        ) {
                            Text(
                                text = stringResource(R.string.empty_search_results),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IceMist,
                            )
                        }
                    }
                } else {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (selectedCategory == "All") {
                                    stringResource(R.string.section_all_modules)
                                } else {
                                    selectedCategory
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = CrystalWhite,
                            )
                            Text(
                                text = "${filteredModules.size} live",
                                style = MaterialTheme.typography.labelMedium,
                                color = LiquidCyan,
                            )
                        }
                    }

                    items(filteredModules, key = { it.id }) { module ->
                        StudyModuleCard(
                            module = module,
                            bookmark = bookmarks[module.id],
                            preferredBrowser = userProfile?.resolvedBrowserMode ?: BrowserMode.CHROME_TAB,
                            onLaunch = { onLaunchModule(module) },
                            onToggleBookmark = { onToggleBookmark(module.id) },
                            onToggleCompleted = { onToggleCompleted(module.id) },
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = CrystalWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = IceMist,
        )
    }
}

@Composable
private fun FeaturedModuleGlassCard(
    module: StudyModule,
    onClick: () -> Unit,
) {
    val accent = GlassAccentPalette.colorForKey(module.accentColorKey)
    LiquidGlassCard(
        modifier = Modifier
            .width(248.dp)
            .testTag("featured_module_${module.id}"),
        shape = RoundedCornerShape(24.dp),
        accentColor = accent,
        fillAlpha = 0.16f,
        onClick = onClick,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ModuleIconBadge(iconKey = module.iconKey, accentColor = accent, size = 44.dp)
                if (module.badgeText.isNotBlank()) {
                    GlassStatusBadge(text = module.badgeText, accentColor = accent)
                }
            }
            Text(
                text = module.title,
                style = MaterialTheme.typography.titleMedium,
                color = CrystalWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = module.subtitle.ifBlank { module.category },
                style = MaterialTheme.typography.bodySmall,
                color = IceMist,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = if (module.resolvedBrowserMode == BrowserMode.CHROME_TAB) {
                        "Open in Chrome"
                    } else {
                        "Open Web Viewer"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = accent,
                )
            }
        }
    }
}

@Composable
fun StudyModuleCard(
    module: StudyModule,
    bookmark: ModuleBookmark?,
    preferredBrowser: BrowserMode,
    onLaunch: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = GlassAccentPalette.colorForKey(module.accentColorKey)
    val hostLabel = remember(module.url) {
        try {
            Uri.parse(module.url).host?.removePrefix("www.") ?: module.url
        } catch (_: Exception) {
            module.url
        }
    }
    val effectiveMode = if (module.resolvedBrowserMode == BrowserMode.IN_APP_WEB ||
        preferredBrowser == BrowserMode.IN_APP_WEB
    ) {
        BrowserMode.IN_APP_WEB
    } else {
        BrowserMode.CHROME_TAB
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("study_module_card_${module.id}"),
        shape = RoundedCornerShape(24.dp),
        accentColor = accent,
        onClick = onLaunch,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                ModuleIconBadge(iconKey = module.iconKey, accentColor = accent)

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = module.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                        )
                        if (module.badgeText.isNotBlank()) {
                            GlassStatusBadge(text = module.badgeText, accentColor = accent)
                        }
                    }
                    Text(
                        text = module.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = CrystalWhite,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (module.subtitle.isNotBlank()) {
                        Text(
                            text = module.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceMist.copy(alpha = 0.86f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = IceMist.copy(alpha = 0.7f),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "$hostLabel • ${if (effectiveMode == BrowserMode.CHROME_TAB) "Chrome" else "WebView"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = IceMist.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    IconButton(
                        onClick = onToggleCompleted,
                        modifier = Modifier.testTag("complete_module_${module.id}"),
                    ) {
                        Icon(
                            imageVector = if (bookmark?.completed == true) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.CheckCircleOutline
                            },
                            contentDescription = stringResource(R.string.cd_toggle_completed),
                            tint = if (bookmark?.completed == true) AuroraEmerald else IceMist,
                        )
                    }
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("bookmark_module_${module.id}"),
                    ) {
                        Icon(
                            imageVector = if (bookmark?.bookmarked == true) {
                                Icons.Rounded.Bookmark
                            } else {
                                Icons.Rounded.BookmarkBorder
                            },
                            contentDescription = stringResource(R.string.cd_toggle_bookmark),
                            tint = if (bookmark?.bookmarked == true) SolarAmber else IceMist,
                        )
                    }
                }
            }
        }
    }
}
