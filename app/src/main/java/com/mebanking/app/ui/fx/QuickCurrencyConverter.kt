package com.mebanking.app.ui.fx

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.domain.model.FxCurrencyRate
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardElevated
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.SpaceNavyTop
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.rememberIsDarkTheme
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Modern Luxury Fintech Light Palette
private val LuxMidnightNavy = Color(0xFF0F172A)
private val LuxRoyalBlue = Color(0xFF1E3A8A)
private val LuxChampagneGold = Color(0xFFD4AF37)
private val LuxGoldBright = Color(0xFFEAB308)
private val LuxGoldRich = Color(0xFFCA8A04)
private val LuxAmberGold = Color(0xFFF59E0B)
private val LuxSlateSub = Color(0xFF64748B)
private val LuxSlateChipText = Color(0xFF475569)
private val LuxSlateChipBg = Color(0xFFF1F5F9)
private val LuxBorderLight = Color(0xFFE2E8F0)
private val LuxSoftBlueTint = Color(0xFFEFF6FF)
private val LuxResultSub = Color(0xFFCBD5E1)
private val LuxResultLabel = Color(0xFF94A3B8)

enum class CurrencyChipStyle {
    PRIMARY_SAPPHIRE,
    LUXURY_GOLD,
}

data class QuickConverterState(
    val amountInput: String = "100",
    val fromCurrencyCode: String = "EUR",
    val toCurrencyCode: String = "VND",
    val rates: List<FxCurrencyRate> = FxRateUiState.defaultRates(),
) {
    val availableCurrencyCodes: List<String>
        get() = listOf("VND") + rates.map { it.code }

    val convertedAmount: Double
        get() {
            val amount = amountInput.toDoubleOrNull() ?: 0.0
            if (fromCurrencyCode == toCurrencyCode) return amount
            val fromRate = rates.firstOrNull { it.code == fromCurrencyCode }
            val toRate = rates.firstOrNull { it.code == toCurrencyCode }
            return when {
                fromCurrencyCode != "VND" && toCurrencyCode == "VND" && fromRate != null ->
                    amount * fromRate.buyTransferVnd
                fromCurrencyCode == "VND" && toCurrencyCode != "VND" && toRate != null && toRate.sellVnd > 0 ->
                    amount / toRate.sellVnd
                fromRate != null && toRate != null && toRate.sellVnd > 0 ->
                    (amount * fromRate.buyTransferVnd) / toRate.sellVnd
                else -> 0.0
            }
        }

    val appliedRateLabel: String
        get() {
            if (fromCurrencyCode == toCurrencyCode) return "1 $fromCurrencyCode = 1 $toCurrencyCode"
            val fromRate = rates.firstOrNull { it.code == fromCurrencyCode }
            val toRate = rates.firstOrNull { it.code == toCurrencyCode }
            return when {
                fromCurrencyCode != "VND" && toCurrencyCode == "VND" && fromRate != null ->
                    String.format(Locale.US, "1 %s = %,.2f VNĐ (Mua CK)", fromCurrencyCode, fromRate.buyTransferVnd)
                fromCurrencyCode == "VND" && toCurrencyCode != "VND" && toRate != null ->
                    String.format(Locale.US, "1 %s = %,.2f VNĐ (Bán ra)", toCurrencyCode, toRate.sellVnd)
                fromRate != null && toRate != null && toRate.sellVnd > 0 ->
                    String.format(
                        Locale.US,
                        "1 %s = %.4f %s (Quy đổi chéo)",
                        fromCurrencyCode,
                        fromRate.buyTransferVnd / toRate.sellVnd,
                        toCurrencyCode,
                    )
                else -> ""
            }
        }
}

/**
 * Self-contained stateful Quick Currency Converter component with full interactive state.
 */
