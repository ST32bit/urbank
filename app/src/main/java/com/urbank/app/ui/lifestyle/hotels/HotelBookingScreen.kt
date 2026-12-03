package com.urbank.app.ui.lifestyle.hotels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbank.app.data.local.entity.lifestyle.HotelEntity
import com.urbank.app.domain.model.Account
import com.urbank.app.domain.model.AccountType
import com.urbank.app.ui.common.label
import com.urbank.app.ui.theme.ChampagneMetallicEnd
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicActionGradient
import com.urbank.app.ui.theme.CosmicAmberGold
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicEmeraldText
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicPrimaryButton
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.NebulaRoseCopper
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme
import java.text.NumberFormat
import java.util.Locale

private val MidnightNavy = Color(0xFF0F172A)
private val RoyalBlue = Color(0xFF1E3A8A)
private val ChampagneGold = Color(0xFFD97706)
private val ChampagneLight = Color(0xFFFCD34D)
private val IceSlateBg = Color(0xFFF1F5F9)
private val GuillocheLine = Color(0xFFE2E8F0)
private val SoftBlueTint = Color(0xFFEFF6FF)
private val CoolGray = Color(0xFF64748B)
private val BodySlate = Color(0xFF475569)

private val luxurySampleHotels = listOf(
    HotelEntity(
        id = 1L,
        name = "Saigon Grand Luxury Hotel",
        city = "TP. Hồ Chí Minh",
        address = "Số 8 Đồng Khởi, Quận 1, TP. Hồ Chí Minh",
        starRating = 5.0,
        pricePerNight = 2_800_000L,
        amenities = "Bể bơi vô cực, Buffet sáng 5 sao, Spa & Gym, Wifi tốc độ cao",
        description = "Khách sạn sang trọng tọa lạc tại trung tâm Quận 1 với tầm nhìn toàn cảnh sông Sài Gòn.",
    ),
    HotelEntity(
        id = 2L,
        name = "Hanoi Opera Metropole Suites",
        city = "Hà Nội",
        address = "15 Ngô Quyền, Quận Hoàn Kiếm, Hà Nội",
        starRating = 5.0,
        pricePerNight = 3_500_000L,
        amenities = "Phục vụ 24/7, Nhà hàng Pháp Michelin, Bể bơi bốn mùa",
        description = "Biểu tượng khách sạn di sản lâu đời ngay cạnh Nhà hát Lớn và Hồ Hoàn Kiếm.",
    ),
    HotelEntity(
        id = 3L,
        name = "Dalat Heritage Pine Resort",
        city = "Đà Lạt",
        address = "02 Lê Lai, Phường 5, TP. Đà Lạt",
        starRating = 4.9,
        pricePerNight = 2_450_000L,
        amenities = "Đồi thông riêng tư, Lò sưởi cổ điển, Trà chiều VIP, Spa thảo mộc",
        description = "Khu nghỉ dưỡng biệt thự Pháp cổ ẩn mình giữa rừng thông xanh mát và sương mờ Đà Lạt.",
    ),
    HotelEntity(
        id = 4L,
        name = "Nha Trang Pearl Bay Villas",
        city = "Nha Trang",
        address = "Đảo Hòn Tre, Vĩnh Nguyên, Nha Trang",
        starRating = 4.9,
        pricePerNight = 3_200_000L,
        amenities = "Bãi biển riêng, Villa hồ bơi riêng, Du thuyền vịnh, Buffet hải sản",
        description = "Quần thể nghỉ dưỡng hướng vịnh biển ngọc với hệ thống villa riêng tư đạt chuẩn 5 sao quốc tế.",
    ),
    HotelEntity(
        id = 5L,
        name = "Phu Quoc Emerald Ocean Resort",
        city = "Phú Quốc",
        address = "Bãi Kem, An Thới, TP. Phú Quốc",
        starRating = 5.0,
        pricePerNight = 4_100_000L,
        amenities = "Bờ cát trắng riêng, Sunset Bar, Đưa đón sân bay VIP, Butler 24/7",
        description = "Thiên đường nghỉ dưỡng bên bờ biển Bãi Kem với kiến trúc nhiệt đới tinh tế và dịch vụ quản gia riêng.",
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelBookingScreen(
    viewModel: HotelBookingViewModel,
    onNavigateBack: () -> Unit,
    onGoHome: () -> Unit = onNavigateBack,
    modifier: Modifier = Modifier,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val isDark = rememberIsDarkTheme()
    val uiState by viewModel.uiState.collectAsState()
    androidx.compose.runtime.LaunchedEffect(uiState.infoMessage) {
        uiState.infoMessage?.let { msg ->
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearInfoMessage()
        }
    }
    val currencyFormat = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }
    val cities = listOf("Tất cả", "TP. Hồ Chí Minh", "Đà Lạt", "Nha Trang", "Hà Nội", "Phú Quốc")

    val displayedHotels = remember(uiState.hotels, uiState.selectedCity, uiState.isLoading) {
        if (uiState.hotels.isNotEmpty()) {
            uiState.hotels
        } else if (!uiState.isLoading) {
            if (uiState.selectedCity == "Tất cả") {
                luxurySampleHotels
            } else {
                luxurySampleHotels.filter { it.city.contains(uiState.selectedCity, ignoreCase = true) }
            }
        } else {
            emptyList()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else IceSlateBg,
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Đặt Phòng Khách Sạn",
                        subtitle = "Luxury Resorts • Ưu đãi hội viên VIP",
                        onBack = onNavigateBack,
                    )
                } else {
                    HotelBookingTopBar(onNavigateBack = onNavigateBack)
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(if (isDark) Color.Transparent else IceSlateBg),
            ) {
                if (!isDark) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        for (i in 0..7) {
                            val yBase = h * (0.08f + i * 0.12f)
                            val wave = Path().apply {
                                moveTo(0f, yBase)
                                cubicTo(
                                    w * 0.28f, yBase - 36.dp.toPx(),
                                    w * 0.72f, yBase + 36.dp.toPx(),
                                    w, yBase - 12.dp.toPx(),
                                )
                            }
                            drawPath(
                                path = wave,
                                color = GuillocheLine.copy(alpha = 0.55f),
                                style = Stroke(width = 1.dp.toPx()),
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        VipResortBanner(isDark = isDark)
                    }

                    item {
                        DestinationFilterRow(
                            cities = cities,
                            selectedCity = uiState.selectedCity,
                            onCitySelected = viewModel::onCitySelected,
                            isDark = isDark,
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Khách sạn & Resort đối tác",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else MidnightNavy,
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDark) ChampagneRose.copy(alpha = 0.16f) else SoftBlueTint,
                                border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                            ) {
                                Text(
                                    text = "${displayedHotels.size} điểm nghỉ",
                                    style = TextStyle(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isDark) ChampagneRose else RoyalBlue,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    if (uiState.isLoading && displayedHotels.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(36.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(color = if (isDark) ChampagneRose else RoyalBlue)
                            }
                        }
                    } else if (displayedHotels.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) CosmicCardSurface else Color.White,
                                ),
                                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else GuillocheLine),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = "Chưa có khách sạn đối tác tại khu vực này.",
                                    fontSize = 13.sp,
                                    color = if (isDark) TextSecondaryDark else CoolGray,
                                    modifier = Modifier.padding(24.dp),
                                )
                            }
                        }
                    } else {
                        items(displayedHotels, key = { it.id }) { hotel ->
                            HotelPartnerCard(
                                hotel = hotel,
                                currencyFormat = currencyFormat,
                                onBookClick = { viewModel.onHotelSelected(hotel) },
                                isDark = isDark,
                            )
                        }
                    }

                    if (uiState.bookingHistory.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "Lịch sử đặt phòng (${uiState.bookingHistory.size})",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) TextPrimaryDark else MidnightNavy,
                            )
                        }
                        items(uiState.bookingHistory, key = { it.id }) { hist ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) CosmicCardSurface else Color.White,
                                ),
                                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else GuillocheLine),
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
                                            text = "Mã ${hist.bookingCode} • ${hist.roomType}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isDark) ChampagneRose else RoyalBlue,
                                        )
                                        Text(
                                            text = "${currencyFormat.format(hist.totalAmount)} ₫",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = if (isDark) TextPrimaryDark else MidnightNavy,
                                        )
                                    }
                                    Text(
                                        text = "Khách: ${hist.guestName} • ${hist.checkInDate} (${hist.nights} đêm)",
                                        fontSize = 12.sp,
                                        color = if (isDark) TextSecondaryDark else CoolGray,
                                    )
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(16.dp)) }
                }
            }

            uiState.selectedHotel?.let { hotel ->
                HotelBookingBottomSheet(
                    hotel = hotel,
                    uiState = uiState,
                    currencyFormat = currencyFormat,
                    onGuestNameChanged = viewModel::onGuestNameChanged,
                    onNightsChanged = viewModel::onNightsChanged,
                    onRoomTypeChanged = viewModel::onRoomTypeChanged,
                    onCheckInChanged = viewModel::onCheckInLabelChanged,
                    onAccountSelected = viewModel::onAccountSelected,
                    onConfirm = viewModel::initiateBookHotel,
                    onDismiss = { viewModel.onHotelSelected(null) },
                    isDark = isDark,
                )
            }

            uiState.errorMessage?.let { error ->
                AlertDialog(
                    onDismissRequest = viewModel::clearError,
                    containerColor = if (isDark) CosmicCardSolid else Color.White,
                    title = {
                        Text(
                            text = "Thông báo",
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else MidnightNavy,
                        )
                    },
                    text = {
                        Text(
                            text = error,
                            color = if (isDark) TextSecondaryDark else BodySlate,
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = viewModel::clearError) {
                            Text(
                                text = "Đóng",
                                color = if (isDark) ChampagneRose else RoyalBlue,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                )
            }

            if (uiState.showOtpDialog || uiState.showFaceDialog) {
                com.urbank.app.ui.common.TransactionAuthSheet(
                    transactionTitle = "Đặt phòng khách sạn",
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

            val activeReceipt = uiState.completedReceipt ?: uiState.successBooking?.let { booking ->
                com.urbank.app.ui.common.TransactionReceipt(
                    transactionId = booking.id.takeIf { it > 0L } ?: (System.currentTimeMillis() % 1_000_000L),
                    amount = booking.totalAmount,
                    transactionType = "Đặt phòng khách sạn",
                    fromAccountNumber = uiState.selectedAccount?.accountNumber.orEmpty(),
                    fromAccountName = booking.guestName,
                    toAccountNumber = booking.bookingCode,
                    toAccountName = booking.roomType,
                    bankName = "Ur Travel • Luxury Resorts",
                    timestamp = System.currentTimeMillis(),
                    note = "${booking.roomType} • ${booking.nights} đêm • Mã ${booking.bookingCode}",
                )
            }
            activeReceipt?.let { receipt ->
                com.urbank.app.ui.common.ReceiptDialog(
                    receipt = receipt,
                    onDismiss = viewModel::dismissSuccess,
                    onSaveTemplate = viewModel::saveTemplateFromReceipt,
                    onNewTransaction = viewModel::dismissSuccess,
                    onGoHome = {
                        viewModel.dismissSuccess()
                        onGoHome()
                    },
                    saveTemplateLabel = "Lưu ưu đãi",
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HotelBookingTopBar(
    onNavigateBack: () -> Unit,
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = "Đặt Phòng Khách Sạn",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White,
                )
                Text(
                    text = "Luxury Resorts • Ưu đãi hội viên VIP",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF93C5FD),
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Quay lại",
                    tint = Color.White,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MidnightNavy,
        ),
    )
}

@Composable
private fun VipResortBanner(isDark: Boolean) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF0A1633).copy(alpha = 0.94f), Color(0xFF1E3A8A).copy(alpha = 0.92f))
                    } else {
                        listOf(MidnightNavy, RoyalBlue)
                    },
                )
            )
            .border(
                width = 1.dp,
                color = if (isDark) ChampagneRose.copy(alpha = 0.48f) else ChampagneGold.copy(alpha = 0.6f),
                shape = RoundedCornerShape(20.dp),
            ),
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        if (isDark) NebulaRoseCopper.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.15f),
                    radius = size.width * 0.45f,
                ),
                center = Offset(size.width * 0.88f, size.height * 0.15f),
                radius = size.width * 0.45f,
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = null,
                    tint = if (isDark) ChampagneRose else ChampagneLight,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "ĐẶC QUYỀN NGHỈ DƯỠNG URBANK",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = if (isDark) ChampagneRose else ChampagneLight,
                )
            }
            Text(
                text = "Miễn phí nâng hạng phòng & nhận phòng sớm tại hệ thống đối tác 5 sao",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 21.sp,
                color = Color.White,
            )
        }
    }
}

