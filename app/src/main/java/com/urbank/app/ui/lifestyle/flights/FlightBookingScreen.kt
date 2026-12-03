package com.urbank.app.ui.lifestyle.flights

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbank.app.data.local.entity.lifestyle.FlightEntity
import com.urbank.app.ui.theme.CosmicActionBlue
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.NebulaSapphire
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.StellarCyan
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightBookingScreen(
    viewModel: FlightBookingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onGoHome: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }
    val isDark = rememberIsDarkTheme()
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val accentColor = if (isDark) StellarCyan else CosmicActionBlue

    val cities = listOf(
        "TP. Hồ Chí Minh (SGN)",
        "Hà Nội (HAN)",
        "Đà Nẵng (DAD)",
        "Nha Trang (CXR)",
        "Phú Quốc (PQC)",
        "Singapore (SIN)",
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF1F5F9),
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Đặt Vé Máy Bay",
                        subtitle = "Đặt vé nội địa · Thanh toán 1-chạm",
                        onBack = onNavigateBack,
                    )
                } else {
                    TopAppBar(
                        title = {
                            Column {
                                Text("Đặt Vé Máy Bay", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color(0xFF0F172A))
                                Text(
                                    text = "Đặt vé nội địa · Thanh toán 1-chạm",
                                    fontSize = 11.sp,
                                    color = CosmicActionBlue,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onNavigateBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = Color(0xFF0F172A),
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,
                        ),
                    )
                }
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
                        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Tìm kiếm chặng bay",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = primaryInk,
                            )

                        var originExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = originExpanded,
                            onExpandedChange = { originExpanded = it },
                        ) {
                            OutlinedTextField(
                                value = uiState.originCity,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Điểm khởi hành") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.FlightTakeoff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = originExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                            )
                            ExposedDropdownMenu(
                                expanded = originExpanded,
                                onDismissRequest = { originExpanded = false },
                            ) {
                                cities.filter { it != uiState.destinationCity }.forEach { city ->
                                    DropdownMenuItem(
                                        text = { Text(city) },
                                        onClick = {
                                            viewModel.onOriginChanged(city)
                                            originExpanded = false
                                        },
                                    )
                                }
                            }
                        }

                        var destExpanded by remember { mutableStateOf(false) }
                        ExposedDropdownMenuBox(
                            expanded = destExpanded,
                            onExpandedChange = { destExpanded = it },
                        ) {
                            OutlinedTextField(
                                value = uiState.destinationCity,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Điểm đến") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.FlightLand,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = destExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(),
                            )
                            ExposedDropdownMenu(
                                expanded = destExpanded,
                                onDismissRequest = { destExpanded = false },
                            ) {
                                cities.filter { it != uiState.originCity }.forEach { city ->
                                    DropdownMenuItem(
                                        text = { Text(city) },
                                        onClick = {
                                            viewModel.onDestinationChanged(city)
                                            destExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                    Text(
                        text = "Các chuyến bay khả dụng (${uiState.flights.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryInk,
                    )
                }

                if (uiState.isLoading) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = accentColor)
                        }
                    }
                } else if (uiState.flights.isEmpty()) {
                    item {
                        Text(
                            text = "Không tìm thấy chuyến bay phù hợp cho chặng này.",
                            color = secondaryInk,
                            modifier = Modifier.padding(vertical = 16.dp),
                        )
                    }
                } else {
                    items(uiState.flights, key = { it.id }) { flight ->
                        FlightCard(
                            flight = flight,
                            currencyFormat = currencyFormat,
                            onClick = { viewModel.onFlightSelected(flight) },
                        )
                    }
                }

                if (uiState.bookingHistory.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Vé máy bay đã đặt (${uiState.bookingHistory.size})",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                    items(uiState.bookingHistory, key = { it.id }) { booking ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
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
                                        text = "PNR ${booking.bookingCode} • Ghế ${booking.seatNumber}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = "${currencyFormat.format(booking.totalAmount)} ₫",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                    )
                                }
                                Text(
                                    text = "Hành khách: ${booking.passengerName}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(32.dp)) }
            }
        }

        uiState.selectedFlight?.let { flight ->
            FlightBookingDialog(
                flight = flight,
                uiState = uiState,
                currencyFormat = currencyFormat,
                onSeatSelected = viewModel::onSeatSelected,
                onAccountSelected = viewModel::onAccountSelected,
                onPassengerNameChanged = viewModel::onPassengerNameChanged,
                onPassengerCountChanged = viewModel::onPassengerCountChanged,
                onConfirm = viewModel::requestAuthAndBook,
                onDismiss = { viewModel.onFlightSelected(null) },
            )
        }

        uiState.errorMessage?.let { error ->
            val isDarkDialog = com.urbank.app.ui.theme.rememberIsDarkTheme()
            AlertDialog(
                onDismissRequest = viewModel::clearError,
                containerColor = if (isDarkDialog) com.urbank.app.ui.theme.CosmicCardSolid else Color.White,
                titleContentColor = if (isDarkDialog) Color.White else Color(0xFF0F172A),
                textContentColor = if (isDarkDialog) Color(0xFFCBD5E1) else Color(0xFF475569),
                shape = RoundedCornerShape(22.dp),
                title = { Text("Thông báo", fontWeight = FontWeight.Bold) },
                text = { Text(error) },
                confirmButton = {
                    TextButton(onClick = viewModel::clearError) { Text("Đóng") }
                },
            )
        }

        if (uiState.showOtpDialog || uiState.showFaceDialog) {
            com.urbank.app.ui.common.TransactionAuthSheet(
                transactionTitle = "Đặt vé máy bay",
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
                transactionType = "Đặt vé máy bay",
                fromAccountNumber = uiState.selectedAccount?.accountNumber.orEmpty(),
                fromAccountName = booking.passengerName,
                toAccountNumber = booking.bookingCode,
                toAccountName = "PNR ${booking.bookingCode}",
                bankName = "Ur Travel • Aviation",
                timestamp = System.currentTimeMillis(),
                note = "PNR ${booking.bookingCode} • Ghế ${booking.seatNumber} • ${booking.passengerName}",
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
                    onGoHome()
                },
                saveTemplateLabel = "Lưu vé",
            )
        }
    }
}

