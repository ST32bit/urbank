package com.mebanking.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlin.random.Random

private data class UniverseStarSeed(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val alpha: Float,
    val isAmberTint: Boolean,
)

/**
 * Full-screen Universe Deep Blue – Amber & Violet ambient backdrop:
 * vertical #060B19 -> #0C1631 gradient, soft Violet (#7C3AED, alpha 0.14f) &
 * Amber (#F59E0B, alpha 0.10f) nebula mists, and ~52 deterministic stardust particles
 * (#FFFFFF & #FDE68A, 0.8.dp..1.6.dp, alpha 0.15f..0.45f).
 */
@Composable
fun UniverseBackground(
    modifier: Modifier = Modifier,
) {
    val stardust = remember {
        val rng = Random(20261128)
        List(52) { idx ->
            UniverseStarSeed(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                radiusDp = 0.8f + rng.nextFloat() * 0.8f,
                alpha = 0.15f + rng.nextFloat() * 0.30f,
                isAmberTint = idx % 3 == 0,
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SpaceNavyTop, SpaceBlueBottom),
                ),
            ),
    ) {
        val w = size.width
        val h = size.height

        // Top-left Nebula Violet glow (#7C3AED, alpha = 0.14f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NebulaViolet.copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.12f, h * 0.10f),
                radius = w * 0.88f,
            ),
            center = Offset(w * 0.12f, h * 0.10f),
            radius = w * 0.88f,
        )

        // Mid-right Nebula Amber glow (#F59E0B, alpha = 0.10f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NebulaAmber.copy(alpha = 0.10f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.52f),
                radius = w * 0.82f,
            ),
            center = Offset(w * 0.88f, h * 0.52f),
            radius = w * 0.82f,
        )

        // Fixed-seed stardust particles (#FFFFFF and #FDE68A)
        stardust.forEach { star ->
            val baseColor = if (star.isAmberTint) Color(0xFFFDE68A) else Color.White
            drawCircle(
                color = baseColor.copy(alpha = star.alpha),
                radius = star.radiusDp.dp.toPx(),
                center = Offset(w * star.xFraction, h * star.yFraction),
            )
        }
    }
}

@Composable
fun CosmicNebulaBackground(modifier: Modifier = Modifier) {
    UniverseBackground(modifier = modifier)
}

/**
 * Unified Universe Deep Blue scaffold for Dark Mode screens, supporting
 * edge-to-edge system bars and transparent top/bottom bars over the nebula backdrop.
 */
@Composable
fun UniverseScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (PaddingValues) -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        DisposableEffect(Unit) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            val previous = controller?.isAppearanceLightStatusBars
            controller?.isAppearanceLightStatusBars = false
            onDispose {
                if (previous != null) {
                    controller.isAppearanceLightStatusBars = previous
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        UniverseBackground(modifier = Modifier.fillMaxSize())
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentColor = TextPrimary,
            contentWindowInsets = contentWindowInsets,
            topBar = topBar,
            bottomBar = bottomBar,
            snackbarHost = snackbarHost,
            floatingActionButton = floatingActionButton,
            content = content,
        )
    }
}

@Composable
fun CosmicNebulaScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (PaddingValues) -> Unit,
) = UniverseScaffold(
    modifier = modifier,
    topBar = topBar,
    bottomBar = bottomBar,
    snackbarHost = snackbarHost,
    floatingActionButton = floatingActionButton,
    contentWindowInsets = contentWindowInsets,
    content = content,
)

/**
 * Translucent Sapphire Glass content card (#111C38 alpha 0.82f) with Violet/Amber hairline border.
 */
@Composable
fun UniverseGlassCard(
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = CosmicCardSurface,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            brush = if (isSelected) HairlineBorderSelected else HairlineBorder,
        ),
        modifier = modifier,
    ) {
        Column(content = content)
    }
}

