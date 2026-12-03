package com.urbank.app.ui.lifestyle.cinema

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
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.urbank.app.R
import com.urbank.app.data.local.entity.lifestyle.MovieEntity
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.rememberIsDarkTheme
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CinemaBookingScreen(
    viewModel: CinemaBookingViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onGoHome: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormat = remember { NumberFormat.getNumberInstance(Locale.GERMANY) }
    val isDark = rememberIsDarkTheme()

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF8FAFC),
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Đặt Vé Xem Phim",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (isDark) Color.White else Color(0xFF0F172A),
                            )
                            Text(
                                text = "Chọn rạp · Chọn ghế trực quan",
                                fontSize = 11.5.sp,
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Quay lại",
                                tint = if (isDark) Color.White else Color(0xFF0F172A),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDark) Color.Transparent else Color.White,
                    ),
                )
            },
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Phim đang chiếu rạp",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) Color.White else Color(0xFF0F172A),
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
                            isDark = isDark,
                            onClick = { viewModel.onMovieSelected(movie) },
                        )
                    }
                }

                if (uiState.bookingHistory.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Vé xem phim đã đặt (${uiState.bookingHistory.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color.White else Color(0xFF0F172A),
                        )
                    }
                    items(uiState.bookingHistory, key = { it.id }) { booking ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF0E1629) else Color.White,
                            ),
                            border = BorderStroke(0.8.dp, if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)),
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
                                        text = "${booking.movieTitle} (${booking.bookingCode})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = if (isDark) Color.White else Color(0xFF0F172A),
                                    )
                                    Text(
                                        text = "${currencyFormat.format(booking.totalAmount)} ₫",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF2563EB),
                                    )
                                }
                                Text(
                                    text = "${booking.cinemaName} • Suất ${booking.showtime} • Ghế ${booking.seats}",
                                    fontSize = 12.sp,
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(32.dp)) }
            }

            uiState.selectedMovie?.let { movie ->
                SeatSelectionDialog(
                    movie = movie,
                    uiState = uiState,
                    currencyFormat = currencyFormat,
                    onCinemaSelected = viewModel::onCinemaSelected,
                    onShowtimeSelected = viewModel::onShowtimeSelected,
                    onSeatToggled = viewModel::toggleSeat,
                    onAccountSelected = viewModel::onAccountSelected,
                    onConfirm = viewModel::requestAuthAndBook,
                    onDismiss = { viewModel.onMovieSelected(null) },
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
                    transactionTitle = "Đặt vé xem phim",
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
                    transactionType = "Đặt vé xem phim",
                    fromAccountNumber = uiState.selectedAccount?.accountNumber.orEmpty(),
                    fromAccountName = "UrBank Customer",
                    toAccountNumber = booking.bookingCode,
                    toAccountName = "${booking.movieTitle} • ${booking.cinemaName}",
                    bankName = "Ur Cinema • E-Ticket",
                    timestamp = System.currentTimeMillis(),
                    note = "${booking.movieTitle} • Suất ${booking.showtime} • Ghế ${booking.seats}",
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
}

@Composable
private fun MovieCard(
    movie: MovieEntity,
    isDark: Boolean,
    onClick: () -> Unit,
) {
    val posterRes = remember(movie.title) {
        when {
            movie.title.contains("Interstellar", ignoreCase = true) -> R.drawable.poster_interstellar
            movie.title.contains("Avengers", ignoreCase = true) -> R.drawable.poster_avengers
            movie.title.contains("Dune", ignoreCase = true) -> R.drawable.poster_dune
            movie.title.contains("Mai", ignoreCase = true) -> R.drawable.poster_mai
            movie.title.contains("Kung Fu", ignoreCase = true) ||
                movie.title.contains("Panda", ignoreCase = true) -> R.drawable.poster_kungfu_panda
            else -> null
        }
    }

    val cardBg = if (isDark) Color(0xFF0E1629) else Color.White
    val cardBorder = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE2E8F0)
    val primaryInk = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryInk = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
    val ctaBg = if (isDark) Color(0xFF2563EB) else Color(0xFF1E3A8A)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(0.6.dp, cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDark) 0.dp else 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(88.dp)
                    .height(128.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDark) Color(0xFF141C2E) else Color(0xFFF1F5F9)),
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
                        tint = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = movie.title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    letterSpacing = (-0.2).sp,
                    color = primaryInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${movie.genre} · ${movie.durationMinutes} phút",
                    fontSize = 12.5.sp,
                    color = secondaryInk,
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
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = primaryInk, fontWeight = FontWeight.Bold)) {
                                append("${movie.rating}")
                            }
                            withStyle(SpanStyle(color = secondaryInk, fontWeight = FontWeight.Normal)) {
                                append(" / 10")
                            }
                        },
                        fontSize = 13.sp,
                    )
                }

                Spacer(Modifier.height(4.dp))

                Surface(
                    onClick = onClick,
                    shape = RoundedCornerShape(10.dp),
                    color = ctaBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ConfirmationNumber,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = "Đặt vé",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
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
    onCinemaSelected: (com.urbank.app.data.local.entity.lifestyle.CinemaEntity) -> Unit,
    onShowtimeSelected: (String) -> Unit,
    onSeatToggled: (String) -> Unit,
    onAccountSelected: (com.urbank.app.domain.model.Account) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val rows = listOf("A", "B", "C", "D", "E")
    val cols = (1..8).toList()
    val cinema = uiState.selectedCinema
    val pricePerSeat = cinema?.pricePerSeat ?: 110_000L
    val totalAmount = pricePerSeat * uiState.selectedSeats.size

    val isDarkDialog = com.urbank.app.ui.theme.rememberIsDarkTheme()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = if (isDarkDialog) com.urbank.app.ui.theme.CosmicCardSolid else Color.White,
        titleContentColor = if (isDarkDialog) Color.White else Color(0xFF0F172A),
        textContentColor = if (isDarkDialog) Color(0xFFCBD5E1) else Color(0xFF475569),
        shape = RoundedCornerShape(22.dp),
        title = { Text("Chọn ghế — ${movie.title}", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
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
                                    if (isBooked) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Đã bán",
                                            tint = textColor,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    } else {
                                        Text(
                                            text = seatId,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = textColor,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    LegendItem(color = MaterialTheme.colorScheme.surfaceVariant, label = "Trống")
                    LegendItem(color = MaterialTheme.colorScheme.primary, label = "Đang chọn")
                    LegendItem(color = Color.Gray.copy(alpha = 0.4f), label = "Đã bán")
                }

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
                uiState.errorMessage?.let { seatErr ->
                    Text(
                        text = seatErr,
                        color = Color(0xFFDC2626),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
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