@Composable
private fun DestinationFilterRow(
    cities: List<String>,
    selectedCity: String,
    onCitySelected: (String) -> Unit,
    isDark: Boolean,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Điểm đến phổ biến",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) TextPrimaryDark else MidnightNavy,
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(cities) { city ->
                val isSelected = selectedCity == city
                Surface(
                    onClick = { onCitySelected(city) },
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                        isDark -> CosmicCardSurface
                        isSelected -> MidnightNavy
                        else -> Color(0xFFF8FAFC)
                    },
                    border = when {
                        isDark && isSelected -> BorderStroke(1.2.dp, ChampagneRose)
                        isDark -> BorderStroke(1.dp, CosmicBorderSubtle)
                        isSelected -> null
                        else -> BorderStroke(1.dp, Color(0xFFCBD5E1))
                    },
                ) {
                    Text(
                        text = city,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = when {
                            isDark && isSelected -> ChampagneRose
                            isDark -> TextSecondaryDark
                            isSelected -> Color.White
                            else -> BodySlate
                        },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HotelPartnerCard(
    hotel: HotelEntity,
    currencyFormat: NumberFormat,
    onBookClick: () -> Unit,
    isDark: Boolean,
) {
    val amenityList = remember(hotel.amenities) {
        hotel.amenities.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else GuillocheLine),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDark) {
                    Modifier
                } else {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = RoundedCornerShape(20.dp),
                        ambientColor = MidnightNavy.copy(alpha = 0.06f),
                        spotColor = MidnightNavy.copy(alpha = 0.06f),
                    )
                }
            )
            .clickable(onClick = onBookClick),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                HotelArchitectureThumbnail(
                    city = hotel.city,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) CosmicControlBg else GuillocheLine),
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp, end = 8.dp),
                ) {
                    Text(
                        text = hotel.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else CoolGray,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = hotel.address,
                            fontSize = 12.sp,
                            color = if (isDark) TextSecondaryDark else CoolGray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) CosmicAmberGold.copy(alpha = 0.16f) else Color(0xFFFEF3C7),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) CosmicAmberGold.copy(alpha = 0.45f) else Color(0xFFFDE68A),
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (isDark) CosmicAmberGold else Color(0xFFF59E0B),
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = String.format(Locale.US, "%.1f", hotel.starRating),
                            style = TextStyle(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) CosmicAmberGold else Color(0xFFB45309),
                                fontFeatureSettings = "tnum",
                            ),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = hotel.description,
                fontSize = 13.sp,
                color = if (isDark) Color(0xFFCBD5E1) else BodySlate,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (amenityList.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    amenityList.forEach { amenity ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDark) CosmicControlBg else SoftBlueTint,
                            border = if (isDark) BorderStroke(0.8.dp, CosmicBorderSubtle) else null,
                        ) {
                            Text(
                                text = amenity,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color(0xFFE2E8F0) else RoyalBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Giá mỗi đêm",
                        fontSize = 11.sp,
                        color = if (isDark) TextSecondaryDark else CoolGray,
                    )
                    Text(
                        text = "${currencyFormat.format(hotel.pricePerNight)} ₫",
                        style = TextStyle(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) TextPrimaryDark else MidnightNavy,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }

                if (isDark) {
                    Surface(
                        onClick = onBookClick,
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .background(CosmicActionGradient)
                                .padding(horizontal = 22.dp, vertical = 12.dp),
                        ) {
                            Text(
                                text = "Đặt phòng",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onBookClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoyalBlue,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 11.dp),
                    ) {
                        Text(
                            text = "Đặt phòng",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HotelArchitectureThumbnail(
    city: String,
    modifier: Modifier = Modifier,
) {
    val skyColors = remember(city) {
        when {
            city.contains("Hà Nội") -> listOf(Color(0xFF1E293B), Color(0xFF475569))
            city.contains("Đà Lạt") -> listOf(Color(0xFF0F172A), Color(0xFF0D9488))
            city.contains("Nha Trang") || city.contains("Phú Quốc") ->
                listOf(Color(0xFF0F172A), Color(0xFF0284C7))
            else -> listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(skyColors),
            size = size,
        )

        drawCircle(
            color = ChampagneLight.copy(alpha = 0.85f),
            radius = w * 0.10f,
            center = Offset(w * 0.78f, h * 0.24f),
        )

        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(w * 0.14f, h * 0.42f),
            size = Size(w * 0.28f, h * 0.46f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
        )

        drawRoundRect(
            color = Color(0xFF0F172A),
            topLeft = Offset(w * 0.34f, h * 0.24f),
            size = Size(w * 0.34f, h * 0.64f),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )

        drawRoundRect(
            color = Color(0xFF334155),
            topLeft = Offset(w * 0.62f, h * 0.48f),
            size = Size(w * 0.24f, h * 0.40f),
            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
        )

        for (row in 0..3) {
            for (col in 0..1) {
                drawRoundRect(
                    color = ChampagneLight.copy(alpha = if ((row + col) % 2 == 0) 0.9f else 0.55f),
                    topLeft = Offset(w * (0.40f + col * 0.13f), h * (0.31f + row * 0.11f)),
                    size = Size(w * 0.08f, h * 0.055f),
                    cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
                )
            }
        }

        drawRect(
            brush = Brush.horizontalGradient(
                listOf(Color(0xFF38BDF8).copy(alpha = 0.45f), ChampagneLight.copy(alpha = 0.35f))
            ),
            topLeft = Offset(0f, h * 0.86f),
            size = Size(w, h * 0.14f),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HotelBookingBottomSheet(
    hotel: HotelEntity,
    uiState: HotelBookingUiState,
    currencyFormat: NumberFormat,
    onGuestNameChanged: (String) -> Unit,
    onNightsChanged: (Int) -> Unit,
    onRoomTypeChanged: (String) -> Unit,
    onCheckInChanged: (String) -> Unit,
    onAccountSelected: (Account) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDark: Boolean,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val roomTypes = listOf("Deluxe King", "Executive Suite (+15%)", "Presidential Suite (+30%)")
    val checkInOptions = remember {
        val sdf = java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
        val cal = java.util.Calendar.getInstance()
        val d0 = sdf.format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        val d1 = sdf.format(cal.time)
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        val d2 = sdf.format(cal.time)
        listOf("Hôm nay ($d0)", "Ngày mai ($d1)", "Ngày kia ($d2)")
    }
    var selectedCheckInIdx by remember { mutableIntStateOf(0) }

    val eligibleAccounts = remember(uiState.accounts) {
        val checking = uiState.accounts.filter { it.accountType == AccountType.CHECKING }
        checking.ifEmpty { uiState.accounts }
    }
    val activeAccount = uiState.selectedAccount ?: eligibleAccounts.firstOrNull()
    val unitPrice = when {
        uiState.roomType.contains("+30%") -> (hotel.pricePerNight * 1.3).toLong()
        uiState.roomType.contains("+15%") -> (hotel.pricePerNight * 1.15).toLong()
        else -> hotel.pricePerNight
    }
    val totalAmount = unitPrice * uiState.nights

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Đặt phòng • ${hotel.name}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDark) TextPrimaryDark else MidnightNavy,
            )
            Text(
                text = hotel.address,
                fontSize = 12.sp,
                color = if (isDark) TextSecondaryDark else CoolGray,
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isDark) CosmicAmberGold.copy(alpha = 0.14f) else Color(0xFFFEF3C7),
                border = BorderStroke(
                    0.8.dp,
                    if (isDark) CosmicAmberGold.copy(alpha = 0.4f) else Color(0xFFFDE68A),
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = null,
                        tint = if (isDark) CosmicAmberGold else ChampagneGold,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Ưu đãi VIP: Miễn phí nâng hạng phòng & nhận phòng sớm",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                    )
                }
            }

            OutlinedTextField(
                value = uiState.guestName,
                onValueChange = onGuestNameChanged,
                label = { Text("Họ tên khách lưu trú") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = if (isDark) {
                    cosmicOutlinedTextFieldColors()
                } else {
                    OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RoyalBlue,
                        unfocusedBorderColor = GuillocheLine,
                        focusedTextColor = MidnightNavy,
                        unfocusedTextColor = MidnightNavy,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = if (isDark) ChampagneRose else RoyalBlue,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Ngày nhận phòng",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    checkInOptions.forEachIndexed { idx, label ->
                        val isSel = selectedCheckInIdx == idx
                        Surface(
                            onClick = {
                                selectedCheckInIdx = idx
                                onCheckInChanged(label)
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isDark && isSel -> ChampagneRose.copy(alpha = 0.18f)
                                isDark -> CosmicControlBg
                                isSel -> MidnightNavy
                                else -> Color(0xFFF8FAFC)
                            },
                            border = when {
                                isDark && isSel -> BorderStroke(1.2.dp, ChampagneRose)
                                isDark -> BorderStroke(1.dp, CosmicBorderSubtle)
                                isSel -> null
                                else -> BorderStroke(1.dp, GuillocheLine)
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.5.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isDark && isSel -> ChampagneRose
                                    isDark -> TextSecondaryDark
                                    isSel -> Color.White
                                    else -> BodySlate
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Số đêm lưu trú",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = { onNightsChanged(uiState.nights - 1) },
                        shape = CircleShape,
                        color = if (isDark) CosmicControlBg else SoftBlueTint,
                        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Remove,
                                contentDescription = "Giảm",
                                tint = if (isDark) ChampagneRose else RoyalBlue,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Text(
                        text = "${uiState.nights} đêm",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else MidnightNavy,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                    Surface(
                        onClick = { onNightsChanged(uiState.nights + 1) },
                        shape = CircleShape,
                        color = if (isDark) CosmicControlBg else SoftBlueTint,
                        border = if (isDark) BorderStroke(1.dp, CosmicBorderSubtle) else null,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = "Tăng",
                                tint = if (isDark) ChampagneRose else RoyalBlue,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Hạng phòng",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(roomTypes) { type ->
                        val isSel = uiState.roomType == type
                        Surface(
                            onClick = { onRoomTypeChanged(type) },
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                isDark && isSel -> ChampagneRose.copy(alpha = 0.18f)
                                isDark -> CosmicControlBg
                                isSel -> SoftBlueTint
                                else -> Color(0xFFF8FAFC)
                            },
                            border = BorderStroke(
                                width = if (isSel) 1.4.dp else 1.dp,
                                color = when {
                                    isDark && isSel -> ChampagneRose
                                    isDark -> CosmicBorderSubtle
                                    isSel -> RoyalBlue
                                    else -> GuillocheLine
                                },
                            ),
                        ) {
                            Text(
                                text = type,
                                fontSize = 12.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = when {
                                    isDark && isSel -> ChampagneRose
                                    isDark -> TextSecondaryDark
                                    isSel -> RoyalBlue
                                    else -> BodySlate
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            if (eligibleAccounts.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Nguồn tiền thanh toán",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) TextPrimaryDark else MidnightNavy,
                    )
                    eligibleAccounts.forEach { acc ->
                        val isSel = activeAccount?.id == acc.id
                        Surface(
                            onClick = { onAccountSelected(acc) },
                            shape = RoundedCornerShape(14.dp),
                            color = when {
                                isDark && isSel -> ChampagneRose.copy(alpha = 0.16f)
                                isDark -> CosmicControlBg
                                isSel -> SoftBlueTint
                                else -> Color(0xFFF8FAFC)
                            },
                            border = BorderStroke(
                                width = if (isSel) 1.4.dp else 1.dp,
                                color = when {
                                    isDark && isSel -> ChampagneRose
                                    isDark -> CosmicBorderSubtle
                                    isSel -> RoyalBlue
                                    else -> GuillocheLine
                                },
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isSel) Icons.Rounded.Check else Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneRose else RoyalBlue,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "${acc.accountType.label()} (••${acc.accountNumber.takeLast(4)})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) TextPrimaryDark else MidnightNavy,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "${currencyFormat.format(acc.balance)} ₫",
                                    style = TextStyle(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) ChampagneRose else RoyalBlue,
                                        fontFeatureSettings = "tnum",
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = if (isDark) CosmicBorderSubtle else GuillocheLine)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Tổng thanh toán",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) TextSecondaryDark else BodySlate,
                )
                Text(
                    text = "${currencyFormat.format(totalAmount)} ₫",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) ChampagneRose else RoyalBlue,
                        fontFeatureSettings = "tnum",
                    ),
                )
            }

            if (isDark) {
                CosmicPrimaryButton(
                    text = "Xác nhận & Thanh toán",
                    onClick = onConfirm,
                    enabled = !uiState.isLoading && activeAccount != null && uiState.guestName.isNotBlank(),
                    isLoading = uiState.isLoading,
                )
            } else {
                Button(
                    onClick = onConfirm,
                    enabled = !uiState.isLoading && activeAccount != null && uiState.guestName.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RoyalBlue,
                        contentColor = Color.White,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = "Xác nhận & Thanh toán",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
