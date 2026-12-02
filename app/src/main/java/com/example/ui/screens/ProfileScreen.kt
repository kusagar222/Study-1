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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.signOutGoogle
import com.example.browser.ChromeStudyLauncher
import com.example.data.BOOTSTRAPPED_OWNER_EMAIL
import com.example.data.BrowserMode
import com.example.data.UserAccessTier
import com.example.data.UserProfile
import com.example.ui.components.GlassStatusBadge
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.IceMist
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.StatusError

@Composable
fun ProfileScreen(
    displayName: String,
    email: String,
    photoUrl: String?,
    accessTier: UserAccessTier,
    userProfile: UserProfile?,
    onSelectBrowserMode: (BrowserMode) -> Unit,
    onOpenAdminTab: () -> Unit,
    onSignedOut: () -> Unit,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val chromeInstalled = remember(context) { ChromeStudyLauncher.isChromeInstalled(context) }
    val chromeSessionReady by ChromeStudyLauncher.chromeSessionReady.collectAsStateWithLifecycle()
    val selectedMode = userProfile?.resolvedBrowserMode ?: BrowserMode.CHROME_TAB
    val isPrimaryOwner = email.equals(BOOTSTRAPPED_OWNER_EMAIL, ignoreCase = true)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineMedium,
                color = CrystalWhite,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Google Account Identity Card
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = when (accessTier) {
                    UserAccessTier.OWNER -> SolarAmber
                    UserAccessTier.ADMIN -> NebulaViolet
                    UserAccessTier.STUDENT -> LiquidCyan
                },
                contentPadding = PaddingValues(20.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!photoUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .border(2.dp, LiquidCyan.copy(alpha = 0.7f), CircleShape),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(LiquidCyan.copy(alpha = 0.22f))
                                .border(1.5.dp, LiquidCyan, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = displayName,
                                tint = CrystalWhite,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = displayName.ifBlank { "Google Learner" },
                            style = MaterialTheme.typography.titleLarge,
                            color = CrystalWhite,
                        )
                        Text(
                            text = email.ifBlank { "Signed in via Google" },
                            style = MaterialTheme.typography.bodySmall,
                            color = IceMist,
                        )
                        GlassStatusBadge(
                            text = when {
                                isPrimaryOwner -> "PRIMARY OWNER"
                                accessTier == UserAccessTier.OWNER -> "OWNER"
                                accessTier == UserAccessTier.ADMIN -> "ADMIN"
                                else -> "LEARNER ACCOUNT"
                            },
                            accentColor = when (accessTier) {
                                UserAccessTier.OWNER -> SolarAmber
                                UserAccessTier.ADMIN -> NebulaViolet
                                UserAccessTier.STUDENT -> AuroraEmerald
                            },
                        )
                    }
                }
            }
        }

        // Browser Engine Selection Card (Original Phone Chrome vs In-App WebView)
        item {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                accentColor = LiquidCyan,
                contentPadding = PaddingValues(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.browser_engine_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = CrystalWhite,
                        )
                        if (chromeInstalled) {
                            GlassStatusBadge(
                                text = if (chromeSessionReady) "CHROME SYNC LIVE" else "CHROME READY",
                                accentColor = AuroraEmerald,
                            )
                        }
                    }
                    Text(
                        text = if (chromeInstalled) {
                            stringResource(R.string.browser_engine_chrome_detected)
                        } else {
                            stringResource(R.string.browser_engine_fallback_note)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = IceMist,
                    )

                    BrowserOptionRow(
                        icon = Icons.Rounded.Public,
                        title = stringResource(R.string.browser_mode_chrome_title),
                        subtitle = stringResource(R.string.browser_mode_chrome_desc),
                        selected = selectedMode == BrowserMode.CHROME_TAB,
                        onClick = { onSelectBrowserMode(BrowserMode.CHROME_TAB) },
                        testTag = "select_chrome_mode_button",
                    )

                    BrowserOptionRow(
                        icon = Icons.Rounded.Web,
                        title = stringResource(R.string.browser_mode_inapp_title),
                        subtitle = stringResource(R.string.browser_mode_inapp_desc),
                        selected = selectedMode == BrowserMode.IN_APP_WEB,
                        onClick = { onSelectBrowserMode(BrowserMode.IN_APP_WEB) },
                        testTag = "select_inapp_web_mode_button",
                    )
                }
            }
        }

        // Admin Shortcut Card (Only visible to verified Admins / Owners)
        if (accessTier.canManageModules) {
            item {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("profile_admin_shortcut"),
                    accentColor = SolarAmber,
                    onClick = onOpenAdminTab,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(28.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.admin_console_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = CrystalWhite,
                            )
                            Text(
                                text = stringResource(R.string.profile_admin_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = IceMist,
                            )
                        }
                    }
                }
            }
        }

        // Sign Out Button
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 54.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(StatusError.copy(alpha = 0.16f))
                        .border(1.dp, StatusError.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .clickable {
                            signOutGoogle(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = onSignedOut,
                            )
                        }
                        .testTag("sign_out_button")
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.btn_sign_out),
                        tint = StatusError,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.btn_sign_out),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CrystalWhite,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun BrowserOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clip(shape)
            .background(
                if (selected) LiquidCyan.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f),
            )
            .border(
                width = 1.dp,
                color = if (selected) LiquidCyan else Color.White.copy(alpha = 0.16f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) LiquidCyan else IceMist,
            modifier = Modifier.size(22.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = CrystalWhite,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = IceMist.copy(alpha = 0.82f),
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = AuroraEmerald,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
