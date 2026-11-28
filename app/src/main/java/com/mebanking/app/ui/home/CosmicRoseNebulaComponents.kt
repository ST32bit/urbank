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
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val CosmicVoid = Color(0xFF05070E)
private val NebulaCardBg = Color(0xFF0B0F1D).copy(alpha = 0.78f)
private val RoseBronze = Color(0xFFE08E6D)
private val NebulaCopper = Color(0xFFC26D53)
private val NebulaGold = Color(0xFFFBBF24)
private val NebulaGoldCream = Color(0xFFFDE68A)
private val GalaxySky = Color(0xFF38BDF8)

private data class StarSpec(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val alpha: Float,
    val isCool: Boolean,
    val hasGlow: Boolean,
)

/**
 * Soft, muted Cosmic Rose-Nebula backdrop with 3 radial nebula clouds and ~70 stardust particles.
 */
@Composable
fun CosmicNebulaBackdrop(modifier: Modifier = Modifier) {
    val stars = remember {
        List(72) { i ->
            val seed1 = ((i * 73 + 19) % 100) / 100f
            val seed2 = ((i * 137 + 43) % 100) / 100f
            val seed3 = ((i * 53 + 7) % 100) / 100f
            StarSpec(
                xFrac = seed1,
                yFrac = seed2,
                radiusDp = 0.75f + seed3 * 1.15f,
                alpha = 0.14f + seed3 * 0.36f, // muted stardust
                isCool = i % 3 == 0,
                hasGlow = i % 11 == 0,
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicVoid),
    ) {
        val w = size.width
        val h = size.height

        // 1. Galaxy Blue nebula at top & bottom (muted)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1E3A8A).copy(alpha = 0.24f),
                    Color(0xFF38BDF8).copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.82f, h * 0.08f),
                radius = w * 0.75f,
            ),
            center = Offset(w * 0.82f, h * 0.08f),
            radius = w * 0.75f,
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF1E3A8A).copy(alpha = 0.22f),
                    Color(0xFF38BDF8).copy(alpha = 0.07f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.22f, h * 0.90f),
                radius = w * 0.72f,
            ),
            center = Offset(w * 0.22f, h * 0.90f),
            radius = w * 0.72f,
        )

        // 2. Mist Purple nebula on the left (muted)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF581C87).copy(alpha = 0.17f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.12f, h * 0.42f),
                radius = w * 0.65f,
            ),
            center = Offset(w * 0.12f, h * 0.42f),
            radius = w * 0.65f,
        )

        // 3. Rose-Amber diagonal nebula across the center (muted)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFC26D53).copy(alpha = 0.18f),
                    Color(0xFF6D3B7E).copy(alpha = 0.10f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.58f, h * 0.50f),
                radius = w * 0.82f,
            ),
            center = Offset(w * 0.58f, h * 0.50f),
            radius = w * 0.82f,
        )

        // 4. Stardust particles
        for (star in stars) {
            val pos = Offset(star.xFrac * w, star.yFrac * h)
            val starColor = (if (star.isCool) Color(0xFFBAE6FD) else Color(0xFFFFF7ED))
                .copy(alpha = star.alpha)
            val rPx = star.radiusDp.dp.toPx()

            if (star.hasGlow) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            starColor.copy(alpha = star.alpha * 0.45f),
                            Color.Transparent,
                        ),
                        center = pos,
                        radius = rPx * 5.5f,
                    ),
                    center = pos,
                    radius = rPx * 5.5f,
                )
            }
            drawCircle(
                color = starColor,
                radius = rPx,
                center = pos,
            )
        }
    }
}

