package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.GlassStatusBadge
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.CobaltPulse
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.GlacialAqua
import com.example.ui.theme.IceMist
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.StatusError

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var checkingAutoSignIn by remember { mutableStateOf(true) }
    var signingIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            scope = scope,
            onAuthSuccess = {
                checkingAutoSignIn = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                checkingAutoSignIn = false
            },
        )
    }

    LiquidGlassBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 520.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Hero Liquid Glass Showcase Banner
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    accentColor = LiquidCyan,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_study_hero_1796215978564),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            ObsidianVoid.copy(alpha = 0.15f),
                                            ObsidianVoid.copy(alpha = 0.72f),
                                            ObsidianVoid.copy(alpha = 0.92f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_app_logo_1796215977590),
                                    contentDescription = stringResource(R.string.app_name),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.55f),
                                            RoundedCornerShape(14.dp),
                                        ),
                                )
                                GlassStatusBadge(
                                    text = stringResource(R.string.badge_liquid_study_os),
                                    accentColor = LiquidCyan,
                                )
                            }
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displaySmall,
                                color = CrystalWhite,
                            )
                            Text(
                                text = stringResource(R.string.auth_tagline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = IceMist,
                            )
                        }
                    }
                }

                // Core Feature Highlights
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = CobaltPulse,
                    contentPadding = PaddingValues(18.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        AuthFeatureRow(
                            icon = Icons.Rounded.Language,
                            accent = LiquidCyan,
                            title = stringResource(R.string.auth_feature_chrome_title),
                            subtitle = stringResource(R.string.auth_feature_chrome_desc),
                        )
                        AuthFeatureRow(
                            icon = Icons.Rounded.AutoAwesome,
                            accent = GlacialAqua,
                            title = stringResource(R.string.auth_feature_sync_title),
                            subtitle = stringResource(R.string.auth_feature_sync_desc),
                        )
                        AuthFeatureRow(
                            icon = Icons.Rounded.AdminPanelSettings,
                            accent = NebulaViolet,
                            title = stringResource(R.string.auth_feature_admin_title),
                            subtitle = stringResource(R.string.auth_feature_admin_desc),
                        )
                    }
                }

                // Sign-In Action Card
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentColor = AuroraEmerald,
                    contentPadding = PaddingValues(20.dp),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = AuroraEmerald,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.auth_direct_google_label),
                                style = MaterialTheme.typography.titleSmall,
                                color = CrystalWhite,
                            )
                        }

                        if (errorMessage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(StatusError.copy(alpha = 0.16f))
                                    .border(1.dp, StatusError.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CrystalWhite,
                                )
                            }
                        }

                        if (checkingAutoSignIn || signingIn) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = LiquidCyan,
                                    strokeWidth = 2.5.dp,
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = if (checkingAutoSignIn) {
                                        stringResource(R.string.auth_checking_session)
                                    } else {
                                        stringResource(R.string.auth_signing_in)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrystalWhite,
                                )
                            }
                        } else {
                            LiquidGlassPrimaryButton(
                                text = stringResource(R.string.btn_sign_in_google),
                                icon = Icons.AutoMirrored.Rounded.Login,
                                onClick = {
                                    errorMessage = null
                                    signingIn = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            signingIn = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            signingIn = false
                                            errorMessage = msg
                                        },
                                        onAuthCancelled = {
                                            signingIn = false
                                        },
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("google_sign_in_button"),
                            )
                        }

                        Text(
                            text = stringResource(R.string.auth_role_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = IceMist.copy(alpha = 0.78f),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthFeatureRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.2f))
                .border(1.dp, accent.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = CrystalWhite,
                modifier = Modifier.size(20.dp),
            )
        }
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
    }
}
