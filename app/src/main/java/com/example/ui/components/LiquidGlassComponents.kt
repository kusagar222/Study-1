package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CobaltPulse
import com.example.ui.theme.CrystalWhite
import com.example.ui.theme.GlacialAqua
import com.example.ui.theme.IceMist
import com.example.ui.theme.LiquidCyan
import com.example.ui.theme.NebulaViolet
import com.example.ui.theme.ObsidianVoid
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "liquid_caustics")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "caustic_phase",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_liquid_backdrop_1796215979650),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.62f,
            modifier = Modifier.fillMaxSize(),
        )

        // Subtle refractive liquid glass orbs drifting gently behind surfaces
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            val orb1 = Offset(
                x = w * (0.18f + 0.08f * cos(phase)),
                y = h * (0.14f + 0.05f * sin(phase)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LiquidCyan.copy(alpha = 0.22f), Color.Transparent),
                    center = orb1,
                    radius = w * 0.65f,
                ),
                center = orb1,
                radius = w * 0.65f,
            )

            val orb2 = Offset(
                x = w * (0.86f + 0.06f * sin(phase * 0.8f)),
                y = h * (0.38f + 0.06f * cos(phase * 0.8f)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CobaltPulse.copy(alpha = 0.18f), Color.Transparent),
                    center = orb2,
                    radius = w * 0.6f,
                ),
                center = orb2,
                radius = w * 0.6f,
            )

            val orb3 = Offset(
                x = w * (0.35f + 0.09f * cos(phase * 0.6f + 1.4f)),
                y = h * (0.85f + 0.04f * sin(phase * 0.6f)),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(GlacialAqua.copy(alpha = 0.17f), Color.Transparent),
                    center = orb3,
                    radius = w * 0.58f,
                ),
                center = orb3,
                radius = w * 0.58f,
            )

            val orb4 = Offset(
                x = w * 0.85f,
                y = h * 0.82f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(NebulaViolet.copy(alpha = 0.11f), Color.Transparent),
                    center = orb4,
                    radius = w * 0.45f,
                ),
                center = orb4,
                radius = w * 0.45f,
            )
        }

        // Deep scrim gradient for effortless high-contrast typography readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianVoid.copy(alpha = 0.25f),
                            ObsidianVoid.copy(alpha = 0.42f),
                            ObsidianVoid.copy(alpha = 0.65f),
                        ),
                    ),
                ),
        )

        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    accentColor: Color = LiquidCyan,
    fillAlpha: Float = 0.13f,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = fillAlpha + 0.05f),
            accentColor.copy(alpha = fillAlpha * 0.45f),
            Color.White.copy(alpha = fillAlpha * 0.35f),
        ),
        start = Offset(0f, 0f),
        end = Offset(900f, 900f),
    )

    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.48f),
            Color.White.copy(alpha = 0.10f),
            accentColor.copy(alpha = 0.38f),
        ),
        start = Offset(0f, 0f),
        end = Offset(700f, 700f),
    )

    val baseModifier = modifier
        .clip(shape)
        .background(Color(0x8A0A1426))
        .background(fillBrush)
        .border(width = 1.dp, brush = rimBrush, shape = shape)
        .drawBehind {
            // Subtle top specular highlight shimmer
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.45f),
                        accentColor.copy(alpha = 0.35f),
                        Color.Transparent,
                    ),
                ),
                start = Offset(size.width * 0.12f, 1.dp.toPx()),
                end = Offset(size.width * 0.88f, 1.dp.toPx()),
                strokeWidth = 1.2.dp.toPx(),
            )
        }
        .then(
            if (onClick != null) {
                Modifier.clickable(onClick = onClick)
            } else {
                Modifier
            },
        )

    Box(
        modifier = baseModifier.padding(contentPadding),
        content = content,
    )
}

@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = LiquidCyan,
    leadingIcon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(50)
    val bgBrush = if (selected) {
        Brush.horizontalGradient(
            colors = listOf(
                accentColor.copy(alpha = 0.34f),
                CobaltPulse.copy(alpha = 0.28f),
            ),
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.10f),
                Color.White.copy(alpha = 0.05f),
            ),
        )
    }
    val borderBrush = if (selected) {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.72f), accentColor.copy(alpha = 0.65f)),
        )
    } else {
        Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.08f)),
        )
    }

    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 40.dp)
            .clip(shape)
            .background(Color(0x660B1528))
            .background(bgBrush)
            .border(1.dp, borderBrush, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (selected) CrystalWhite else IceMist,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) CrystalWhite else IceMist,
            maxLines = 1,
        )
    }
}

