package com.urbank.app.ui.bills

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.domain.util.CurrencyFormatter
import com.urbank.app.ui.home.UrBankIcons
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicActionBlue
import com.urbank.app.ui.theme.CosmicActionCopper
import com.urbank.app.ui.theme.CosmicActionGradient
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderActive
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicCrimsonAlert
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicInputBg
import com.urbank.app.ui.theme.CosmicNavBarSurface
import com.urbank.app.ui.theme.UrBankTheme
import com.urbank.app.ui.theme.NebulaCelestialBlue
import com.urbank.app.ui.theme.NebulaRoseCopper
import com.urbank.app.ui.theme.TextPlaceholderDark
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.rememberIsDarkTheme
import kotlin.math.PI
import kotlin.math.sin

private val TopUpSlateBg = Color(0xFFF1F5F9)
private val TopUpGuillocheColor = Color(0xFFE2E8F0)
private val TopUpMidnightNavy = Color(0xFF0F172A)
private val TopUpRoyalBlue = Color(0xFF1E3A8A)
private val TopUpMutedSlate = Color(0xFF64748B)
private val TopUpCardBorder = Color(0xFFE2E8F0)
private val TopUpSoftBlue = Color(0xFFEFF6FF)
private val TopUpGoldText = Color(0xFFFCD34D)
private val TopUpBannerSub = Color(0xFFCBD5E1)
private val TopUpAmberBg = Color(0xFFFEF3C7)
private val TopUpAmberInk = Color(0xFFB45309)

/**
 * Subtle guilloche wave lines behind the top banner zone in Light Mode (#E2E8F0 at alpha 0.5f).
 */
@Composable
fun TopUpGuillocheBackdrop(
    isDark: Boolean = rememberIsDarkTheme(),
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxWidth().height(260.dp)) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round)
        for (i in 0 until 5) {
            val baseY = h * (0.15f + i * 0.16f)
            val amp = h * (0.045f + (i % 2) * 0.02f)
            val phase = i * 0.7f
            val path = Path()
            val steps = 40
            for (s in 0..steps) {
                val t = s.toFloat() / steps
                val x = w * t
                val y = baseY + sin(t * 2.2f * PI.toFloat() + phase) * amp
                if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = if (isDark) ChampagneRose.copy(alpha = 0.08f) else TopUpGuillocheColor.copy(alpha = 0.5f),
                style = stroke,
            )
        }
    }
}

@Composable
fun TopUpVipBanner(
    isDark: Boolean = rememberIsDarkTheme(),
    modifier: Modifier = Modifier,
) {
    val bannerBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                CosmicCardSolid,
                NebulaCelestialBlue.copy(alpha = 0.85f),
                NebulaRoseCopper.copy(alpha = 0.36f),
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 400f),
        )
    } else {
        Brush.linearGradient(
            colors = listOf(TopUpMidnightNavy, Color(0xFF172554), TopUpRoyalBlue),
            start = Offset(0f, 0f),
            end = Offset(900f, 400f),
        )
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = if (isDark) BorderStroke(1.dp, ChampagneRose.copy(alpha = 0.45f)) else null,
        shadowElevation = if (isDark) 0.dp else 6.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(bannerBrush),
        ) {
            // Frosted glass diagonal shimmer & delicate wave arcs
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height

                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        start = Offset(w * 0.25f, 0f),
                        end = Offset(w * 0.75f, h),
                    ),
                )

                val wave = Path().apply {
                    moveTo(0f, h * 0.75f)
                    cubicTo(w * 0.35f, h * 0.42f, w * 0.68f, h * 0.98f, w, h * 0.48f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = wave, color = Color.White.copy(alpha = 0.05f))
            }

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = TopUpGoldText,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "ĐẶC QUYỀN VIP TOPUP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = TopUpGoldText,
                    )
                }

                Text(
                    text = "Nạp điện thoại siêu tốc • Hoàn tiền đến 5%",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )

                Text(
                    text = "Chiết khấu trừ trực tiếp vào số tiền thanh toán.",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = TopUpBannerSub,
                )
            }
        }
    }
}