@Composable
fun UniverseGlassCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = CosmicCardSurface,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            brush = if (isSelected) HairlineBorderSelected else HairlineBorder,
        ),
        modifier = modifier,
    ) {
        Column(content = content)
    }
}

@Composable
fun SoftNebulaCard(
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = CosmicCardSurface,
    content: @Composable ColumnScope.() -> Unit,
) = UniverseGlassCard(
    modifier = modifier,
    isSelected = isSelected,
    cornerRadius = cornerRadius,
    containerColor = containerColor,
    content = content,
)

@Composable
fun SoftNebulaCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = CosmicCardSurface,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) = UniverseGlassCard(
    onClick = onClick,
    modifier = modifier,
    isSelected = isSelected,
    cornerRadius = cornerRadius,
    containerColor = containerColor,
    enabled = enabled,
    content = content,
)

/**
 * Standard Universe Top App Bar: 40.dp circular #172547 back button, 20.sp Bold white title,
 * optional 12.sp StellarAmber subtitle, optional trailing action pills.
 */
@Composable
fun CosmicTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            onClick = onBack,
            shape = CircleShape,
            color = CosmicControlBg.copy(alpha = 0.75f),
            border = BorderStroke(1.dp, HairlineBorder),
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = StellarAmber,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = actions,
        )
    }
}

@Composable
fun CosmicSegmentedControl(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CosmicCardSolid,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            labels.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .then(if (selected) Modifier.background(NebulaAccentGradient) else Modifier)
                        .clickable { onSelect(index) }
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (selected) SpaceNavyTop else TextSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun CosmicPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            contentColor = TextPrimary,
            disabledContentColor = TextPrimary.copy(alpha = 0.5f),
        ),
        contentPadding = PaddingValues(0.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (enabled && !isLoading) {
                        PrimaryCtaGradient
                    } else {
                        Brush.linearGradient(
                            listOf(
                                CosmicActionBlue.copy(alpha = 0.42f),
                                CosmicActionCopper.copy(alpha = 0.42f),
                            ),
                        )
                    },
                ),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = TextPrimary,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = TextPrimary.copy(alpha = if (enabled) 1f else 0.55f),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    Text(
                        text = text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary.copy(alpha = if (enabled) 1f else 0.55f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
fun CosmicFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) StellarAmber.copy(alpha = 0.18f) else CosmicCardSolid,
        border = BorderStroke(
            width = 1.dp,
            brush = if (selected) HairlineBorderSelected else HairlineBorder,
        ),
        modifier = modifier,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) StellarAmber else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}

@Composable
fun CosmicIconSquircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 20.dp,
    tint: Color = StellarAmber,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CosmicControlBg,
        border = BorderStroke(1.dp, CosmicViolet.copy(alpha = 0.22f)),
        modifier = modifier.size(size),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(iconSize),
            )
        }
    }
}

@Composable
fun cosmicSwitchColors() = SwitchDefaults.colors(
    checkedThumbColor = Color.White,
    checkedTrackColor = StellarAmber,
    checkedBorderColor = Color.Transparent,
    uncheckedThumbColor = TextSecondary,
    uncheckedTrackColor = CosmicControlBg,
    uncheckedBorderColor = CosmicViolet.copy(alpha = 0.22f),
)

@Composable
fun cosmicOutlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    disabledTextColor = TextSecondary,
    focusedContainerColor = CosmicInputBg,
    unfocusedContainerColor = CosmicInputBg,
    disabledContainerColor = CosmicInputBg.copy(alpha = 0.45f),
    focusedBorderColor = StellarAmber.copy(alpha = 0.75f),
    unfocusedBorderColor = CosmicViolet.copy(alpha = 0.28f),
    disabledBorderColor = CosmicBorderSubtle,
    focusedLabelColor = StellarAmber,
    unfocusedLabelColor = TextSecondary,
    focusedPlaceholderColor = TextPlaceholderDark,
    unfocusedPlaceholderColor = TextPlaceholderDark,
    cursorColor = StellarAmber,
)
