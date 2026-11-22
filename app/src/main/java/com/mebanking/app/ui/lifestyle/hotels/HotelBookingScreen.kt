package com.mebanking.app.ui.lifestyle.hotels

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.data.local.entity.lifestyle.HotelEntity
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HotelBookingScreen(
    viewModel: HotelBookingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }

    val cities = listOf("Tất cả", "TP. Hồ Chí Minh", "Đà Lạt", "Nha Trang", "Phú Quốc", "Hà Nội")

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Đặt Phòng Khách Sạn") },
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
                Text(
                    text = "Điểm đến phổ biến",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cities) { city ->
                        FilterChip(
                            selected = uiState.selectedCity == city,
                            onClick = { viewModel.onCitySelected(city) },
                            label = { Text(city) },
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Danh sách khách sạn & resort (${uiState.hotels.size})",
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
            } else if (uiState.hotels.isEmpty()) {
                item {
                    Text(
                        text = "Không tìm thấy khách sạn tại khu vực này.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            } else {
                items(uiState.hotels, key = { it.id }) { hotel ->
                    HotelCard(
                        hotel = hotel,
                        currencyFormat = currencyFormat,
                        onClick = { viewModel.onHotelSelected(hotel) },
                    )
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }

        // Booking dialog
        uiState.selectedHotel?.let { hotel ->
            HotelBookingDialog(
                hotel = hotel,
                uiState = uiState,
                currencyFormat = currencyFormat,
                onGuestNameChanged = viewModel::onGuestNameChanged,
                onNightsChanged = viewModel::onNightsChanged,
                onRoomTypeChanged = viewModel::onRoomTypeChanged,
                onAccountSelected = viewModel::onAccountSelected,
                onConfirm = viewModel::bookHotel,
                onDismiss = { viewModel.onHotelSelected(null) },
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

        // Success dialog
        uiState.successBooking?.let { booking ->
            AlertDialog(
                onDismissRequest = viewModel::dismissSuccess,
                icon = { Text("🏨", fontSize = 40.sp) },
                title = { Text("Đặt phòng thành công!") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Mã đặt phòng: ${booking.bookingCode}", fontWeight = FontWeight.Bold)
                        Text("Khách hàng: ${booking.guestName}")
                        Text("Hạng phòng: ${booking.roomType}")
                        Text("Thời gian lưu trú: ${booking.nights} đêm (${booking.checkInDate} - ${booking.checkOutDate})")
                        Text("Tổng thanh toán: ${currencyFormat.format(booking.totalAmount)} VND", fontWeight = FontWeight.SemiBold)
                        Text("Trạng thái: ĐÃ XÁC NHẬN PHÒNG", color = MaterialTheme.colorScheme.primary)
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
private fun HotelCard(
    hotel: HotelEntity,
    currencyFormat: NumberFormat,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏨", fontSize = 20.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(hotel.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⭐", fontSize = 14.sp)
                    Text(" ${hotel.starRating}", fontWeight = FontWeight.Bold)
                }
            }

            Text(hotel.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(hotel.description, style = MaterialTheme.typography.bodyMedium)

            Text(
                "Tiện ích: ${hotel.amenities}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = "${currencyFormat.format(hotel.pricePerNight)} VND",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(" / đêm", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HotelBookingDialog(
    hotel: HotelEntity,
    uiState: HotelBookingUiState,
    currencyFormat: NumberFormat,
    onGuestNameChanged: (String) -> Unit,
    onNightsChanged: (Int) -> Unit,
    onRoomTypeChanged: (String) -> Unit,
    onAccountSelected: (com.mebanking.app.domain.model.Account) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val roomTypes = listOf("Deluxe King", "Executive Suite", "Presidential Suite (+30%)")
    val totalAmount = hotel.pricePerNight * uiState.nights

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đặt phòng — ${hotel.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Địa chỉ: ${hotel.address}")

                OutlinedTextField(
                    value = uiState.guestName,
                    onValueChange = onGuestNameChanged,
                    label = { Text("Họ tên khách lưu trú") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Night Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Số đêm lưu trú:", fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(onClick = { onNightsChanged(uiState.nights - 1) }) { Text("-") }
                        Text(" ${uiState.nights} đêm ", fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = { onNightsChanged(uiState.nights + 1) }) { Text("+") }
                    }
                }

                // Room type picker
                Text("Hạng phòng:", fontWeight = FontWeight.SemiBold)
                var roomExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = roomExpanded,
                    onExpandedChange = { roomExpanded = it },
                ) {
                    OutlinedTextField(
                        value = uiState.roomType,
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roomExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                    )
                    ExposedDropdownMenu(
                        expanded = roomExpanded,
                        onDismissRequest = { roomExpanded = false },
                    ) {
                        roomTypes.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type) },
                                onClick = {
                                    onRoomTypeChanged(type)
                                    roomExpanded = false
                                },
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

                Text(
                    "Tổng tiền: ${currencyFormat.format(totalAmount)} VND",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !uiState.isLoading && uiState.selectedAccount != null && uiState.guestName.isNotBlank(),
            ) {
                if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp)) else Text("Xác nhận & Trả tiền")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}
