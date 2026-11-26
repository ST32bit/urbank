package com.mebanking.app.ui.lifestyle.cinema

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.R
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
                title = {
                    Column {
                        Text("Đặt Vé Xem Phim", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = "Chọn rạp · Chọn ghế trực quan",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Quay lại",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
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
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.ConfirmationNumber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                },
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
    val posterRes = remember(movie.title) {
        when {
            movie.title.contains("Interstellar", ignoreCase = true) -> R.drawable.poster_interstellar
            movie.title.contains("Avengers", ignoreCase = true) -> R.drawable.poster_avengers
            movie.title.contains("Dune", ignoreCase = true) -> R.drawable.poster_dune
            movie.title.contains("Mai", ignoreCase = true) -> R.drawable.poster_mai
            else -> null
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(98.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF92400E), Color(0xFF311B4F)),
                        ),
                    )
                    .border(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (posterRes != null) {
                    Image(
                        painter = painterResource(id = posterRes),
                        contentDescription = movie.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Movie,
                        contentDescription = movie.title,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = movie.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${movie.genre} · ${movie.durationMinutes} phút",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "${movie.rating} / 10",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color(0xFFFDE68A),
                    )
                }

                Spacer(Modifier.height(2.dp))

                Surface(
                    onClick = onClick,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Đặt vé",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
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
