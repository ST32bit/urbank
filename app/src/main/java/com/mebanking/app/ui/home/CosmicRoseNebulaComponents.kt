package com.mebanking.app.ui.home

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.domain.util.CurrencyFormatter
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.domain.model.UserState
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicNavBarSurface
import com.mebanking.app.ui.theme.HairlineBorder
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.IncomeEmerald
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextSecondary
import com.mebanking.app.ui.theme.UniverseBackground
import com.mebanking.app.ui.theme.UniverseGlassCard
import com.mebanking.app.ui.theme.UniverseProgressGradient
import java.util.Calendar

private val VipPlatinumStart = Color(0xFFE0F2FE)
private val VipPlatinumEnd = Color(0xFF93C5FD)

@Composable
fun CosmicNebulaBackdrop(modifier: Modifier = Modifier) {
    UniverseBackground(modifier = modifier)
}

@Composable
fun NebulaGlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (onClick != null) {
        UniverseGlassCard(
            onClick = onClick,
            cornerRadius = 20.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    } else {
        UniverseGlassCard(
            cornerRadius = 20.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    }
}

@Composable
fun UniverseGreetingHeader(
    avatarBitmap: Bitmap?,
    isCustomer: Boolean,
    hasUnreadNotifications: Boolean,
    onNavigateToQr: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
    userFullName: String = UserState.DEFAULT_HOLDER_NAME,
) {
    val resolvedName = userFullName.trim().ifBlank { UserState.DEFAULT_HOLDER_NAME }
    val avatarLetter = resolvedName.split(" ").lastOrNull()?.take(1)?.uppercase() ?: "Q"
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Chào buổi sáng,"
            hour < 18 -> "Chào buổi chiều,"
            else -> "Chào buổi tối,"
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Avatar 48.dp + Sapphire-Cyan 1.8.dp border + emerald dot
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Mở hồ sơ cá nhân",
                    onClick = onNavigateToProfile,
                ),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(CosmicControlBg)
                    .border(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(listOf(SapphireGlow, StellarCyan)),
                        shape = CircleShape,
                    ),
            ) {
                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap.asImageBitmap(),
                        contentDescription = "Ảnh đại diện khách hàng",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        text = avatarLetter,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = IceMist,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981))
                    .border(2.dp, SpaceNavyTop, CircleShape),
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 14.dp, end = 10.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Mở hồ sơ cá nhân",
                    onClick = onNavigateToProfile,
                ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = greeting,
                    fontSize = 13.sp,
                    color = Color(0xFFCBD5E1),
                    maxLines = 1,
                    softWrap = false,
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(VipPlatinumStart, VipPlatinumEnd)),
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = SpaceNavyTop,
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "VIP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = SpaceNavyTop,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = resolvedName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UniverseHeaderPill(
                onClick = onNavigateToQr,
                contentDesc = "Quét mã QR",
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = "Quét mã QR",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
            if (isCustomer) {
                UniverseHeaderPill(
                    onClick = onNavigateToNotifications,
                    contentDesc = "Thông báo",
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Thông báo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        if (hasUnreadNotifications) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 1.dp, y = (-1).dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CosmicGreetingHeader(
    avatarBitmap: Bitmap?,
    isCustomer: Boolean,
    hasUnreadNotifications: Boolean,
    onNavigateToQr: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
    userFullName: String = UserState.DEFAULT_HOLDER_NAME,
) = UniverseGreetingHeader(
    avatarBitmap = avatarBitmap,
    isCustomer = isCustomer,
    hasUnreadNotifications = hasUnreadNotifications,
    onNavigateToQr = onNavigateToQr,
    onNavigateToNotifications = onNavigateToNotifications,
    onNavigateToProfile = onNavigateToProfile,
    modifier = modifier,
    userFullName = userFullName,
)

@Composable
private fun UniverseHeaderPill(
    onClick: () -> Unit,
    contentDesc: String,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = CosmicControlBg.copy(alpha = 0.75f),
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .size(40.dp)
            .semantics { contentDescription = contentDesc },
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

internal data class PfmSpendingPalette(
    val serviceIconBg: Color,
    val serviceIconBorder: Color,
    val serviceIconTint: Color,
    val titleColor: Color,
    val mutedColor: Color,
    val amountColor: Color,
    val ctaBg: Color,
    val ctaBorder: Color,
    val ctaTextColor: Color,
    val progressTrackColor: Color,
    val normalProgressColors: List<Color>,
    val sparkBg: Color,
    val sparkBorder: Color,
    val sparkGridColor: Color,
    val sparkLineColors: List<Color>,
    val sparkAreaTopAlpha: Float,
    val sparkDotHalo: Color,
    val sparkDotRing: Color,
    val sparkDotCore: Color,
    val tileBg: Color,
    val tileBorder: Color,
    val incomeAccentBg: Color,
    val incomeAccentColor: Color,
    val remainingAccentBg: Color,
    val remainingAccentColor: Color,
    val statusHealthyBg: Color,
    val statusHealthyFg: Color,
    val statusWarnBg: Color,
    val statusWarnFg: Color,
    val statusOverBg: Color,
    val statusOverFg: Color,
    val dividerColor: Color,
    val actionPillBg: Color,
    val actionPillBorder: Color,
    val actionPillIconTint: Color,
    val actionPillTextTint: Color,
)

private val DarkPfmPalette = PfmSpendingPalette(
    serviceIconBg = CosmicControlBg,
    serviceIconBorder = Color(0xFF60A5FA).copy(alpha = 0.24f),
    serviceIconTint = StellarCyan,
    titleColor = Color.White,
    mutedColor = TextSecondary,
    amountColor = Color.White,
    ctaBg = CosmicControlBg,
    ctaBorder = Color(0xFF60A5FA).copy(alpha = 0.28f),
    ctaTextColor = IceMist,
    progressTrackColor = Color.White.copy(alpha = 0.09f),
    normalProgressColors = listOf(Color(0xFF2563EB), Color(0xFF38BDF8)),
    sparkBg = Color(0xFF0B142B).copy(alpha = 0.72f),
    sparkBorder = Color(0xFF60A5FA).copy(alpha = 0.16f),
    sparkGridColor = Color(0xFF93C5FD).copy(alpha = 0.14f),
    sparkLineColors = listOf(SapphireGlow, StellarCyan),
    sparkAreaTopAlpha = 0.28f,
    sparkDotHalo = IceMist.copy(alpha = 0.55f),
    sparkDotRing = Color(0xFF0B142B),
    sparkDotCore = Color(0xFFE0F2FE),
    tileBg = Color(0xFF0C1631).copy(alpha = 0.65f),
    tileBorder = Color(0xFF93C5FD).copy(alpha = 0.14f),
    incomeAccentBg = Color(0xFF064E3B).copy(alpha = 0.45f),
    incomeAccentColor = IncomeEmerald,
    remainingAccentBg = Color(0xFF1E3A8A).copy(alpha = 0.45f),
    remainingAccentColor = StellarCyan,
    statusHealthyBg = Color(0xFF064E3B).copy(alpha = 0.42f),
    statusHealthyFg = IncomeEmerald,
    statusWarnBg = Color(0xFF78350F).copy(alpha = 0.42f),
    statusWarnFg = Color(0xFFFBBF24),
    statusOverBg = Color(0xFF7F1D1D).copy(alpha = 0.42f),
    statusOverFg = Color(0xFFF87171),
    dividerColor = Color.White.copy(alpha = 0.08f),
    actionPillBg = CosmicControlBg.copy(alpha = 0.72f),
    actionPillBorder = Color(0xFF60A5FA).copy(alpha = 0.20f),
    actionPillIconTint = StellarCyan,
    actionPillTextTint = PlatinumIce,
)

@Composable
internal fun PfmSpendingHubContent(
    palette: PfmSpendingPalette,
    spent: Long,
    income: Long,
    budget: Long,
    isBlurred: Boolean,
    onClick: () -> Unit,
    onNavigateToSplitBill: () -> Unit,
    onNavigateToSavings: () -> Unit,
    onNavigateToScheduledTransfer: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val safeBudget = budget.coerceAtLeast(1L)
    val ratio = (spent.toFloat() / safeBudget.toFloat()).coerceIn(0f, 1f)
    val percent = ((spent.toFloat() / safeBudget.toFloat()) * 100f).toInt().coerceAtLeast(0)
    val isOverBudget = spent > budget
    val isNearLimit = !isOverBudget && ratio >= 0.70f

    val (statusLabel, statusBg, statusFg) = when {
        isOverBudget -> Triple("Vượt hạn mức", palette.statusOverBg, palette.statusOverFg)
        isNearLimit -> Triple("Sắp chạm trần", palette.statusWarnBg, palette.statusWarnFg)
        else -> Triple("Trong ngân sách", palette.statusHealthyBg, palette.statusHealthyFg)
    }

    val progressColors = when {
        isOverBudget -> listOf(Color(0xFFDC2626), Color(0xFFF87171))
        isNearLimit -> listOf(Color(0xFFD97706), Color(0xFFFBBF24))
        else -> palette.normalProgressColors
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Service Header: Icon badge, PFM title + budget status pill, Analytics CTA
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.serviceIconBg)
                        .border(0.8.dp, palette.serviceIconBorder, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MEBankingIcons.Analytics,
                        contentDescription = null,
                        tint = palette.serviceIconTint,
                        modifier = Modifier.size(17.dp),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Quản lý chi tiêu",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Tháng 11",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.mutedColor,
                            maxLines = 1,
                        )
                        Surface(
                            shape = CircleShape,
                            color = statusBg,
                            border = BorderStroke(0.6.dp, statusFg.copy(alpha = 0.28f)),
                        ) {
                            Text(
                                text = statusLabel,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = statusFg,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = CircleShape,
                color = palette.ctaBg,
                border = BorderStroke(0.8.dp, palette.ctaBorder),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Phân tích",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.ctaTextColor,
                        maxLines = 1,
                        softWrap = false,
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = palette.ctaTextColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        // 2. Primary Spent Deck + Framed 7-Day Trend Sparkline Panel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Đã chi trong kỳ",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.mutedColor,
                )
                Text(
                    text = if (isBlurred) "•••••••• ₫" else CurrencyFormatter.formatVnd(spent),
                    fontSize = 22.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = palette.amountColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val fillFraction = if (spent > 0L) ratio.coerceAtLeast(0.04f) else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(palette.progressTrackColor),
                    ) {
                        if (fillFraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fillFraction)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Brush.horizontalGradient(progressColors)),
                            )
                        }
                    }
                    Text(
                        text = if (isBlurred) {
                            "••% của hạn mức tháng"
                        } else {
                            "$percent% của ${CurrencyFormatter.formatVnd(budget)}"
                        },
                        fontSize = 11.sp,
                        color = palette.mutedColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = palette.sparkBg,
                border = BorderStroke(0.8.dp, palette.sparkBorder),
                modifier = Modifier.width(128.dp),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Xu hướng",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = palette.mutedColor,
                            maxLines = 1,
                        )
                        Text(
                            text = "7 ngày",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.sparkLineColors.last(),
                            maxLines = 1,
                        )
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        val points = HomeSampleData.monthlySparkline
                        if (points.size < 2) return@Canvas

                        val padTop = 7.dp.toPx()
                        val padBottom = 5.dp.toPx()
                        val padH = 4.dp.toPx()
                        val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
                        val usableH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                        val stepX = usableW / (points.size - 1)
                        val axisY = size.height - 2.dp.toPx()

                        // Subtle horizontal reference gridlines + baseline
                        listOf(0.33f, 0.66f).forEach { level ->
                            val y = padTop + usableH * level
                            drawLine(
                                color = palette.sparkGridColor,
                                start = Offset(padH, y),
                                end = Offset(size.width - padH, y),
                                strokeWidth = 0.6.dp.toPx(),
                            )
                        }
                        drawLine(
                            color = palette.sparkGridColor.copy(alpha = (palette.sparkGridColor.alpha * 1.4f).coerceAtMost(0.8f)),
                            start = Offset(padH, axisY),
                            end = Offset(size.width - padH, axisY),
                            strokeWidth = 0.8.dp.toPx(),
                        )

                        val coords = points.mapIndexed { idx, value ->
                            Offset(
                                x = padH + idx * stepX,
                                y = padTop + usableH * (1f - value.coerceIn(0f, 1f)),
                            )
                        }

                        val linePath = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 0 until coords.lastIndex) {
                                val p0 = coords[i]
                                val p1 = coords[i + 1]
                                val cx = (p0.x + p1.x) / 2f
                                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                            }
                        }

                        val fillPath = Path().apply {
                            addPath(linePath)
                            lineTo(coords.last().x, axisY)
                            lineTo(coords.first().x, axisY)
                            close()
                        }

                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    palette.sparkLineColors.first().copy(alpha = palette.sparkAreaTopAlpha),
                                    palette.sparkLineColors.last().copy(alpha = 0.06f),
                                    Color.Transparent,
                                ),
                                startY = padTop,
                                endY = axisY,
                            ),
                        )

                        drawPath(
                            path = linePath,
                            brush = Brush.horizontalGradient(palette.sparkLineColors),
                            style = Stroke(
                                width = 2.2.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )

                        val last = coords.last()
                        drawCircle(
                            color = palette.sparkDotHalo,
                            radius = 7.dp.toPx(),
                            center = last,
                        )
                        drawCircle(
                            color = palette.sparkDotRing,
                            radius = 4.dp.toPx(),
                            center = last,
                        )
                        drawCircle(
                            color = palette.sparkDotCore,
                            radius = 2.6.dp.toPx(),
                            center = last,
                        )
                    }
                }
            }
        }

        // 3. Cashflow Summary Tiles: Monthly Income (+) & Remaining Budget
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PfmCashflowTile(
                modifier = Modifier.weight(1f),
                label = "Thu nhập tháng",
                value = if (isBlurred) "+•••••• ₫" else "+${CurrencyFormatter.formatVnd(income)}",
                icon = Icons.Rounded.SouthWest,
                iconBg = palette.incomeAccentBg,
                iconTint = palette.incomeAccentColor,
                valueColor = palette.incomeAccentColor,
                labelColor = palette.mutedColor,
                tileBg = palette.tileBg,
                tileBorder = palette.tileBorder,
            )
            val remainingOrOver = if (isOverBudget) spent - budget else (budget - spent).coerceAtLeast(0L)
            PfmCashflowTile(
                modifier = Modifier.weight(1f),
                label = if (isOverBudget) "Đã vượt mức" else "Còn hạn mức",
                value = if (isBlurred) "•••••• ₫" else CurrencyFormatter.formatVnd(remainingOrOver),
                icon = MEBankingIcons.ShieldCheck,
                iconBg = if (isOverBudget) palette.statusOverBg else palette.remainingAccentBg,
                iconTint = if (isOverBudget) palette.statusOverFg else palette.remainingAccentColor,
                valueColor = if (isOverBudget) palette.statusOverFg else palette.titleColor,
                labelColor = palette.mutedColor,
                tileBg = palette.tileBg,
                tileBorder = palette.tileBorder,
            )
        }

        HorizontalDivider(thickness = 0.6.dp, color = palette.dividerColor)

        // 4. Bottom PFM Banking Service Action Strip (1-tap financial tools)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            PfmServiceShortcutPill(
                modifier = Modifier.weight(1f),
                icon = MEBankingIcons.Split,
                label = "Chia bill",
                bg = palette.actionPillBg,
                border = palette.actionPillBorder,
                iconTint = palette.actionPillIconTint,
                textTint = palette.actionPillTextTint,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNavigateToSplitBill()
                },
            )
            PfmServiceShortcutPill(
                modifier = Modifier.weight(1f),
                icon = MEBankingIcons.Savings,
                label = "Tích lũy",
                bg = palette.actionPillBg,
                border = palette.actionPillBorder,
                iconTint = palette.actionPillIconTint,
                textTint = palette.actionPillTextTint,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNavigateToSavings()
                },
            )
            PfmServiceShortcutPill(
                modifier = Modifier.weight(1f),
                icon = MEBankingIcons.CalendarClock,
                label = "Chi định kỳ",
                bg = palette.actionPillBg,
                border = palette.actionPillBorder,
                iconTint = palette.actionPillIconTint,
                textTint = palette.actionPillTextTint,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNavigateToScheduledTransfer()
                },
            )
        }
    }
}