@Composable
fun LiquidGlassPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accentColor: Color = LiquidCyan,
) {
    val shape = RoundedCornerShape(18.dp)
    val gradient = Brush.horizontalGradient(
        colors = if (enabled) {
            listOf(accentColor, CobaltPulse)
        } else {
            listOf(accentColor.copy(alpha = 0.35f), CobaltPulse.copy(alpha = 0.35f))
        },
    )

    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 52.dp)
            .clip(shape)
            .background(gradient)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.15f)),
                ),
                shape = shape,
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ObsidianVoid,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = ObsidianVoid,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun LiquidGlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    leadingIcon: ImageVector? = null,
    supportingText: String? = null,
    isError: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = if (placeholder.isNotBlank()) {
            { Text(placeholder, color = IceMist.copy(alpha = 0.5f)) }
        } else null,
        leadingIcon = leadingIcon?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = LiquidCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
        },
        supportingText = supportingText?.let { { Text(it) } },
        isError = isError,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = CrystalWhite,
            unfocusedTextColor = CrystalWhite,
            focusedContainerColor = Color(0x660B172B),
            unfocusedContainerColor = Color(0x4D0B172B),
            focusedBorderColor = LiquidCyan,
            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
            focusedLabelColor = LiquidCyan,
            unfocusedLabelColor = IceMist,
            cursorColor = LiquidCyan,
        ),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun ModuleIconBadge(
    iconKey: String,
    accentColor: Color,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        accentColor.copy(alpha = 0.32f),
                        accentColor.copy(alpha = 0.12f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.55f), accentColor.copy(alpha = 0.45f)),
                ),
                shape = shape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = moduleIconForKey(iconKey),
            contentDescription = null,
            tint = CrystalWhite,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

fun moduleIconForKey(key: String): ImageVector = when (key.lowercase()) {
    "calculate" -> Icons.Rounded.Calculate
    "science" -> Icons.Rounded.Science
    "code" -> Icons.Rounded.Code
    "terminal" -> Icons.Rounded.Terminal
    "menu_book" -> Icons.AutoMirrored.Rounded.MenuBook
    "school" -> Icons.Rounded.School
    "biotech" -> Icons.Rounded.Biotech
    "language" -> Icons.Rounded.Language
    "bolt" -> Icons.Rounded.Bolt
    "hub" -> Icons.Rounded.Hub
    "public" -> Icons.Rounded.Public
    else -> Icons.Rounded.AutoStories
}

val AvailableModuleIcons: List<Pair<String, String>> = listOf(
    "calculate" to "Math",
    "science" to "Physics",
    "code" to "Coding",
    "biotech" to "Bio / Chem",
    "school" to "Exams",
    "menu_book" to "Notes",
    "language" to "Language",
    "bolt" to "Quick",
    "terminal" to "Labs",
    "public" to "Portal",
)

data class LiquidNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String,
)

@Composable
fun LiquidGlassBottomDock(
    items: List<LiquidNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dockShape = RoundedCornerShape(30.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = dockShape,
            color = Color(0xC2091326),
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.12f),
                        LiquidCyan.copy(alpha = 0.32f),
                    ),
                ),
            ),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color.White.copy(alpha = 0.03f),
                            ),
                        ),
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = item.id == selectedId
                    val pillShape = RoundedCornerShape(22.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 52.dp)
                            .clip(pillShape)
                            .then(
                                if (selected) {
                                    Modifier
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(
                                                    LiquidCyan.copy(alpha = 0.28f),
                                                    CobaltPulse.copy(alpha = 0.24f),
                                                ),
                                            ),
                                        )
                                        .border(
                                            1.dp,
                                            Color.White.copy(alpha = 0.42f),
                                            pillShape,
                                        )
                                } else {
                                    Modifier
                                },
                            )
                            .clickable { onSelect(item.id) }
                            .testTag(item.testTag)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (selected) CrystalWhite else IceMist.copy(alpha = 0.72f),
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) CrystalWhite else IceMist.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlassStatusBadge(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val shape = CircleShape
    Box(
        modifier = modifier
            .clip(shape)
            .background(accentColor.copy(alpha = 0.22f))
            .border(1.dp, accentColor.copy(alpha = 0.55f), shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = CrystalWhite,
            maxLines = 1,
        )
    }
}
