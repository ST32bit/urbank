package com.urbank.app.ui.lifestyle.shop

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbank.app.R
import com.urbank.app.data.local.entity.lifestyle.ProductEntity
import com.urbank.app.ui.theme.ChampagneMetallicEnd
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicActionGradient
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicNavBarSurface
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicPrimaryButton
import com.urbank.app.ui.theme.SpaceNavyTop
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme
import java.text.NumberFormat
import java.util.Locale

private val ShopRoyalBlue = Color(0xFF1E3A8A)
private val ShopSapphireBright = Color(0xFF2563EB)
private val ShopMidnightNavy = Color(0xFF0F172A)
private val ShopSlateBg = Color(0xFFF1F5F9)
private val ShopStudioSurface = Color(0xFFF8FAFC)
private val ShopCardBorder = Color(0xFFE2E8F0)
private val ShopMutedInk = Color(0xFF64748B)
private val ShopChipIdleBg = Color(0xFFE2E8F0)
private val ShopChampagneStart = Color(0xFFF5E7C6)
private val ShopChampagneEnd = Color(0xFFE7CE9B)
private val ShopChampagneText = Color(0xFF78350F)
private val ShopSheetLightBg = Color(0xFFF4F6FA)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopScreen(
    viewModel: ShopViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }
    val categories = listOf("Tất cả", "Smartphone", "Laptop", "Audio", "Tablet")

    val isDark = rememberIsDarkTheme()
    val screenBg = if (isDark) Color.Transparent else ShopSlateBg
    val cardBg = if (isDark) CosmicCardSurface else Color.White
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.08f) else ShopCardBorder
    val primaryInk = if (isDark) TextPrimaryDark else ShopMidnightNavy
    val secondaryInk = if (isDark) TextSecondaryDark else ShopMutedInk

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = screenBg,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Ur-Shop Công Nghệ",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = primaryInk,
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "Chính hãng VN/A ·",
                                    fontSize = 11.5.sp,
                                    color = secondaryInk,
                                    fontWeight = FontWeight.Normal,
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(
                                        0.8.dp,
                                        if (isDark) ChampagneRose.copy(alpha = 0.45f)
                                        else Color(0xFFD97706).copy(alpha = 0.35f),
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                if (isDark) {
                                                    listOf(ChampagneMetallicStart, ChampagneMetallicEnd)
                                                } else {
                                                    listOf(ShopChampagneStart, ShopChampagneEnd)
                                                },
                                            ),
                                        ),
                                ) {
                                    Text(
                                        text = "Trả góp 0%",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDark) TextOnChampagne else ShopChampagneText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        if (isDark) {
                            Surface(
                                onClick = onNavigateBack,
                                shape = CircleShape,
                                color = CosmicControlBg,
                                modifier = Modifier
                                    .padding(start = 10.dp)
                                    .size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Quay lại",
                                        tint = TextPrimaryDark,
                                    )
                                }
                            }
                        } else {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = primaryInk,
                                )
                            }
                        }
                    },
                    actions = {
                        Box(modifier = Modifier.padding(end = 14.dp)) {
                            Surface(
                                onClick = viewModel::openCart,
                                shape = CircleShape,
                                color = if (isDark) CosmicControlBg else ShopRoyalBlue,
                                border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                                shadowElevation = if (isDark) 0.dp else 4.dp,
                                modifier = Modifier.size(40.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ShoppingCart,
                                        contentDescription = "Giỏ hàng",
                                        tint = if (isDark) ChampagneRose else Color.White,
                                        modifier = Modifier.size(19.dp),
                                    )
                                }
                            }
                            if (uiState.totalItemCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isDark) CosmicAmberGold else Color(0xFFD97706),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (isDark) SpaceNavyTop else ShopSlateBg,
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${uiState.totalItemCount}",
                                            style = TextStyle(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) TextOnChampagne else Color.White,
                                                fontFeatureSettings = "tnum",
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDark) Color.Transparent else screenBg,
                    ),
                )
            },
            bottomBar = {
                if (uiState.totalItemCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                        color = if (isDark) CosmicNavBarSurface else cardBg,
                        border = BorderStroke(1.dp, cardBorder),
                        shadowElevation = if (isDark) 0.dp else 12.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Giỏ hàng (${uiState.totalItemCount} sản phẩm)",
                                    fontSize = 12.sp,
                                    color = secondaryInk,
                                )
                                Text(
                                    text = "${currencyFormat.format(uiState.totalCartAmount)} ₫",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryInk,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                )
                            }
                            if (isDark) {
                                Surface(
                                    onClick = viewModel::openCart,
                                    shape = RoundedCornerShape(999.dp),
                                    color = Color.Transparent,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(CosmicActionGradient)
                                            .padding(horizontal = 18.dp, vertical = 10.dp),
                                    ) {
                                        Text("Xem giỏ hàng", fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            } else {
                                Button(
                                    onClick = viewModel::openCart,
                                    shape = RoundedCornerShape(999.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ShopRoyalBlue,
                                        contentColor = Color.White,
                                    ),
                                ) {
                                    Text("Xem giỏ hàng", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(categories) { cat ->
                            val isSelected = uiState.selectedCategory == cat
                            Surface(
                                onClick = { viewModel.onCategorySelected(cat) },
                                shape = RoundedCornerShape(999.dp),
                                color = when {
                                    isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                                    isDark -> CosmicCardSurface
                                    isSelected -> ShopRoyalBlue
                                    else -> ShopChipIdleBg
                                },
                                border = when {
                                    isDark && isSelected -> BorderStroke(1.2.dp, ChampagneRose)
                                    isDark -> BorderStroke(1.dp, CosmicBorderSubtle)
                                    else -> null
                                },
                            ) {
                                Text(
                                    text = cat,
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = when {
                                        isDark && isSelected -> ChampagneRose
                                        isDark -> TextSecondaryDark
                                        isSelected -> Color.White
                                        else -> Color(0xFF334155)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Sản phẩm công nghệ chính hãng (${uiState.products.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }

                if (uiState.isLoading && uiState.products.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = if (isDark) ChampagneRose else ShopRoyalBlue)
                        }
                    }
                } else {
                    items(uiState.products, key = { it.id }) { product ->
                        ProductCard(
                            product = product,
                            currencyFormat = currencyFormat,
                            quantityInCart = uiState.cartItems[product.id]?.second ?: 0,
                            isDark = isDark,
                            cardBg = cardBg,
                            cardBorder = cardBorder,
                            primaryInk = primaryInk,
                            secondaryInk = secondaryInk,
                            onAddToCart = { viewModel.addToCart(product) },
                        )
                    }
                }

                if (uiState.orderHistory.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Lịch sử đơn hàng (${uiState.orderHistory.size})",
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryInk,
                        )
                    }
                    items(uiState.orderHistory, key = { it.id }) { order ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Đơn ${order.orderCode} • ${order.itemCount} SP",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = primaryInk,
                                    )
                                    Text(
                                        text = "${currencyFormat.format(order.totalAmount)} ₫",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isDark) ChampagneRose else ShopRoyalBlue,
                                    )
                                }
                                Text(
                                    text = "${order.shippingAddress} • Trạng thái: ${order.status}",
                                    fontSize = 11.5.sp,
                                    color = secondaryInk,
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }

            if (uiState.isCartOpen) {
                val sheetBg = if (isDark) CosmicCardSolid else ShopSheetLightBg
                ModalBottomSheet(
                    onDismissRequest = viewModel::closeCart,
                    sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                    containerColor = sheetBg,
                    dragHandle = {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp, bottom = 4.dp)
                                .size(width = 44.dp, height = 4.dp)
                                .clip(CircleShape)
                                .background(if (isDark) Color(0xFF475569) else Color(0xFF334155)),
                        )
                    },
                ) {
                    CartSheetContent(
                        uiState = uiState,
                        currencyFormat = currencyFormat,
                        isDark = isDark,
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        onUpdateQuantity = viewModel::updateQuantity,
                        onAddressChanged = viewModel::onAddressChanged,
                        onPhoneChanged = viewModel::onPhoneChanged,
                        onAccountSelected = viewModel::onAccountSelected,
                        onCheckout = viewModel::requestAuthAndCheckout,
                        onClose = viewModel::closeCart,
                    )
                }
            }

            uiState.errorMessage?.let { error ->
                AlertDialog(
                    onDismissRequest = viewModel::clearError,
                    containerColor = if (isDark) CosmicCardSolid else Color.White,
                    title = { Text("Thông báo", fontWeight = FontWeight.Bold, color = primaryInk) },
                    text = { Text(error, color = secondaryInk) },
                    confirmButton = {
                        TextButton(onClick = viewModel::clearError) {
                            Text(
                                text = "Đóng",
                                color = if (isDark) ChampagneRose else ShopRoyalBlue,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    },
                )
            }

            if (uiState.showOtpDialog || uiState.showFaceDialog) {
                com.urbank.app.ui.common.TransactionAuthSheet(
                    transactionTitle = "Thanh toán Ur-Shop",
                    amount = uiState.pendingAmount,
                    requiresBiometricFirst = uiState.showFaceDialog,
                    simulatedOtpCode = uiState.simulatedOtpCode,
                    isVerifying = uiState.isVerifyingOtp || uiState.isVerifyingFace || uiState.isLoading,
                    errorMessage = uiState.otpErrorMessage ?: uiState.faceErrorMessage,
                    reasonText = uiState.faceReasonMessage,
                    onResendOtp = viewModel::onResendOtp,
                    onVerifyPinOrOtp = viewModel::onVerifyOtp,
                    onVerifyBiometricAndPin = viewModel::onVerifyFaceWithPin,
                    onDismiss = {
                        viewModel.dismissOtpDialog()
                        viewModel.dismissFaceDialog()
                    },
                )
            }

            val activeReceipt = uiState.completedReceipt ?: uiState.successOrder?.let { order ->
                com.urbank.app.ui.common.TransactionReceipt(
                    transactionId = order.id.takeIf { it > 0L } ?: (System.currentTimeMillis() % 1_000_000L),
                    amount = order.totalAmount,
                    transactionType = "Thanh toán Ur-Shop",
                    fromAccountNumber = uiState.selectedAccount?.accountNumber.orEmpty(),
                    fromAccountName = "UrBank Customer",
                    toAccountNumber = order.orderCode,
                    toAccountName = "Ur-Shop (${order.itemCount} sản phẩm)",
                    bankName = "Ur-Shop • Luxury Store",
                    timestamp = System.currentTimeMillis(),
                    note = "Đơn ${order.orderCode} • ${order.itemCount} món • Giao tới ${order.shippingAddress}",
                )
            }
            activeReceipt?.let { receipt ->
                com.urbank.app.ui.common.ReceiptDialog(
                    receipt = receipt,
                    onDismiss = viewModel::dismissSuccess,
                    onSaveTemplate = viewModel::dismissSuccess,
                    onNewTransaction = viewModel::dismissSuccess,
                    onGoHome = {
                        viewModel.dismissSuccess()
                        onNavigateBack()
                    },
                    saveTemplateLabel = "Lưu đơn hàng",
                )
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: ProductEntity,
    currencyFormat: NumberFormat,
    quantityInCart: Int,
    isDark: Boolean,
    cardBg: Color,
    cardBorder: Color,
    primaryInk: Color,
    secondaryInk: Color,
    onAddToCart: () -> Unit,
) {
    val (chipBg, chipText) = remember(product.category, isDark) {
        when {
            product.category.equals("Audio", ignoreCase = true) ->
                (if (isDark) Color(0xFF4C1D95).copy(alpha = 0.45f) else Color(0xFFEDE9FE)) to
                    (if (isDark) Color(0xFFDDD6FE) else Color(0xFF6D28D9))
            product.category.equals("Laptop", ignoreCase = true) ->
                (if (isDark) Color(0xFF0C4A6E).copy(alpha = 0.45f) else Color(0xFFE0F2FE)) to
                    (if (isDark) Color(0xFFBAE6FD) else Color(0xFF0369A1))
            product.category.equals("Tablet", ignoreCase = true) ->
                (if (isDark) Color(0xFF064E3B).copy(alpha = 0.45f) else Color(0xFFECFDF5)) to
                    (if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857))
            else ->
                (if (isDark) ShopRoyalBlue.copy(alpha = 0.35f) else Color(0xFFEFF6FF)) to
                    (if (isDark) Color(0xFFBFDBFE) else ShopRoyalBlue)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) Modifier
                else Modifier.shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(20.dp),
                    ambientColor = ShopMidnightNavy.copy(alpha = 0.05f),
                    spotColor = ShopMidnightNavy.copy(alpha = 0.05f),
                ),
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) Color(0xFF0F172A) else ShopStudioSurface)
                    .then(
                        if (isDark) Modifier else Modifier.border(0.6.dp, ShopCardBorder, RoundedCornerShape(14.dp)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = productDrawableRes(product)),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(14.dp)),
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = chipBg,
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = chipText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "Chính hãng VN/A",
                        fontSize = 10.5.sp,
                        color = secondaryInk,
                    )
                }

                Text(
                    text = product.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = primaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = product.description,
                    fontSize = 12.sp,
                    color = secondaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp,
                )

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${currencyFormat.format(product.price)} ₫",
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                        style = TextStyle(fontFeatureSettings = "tnum"),
                    )

                    if (isDark) {
                        Surface(
                            onClick = onAddToCart,
                            shape = RoundedCornerShape(999.dp),
                            color = Color.Transparent,
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(CosmicActionGradient)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddShoppingCart,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (quantityInCart > 0) "+1 ($quantityInCart)" else "Mua",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                            }
                        }
                    } else {
                        Surface(
                            onClick = onAddToCart,
                            shape = RoundedCornerShape(999.dp),
                            color = ShopRoyalBlue,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddShoppingCart,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (quantityInCart > 0) "+1 ($quantityInCart)" else "Mua",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@DrawableRes
private fun productDrawableRes(product: ProductEntity): Int {
    val name = product.name.lowercase(Locale.ROOT)
    return when {
        name.contains("airpods") -> R.drawable.prod_airpods_pro_2
        name.contains("dell") || name.contains("xps") -> R.drawable.prod_dell_xps_13
        name.contains("macbook") -> R.drawable.prod_macbook_pro_14
        name.contains("iphone") -> R.drawable.prod_iphone_16_pro_max
        name.contains("samsung") || name.contains("galaxy") -> R.drawable.prod_samsung_s24_ultra
        name.contains("sony") || name.contains("wh-") -> R.drawable.prod_sony_wh1000xm5
        name.contains("ipad") -> R.drawable.prod_ipad_air_11
        product.category.equals("Audio", ignoreCase = true) -> R.drawable.prod_airpods_pro_2
        product.category.equals("Laptop", ignoreCase = true) -> R.drawable.prod_macbook_pro_14
        product.category.equals("Tablet", ignoreCase = true) -> R.drawable.prod_ipad_air_11
        else -> R.drawable.prod_iphone_16_pro_max
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartSheetContent(
    uiState: ShopUiState,
    currencyFormat: NumberFormat,
    isDark: Boolean,
    primaryInk: Color,
    secondaryInk: Color,
    onUpdateQuantity: (Long, Int) -> Unit,
    onAddressChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onAccountSelected: (com.urbank.app.domain.model.Account) -> Unit,
    onCheckout: () -> Unit,
    onClose: () -> Unit,
) {
    if (uiState.cartItems.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onClose) {
                    Text(
                        text = "Đóng",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) ChampagneRose else ShopSapphireBright,
                    )
                }
            }

            Image(
                painter = painterResource(id = R.drawable.illu_empty_cart_bag),
                contentDescription = "Giỏ hàng trống",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(164.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Giỏ hàng của bạn",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = primaryInk,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Giỏ hàng đang trống. Hãy chọn thêm sản phẩm nhé!",
                fontSize = 14.sp,
                color = secondaryInk,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(24.dp))

            if (isDark) {
                CosmicPrimaryButton(
                    text = "Tiếp tục mua sắm",
                    onClick = onClose,
                )
            } else {
                Button(
                    onClick = onClose,
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ShopRoyalBlue, ShopSapphireBright),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Tiếp tục mua sắm",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Giỏ hàng của bạn",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                    )
                    TextButton(onClick = onClose) {
                        Text(
                            text = "Đóng",
                            color = if (isDark) ChampagneRose else ShopSapphireBright,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            items(uiState.cartItems.values.toList(), key = { it.first.id }) { (prod, qty) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isDark) CosmicControlBg else Color.White,
                    border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else ShopCardBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = productDrawableRes(prod)),
                            contentDescription = prod.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isDark) Color(0xFF0F172A) else ShopStudioSurface),
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prod.name,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = primaryInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "${currencyFormat.format(prod.price)} ₫",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = secondaryInk,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onUpdateQuantity(prod.id, -1) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Giảm",
                                    tint = primaryInk,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = "$qty",
                                fontWeight = FontWeight.Bold,
                                color = primaryInk,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                            IconButton(
                                onClick = { onUpdateQuantity(prod.id, 1) },
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Tăng",
                                    tint = if (isDark) ChampagneRose else ShopRoyalBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.shippingAddress,
                    onValueChange = onAddressChanged,
                    label = { Text("Địa chỉ giao hàng") },
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.contactPhone,
                    onValueChange = onPhoneChanged,
                    label = { Text("Số điện thoại nhận hàng") },
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                if (uiState.accounts.isNotEmpty()) {
                    var accExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = accExpanded,
                        onExpandedChange = { accExpanded = it },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedAccount?.let { "${it.accountNumber} (${currencyFormat.format(it.balance)} ₫)" }
                                ?: "Chọn tài khoản",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tài khoản thanh toán") },
                            shape = RoundedCornerShape(14.dp),
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else androidx.compose.material3.OutlinedTextFieldDefaults.colors(),
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(),
                        )
                        ExposedDropdownMenu(
                            expanded = accExpanded,
                            onDismissRequest = { accExpanded = false },
                        ) {
                            uiState.accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${acc.accountNumber} — ${currencyFormat.format(acc.balance)} ₫",
                                            style = TextStyle(fontFeatureSettings = "tnum"),
                                        )
                                    },
                                    onClick = {
                                        onAccountSelected(acc)
                                        accExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item {
                HorizontalDivider(color = if (isDark) CosmicBorderSubtle else ShopCardBorder)
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Tổng thanh toán:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryInk,
                    )
                    Text(
                        text = "${currencyFormat.format(uiState.totalCartAmount)} ₫",
                        style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) ChampagneRose else ShopRoyalBlue,
                    )
                }
            }

            item {
                if (isDark) {
                    CosmicPrimaryButton(
                        text = "Thanh toán 1-chạm UrBank",
                        onClick = onCheckout,
                        enabled = !uiState.isLoading && uiState.selectedAccount != null && uiState.totalItemCount > 0,
                        isLoading = uiState.isLoading,
                    )
                } else {
                    Button(
                        onClick = onCheckout,
                        enabled = !uiState.isLoading && uiState.selectedAccount != null && uiState.totalItemCount > 0,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShopRoyalBlue,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White)
                        } else {
                            Text(
                                text = "Thanh toán 1-chạm UrBank",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