@Composable
fun NebulaGlassCard(
    modifier: Modifier = Modifier,
    padding: Dp = 16.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(22.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            RoseBronze.copy(alpha = 0.38f),
            Color(0xFF8B5CF6).copy(alpha = 0.22f),
            Color(0xFF3B82F6).copy(alpha = 0.30f),
        ),
    )

    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = shape,
            color = NebulaCardBg,
            border = BorderStroke(1.dp, borderBrush),
            shadowElevation = 0.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(padding), content = content)
        }
    } else {
        Surface(
            shape = shape,
            color = NebulaCardBg,
            border = BorderStroke(1.dp, borderBrush),
            shadowElevation = 0.dp,
            modifier = modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(padding), content = content)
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
) {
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
        // Avatar 50.dp + glowing rose-copper-gold border + emerald dot
        Box(
            modifier = Modifier
                .size(50.dp)
                .clickable(
                    role = Role.Button,
                    onClickLabel = "Mở hồ sơ cá nhân",
                    onClick = onNavigateToProfile,
                ),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF111827))
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(listOf(NebulaGold, NebulaCopper)),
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
                        text = "Q",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = NebulaGoldCream,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF10B981))
                    .border(2.dp, CosmicVoid, CircleShape),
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
                            Brush.horizontalGradient(listOf(NebulaGoldCream, RoseBronze)),
                        )
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Diamond,
                            contentDescription = null,
                            tint = CosmicVoid,
                            modifier = Modifier.size(11.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "VIP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = CosmicVoid,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = "Phạm Minh Quân",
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
            CosmicHeaderPill(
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
                CosmicHeaderPill(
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
private fun CosmicHeaderPill(
    onClick: () -> Unit,
    contentDesc: String,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xFF111827).copy(alpha = 0.70f),
        border = BorderStroke(1.dp, RoseBronze.copy(alpha = 0.30f)),
        modifier = Modifier
            .size(40.dp)
            .semantics { contentDescription = contentDesc },
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
fun CosmicSpendingCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spent = HomeSampleData.monthlySpentAmount
    val budget = HomeSampleData.monthlyBudgetAmount
    val ratio = (spent.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    val percent = (ratio * 100).toInt()

    NebulaGlassCard(
        padding = 18.dp,
        onClick = onClick,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Chi tiêu tháng 11",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF94A3B8),
                )
                Text(
                    text = CurrencyFormatter.formatVnd(spent),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.09f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(ratio)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(listOf(GalaxySky, RoseBronze)),
                                ),
                        )
                    }
                    Text(
                        text = "$percent% của ${CurrencyFormatter.formatVnd(budget)}",
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            // Sparkline chart (#38BDF8 -> #FBBF24) + glowing star dot
            Canvas(
                modifier = Modifier
                    .width(120.dp)
                    .height(74.dp),
            ) {
                val points = HomeSampleData.monthlySparkline
                if (points.size < 2) return@Canvas

                val padTop = 10.dp.toPx()
                val padBottom = 6.dp.toPx()
                val padH = 6.dp.toPx()
                val usableW = (size.width - padH * 2f).coerceAtLeast(1f)
                val usableH = (size.height - padTop - padBottom).coerceAtLeast(1f)
                val stepX = usableW / (points.size - 1)
                val axisY = size.height - 2.dp.toPx()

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
                            GalaxySky.copy(alpha = 0.28f),
                            NebulaGold.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        startY = padTop,
                        endY = axisY,
                    ),
                )

                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(GalaxySky, NebulaGold)),
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                val last = coords.last()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NebulaGold.copy(alpha = 0.55f), Color.Transparent),
                        center = last,
                        radius = 10.dp.toPx(),
                    ),
                    radius = 10.dp.toPx(),
                    center = last,
                )
                drawCircle(
                    color = NebulaGoldCream,
                    radius = 3.5.dp.toPx(),
                    center = last,
                )
            }
        }
    }
}

private data class CosmicTxVisual(
    val icon: ImageVector,
    val bg: Color,
    val border: Color,
    val tint: Color,
)

@Composable
fun CosmicRecentTransactionsSection(
    onViewAll: () -> Unit,
    modifier: Modifier = Modifier,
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
                    color = RoseBronze,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = RoseBronze,
                    modifier = Modifier.size(17.dp),
                )
            }
        }

        NebulaGlassCard(padding = 14.dp) {
            HomeSampleData.recentTransactions.forEachIndexed { index, tx ->
                val visual = cosmicVisualForTx(tx)
                val signPrefix = if (tx.isIncome) "+" else "-"
                val amountColor = if (tx.isIncome) Color(0xFF34D399) else Color.White

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(visual.bg)
                            .border(1.dp, visual.border, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = tx.category,
                            tint = visual.tint,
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
                            color = Color(0xFF94A3B8),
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

                if (index < HomeSampleData.recentTransactions.lastIndex) {
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.06f),
                        thickness = 1.dp,
                    )
                }
            }
        }
    }
}

