package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.browser.ChromeStudyLauncher
import com.example.data.BrowserMode
import com.example.data.StudyCategories
import com.example.data.StudyModule
import com.example.data.StudyModuleInput
import com.example.ui.components.AvailableModuleIcons
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.components.LiquidGlassTextField
import com.example.ui.components.moduleIconForKey
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.GlassAccentPalette
import com.example.ui.theme.IceMist
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.MidnightDepth
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusError

@Composable
fun AdminModuleEditorDialog(
    initialModule: StudyModule?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onSave: (StudyModuleInput) -> Unit,
) {
    var title by remember(initialModule) { mutableStateOf(initialModule?.title ?: "") }
    var subtitle by remember(initialModule) { mutableStateOf(initialModule?.subtitle ?: "") }
    var category by remember(initialModule) { mutableStateOf(initialModule?.category ?: "Mathematics") }
    var url by remember(initialModule) { mutableStateOf(initialModule?.url ?: "https://") }
    var iconKey by remember(initialModule) { mutableStateOf(initialModule?.iconKey ?: "menu_book") }
    var accentColorKey by remember(initialModule) { mutableStateOf(initialModule?.accentColorKey ?: "cyan") }
    var badgeText by remember(initialModule) { mutableStateOf(initialModule?.badgeText ?: "") }
    var sortOrderText by remember(initialModule) {
        mutableStateOf((initialModule?.sortOrder ?: 10L).toString())
    }
    var openMode by remember(initialModule) {
        mutableStateOf(initialModule?.resolvedBrowserMode ?: BrowserMode.CHROME_TAB)
    }
    var published by remember(initialModule) { mutableStateOf(initialModule?.published ?: true) }
    var featured by remember(initialModule) { mutableStateOf(initialModule?.featured ?: false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 720.dp),
            shape = RoundedCornerShape(28.dp),
            accentColor = GlassAccentPalette.colorForKey(accentColorKey),
            fillAlpha = 0.18f,
            contentPadding = PaddingValues(0.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightDepth.copy(alpha = 0.90f))
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (initialModule == null) {
                            stringResource(R.string.editor_new_module)
                        } else {
                            stringResource(R.string.editor_edit_module)
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = CrystalWhite,
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close_dialog),
                            tint = IceMist,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (validationError != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(StatusError.copy(alpha = 0.18f))
                                .border(1.dp, StatusError.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                        ) {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = CrystalWhite,
                            )
                        }
                    }

                    LiquidGlassTextField(
                        value = title,
                        onValueChange = { title = it.take(120) },
                        label = "Module Title",
                        placeholder = "e.g., Quantum Mechanics Notes",
                        leadingIcon = Icons.Rounded.Title,
                        modifier = Modifier.testTag("editor_module_title_input"),
                    )

                    LiquidGlassTextField(
                        value = subtitle,
                        onValueChange = { subtitle = it.take(240) },
                        label = "Short Description",
                        placeholder = "Topics, notes, or live portal description",
                        singleLine = false,
                        minLines = 2,
                        maxLines = 3,
                        modifier = Modifier.testTag("editor_module_subtitle_input"),
                    )

                    LiquidGlassTextField(
                        value = url,
                        onValueChange = { url = it.take(1000) },
                        label = "Study Website URL (HTTPS)",
                        placeholder = "https://www.khanacademy.org/...",
                        leadingIcon = Icons.Rounded.Link,
                        modifier = Modifier.testTag("editor_module_url_input"),
                    )

                    // Category quick chips + custom field
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceMist,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(StudyCategories) { cat ->
                            LiquidGlassChip(
                                label = cat,
                                selected = category.equals(cat, ignoreCase = true),
                                onClick = { category = cat },
                            )
                        }
                    }
                    LiquidGlassTextField(
                        value = category,
                        onValueChange = { category = it.take(48) },
                        label = "Custom Category Name",
                        modifier = Modifier.testTag("editor_module_category_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        LiquidGlassTextField(
                            value = badgeText,
                            onValueChange = { badgeText = it.take(24) },
                            label = "Badge (optional)",
                            placeholder = "LIVE / NEW",
                            modifier = Modifier.weight(1f),
                        )
                        LiquidGlassTextField(
                            value = sortOrderText,
                            onValueChange = { sortOrderText = it.filter(Char::isDigit).take(5) },
                            label = "Order #",
                            placeholder = "1",
                            modifier = Modifier.weight(0.65f),
                        )
                    }

                    // Liquid Glass Tint Picker
                    Text(
                        text = "Liquid Glass Glow Tint",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceMist,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GlassAccentPalette.allKeys.forEach { (key, color) ->
                            val isSelected = accentColorKey == key
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(color.copy(alpha = if (isSelected) 0.95f else 0.45f))
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) CrystalWhite else Color.White.copy(alpha = 0.25f),
                                        shape = CircleShape,
                                    )
                                    .clickable { accentColorKey = key },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = key,
                                        tint = ObsidianVoid,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Module Icon Picker
                    Text(
                        text = "Module Icon",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceMist,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AvailableModuleIcons) { (key, label) ->
                            LiquidGlassChip(
                                label = label,
                                selected = iconKey == key,
                                leadingIcon = moduleIconForKey(key),
                                accentColor = GlassAccentPalette.colorForKey(accentColorKey),
                                onClick = { iconKey = key },
                            )
                        }
                    }

                    // Browser Launch Mode
                    Text(
                        text = "Default Web Viewer",
                        style = MaterialTheme.typography.labelMedium,
                        color = IceMist,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassChip(
                            label = "Original Chrome",
                            selected = openMode == BrowserMode.CHROME_TAB,
                            onClick = { openMode = BrowserMode.CHROME_TAB },
                        )
                        LiquidGlassChip(
                            label = "In-App WebView",
                            selected = openMode == BrowserMode.IN_APP_WEB,
                            onClick = { openMode = BrowserMode.IN_APP_WEB },
                        )
                    }

                    // Visibility & Spotlight Toggles
                    EditorToggleRow(
                        label = "Publish Live to All Users",
                        checked = published,
                        onCheckedChange = { published = it },
                    )
                    EditorToggleRow(
                        label = "Pin to Hero Spotlight Carousel",
                        checked = featured,
                        onCheckedChange = { featured = it },
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassPrimaryButton(
                    text = if (initialModule == null) "Publish Study Module" else "Save Changes Live",
                    icon = Icons.Rounded.Save,
                    enabled = !busy,
                    accentColor = GlassAccentPalette.colorForKey(accentColorKey),
                    onClick = {
                        val trimmedTitle = title.trim()
                        val trimmedCategory = category.trim()
                        val trimmedUrl = url.trim()
                        when {
                            trimmedTitle.length < 2 -> {
                                validationError = "Enter a module title (at least 2 characters)."
                            }
                            trimmedCategory.length < 2 -> {
                                validationError = "Enter a category name (at least 2 characters)."
                            }
                            !ChromeStudyLauncher.isSafeWebUrl(trimmedUrl) -> {
                                validationError = "Enter a valid website URL starting with https:// or http://"
                            }
                            else -> {
                                validationError = null
                                onSave(
                                    StudyModuleInput(
                                        existingId = initialModule?.id,
                                        title = trimmedTitle,
                                        subtitle = subtitle.trim(),
                                        category = trimmedCategory,
                                        url = trimmedUrl,
                                        iconKey = iconKey,
                                        accentColorKey = accentColorKey,
                                        badgeText = badgeText.trim(),
                                        openMode = openMode,
                                        sortOrder = sortOrderText.toLongOrNull()?.coerceIn(0L, 10000L) ?: 10L,
                                        published = published,
                                        featured = featured,
                                    ),
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_save_module_button"),
                )
            }
        }
    }
}

@Composable
private fun EditorToggleRow(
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
            style = MaterialTheme.typography.bodyMedium,
            color = CrystalWhite,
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