@Composable
private fun FlightCard(
    flight: FlightEntity,
    currencyFormat: NumberFormat,
    onClick: () -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val iconBoxBg = if (isDark) CosmicControlBg else Color(0xFFEFF6FF)
    val iconBoxBorder = if (isDark) SapphireGlow.copy(alpha = 0.24f) else Color(0xFFDBEAFE)
    val iconFg = if (isDark) PlatinumIce else Color(0xFF1E3A8A)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDark) CosmicCardSurface else Color.White),
        border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(iconBoxBg)
                            .border(0.8.dp, iconBoxBorder, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FlightTakeoff,
                            contentDescription = flight.airline,
                            tint = iconFg,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    Text(
                        text = flight.airline,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    )
                }
                Text(
                    text = "${currencyFormat.format(flight.price)} ₫",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF34D399),
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(flight.departureTime, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(flight.departureCity, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Flight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .size(18.dp)
                            .rotate(90f),
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(flight.arrivalTime, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(flight.arrivalCity, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Số hiệu: ${flight.flightNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                ) {
                    Text(
                        text = "Còn ${flight.availableSeats} ghế",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FlightBookingDialog(
    flight: FlightEntity,
    uiState: FlightBookingUiState,
    currencyFormat: NumberFormat,
    onSeatSelected: (String) -> Unit,
    onAccountSelected: (com.urbank.app.domain.model.Account) -> Unit,
    onPassengerNameChanged: (String) -> Unit,
    onPassengerCountChanged: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sampleSeats = listOf("1A", "1B", "2A", "2B", "3A", "3B", "4A", "4B")

    val isDark = rememberIsDarkTheme()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDark) CosmicCardSolid else Color.White,
        title = { Text("Xác nhận đặt vé — ${flight.flightNumber}", color = if (isDark) TextPrimaryDark else Color(0xFF0F172A)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Chặng: ${flight.departureCity} → ${flight.arrivalCity}")
                Text("Giờ bay: ${flight.departureTime} - ${flight.arrivalTime} (${flight.airline})")
                Text(
                    "Tổng giá (${uiState.passengerCount} vé): ${com.urbank.app.domain.util.CurrencyFormatter.formatVnd(flight.price * uiState.passengerCount)}",
                    fontWeight = FontWeight.Bold,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Số hành khách:", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onPassengerCountChanged(uiState.passengerCount - 1) },
                            enabled = uiState.passengerCount > 1,
                        ) {
                            Text("-")
                        }
                        Text("${uiState.passengerCount}", fontWeight = FontWeight.Bold)
                        androidx.compose.material3.OutlinedButton(
                            onClick = { onPassengerCountChanged(uiState.passengerCount + 1) },
                            enabled = uiState.passengerCount < 5,
                        ) {
                            Text("+")
                        }
                    }
                }

                OutlinedTextField(
                    value = uiState.passengerName,
                    onValueChange = onPassengerNameChanged,
                    label = { Text("Họ tên hành khách") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Text("Chọn ghế ngồi:", fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    sampleSeats.take(4).forEach { seat ->
                        val isSelected = uiState.selectedSeat == seat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { onSeatSelected(seat) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = seat,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                if (uiState.accounts.isNotEmpty()) {
                    Text("Tài khoản thanh toán:", fontWeight = FontWeight.SemiBold)
                    var accExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = accExpanded,
                        onExpandedChange = { accExpanded = it },
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedAccount?.let { "${it.accountNumber} (${currencyFormat.format(it.balance)} VND)" } ?: "Chọn tài khoản",
                            onValueChange = {},
                            readOnly = true,
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = accExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                        )
                        ExposedDropdownMenu(
                            expanded = accExpanded,
                            onDismissRequest = { accExpanded = false },
                        ) {
                            uiState.accounts.forEach { acc ->
                                DropdownMenuItem(
                                    text = { Text("${acc.accountNumber} — ${currencyFormat.format(acc.balance)} VND") },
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
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !uiState.isLoading && uiState.selectedAccount != null && uiState.passengerName.isNotBlank(),
            ) {
                if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp)) else Text("Thanh toán ngay")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}