@Composable
fun PhoneInputCard(
    phoneNumber: String,
    phoneErrorMessage: String?,
    onPhoneNumberChanged: (String) -> Unit,
    onFillMyPhone: () -> Unit,
    isDark: Boolean = rememberIsDarkTheme(),
    modifier: Modifier = Modifier,
) {
    var showContactsMenu by remember { mutableStateOf(false) }
    val sampleContacts = remember {
        listOf(
            "Số của tôi (Viettel)" to "0988123456",
            "Nguyễn Minh Anh (MobiFone)" to "0909123456",
            "Lê Hoàng Nam (VinaPhone)" to "0918123456",
        )
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else Color.White,
        ),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else TopUpCardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 3.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "SỐ ĐIỆN THOẠI NHẬN TIỀN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) TextSecondaryDark else TopUpMutedSlate,
                    letterSpacing = 0.5.sp,
                )

                Surface(
                    onClick = onFillMyPhone,
                    shape = RoundedCornerShape(999.dp),
                    color = if (isDark) ChampagneRose.copy(alpha = 0.18f) else TopUpSoftBlue,
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) ChampagneRose.copy(alpha = 0.45f) else Color(0xFFDBEAFE),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = UrBankIcons.Phone,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else TopUpRoyalBlue,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "SĐT của tôi",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) ChampagneRose else TopUpRoyalBlue,
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) CosmicInputBg else TopUpSlateBg)
                    .border(
                        width = 1.dp,
                        color = when {
                            phoneErrorMessage != null -> CosmicCrimsonAlert
                            isDark -> ChampagneRose.copy(alpha = 0.25f)
                            else -> TopUpCardBorder
                        },
                        shape = RoundedCornerShape(14.dp),
                    )
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (phoneNumber.isEmpty()) {
                        Text(
                            text = "09xx xxx xxx",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPlaceholderDark else TopUpMutedSlate.copy(alpha = 0.6f),
                        )
                    }
                    BasicTextField(
                        value = phoneNumber,
                        onValueChange = onPhoneNumberChanged,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        textStyle = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else TopUpMidnightNavy,
                            fontFeatureSettings = "tnum",
                        ),
                        cursorBrush = SolidColor(if (isDark) ChampagneMetallicStart else TopUpRoyalBlue),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Box {
                    IconButton(
                        onClick = { showContactsMenu = true },
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Contacts,
                            contentDescription = "Chọn từ danh bạ",
                            tint = if (isDark) ChampagneRose else TopUpMutedSlate,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    DropdownMenu(
                        expanded = showContactsMenu,
                        onDismissRequest = { showContactsMenu = false },
                        containerColor = if (isDark) CosmicCardSolid else Color.White,
                    ) {
                        sampleContacts.forEach { (label, number) ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            label,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = if (isDark) TextPrimaryDark else TopUpMidnightNavy,
                                        )
                                        Text(
                                            number,
                                            fontSize = 12.sp,
                                            color = if (isDark) TextSecondaryDark else TopUpMutedSlate,
                                            style = TextStyle(fontFeatureSettings = "tnum"),
                                        )
                                    }
                                },
                                onClick = {
                                    showContactsMenu = false
                                    onPhoneNumberChanged(number)
                                },
                            )
                        }
                    }
                }
            }

            if (phoneErrorMessage != null) {
                Spacer(Modifier.height(5.dp))
                Text(
                    text = phoneErrorMessage,
                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                    fontSize = 11.5.sp,
                )
            }
        }
    }
}

