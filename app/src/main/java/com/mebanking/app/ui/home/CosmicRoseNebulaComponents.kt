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
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicNavBarSurface
import com.mebanking.app.ui.theme.CosmicViolet
import com.mebanking.app.ui.theme.HairlineBorder
import com.mebanking.app.ui.theme.IncomeEmerald
import com.mebanking.app.ui.theme.NebulaAccentGradient
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarAmber
import com.mebanking.app.ui.theme.SunsetGlow
import com.mebanking.app.ui.theme.TextSecondary
import com.mebanking.app.ui.theme.UniverseBackground
import com.mebanking.app.ui.theme.UniverseGlassCard
import java.util.Calendar

private val AmberGoldLight = Color(0xFFFDE68A)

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
        // Avatar 48.dp + Violet-Amber 1.8.dp border + emerald dot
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
                        brush = Brush.linearGradient(listOf(CosmicViolet, StellarAmber)),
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
                        color = AmberGoldLight,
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
                            Brush.horizontalGradient(listOf(AmberGoldLight, StellarAmber)),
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
) = UniverseGreetingHeader(
    avatarBitmap = avatarBitmap,
    isCustomer = isCustomer,
    hasUnreadNotifications = hasUnreadNotifications,
    onNavigateToQr = onNavigateToQr,
    onNavigateToNotifications = onNavigateToNotifications,
    onNavigateToProfile = onNavigateToProfile,
    modifier = modifier,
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
                    color = TextSecondary,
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
                                .background(NebulaAccentGradient),
                        )
                    }
                    Text(
                        text = "$percent% của ${CurrencyFormatter.formatVnd(budget)}",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )
                }
            }

            // Sparkline chart (CosmicViolet #8B5CF6 -> SunsetGlow #FB923C) + glowing #FDE68A endpoint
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
                            CosmicViolet.copy(alpha = 0.28f),
                            SunsetGlow.copy(alpha = 0.12f),
                            Color.Transparent,
                        ),
                        startY = padTop,
                        endY = axisY,
                    ),
                )

                drawPath(
                    path = linePath,
                    brush = Brush.horizontalGradient(listOf(CosmicViolet, SunsetGlow)),
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )

                val last = coords.last()
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmberGoldLight.copy(alpha = 0.65f), Color.Transparent),
                        center = last,
                        radius = 10.dp.toPx(),
                    ),
                    radius = 10.dp.toPx(),
                    center = last,
                )
                drawCircle(
                    color = AmberGoldLight,
                    radius = 3.5.dp.toPx(),
                    center = last,
                )
            }
        }
    }
}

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
                    color = StellarAmber,
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = StellarAmber,
                    modifier = Modifier.size(17.dp),
                )
            }
        }

        NebulaGlassCard(padding = 14.dp) {
            HomeSampleData.recentTransactions.forEachIndexed { index, tx ->
                val icon = cosmicIconForTx(tx)
                val signPrefix = if (tx.isIncome) "+" else "-"
                val amountColor = if (tx.isIncome) IncomeEmerald else Color.White

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CosmicControlBg)
                            .border(1.dp, CosmicViolet.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tx.category,
                            tint = StellarAmber,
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
                    .border(1.dp, CosmicViolet.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = StellarAmber,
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

            // Center 54.dp QR button: #111C38 fill, 1.5.dp Violet->Amber border, #FBBF24 icon, violet glow
            Surface(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onQr()
                },
                shape = CircleShape,
                color = CosmicCardSolid,
                border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(CosmicViolet, StellarAmber))),
                modifier = Modifier
                    .size(54.dp)
                    .shadow(
                        elevation = 10.dp,
                        shape = CircleShape,
                        ambientColor = Color(0xFF7C3AED).copy(alpha = 0.50f),
                        spotColor = Color(0xFF7C3AED),
                    )
                    .semantics { contentDescription = "Quét mã QR" },
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = MEBankingIcons.QrCodeScan,
                        contentDescription = "Quét mã QR",
                        tint = Color(0xFFFBBF24),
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
    val color = if (selected) StellarAmber else Color(0xFF64748B)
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