@Composable
private fun PfmCashflowTile(
    label: String,
    value: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    valueColor: Color,
    labelColor: Color,
    tileBg: Color,
    tileBorder: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tileBg,
        border = BorderStroke(0.75.dp, tileBorder),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(iconBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(11.dp),
                    )
                }
                Text(
                    text = label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = labelColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = value,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(fontFeatureSettings = "tnum"),
            )
        }
    }
}

@Composable
private fun PfmServiceShortcutPill(
    icon: ImageVector,
    label: String,
    bg: Color,
    border: Color,
    iconTint: Color,
    textTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(0.75.dp, border),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(14.dp),
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = textTint,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CosmicSpendingCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    spent: Long = HomeSampleData.monthlySpentAmount,
    income: Long = 28_500_000L,
    budget: Long = HomeSampleData.monthlyBudgetAmount,
    isBlurred: Boolean = false,
    onNavigateToSplitBill: () -> Unit = {},
    onNavigateToSavings: () -> Unit = {},
    onNavigateToScheduledTransfer: () -> Unit = {},
) {
    NebulaGlassCard(
        padding = 16.dp,
        onClick = onClick,
        modifier = modifier,
    ) {
        PfmSpendingHubContent(
            palette = DarkPfmPalette,
            spent = spent,
            income = income,
            budget = budget,
            isBlurred = isBlurred,
            onClick = onClick,
            onNavigateToSplitBill = onNavigateToSplitBill,
            onNavigateToSavings = onNavigateToSavings,
            onNavigateToScheduledTransfer = onNavigateToScheduledTransfer,
        )
    }
}

