package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BrowserMode
import com.example.data.ModuleBookmark
import com.example.data.StudyModule
import com.example.data.UserProfile
import com.example.ui.UiState
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.IceMist
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.SolarAmber

private enum class SavedFilter(val label: String) {
    BOOKMARKED("Saved"),
    COMPLETED("Completed"),
    FREQUENT("Visited"),
}

@Composable
fun SavedLibraryScreen(
    modulesState: UiState<List<StudyModule>>,
    bookmarks: Map<String, ModuleBookmark>,
    userProfile: UserProfile?,
    onLaunchModule: (StudyModule) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onToggleCompleted: (String) -> Unit,
    contentPadding: PaddingValues,
) {
    var activeFilter by rememberSaveable { mutableStateOf(SavedFilter.BOOKMARKED) }
    val allModules = (modulesState as? UiState.Success)?.data.orEmpty()

    val filtered = remember(allModules, bookmarks, activeFilter) {
        when (activeFilter) {
            SavedFilter.BOOKMARKED -> allModules.filter { bookmarks[it.id]?.bookmarked == true }
            SavedFilter.COMPLETED -> allModules.filter { bookmarks[it.id]?.completed == true }
            SavedFilter.FREQUENT -> allModules
                .filter { (bookmarks[it.id]?.openCount ?: 0L) > 0L }
                .sortedByDescending { bookmarks[it.id]?.openCount ?: 0L }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.saved_library_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CrystalWhite,
                )
                Text(
                    text = stringResource(R.string.saved_library_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = IceMist,
                )
            }
        }

        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = AuroraEmerald,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LibraryMetric(
                        label = "Saved",
                        value = "${bookmarks.values.count { it.bookmarked }}",
                    )
                    LibraryMetric(
                        label = "Completed",
                        value = "${bookmarks.values.count { it.completed }}",
                    )
                    LibraryMetric(
                        label = "Chrome Launches",
                        value = "${userProfile?.modulesOpenedCount ?: 0L}",
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiquidGlassChip(
                    label = SavedFilter.BOOKMARKED.label,
                    selected = activeFilter == SavedFilter.BOOKMARKED,
                    leadingIcon = Icons.Rounded.Bookmark,
                    accentColor = SolarAmber,
                    onClick = { activeFilter = SavedFilter.BOOKMARKED },
                    modifier = Modifier.testTag("filter_saved_chip"),
                )
                LiquidGlassChip(
                    label = SavedFilter.COMPLETED.label,
                    selected = activeFilter == SavedFilter.COMPLETED,
                    leadingIcon = Icons.Rounded.CheckCircle,
                    accentColor = AuroraEmerald,
                    onClick = { activeFilter = SavedFilter.COMPLETED },
                    modifier = Modifier.testTag("filter_completed_chip"),
                )
                LiquidGlassChip(
                    label = SavedFilter.FREQUENT.label,
                    selected = activeFilter == SavedFilter.FREQUENT,
                    leadingIcon = Icons.Rounded.History,
                    accentColor = LiquidCyan,
                    onClick = { activeFilter = SavedFilter.FREQUENT },
                    modifier = Modifier.testTag("filter_visited_chip"),
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    accentColor = LiquidCyan,
                    contentPadding = PaddingValues(24.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = when (activeFilter) {
                                SavedFilter.BOOKMARKED -> Icons.Rounded.Bookmark
                                SavedFilter.COMPLETED -> Icons.Rounded.CheckCircle
                                SavedFilter.FREQUENT -> Icons.Rounded.History
                            },
                            contentDescription = null,
                            tint = LiquidCyan,
                            modifier = Modifier.size(34.dp),
                        )
                        Text(
                            text = when (activeFilter) {
                                SavedFilter.BOOKMARKED -> stringResource(R.string.empty_saved_msg)
                                SavedFilter.COMPLETED -> stringResource(R.string.empty_completed_msg)
                                SavedFilter.FREQUENT -> stringResource(R.string.empty_visited_msg)
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = IceMist,
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { "saved_${it.id}" }) { module ->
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

@Composable
private fun LibraryMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = CrystalWhite,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = IceMist,
        )
    }
}