@Composable
fun CarrierSelectorRow(
    telcoProviders: List<TelcoProvider>,
    selectedTelcoIndex: Int,
    onTelcoSelected: (Int) -> Unit,
    isDark: Boolean = rememberIsDarkTheme(),
    modifier: Modifier = Modifier,
) {
    val visibleCarriers = remember(telcoProviders) { telcoProviders.take(3) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Chọn nhà mạng viễn thông",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark) TextPrimaryDark else TopUpMidnightNavy,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            visibleCarriers.forEachIndexed { index, telco ->
                val isSelected = index == selectedTelcoIndex
                val (logoWord, logoColor, logoTextSize) = carrierLogoStyle(telco.shortName)

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) CosmicCardSurface else Color.White,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = when {
                            isDark && isSelected -> CosmicBorderActive
                            isDark -> CosmicBorderSubtle
                            isSelected -> TopUpRoyalBlue
                            else -> TopUpCardBorder
                        },
                    ),
                    shadowElevation = if (isDark) 0.dp else if (isSelected) 4.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onTelcoSelected(index) },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(logoColor),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = logoWord,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = logoTextSize.sp,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }

                        Spacer(Modifier.height(9.dp))

                        Text(
                            text = telco.shortName.uppercase(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else TopUpMidnightNavy,
                            maxLines = 1,
                        )

                        Spacer(Modifier.height(6.dp))

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = when {
                                isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                                isDark -> CosmicControlBg
                                isSelected -> TopUpAmberBg
                                else -> TopUpSlateBg
                            },
                        ) {
                            Text(
                                text = telco.discountLabel,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = when {
                                    isDark && isSelected -> ChampagneRose
                                    isDark -> TextSecondaryDark
                                    isSelected -> TopUpAmberInk
                                    else -> TopUpMutedSlate
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun carrierLogoStyle(shortName: String): Triple<String, Color, Float> = when {
    shortName.contains("VIETTEL", ignoreCase = true) -> Triple("viettel", Color(0xFFEE0033), 8.5f)
    shortName.contains("MOBI", ignoreCase = true) -> Triple("mobifone", Color(0xFF005AAB), 7.2f)
    shortName.contains("VINA", ignoreCase = true) -> Triple("vinaphone", Color(0xFF0088CC), 6.8f)
    else -> Triple(shortName.take(6).lowercase(), TopUpRoyalBlue, 8f)
}

@Composable
fun DenominationGrid(
    denominations: List<Long>,
    selectedDenomination: Long,
    discountPercent: Double,
    onDenominationSelected: (Long) -> Unit,
    isDark: Boolean = rememberIsDarkTheme(),
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Chọn mệnh giá nạp",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isDark) TextPrimaryDark else TopUpMidnightNavy,
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            denominations.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { denom ->
                        val isSelected = selectedDenomination == denom
                        val payAmount = denom - (denom * discountPercent).toLong()

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                                isDark -> CosmicCardSolid
                                isSelected -> TopUpSoftBlue
                                else -> Color.White
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = when {
                                    isDark && isSelected -> ChampagneRose
                                    isDark -> CosmicBorderSubtle
                                    isSelected -> TopUpRoyalBlue
                                    else -> TopUpCardBorder
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onDenominationSelected(denom) },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 13.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp),
                            ) {
                                Text(
                                    text = CurrencyFormatter.formatVnd(denom),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isDark && isSelected) ChampagneMetallicStart else if (isDark) TextPrimaryDark else TopUpMidnightNavy,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    maxLines = 1,
                                )
                                Text(
                                    text = "Trả: ${CurrencyFormatter.formatVnd(payAmount)}",
                                    fontSize = 11.5.sp,
                                    color = if (isDark && isSelected) CosmicEmeraldText else if (isDark) TextSecondaryDark else TopUpMutedSlate,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StickyPaymentFooter(
    activeAccount: Account?,
    onOpenAccountPicker: () -> Unit,
    ctaText: String,
    ctaEnabled: Boolean,
    isSubmitting: Boolean,
    onCtaClick: () -> Unit,
    paymentMethod: BillPaymentMethod = BillPaymentMethod.URBANK_ACCOUNT,
    onPaymentMethodSelected: (BillPaymentMethod) -> Unit = {},
    isDark: Boolean = rememberIsDarkTheme(),
    modifier: Modifier = Modifier,
) {
    Surface(
        color = if (isDark) CosmicNavBarSurface else Color.White,
        shadowElevation = if (isDark) 0.dp else 8.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            HorizontalDivider(
                color = if (isDark) CosmicBorderSubtle else TopUpCardBorder,
                thickness = 1.dp,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BillPaymentMethod.entries.forEach { method ->
                        val isSelected = paymentMethod == method
                        Surface(
                            onClick = { onPaymentMethodSelected(method) },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isDark && isSelected -> Color(0xFF1E3A8A).copy(alpha = 0.55f)
                                isDark -> CosmicCardSurface
                                isSelected -> Color(0xFFEFF6FF)
                                else -> Color(0xFFF8FAFC)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.3.dp else 0.8.dp,
                                color = when {
                                    isDark && isSelected -> ChampagneRose
                                    isDark -> CosmicBorderSubtle
                                    isSelected -> TopUpMidnightNavy
                                    else -> TopUpCardBorder
                                },
                            ),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (method == BillPaymentMethod.VNPAY_SANDBOX) {
                                        Icons.Rounded.QrCode2
                                    } else {
                                        Icons.Rounded.AccountBalanceWallet
                                    },
                                    contentDescription = null,
                                    tint = if (isSelected) {
                                        if (isDark) ChampagneRose else TopUpMidnightNavy
                                    } else {
                                        if (isDark) TextSecondaryDark else TopUpMutedSlate
                                    },
                                    modifier = Modifier.size(15.dp),
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = method.label,
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) {
                                        if (isDark) TextPrimaryDark else TopUpMidnightNavy
                                    } else {
                                        if (isDark) TextSecondaryDark else TopUpMutedSlate
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                Surface(
                    onClick = onOpenAccountPicker,
                    shape = RoundedCornerShape(14.dp),
                    color = if (isDark) CosmicCardSurface else Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else TopUpCardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else TopUpMidnightNavy,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        val tail = activeAccount?.accountNumber?.takeLast(4) ?: "6789"
                        val balanceText = activeAccount?.let { CurrencyFormatter.formatVnd(it.balance) } ?: "0 ₫"
                        Text(
                            text = "Tài khoản thanh toán (••$tail) | Số dư: $balanceText",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isDark) TextPrimaryDark else TopUpMidnightNavy,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Đổi tài khoản",
                            tint = if (isDark) ChampagneRose else TopUpMutedSlate,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Button(
                    onClick = onCtaClick,
                    enabled = ctaEnabled,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDark) Color.Transparent else TopUpMidnightNavy,
                        contentColor = Color.White,
                        disabledContainerColor = if (isDark) Color.Transparent else TopUpMidnightNavy.copy(alpha = 0.35f),
                        disabledContentColor = Color.White.copy(alpha = 0.78f),
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                when {
                                    isDark && ctaEnabled -> Modifier.background(CosmicActionGradient)
                                    isDark -> Modifier.background(
                                        Brush.linearGradient(
                                            listOf(
                                                CosmicActionBlue.copy(alpha = 0.42f),
                                                CosmicActionCopper.copy(alpha = 0.42f),
                                            ),
                                        ),
                                    )
                                    else -> Modifier
                                },
                            )
                            .padding(horizontal = 16.dp),
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = ctaText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White.copy(alpha = if (ctaEnabled) 1f else 0.58f),
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
private fun MobileTopUpScreenPreview() {
    val previewState = BillPaymentUiState(
        isLoading = false,
        selectedTab = BillHubTab.TOPUP,
        accounts = listOf(
            Account(
                id = 1L,
                userId = 1L,
                accountNumber = "190388296789",
                accountType = AccountType.CHECKING,
                balance = 47_153_000L,
                status = "ACTIVE",
            ),
        ),
        selectedAccountId = 1L,
    )
    UrBankTheme {
        Scaffold(
            containerColor = TopUpSlateBg,
            topBar = {
                Column(modifier = Modifier.background(Color.White)) {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Tiện ích & Nạp tiền ĐT",
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = TopUpMidnightNavy,
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {}) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = TopUpMidnightNavy,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                    )
                }
            },
            bottomBar = {
                StickyPaymentFooter(
                    activeAccount = previewState.accounts.first(),
                    onOpenAccountPicker = {},
                    ctaText = "Nạp ngay • ${CurrencyFormatter.formatVnd(previewState.topupFinalAmount)}",
                    ctaEnabled = true,
                    isSubmitting = false,
                    onCtaClick = {},
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                TopUpGuillocheBackdrop()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    TopUpVipBanner()
                    PhoneInputCard(
                        phoneNumber = previewState.phoneNumber,
                        phoneErrorMessage = null,
                        onPhoneNumberChanged = {},
                        onFillMyPhone = {},
                    )
                    CarrierSelectorRow(
                        telcoProviders = previewState.telcoProviders,
                        selectedTelcoIndex = previewState.selectedTelcoIndex,
                        onTelcoSelected = {},
                    )
                    DenominationGrid(
                        denominations = previewState.denominationPresets,
                        selectedDenomination = previewState.selectedDenomination,
                        discountPercent = previewState.selectedTelco.discountPercent,
                        onDenominationSelected = {},
                    )
                }
            }
        }
    }
}