@Composable
fun CosmicRecentTransactionsSection(
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
    displayTransactions: List<com.mebanking.app.ui.home.RecentTransactionSample> = HomeSampleData.recentTransactions,
    onTransactionClick: ((Int) -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Giao dịch gần đây",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onViewAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "Xem tất cả",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SapphireGlow,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = SapphireGlow,
                    modifier = Modifier.size(17.dp),
                )
            }
        }

        NebulaGlassCard(padding = 14.dp) {
            displayTransactions.forEachIndexed { index, tx ->
                val icon = cosmicIconForTx(tx)
                val signPrefix = if (tx.isIncome) "+" else "-"
                val amountColor = if (tx.isIncome) IncomeEmerald else Color.White

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(
                            enabled = onTransactionClick != null,
                            role = Role.Button,
                        ) { onTransactionClick?.invoke(index) }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CosmicControlBg)
                            .border(1.dp, SapphireGlow.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tx.category,
                            tint = PlatinumIce,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tx.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${tx.category} • ${tx.dateTime}",
                            fontSize = 11.5.sp,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "$signPrefix${CurrencyFormatter.formatVnd(tx.amount)}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = amountColor,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }

                if (index < displayTransactions.lastIndex) {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.06f),
                        thickness = 1.dp,
                    )
                }
            }
        }
    }
}

