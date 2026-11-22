package com.mebanking.app.ui.lifestyle.cinema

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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.data.local.entity.lifestyle.MovieEntity
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinemaBookingScreen(
    viewModel: CinemaBookingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Đặt Vé Xem Phim") },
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
                    text = "Phim đang chiếu rạp",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (uiState.isLoading && uiState.movies.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                items(uiState.movies, key = { it.id }) { movie ->
                    MovieCard(
                        movie = movie,
                        onClick = { viewModel.onMovieSelected(movie) },
                    )
                }
            }

            item { Spacer(Modifier.height(32.dp)) }
        }

        // Seat Map & Booking Dialog
        uiState.selectedMovie?.let { movie ->
            SeatSelectionDialog(
                movie = movie,
                uiState = uiState,
                currencyFormat = currencyFormat,
                onCinemaSelected = viewModel::onCinemaSelected,
                onShowtimeSelected = viewModel::onShowtimeSelected,
                onSeatToggled = viewModel::toggleSeat,
                onAccountSelected = viewModel::onAccountSelected,
                onConfirm = viewModel::bookTickets,
                onDismiss = { viewModel.onMovieSelected(null) },
            )
        }

        // Error Dialog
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

        // Ticket Confirmation Pass Dialog
        uiState.successBooking?.let { booking ->
            AlertDialog(
                onDismissRequest = viewModel::dismissSuccess,
                icon = { Text("🎬", fontSize = 40.sp) },
                title = { Text("Vé xem phim điện tử") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // QR Simulation Box
                        Box(
                            modifier = Modifier
                                .size(110.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("QR PASS\n${booking.bookingCode}", textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(Modifier.height(4.dp))
                        Text(booking.movieTitle, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Text(booking.cinemaName, style = MaterialTheme.typography.bodyMedium)
                        Text("Suất chiếu: ${booking.showtime}", fontWeight = FontWeight.SemiBold)
                        Text("Ghế ngồi: ${booking.seats}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("Tổng tiền: ${currencyFormat.format(booking.totalAmount)} VND")
                        Text("Mã vé: ${booking.bookingCode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    Button(onClick = viewModel::dismissSuccess) { Text("Lưu vé") }
                },
            )
        }
    }
}

@Composable
private fun MovieCard(
    movie: MovieEntity,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(movie.posterEmoji, fontSize = 32.sp)
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(movie.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("${movie.genre} • ${movie.durationMinutes} phút", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⭐", fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text("${movie.rating} / 10", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(onClick = onClick) {
                Text("Đặt vé")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SeatSelectionDialog(
    movie: MovieEntity,
    uiState: CinemaBookingUiState,
    currencyFormat: NumberFormat,
    onCinemaSelected: (com.mebanking.app.data.local.entity.lifestyle.CinemaEntity) -> Unit,
    onShowtimeSelected: (String) -> Unit,
    onSeatToggled: (String) -> Unit,
    onAccountSelected: (com.mebanking.app.domain.model.Account) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val rows = listOf("A", "B", "C", "D", "E")
    val cols = (1..8).toList()
    val cinema = uiState.selectedCinema
    val pricePerSeat = cinema?.pricePerSeat ?: 110_000L
    val totalAmount = pricePerSeat * uiState.selectedSeats.size

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn ghế — ${movie.title}") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Cinema picker
                if (uiState.cinemas.isNotEmpty()) {
                    var cinemaExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = cinemaExpanded,
                        onExpandedChange = { cinemaExpanded = it },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = cinema?.name ?: "Chọn rạp chiếu",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Cụm rạp") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = cinemaExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                        )
                        ExposedDropdownMenu(
                            expanded = cinemaExpanded,
                            onDismissRequest = { cinemaExpanded = false },
                        ) {
                            uiState.cinemas.forEach { cin ->
                                DropdownMenuItem(
                                    text = { Text(cin.name) },
                                    onClick = {
                                        onCinemaSelected(cin)
                                        cinemaExpanded = false
                                    },
                                )
                            }
                        }
                    }
                }

                // Showtimes
                cinema?.showtimes?.split(",")?.let { times ->
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(times.map { it.trim() }) { time ->
                            FilterChip(
                                selected = uiState.selectedShowtime == time,
                                onClick = { onShowtimeSelected(time) },
                                label = { Text(time) },
                            )
                        }
                    }
                }

                // Screen curvature banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(14.dp)
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("MÀN HÌNH CHIẾU", color = MaterialTheme.colorScheme.onPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(4.dp))

                // Interactive 5x8 Seat Grid
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    rows.forEach { rowLetter ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            cols.forEach { colNum ->
                                val seatId = "$rowLetter$colNum"
                                val isBooked = seatId in uiState.bookedSeats
                                val isSelected = seatId in uiState.selectedSeats

                                val bgColor = when {
                                    isBooked -> Color.Gray.copy(alpha = 0.4f)
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                val textColor = when {
                                    isBooked -> Color.DarkGray
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }

                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(bgColor)
                                        .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                        .clickable(enabled = !isBooked) { onSeatToggled(seatId) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (isBooked) "✕" else seatId,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textColor,
                                    )
                                }
                            }
                        }
                    }
                }

                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    LegendItem(color = MaterialTheme.colorScheme.surfaceVariant, label = "Trống")
                    LegendItem(color = MaterialTheme.colorScheme.primary, label = "Đang chọn")
                    LegendItem(color = Color.Gray.copy(alpha = 0.4f), label = "Đã bán")
                }

                // Account picker
                if (uiState.accounts.isNotEmpty()) {
                    var accExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = accExpanded,
                        onExpandedChange = { accExpanded = it },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedTextField(
                            value = uiState.selectedAccount?.let { "${it.accountNumber} (${currencyFormat.format(it.balance)} VND)" } ?: "Chọn tài khoản",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tài khoản thanh toán") },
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
                    text = "Ghế: ${if (uiState.selectedSeats.isEmpty()) "Chưa chọn" else uiState.selectedSeats.joinToString(", ")} | Tổng: ${currencyFormat.format(totalAmount)} VND",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !uiState.isLoading && uiState.selectedAccount != null && uiState.selectedSeats.isNotEmpty(),
            ) {
                if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp)) else Text("Xác nhận & Thanh toán")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        },
    )
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