@Composable
fun StatefulQuickCurrencyConverter(
    modifier: Modifier = Modifier,
    initialState: QuickConverterState = QuickConverterState(),
) {
    var state by remember { mutableStateOf(initialState) }

    QuickCurrencyConverter(
        amountInput = state.amountInput,
        fromCurrencyCode = state.fromCurrencyCode,
        toCurrencyCode = state.toCurrencyCode,
        availableCurrencyCodes = state.availableCurrencyCodes,
        convertedAmount = state.convertedAmount,
        appliedRateLabel = state.appliedRateLabel,
        onAmountChanged = { raw ->
            val cleaned = raw.filter { it.isDigit() || it == '.' }
            val parts = cleaned.split('.')
            val normalized = if (parts.size > 2) parts[0] + "." + parts.drop(1).joinToString("") else cleaned
            state = state.copy(amountInput = normalized.take(15))
        },
        onFromCurrencySelected = { code ->
            val nextTo = if (code == state.toCurrencyCode) {
                if (code == "VND") "USD" else "VND"
            } else {
                state.toCurrencyCode
            }
            state = state.copy(fromCurrencyCode = code, toCurrencyCode = nextTo)
        },
        onToCurrencySelected = { code ->
            val nextFrom = if (code == state.fromCurrencyCode) {
                if (code == "VND") "USD" else "VND"
            } else {
                state.fromCurrencyCode
            }
            state = state.copy(fromCurrencyCode = nextFrom, toCurrencyCode = code)
        },
        onSwap = {
            state = state.copy(
                fromCurrencyCode = state.toCurrencyCode,
                toCurrencyCode = state.fromCurrencyCode,
            )
        },
        modifier = modifier,
    )
}

/**
 * Modern & Luxury Fintech Quick Currency Converter card.
 * Features pearl-champagne gradient surface, sunken security guilloche arcs,
 * SAPPHIRE/CHAMPAGNE focused CurrencyInput, From/To CurrencySelectors, and Midnight->Royal Blue Result Card.
 */
@Composable
fun QuickCurrencyConverter(
    amountInput: String,
    fromCurrencyCode: String,
    toCurrencyCode: String,
    availableCurrencyCodes: List<String>,
    convertedAmount: Double,
    appliedRateLabel: String,
    onAmountChanged: (String) -> Unit,
    onFromCurrencySelected: (String) -> Unit,
    onToCurrencySelected: (String) -> Unit,
    onSwap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = rememberIsDarkTheme()

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.dp,
            brush = if (isDark) {
                Brush.linearGradient(
                    colors = listOf(SapphireGlow.copy(alpha = 0.34f), Color.White.copy(alpha = 0.16f)),
                )
            } else {
                Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        LuxBorderLight,
                        LuxChampagneGold.copy(alpha = 0.35f),
                    ),
                )
            },
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 14.dp,
                        shape = RoundedCornerShape(24.dp),
                        ambientColor = LuxMidnightNavy.copy(alpha = 0.08f),
                        spotColor = LuxRoyalBlue.copy(alpha = 0.08f),
                    )
                }
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (isDark) {
                        Brush.linearGradient(
                            colors = listOf(CosmicCardSolid, Color(0xFF142144).copy(alpha = 0.94f)),
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF), // Pearl white top-left
                                Color(0xFFF8FAFC), // Soft cool pearl mist
                                Color(0xFFFEFBF2), // Subtle warm champagne gold glow
                            ),
                        )
                    },
                ),
        ) {
            // Subtle sunken guilloche security arcs
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val arcStroke = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                val arcColor = if (isDark) CosmicBorderSubtle.copy(alpha = 0.28f) else LuxSlateChipBg

                val wave1 = Path().apply {
                    moveTo(0f, h * 0.22f)
                    cubicTo(w * 0.32f, h * 0.06f, w * 0.68f, h * 0.38f, w, h * 0.14f)
                }
                drawPath(path = wave1, color = arcColor, style = arcStroke)

                val wave2 = Path().apply {
                    moveTo(0f, h * 0.44f)
                    cubicTo(w * 0.38f, h * 0.58f, w * 0.65f, h * 0.28f, w, h * 0.46f)
                }
                drawPath(path = wave2, color = arcColor.copy(alpha = if (isDark) 0.2f else 0.85f), style = arcStroke)

                val wave3 = Path().apply {
                    moveTo(w * 0.10f, h * 0.72f)
                    cubicTo(w * 0.42f, h * 0.54f, w * 0.72f, h * 0.84f, w, h * 0.62f)
                }
                drawPath(path = wave3, color = arcColor, style = arcStroke)

                drawCircle(
                    color = (if (isDark) SapphireGlow else LuxChampagneGold).copy(alpha = 0.08f),
                    radius = w * 0.45f,
                    center = Offset(w * 0.92f, h * 0.12f),
                    style = arcStroke,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. Header
                Text(
                    text = "Quy đổi ngoại tệ nhanh",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = if (isDark) TextPrimaryDark else LuxMidnightNavy,
                )

                // 2. Amount Input Field
                CurrencyInput(
                    amountInput = amountInput,
                    currencyCode = fromCurrencyCode,
                    onAmountChanged = onAmountChanged,
                    isDark = isDark,
                )

                // 3. "Từ:" Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Từ:",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = if (isDark) TextSecondaryDark else LuxSlateSub,
                    )
                    CurrencySelector(
                        currencyCodes = availableCurrencyCodes,
                        selectedCode = fromCurrencyCode,
                        chipStyle = CurrencyChipStyle.PRIMARY_SAPPHIRE,
                        onCurrencySelected = onFromCurrencySelected,
                        isDark = isDark,
                    )
                }

                // 4. "Sang:" Row + "Đảo chiều" Pill + Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Sang:",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = if (isDark) TextSecondaryDark else LuxSlateSub,
                        )

                        // Frosted Swap Pill
                        Surface(
                            onClick = onSwap,
                            shape = RoundedCornerShape(999.dp),
                            color = if (isDark) CosmicControlBg else LuxSoftBlueTint,
                            border = BorderStroke(
                                1.dp,
                                if (isDark) SapphireGlow.copy(alpha = 0.32f) else LuxRoyalBlue.copy(alpha = 0.18f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SwapVert,
                                    contentDescription = "Đảo chiều tiền tệ",
                                    tint = if (isDark) IceMist else LuxRoyalBlue,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = "Đảo chiều",
                                    color = if (isDark) IceMist else LuxRoyalBlue,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    CurrencySelector(
                        currencyCodes = availableCurrencyCodes,
                        selectedCode = toCurrencyCode,
                        chipStyle = CurrencyChipStyle.LUXURY_GOLD,
                        onCurrencySelected = onToCurrencySelected,
                        isDark = isDark,
                    )
                }

                // 5. Conversion Result Card
                ConversionResultCard(
                    convertedAmount = convertedAmount,
                    toCurrencyCode = toCurrencyCode,
                    appliedRateLabel = appliedRateLabel,
                    isDark = isDark,
                )
            }
        }
    }
}

