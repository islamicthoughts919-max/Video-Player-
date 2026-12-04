package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidGlassStyle
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ObsidianVoid
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated refractive aurora background that gives Liquid Glass surfaces rich
 * translucent depth without cluttering readability.
 */
@Composable
fun LiquidAuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val style = LocalLiquidGlassStyle.current
    val transition = rememberInfiniteTransition(label = "liquid_aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aurora_phase"
    )

    Box(modifier = modifier.fillMaxSize().background(ObsidianVoid)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base obsidian vertical depth gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(ObsidianDeep, ObsidianVoid, Color(0xFF070A16))
                )
            )

            // Drifting Orb 1 (Top-Left Primary Refractive Glow)
            val orb1Center = Offset(
                x = w * (0.18f + 0.08f * cos(phase)),
                y = h * (0.14f + 0.06f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.palette.orbOne.copy(alpha = 0.24f),
                        style.palette.orbOne.copy(alpha = 0.06f),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = maxOf(w, h) * 0.58f
                ),
                radius = maxOf(w, h) * 0.58f,
                center = orb1Center
            )

            // Drifting Orb 2 (Mid-Right Prismatic Secondary Glow)
            val orb2Center = Offset(
                x = w * (0.86f + 0.07f * sin(phase * 0.8f)),
                y = h * (0.42f + 0.09f * cos(phase * 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.palette.orbTwo.copy(alpha = 0.22f),
                        style.palette.orbTwo.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = maxOf(w, h) * 0.52f
                ),
                radius = maxOf(w, h) * 0.52f,
                center = orb2Center
            )

            // Drifting Orb 3 (Bottom-Center Subtle Caustic Accent)
            val orb3Center = Offset(
                x = w * (0.35f + 0.10f * sin(phase * 0.6f + 1.4f)),
                y = h * (0.88f + 0.05f * cos(phase * 0.6f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        style.palette.orbThree.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = orb3Center,
                    radius = maxOf(w, h) * 0.48f
                ),
                radius = maxOf(w, h) * 0.48f,
                center = orb3Center
            )
        }
        content()
    }
}

/**
 * Multi-layered Liquid Glass surface with translucent frosted fill, specular inner
 * top sheen, Fresnel rim highlight, and automatic Android TV D-pad focus halo + scale.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(24.dp),
    tintColor: Color? = null,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val style = LocalLiquidGlassStyle.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isFocused && onClick != null) 1.045f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "glass_focus_scale"
    )

    val baseTint = tintColor ?: ObsidianDeep
    val fillAlpha = when {
        isFocused -> (style.frostLevel.surfaceAlpha + 0.12f).coerceAtMost(0.42f)
        highlighted -> (style.frostLevel.surfaceAlpha + 0.08f).coerceAtMost(0.36f)
        else -> style.frostLevel.surfaceAlpha
    }
    val topRimAlpha = when {
        isFocused -> 0.88f
        highlighted -> (style.frostLevel.borderAlpha + 0.24f).coerceAtMost(0.80f)
        else -> style.frostLevel.borderAlpha
    }
    val borderWidth = if (isFocused) 1.8.dp else 1.dp

    val focusTintColor by animateColorAsState(
        targetValue = if (isFocused || highlighted) style.palette.primary else GlassWhite,
        label = "glass_rim_color"
    )

    val glassFillBrush = Brush.verticalGradient(
        colors = listOf(
            GlassWhite.copy(alpha = fillAlpha + 0.06f),
            baseTint.copy(alpha = (fillAlpha + 0.42f).coerceAtMost(0.76f)),
            ObsidianVoid.copy(alpha = (fillAlpha + 0.50f).coerceAtMost(0.84f))
        )
    )

    val fresnelBorderBrush = Brush.linearGradient(
        colors = listOf(
            focusTintColor.copy(alpha = topRimAlpha),
            style.palette.accent.copy(alpha = topRimAlpha * 0.55f),
            GlassWhite.copy(alpha = topRimAlpha * 0.22f),
            style.palette.orbTwo.copy(alpha = topRimAlpha * 0.35f)
        )
    )

    val interactiveModifier = if (onClick != null) {
        Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(glassFillBrush)
            .border(BorderStroke(borderWidth, fresnelBorderBrush), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = style.palette.primary.copy(alpha = 0.35f)),
                onClick = onClick
            )
            .focusable(interactionSource = interactionSource)
    } else {
        Modifier
            .clip(shape)
            .background(glassFillBrush)
            .border(BorderStroke(borderWidth, fresnelBorderBrush), shape)
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .drawWithContent {
                drawContent()
                // Subtle internal liquid specular caustic along the top curve
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            GlassWhite.copy(alpha = if (isFocused) 0.16f else 0.08f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.36f
                    )
                )
            }
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun LiquidGlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val style = LocalLiquidGlassStyle.current
    LiquidGlassSurface(
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(999.dp),
        tintColor = if (accent) style.palette.accent.copy(alpha = 0.45f) else null,
        highlighted = accent,
        onClick = onClick,
        contentPadding = contentPadding
    ) {
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun LiquidGlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    iconSize: Dp = 22.dp,
    highlighted: Boolean = false,
    iconTint: Color? = null
) {
    val style = LocalLiquidGlassStyle.current
    LiquidGlassSurface(
        modifier = modifier
            .size(size)
            .semantics {
                this.contentDescription = contentDescription
            },
        shape = CircleShape,
        tintColor = if (highlighted) style.palette.accent.copy(alpha = 0.42f) else null,
        highlighted = highlighted,
        onClick = onClick
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint ?: if (highlighted) style.palette.primary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .size(iconSize)
                .align(Alignment.Center)
        )
    }
}

@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val style = LocalLiquidGlassStyle.current
    LiquidGlassSurface(
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        shape = RoundedCornerShape(999.dp),
        tintColor = if (selected) style.palette.accent.copy(alpha = 0.36f) else null,
        highlighted = selected,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.align(Alignment.Center),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) style.palette.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) style.palette.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@DrawableRes
fun artworkDrawableForKey(key: String): Int = when (key) {
    "scifi" -> R.drawable.img_stream_scifi_1796414932529
    "nature" -> R.drawable.img_stream_nature_1796414933551
    "banner" -> R.drawable.img_tv_banner_1796414930803
    else -> R.drawable.img_hero_cinema_1796414932612
}

fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "00:00"
    val totalSeconds = ms / 1000L
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}