private fun cosmicIconForTx(tx: RecentTransactionSample): ImageVector {
    val titleUpper = tx.title.uppercase()
    val catLower = tx.category.lowercase()
    return when {
        tx.isIncome || catLower.contains("lương") -> Icons.Rounded.AccountBalanceWallet
        titleUpper.contains("EVN") || catLower.contains("hóa đơn") -> Icons.Rounded.Bolt
        titleUpper.contains("COFFEE") || catLower.contains("ăn uống") -> Icons.Rounded.LocalCafe
        titleUpper.contains("GRAB") || catLower.contains("di chuyển") -> Icons.Rounded.DirectionsCar
        else -> Icons.Rounded.SwapHoriz
    }
}

@Composable
fun CosmicMeAiCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NebulaGlassCard(
        padding = 14.dp,
        onClick = onClick,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CosmicControlBg)
                    .border(1.dp, SapphireGlow.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = StellarCyan,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Trợ lý tài chính ME AI",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Hỏi đáp giao dịch, chi tiêu & gợi ý tiết kiệm",
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Mở trợ lý AI",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun CosmicBottomNav(
    onHome: () -> Unit,
    onCards: () -> Unit,
    onQr: () -> Unit,
    onRewards: () -> Unit,
    onProfile: () -> Unit,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CosmicNavBarSurface),
    ) {
        // 1.dp top HairlineBorder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(HairlineBorder),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            UniverseBottomNavItem(MEBankingIcons.Home, "Trang chủ", selectedTab == 0) {
                selectedTab = 0
                onHome()
            }
            UniverseBottomNavItem(MEBankingIcons.CreditCard, "Thẻ", selectedTab == 1) {
                selectedTab = 1
                onCards()
            }

            // Center 54.dp QR button: #111C38 fill, 1.5.dp Sapphire->Cyan border, IceMist icon, Sapphire glow
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onQr()
                },
                shape = CircleShape,
                color = CosmicCardSolid,
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(SapphireGlow, StellarCyan))),
                modifier = Modifier
                    .size(54.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF2563EB).copy(alpha = 0.45f),
                        spotColor = Color(0xFF2563EB),
                    )
                    .semantics { contentDescription = "Quét mã QR" },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = MEBankingIcons.QrCodeScan,
                        contentDescription = "Quét mã QR",
                        tint = IceMist,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }

            UniverseBottomNavItem(MEBankingIcons.Gift, "Ưu đãi", selectedTab == 3) {
                selectedTab = 3
                onRewards()
            }
            UniverseBottomNavItem(MEBankingIcons.User, "Tài khoản", selectedTab == 4) {
                selectedTab = 4
                onProfile()
            }
        }
    }
}

@Composable
private fun UniverseBottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val color = if (selected) StellarCyan else Color(0xFF64748B)
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .sizeIn(minWidth = 52.dp, minHeight = 44.dp)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = color,
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = color,
            maxLines = 1,
        )
    }
}