@Composable
fun CurrencyInput(
    amountInput: String,
    currencyCode: String,
    onAmountChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = rememberIsDarkTheme(),
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    val boxBorderModifier = if (isFocused) {
        Modifier.border(
            width = 1.6.dp,
            brush = Brush.horizontalGradient(
                if (isDark) listOf(Color.White.copy(alpha = 0.85f), SapphireGlow, StellarCyan)
                else listOf(LuxRoyalBlue, LuxChampagneGold),
            ),
            shape = RoundedCornerShape(16.dp),
        )
    } else {
        Modifier
    }

    OutlinedTextField(
        value = amountInput,
        onValueChange = onAmountChanged,
        interactionSource = interactionSource,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        label = {
            Text(
                text = "Số tiền ($currencyCode)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            )
        },
        trailingIcon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier.padding(end = 12.dp),
            ) {
                CurrencyFlagBadge(currencyCode = currencyCode, isDark = isDark)
                Text(
                    text = currencyCode,
                    color = if (isDark) PlatinumIce else LuxSlateSub,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyle(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = if (isDark) TextPrimaryDark else LuxMidnightNavy,
            fontFeatureSettings = "tnum",
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = if (isDark) CosmicControlBg.copy(alpha = 0.90f) else Color.White,
            unfocusedContainerColor = if (isDark) CosmicControlBg.copy(alpha = 0.72f) else Color(0xFFFCFCFD),
            focusedBorderColor = if (isFocused) Color.Transparent else (if (isDark) SapphireGlow.copy(alpha = 0.34f) else LuxBorderLight),
            unfocusedBorderColor = if (isDark) SapphireGlow.copy(alpha = 0.28f) else LuxBorderLight,
            focusedLabelColor = if (isDark) IceMist else LuxRoyalBlue,
            unfocusedLabelColor = if (isDark) TextSecondaryDark else LuxSlateSub,
            cursorColor = if (isDark) IceMist else LuxRoyalBlue,
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(boxBorderModifier),
    )
}

@Composable
fun CurrencySelector(
    currencyCodes: List<String>,
    selectedCode: String,
    chipStyle: CurrencyChipStyle,
    onCurrencySelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = rememberIsDarkTheme(),
) {
    // Reorder so popular currencies (VND, USD, EUR, JPY, GBP, SGD) appear cleanly first
    val orderedCodes = remember(currencyCodes) {
        val priority = listOf("VND", "USD", "EUR", "JPY", "GBP", "SGD")
        priority.filter { it in currencyCodes } + currencyCodes.filterNot { it in priority }
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(orderedCodes, key = { it }) { code ->
            val isSelected = code == selectedCode
            val chipShape = RoundedCornerShape(14.dp)

            val backgroundModifier = when {
                !isSelected -> Modifier.background(if (isDark) CosmicControlBg else LuxSlateChipBg, chipShape)
                isDark && chipStyle == CurrencyChipStyle.PRIMARY_SAPPHIRE -> Modifier.background(
                    color = SapphireGlow.copy(alpha = 0.28f),
                    shape = chipShape,
                )
                isDark -> Modifier.background(
                    color = Color(0xFF0284C7).copy(alpha = 0.24f),
                    shape = chipShape,
                )
                chipStyle == CurrencyChipStyle.PRIMARY_SAPPHIRE -> Modifier.background(LuxRoyalBlue, chipShape)
                else -> Modifier.background(
                    brush = Brush.horizontalGradient(listOf(LuxGoldBright, LuxChampagneGold, LuxGoldRich)),
                    shape = chipShape,
                )
            }

            val borderStroke = when {
                !isSelected -> BorderStroke(1.dp, if (isDark) SapphireGlow.copy(alpha = 0.24f) else LuxBorderLight)
                isDark && chipStyle == CurrencyChipStyle.PRIMARY_SAPPHIRE -> BorderStroke(1.1.dp, StellarCyan.copy(alpha = 0.78f))
                isDark -> BorderStroke(1.1.dp, Color(0xFF38BDF8).copy(alpha = 0.72f))
                chipStyle == CurrencyChipStyle.PRIMARY_SAPPHIRE -> BorderStroke(1.dp, LuxRoyalBlue)
                else -> BorderStroke(1.dp, LuxGoldRich.copy(alpha = 0.45f))
            }

            val textColor = when {
                !isSelected -> if (isDark) PlatinumIce else LuxSlateChipText
                isDark && chipStyle == CurrencyChipStyle.PRIMARY_SAPPHIRE -> StellarCyan
                isDark -> Color(0xFFBAE6FD)
                chipStyle == CurrencyChipStyle.PRIMARY_SAPPHIRE -> Color.White
                else -> LuxMidnightNavy
            }

            Box(
                modifier = Modifier
                    .clip(chipShape)
                    .then(backgroundModifier)
                    .border(borderStroke, chipShape)
                    .clickable { onCurrencySelected(code) }
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = code,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                    color = textColor,
                )
            }
        }
    }
}

@Composable
private fun ConversionResultCard(
    convertedAmount: Double,
    toCurrencyCode: String,
    appliedRateLabel: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val dotFormatter = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }
    val formattedResult = remember(convertedAmount, toCurrencyCode) {
        if (toCurrencyCode == "VND") {
            buildAnnotatedString {
                append(dotFormatter.format(convertedAmount.toLong()))
                append(" ")
                withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                    append("₫")
                }
            }
        } else {
            buildAnnotatedString {
                append(String.format(Locale.US, "%,.2f %s", convertedAmount, toCurrencyCode))
            }
        }
    }

    val normalizedRateLabel = remember(appliedRateLabel) {
        appliedRateLabel.replace(" VND ", " VNĐ ")
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = if (isDark) {
            BorderStroke(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.30f),
                        SapphireGlow.copy(alpha = 0.48f),
                        Color(0xFFF3DFB1).copy(alpha = 0.38f),
                    ),
                ),
            )
        } else {
            null
        },
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = LuxMidnightNavy.copy(alpha = 0.35f),
                        spotColor = LuxRoyalBlue.copy(alpha = 0.30f),
                    )
                }
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        colors = if (isDark) {
                            listOf(SpaceNavyTop, Color(0xFF132248), CosmicCardElevated)
                        } else {
                            listOf(LuxMidnightNavy, Color(0xFF172554), LuxRoyalBlue)
                        },
                    ),
                ),
        ) {
            // Subtle inner wave sheen
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val sheen = Path().apply {
                    moveTo(0f, h * 0.78f)
                    cubicTo(w * 0.35f, h * 0.45f, w * 0.72f, h * 0.98f, w, h * 0.50f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = sheen,
                    color = if (isDark) SapphireGlow.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.05f),
                )
            }

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Text(
                    text = "Kết quả quy đổi",
                    color = if (isDark) PlatinumIce else LuxResultLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                )

                Text(
                    text = formattedResult,
                    color = if (isDark) Color(0xFFFAF6EB) else LuxAmberGold,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    style = TextStyle(fontFeatureSettings = "tnum"),
                )

                Text(
                    text = normalizedRateLabel,
                    color = if (isDark) IceMist else LuxResultSub,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                )
            }
        }
    }
}

