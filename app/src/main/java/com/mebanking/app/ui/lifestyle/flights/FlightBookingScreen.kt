package com.mebanking.app.ui.lifestyle.flights

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.data.local.entity.lifestyle.FlightEntity
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightBookingScreen(
    viewModel: FlightBookingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }

    val cities = listOf(
        "TP. Hồ Chí Minh (SGN)",
        "Hà Nội (HAN)",
        "Đà Nẵng (DAD)",
        "Nha Trang (CXR)",
        "Phú Quốc (PQC)",
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Đặt Vé Máy Bay") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) { Text("‹ Quay lại") }
                },
            )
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Tìm kiếm chặng bay",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )

                        // Origin picker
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

                        // Destination picker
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
                )
            }

            if (uiState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (uiState.flights.isEmpty()) {
                item {
                    Text(
                        text = "Không tìm thấy chuyến bay phù hợp cho chặng này.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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

            item { Spacer(Modifier.height(32.dp)) }
        }

        // Booking dialog
        uiState.selectedFlight?.let { flight ->
            FlightBookingDialog(
                flight = flight,
                uiState = uiState,
                currencyFormat = currencyFormat,
                onSeatSelected = viewModel::onSeatSelected,
                onAccountSelected = viewModel::onAccountSelected,
                onPassengerNameChanged = viewModel::onPassengerNameChanged,
                onConfirm = viewModel::bookFlight,
                onDismiss = { viewModel.onFlightSelected(null) },
            )
        }

        // Error dialog
        uiState.errorMessage?.let { error ->
            AlertDialog(
                onDismissRequest = viewModel::clearError,
                title = { Text("Thông báo") },
                text = { Text(error) },
                confirmButton = {
                    TextButton(onClick = viewModel::clearError) { Text("Đóng") }
                },
            )
        }

        // Success Boarding Pass Dialog
        uiState.successBooking?.let { booking ->
            AlertDialog(
                onDismissRequest = viewModel::dismissSuccess,
                icon = { Text("✈️", fontSize = 40.sp) },
                title = { Text("Đặt vé máy bay thành công!") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Mã đặt chỗ (PNR): ${booking.bookingCode}", fontWeight = FontWeight.Bold)
                        Text("Hành khách: ${booking.passengerName}")
                        Text("Số ghế: ${booking.seatNumber}", fontWeight = FontWeight.SemiBold)
                        Text("Tổng thanh toán: ${currencyFormat.format(booking.totalAmount)} VND")
                        Text("Trạng thái: ĐÃ XÁC NHẬN VÉ", color = MaterialTheme.colorScheme.primary)
                        Text("Thẻ lên máy bay điện tử đã được lưu vào hệ thống MEbanking.")
                    }
                },
                confirmButton = {
                    Button(onClick = viewModel::dismissSuccess) { Text("Hoàn tất") }
                },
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✈️", fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(flight.airline, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = "${currencyFormat.format(flight.price)} VND",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(flight.departureTime, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(flight.departureCity, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Text(" ➔ ", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Column(horizontalAlignment = Alignment.End) {
                    Text(flight.arrivalTime, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(flight.arrivalCity, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Số hiệu: ${flight.flightNumber}", style = MaterialTheme.typography.bodySmall)
                Text("Còn ${flight.availableSeats} ghế", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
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
    onAccountSelected: (com.mebanking.app.domain.model.Account) -> Unit,
    onPassengerNameChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sampleSeats = listOf("1A", "1B", "2A", "2B", "3A", "3B", "4A", "4B")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xác nhận đặt vé — ${flight.flightNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Chặng: ${flight.departureCity} ➔ ${flight.arrivalCity}")
                Text("Giờ bay: ${flight.departureTime} - ${flight.arrivalTime} (${flight.airline})")
                Text("Giá vé: ${currencyFormat.format(flight.price)} VND", fontWeight = FontWeight.Bold)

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

                // Account picker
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