private fun cosmicVisualForTx(tx: RecentTransactionSample): CosmicTxVisual {
    val titleUpper = tx.title.uppercase()
    val catLower = tx.category.lowercase()
    return when {
        tx.isIncome || catLower.contains("lương") -> CosmicTxVisual(
            icon = Icons.Rounded.AccountBalanceWallet,
            bg = Color(0xFF064E3B).copy(alpha = 0.55f),
            border = Color(0xFF34D399).copy(alpha = 0.40f),
            tint = Color(0xFF34D399),
        )
        titleUpper.contains("EVN") || catLower.contains("hóa đơn") -> CosmicTxVisual(
            icon = Icons.Rounded.Bolt,
            bg = Color(0xFF451A03).copy(alpha = 0.65f),
            border = Color(0xFFFBBF24).copy(alpha = 0.45f),
            tint = Color(0xFFFBBF24),
        )
        titleUpper.contains("COFFEE") || catLower.contains("ăn uống") -> CosmicTxVisual(
            icon = Icons.Rounded.LocalCafe,
            bg = Color(0xFF3B0764).copy(alpha = 0.60f),
            border = Color(0xFFC084FC).copy(alpha = 0.40f),
            tint = Color(0xFFC084FC),
        )
        titleUpper.contains("GRAB") || catLower.contains("di chuyển") -> CosmicTxVisual(
            icon = Icons.Rounded.DirectionsCar,
            bg = Color(0xFF0C4A6E).copy(alpha = 0.60f),
            border = Color(0xFF38BDF8).copy(alpha = 0.40f),
            tint = Color(0xFF38BDF8),
        )
        else -> CosmicTxVisual(
            icon = Icons.Rounded.SwapHoriz,
            bg = Color(0xFF172554).copy(alpha = 0.60f),
            border = Color(0xFF3B82F6).copy(alpha = 0.40f),
            tint = Color(0xFF60A5FA),
        )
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
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF6D28D9), NebulaCopper),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = NebulaGoldCream,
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
                    color = Color(0xFF94A3B8),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Mở trợ lý AI",
                tint = Color(0xFF94A3B8),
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
            .background(Color(0xFF070B16).copy(alpha = 0.92f)),
    ) {
        // 1.dp top gradient border (#3B82F6 -> #E08E6D alpha 0.35f)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF3B82F6).copy(alpha = 0.35f),
                            RoseBronze.copy(alpha = 0.35f),
                        ),
                    ),
                ),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CosmicBottomNavItem(MEBankingIcons.Home, "Trang chủ", selectedTab == 0) {
                selectedTab = 0
                onHome()
            }
            CosmicBottomNavItem(MEBankingIcons.CreditCard, "Thẻ", selectedTab == 1) {
                selectedTab = 1
                onCards()
            }

            // Center floating 54.dp QR button (#1D4ED8 -> #6D28D9 -> #C26D53, #FDE68A border & soft glow)
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onQr()
                },
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(1.5.dp, NebulaGoldCream),
                modifier = Modifier
                    .size(54.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = RoseBronze.copy(alpha = 0.45f),
                        spotColor = Color(0xFF6D28D9).copy(alpha = 0.45f),
                    )
                    .semantics { contentDescription = "Quét mã QR" },
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1D4ED8),
                                    Color(0xFF6D28D9),
                                    NebulaCopper,
                                ),
                            ),
                        ),
                ) {
                    Icon(
                        imageVector = MEBankingIcons.QrCodeScan,
                        contentDescription = "Quét mã QR",
                        tint = Color.White,
                        modifier = Modifier.size(23.dp),
                    )
                }
            }

            CosmicBottomNavItem(MEBankingIcons.Gift, "Ưu đãi", selectedTab == 3) {
                selectedTab = 3
                onRewards()
            }
            CosmicBottomNavItem(MEBankingIcons.User, "Tài khoản", selectedTab == 4) {
                selectedTab = 4
                onProfile()
            }
        }
    }
}

@Composable
private fun CosmicBottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val color = if (selected) RoseBronze else Color(0xFF64748B)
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