@Composable
private fun CurrencyFlagBadge(
    currencyCode: String,
    isDark: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(0.8.dp, if (isDark) Color.White.copy(alpha = 0.38f) else LuxBorderLight, CircleShape),
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        when (currencyCode.uppercase(Locale.ROOT)) {
            "EUR" -> {
                // European Union flag: Cobalt blue + 12 gold stars circle
                drawRect(color = Color(0xFF003399))
                val ringRadius = w * 0.30f
                val starRadius = w * 0.045f
                for (i in 0 until 12) {
                    val angle = (i * 30.0) * PI / 180.0
                    val sx = cx + (cos(angle) * ringRadius).toFloat()
                    val sy = cy + (sin(angle) * ringRadius).toFloat()
                    drawCircle(
                        color = Color(0xFFFFCC00),
                        radius = starRadius,
                        center = Offset(sx, sy),
                    )
                }
            }
            "VND" -> {
                // Vietnam flag: Red + crisp central 5-point gold star
                drawRect(color = Color(0xFFDA251D))
                val outerR = w * 0.28f
                val innerR = outerR * 0.40f
                val starPath = Path()
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) outerR else innerR
                    val angle = (-90.0 + i * 36.0) * PI / 180.0
                    val px = cx + (cos(angle) * r).toFloat()
                    val py = cy + (sin(angle) * r).toFloat()
                    if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                }
                starPath.close()
                drawPath(path = starPath, color = Color(0xFFFFCD00))
            }
            "USD" -> {
                // US simplified stripes + blue canton
                drawRect(color = Color.White)
                val stripeH = h / 7f
                for (i in 0..6 step 2) {
                    drawRect(
                        color = Color(0xFFB22234),
                        topLeft = Offset(0f, i * stripeH),
                        size = Size(w, stripeH),
                    )
                }
                drawRect(color = Color(0xFF3C3B6E), topLeft = Offset.Zero, size = Size(w * 0.5f, h * 0.54f))
            }
            "JPY" -> {
                drawRect(color = Color.White)
                drawCircle(color = Color(0xFFBC002D), radius = w * 0.24f, center = Offset(cx, cy))
            }
            "GBP" -> {
                drawRect(color = Color(0xFF012169))
                drawRect(color = Color.White, topLeft = Offset(0f, cy - h * 0.14f), size = Size(w, h * 0.28f))
                drawRect(color = Color.White, topLeft = Offset(cx - w * 0.14f, 0f), size = Size(w * 0.28f, h))
                drawRect(color = Color(0xFFC8102E), topLeft = Offset(0f, cy - h * 0.08f), size = Size(w, h * 0.16f))
                drawRect(color = Color(0xFFC8102E), topLeft = Offset(cx - w * 0.08f, 0f), size = Size(w * 0.16f, h))
            }
            "SGD" -> {
                drawRect(color = Color.White)
                drawRect(color = Color(0xFFEF3340), topLeft = Offset.Zero, size = Size(w, h * 0.5f))
                drawCircle(color = Color.White, radius = w * 0.13f, center = Offset(w * 0.34f, h * 0.26f))
            }
            else -> {
                drawRect(color = LuxRoyalBlue)
                drawCircle(color = LuxChampagneGold, radius = w * 0.18f, center = Offset(cx, cy))
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF1F5F9)
@Composable
private fun QuickCurrencyConverterPreview() {
    MEbankingTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            StatefulQuickCurrencyConverter(
                initialState = QuickConverterState(
                    amountInput = "100",
                    fromCurrencyCode = "EUR",
                    toCurrencyCode = "VND",
                ),
            )
        }
    }
}
