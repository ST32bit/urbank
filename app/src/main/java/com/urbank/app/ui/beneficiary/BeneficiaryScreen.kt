package com.urbank.app.ui.beneficiary

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.urbank.app.UrBankApplication
import com.urbank.app.domain.model.Beneficiary
import com.urbank.app.ui.theme.ChampagneMetallicEnd
import com.urbank.app.ui.theme.ChampagneMetallicStart
import com.urbank.app.ui.theme.ChampagneRose
import com.urbank.app.ui.theme.CosmicActionGradient
import com.urbank.app.ui.theme.CosmicBorderSubtle
import com.urbank.app.ui.theme.CosmicCardElevated
import com.urbank.app.ui.theme.CosmicCardSolid
import com.urbank.app.ui.theme.CosmicCardSurface
import com.urbank.app.ui.theme.CosmicControlBg
import com.urbank.app.ui.theme.CosmicNebulaBackground
import com.urbank.app.ui.theme.CosmicTopBar
import com.urbank.app.ui.theme.IceMist
import com.urbank.app.ui.theme.PlatinumIce
import com.urbank.app.ui.theme.SapphireGlow
import com.urbank.app.ui.theme.TextOnChampagne
import com.urbank.app.ui.theme.TextPrimaryDark
import com.urbank.app.ui.theme.TextSecondaryDark
import com.urbank.app.ui.theme.cosmicOutlinedTextFieldColors
import com.urbank.app.ui.theme.rememberIsDarkTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BeneficiaryScreen(
    onBack: () -> Unit,
    onNavigateToTransfer: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BeneficiaryViewModel = run {
        val app = LocalContext.current.applicationContext as UrBankApplication
        viewModel(factory = app.container.viewModelFactory)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var deletingBeneficiary by remember { mutableStateOf<Beneficiary?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val isDark = rememberIsDarkTheme()

    LaunchedEffect(uiState.successMessage, uiState.errorMessage) {
        uiState.successMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
        }
    }

    val isBackdropBlurred = uiState.editingBeneficiary != null

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (isBackdropBlurred) Modifier.blur(8.dp) else Modifier),
    ) {
        if (isDark) {
            CosmicNebulaBackground()
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF1F5F9),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                if (isDark) {
                    CosmicTopBar(
                        title = "Danh bạ thụ hưởng",
                        subtitle = "${uiState.allBeneficiaries.size} người nhận đã lưu",
                        onBack = onBack,
                        actions = {
                            Surface(
                                onClick = viewModel::openAddDialog,
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(ChampagneMetallicStart, ChampagneMetallicEnd),
                                            ),
                                        )
                                        .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = null,
                                        tint = TextOnChampagne,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Thêm mới",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextOnChampagne,
                                    )
                                }
                            }
                        },
                    )
                } else {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White,
                            titleContentColor = Color(0xFF0F172A),
                        ),
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Danh bạ thụ hưởng",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                )
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFE2E8F0),
                                ) {
                                    Text(
                                        text = "${uiState.allBeneficiaries.size}",
                                        color = Color(0xFF334155),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            IconButton(onClick = onBack) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Quay lại",
                                    tint = Color(0xFF0F172A),
                                )
                            }
                        },
                        actions = {
                            Surface(
                                onClick = viewModel::openAddDialog,
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF1E3A8A),
                                modifier = Modifier.padding(end = 12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "Thêm mới",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                    )
                                }
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    },
                    placeholder = {
                        Text(
                            text = "Tìm tên, biệt danh, số tài khoản...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Xóa tìm kiếm",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                )

                when {
                    uiState.isLoading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary)
                        }
                    }

                    uiState.filteredBeneficiaries.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDark) CosmicControlBg
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                        )
                                        .border(
                                            0.8.dp,
                                            if (isDark) CosmicBorderSubtle
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                            CircleShape,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Contacts,
                                        contentDescription = null,
                                        tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(32.dp),
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = if (uiState.searchQuery.isNotBlank()) "Không tìm thấy người nhận nào phù hợp" else "Chưa có người nhận nào trong danh bạ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(16.dp))
                                if (isDark) {
                                    Surface(
                                        onClick = viewModel::openAddDialog,
                                        shape = RoundedCornerShape(14.dp),
                                        color = Color.Transparent,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(CosmicActionGradient)
                                                .padding(horizontal = 18.dp, vertical = 12.dp),
                                        ) {
                                            Text("+ Thêm người thụ hưởng đầu tiên", color = Color.White, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                } else {
                                    Button(onClick = viewModel::openAddDialog) {
                                        Text("+ Thêm người thụ hưởng đầu tiên")
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(uiState.filteredBeneficiaries, key = { it.id }) { beneficiary ->
                                BeneficiaryCard(
                                    beneficiary = beneficiary,
                                    isDark = isDark,
                                    onTransferClick = { onNavigateToTransfer(beneficiary.accountNumber) },
                                    onCopyAccount = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        val clip = ClipData.newPlainText("Account Number", beneficiary.accountNumber)
                                        clipboard.setPrimaryClip(clip)
                                        Toast.makeText(context, "Đã sao chép STK: ${beneficiary.accountNumber}", Toast.LENGTH_SHORT).show()
                                    },
                                    onEditNickname = { viewModel.openEditNicknameDialog(beneficiary) },
                                    onToggleFavorite = { viewModel.toggleFavorite(beneficiary.id) },
                                    onDelete = { deletingBeneficiary = beneficiary },
                                )
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showAddDialog) {
            var accNum by remember { mutableStateOf("") }
            var name by remember { mutableStateOf("") }
            var nick by remember { mutableStateOf("") }
            var bank by remember { mutableStateOf("UrBank Nội bộ") }
            var formError by remember { mutableStateOf<String?>(null) }
            val bankOptions = listOf("UrBank Nội bộ", "Vietcombank", "Techcombank", "MBBank", "BIDV", "VietinBank")

            AlertDialog(
                onDismissRequest = viewModel::dismissAddDialog,
                containerColor = if (isDark) CosmicCardSolid else MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(24.dp),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDark) CosmicControlBg
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                )
                                .border(
                                    0.8.dp,
                                    if (isDark) CosmicBorderSubtle
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PersonAdd,
                                contentDescription = null,
                                tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = "Thêm người thụ hưởng",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = accNum,
                            onValueChange = { accNum = it },
                            label = { Text("Số tài khoản *") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.CreditCard,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Tên người nhận *") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = nick,
                            onValueChange = { nick = it },
                            label = { Text("Biệt danh gợi nhớ") },
                            placeholder = { Text("Ví dụ: Bạn thân, Tiền nhà...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = null,
                                    tint = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Ngân hàng thụ hưởng",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            bankOptions.chunked(3).forEach { rowBanks ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    rowBanks.forEach { b ->
                                        val isSelected = bank == b
                                        Surface(
                                            onClick = { bank = b },
                                            shape = RoundedCornerShape(50),
                                            color = when {
                                                isDark && isSelected -> ChampagneRose.copy(alpha = 0.18f)
                                                isDark -> CosmicControlBg
                                                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                            },
                                            border = BorderStroke(
                                                width = if (isSelected) 1.dp else 0.7.dp,
                                                color = when {
                                                    isDark && isSelected -> ChampagneRose
                                                    isDark -> CosmicBorderSubtle
                                                    isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                },
                                            ),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text(
                                                text = b.replace(" Nội bộ", ""),
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                                color = when {
                                                    isDark && isSelected -> ChampagneRose
                                                    isDark -> TextSecondaryDark
                                                    isSelected -> MaterialTheme.colorScheme.primary
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                },
                                                maxLines = 1,
                                                softWrap = false,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (formError != null) {
                            Text(formError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                confirmButton = {
                    if (isDark) {
                        Surface(
                            onClick = {
                                if (accNum.isBlank() || name.isBlank()) {
                                    formError = "Vui lòng nhập số tài khoản và tên người nhận"
                                } else {
                                    viewModel.addBeneficiary(accNum, name, nick, bank)
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(ChampagneMetallicStart, ChampagneMetallicEnd)))
                                    .padding(horizontal = 18.dp, vertical = 9.dp),
                            ) {
                                Text("Lưu danh bạ", color = TextOnChampagne, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                if (accNum.isBlank() || name.isBlank()) {
                                    formError = "Vui lòng nhập số tài khoản và tên người nhận"
                                } else {
                                    viewModel.addBeneficiary(accNum, name, nick, bank)
                                }
                            },
                            shape = RoundedCornerShape(50),
                        ) {
                            Text("Lưu danh bạ", fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = viewModel::dismissAddDialog) {
                        Text("Hủy", color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.primary)
                    }
                },
            )
        }

        deletingBeneficiary?.let { target ->
            AlertDialog(
                onDismissRequest = { deletingBeneficiary = null },
                containerColor = if (isDark) CosmicCardSolid else MaterialTheme.colorScheme.surface,
                title = { Text("Xóa người thụ hưởng?", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "Bạn có chắc chắn muốn xóa ${target.nickname} (${target.accountNumber}) khỏi danh bạ?",
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteBeneficiary(target.id)
                            deletingBeneficiary = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    ) {
                        Text("Xóa")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { deletingBeneficiary = null }) {
                        Text("Hủy")
                    }
                },
            )
        }

        uiState.editingBeneficiary?.let { beneficiary ->
            var newNick by remember(beneficiary.id) { mutableStateOf(beneficiary.nickname) }
            var editAccNum by remember(beneficiary.id) { mutableStateOf(beneficiary.accountNumber) }
            var editRecipientName by remember(beneficiary.id) { mutableStateOf(beneficiary.recipientName) }
            var editBank by remember(beneficiary.id) { mutableStateOf(beneficiary.bankName) }
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            val focusRequester = remember { FocusRequester() }

            LaunchedEffect(beneficiary.id) {
                focusRequester.requestFocus()
            }

            ModalBottomSheet(
                onDismissRequest = viewModel::dismissEditNicknameDialog,
                sheetState = sheetState,
                containerColor = if (isDark) CosmicCardSolid else Color.White,
                scrimColor = Color(0xFF0F172A).copy(alpha = if (isDark) 0.56f else 0.32f),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 6.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color(0xFF475569) else Color(0xFFCBD5E1)),
                    )
                },
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .padding(top = 8.dp, bottom = 28.dp),
                ) {
                    Text(
                        text = "Cập nhật người thụ hưởng",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                    )

                    Spacer(Modifier.height(10.dp))

                    val editFieldColors = if (isDark) {
                        cosmicOutlinedTextFieldColors()
                    } else {
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1E3A8A),
                            unfocusedBorderColor = Color(0xFFCBD5E1),
                            focusedLabelColor = Color(0xFF1E3A8A),
                            unfocusedLabelColor = Color(0xFF64748B),
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            cursorColor = Color(0xFF1E3A8A),
                        )
                    }

                    OutlinedTextField(
                        value = editAccNum,
                        onValueChange = { editAccNum = it.filter(Char::isDigit).take(20) },
                        label = { Text("Số tài khoản", fontSize = 12.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = editFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editRecipientName,
                        onValueChange = { editRecipientName = it },
                        label = { Text("Tên người nhận", fontSize = 12.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = editFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = newNick,
                        onValueChange = { newNick = it },
                        label = { Text("Biệt danh gợi nhớ", fontSize = 12.5.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = {
                            if (newNick.isNotEmpty()) {
                                IconButton(
                                    onClick = { newNick = "" },
                                    modifier = Modifier.size(28.dp),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (isDark) CosmicControlBg else Color(0xFFE2E8F0)),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Xóa nhanh",
                                            tint = if (isDark) TextSecondaryDark else Color(0xFF475569),
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        },
                        colors = if (isDark) {
                            cosmicOutlinedTextFieldColors()
                        } else {
                            OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF1E3A8A),
                                unfocusedBorderColor = Color(0xFFCBD5E1),
                                focusedLabelColor = Color(0xFF1E3A8A),
                                unfocusedLabelColor = Color(0xFF64748B),
                                focusedTextColor = Color(0xFF0F172A),
                                unfocusedTextColor = Color(0xFF0F172A),
                                cursorColor = Color(0xFF1E3A8A),
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )

                    Spacer(Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = viewModel::dismissEditNicknameDialog,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = "Hủy",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isDark) TextSecondaryDark else Color(0xFF64748B),
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        if (isDark) {
                            Surface(
                                onClick = {
                                    viewModel.updateBeneficiary(
                                        id = beneficiary.id,
                                        accountNumber = editAccNum,
                                        recipientName = editRecipientName,
                                        nickname = newNick,
                                        bankName = editBank,
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(CosmicActionGradient)
                                        .padding(horizontal = 24.dp, vertical = 12.dp),
                                ) {
                                    Text(
                                        text = "Cập nhật",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        } else {
                            Button(
                                onClick = {
                                    viewModel.updateBeneficiary(
                                        id = beneficiary.id,
                                        accountNumber = editAccNum,
                                        recipientName = editRecipientName,
                                        nickname = newNick,
                                        bankName = editBank,
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF1E3A8A),
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                                modifier = Modifier.shadow(
                                    elevation = 8.dp,
                                    shape = RoundedCornerShape(50),
                                    ambientColor = Color(0xFF1E3A8A).copy(alpha = 0.28f),
                                    spotColor = Color(0xFF1E3A8A).copy(alpha = 0.28f),
                                ),
                            ) {
                                Text(
                                    text = "Cập nhật",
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
    }
}

@Composable
private fun BeneficiaryCard(
    beneficiary: Beneficiary,
    isDark: Boolean,
    onTransferClick: () -> Unit,
    onCopyAccount: () -> Unit,
    onEditNickname: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
) {
    val initial = beneficiary.recipientName.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?"

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDark) CosmicCardSurface else MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(
            if (isDark) 1.dp else 0.8.dp,
            if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = if (isDark) {
                                        listOf(CosmicCardElevated, CosmicControlBg)
                                    } else {
                                        listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE))
                                    },
                                ),
                            )
                            .border(
                                1.dp,
                                if (isDark) SapphireGlow.copy(alpha = 0.34f) else Color(0xFF93C5FD).copy(alpha = 0.7f),
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = initial,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) PlatinumIce else Color(0xFF1E3A8A),
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = beneficiary.nickname,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isDark) ChampagneRose.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                border = BorderStroke(
                                    0.6.dp,
                                    if (isDark) CosmicBorderSubtle else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                ),
                            ) {
                                Text(
                                    text = beneficiary.bankName.replace(" Nội bộ", ""),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                )
                            }
                            Text(
                                text = beneficiary.recipientName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = if (beneficiary.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Yêu thích",
                            tint = if (beneficiary.isFavorite) {
                                Color(0xFFF59E0B)
                            } else {
                                if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    IconButton(onClick = onEditNickname, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Chỉnh sửa",
                            tint = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Xóa",
                            tint = if (isDark) TextSecondaryDark else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) CosmicControlBg else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.clickable(onClick = onCopyAccount),
                ) {
                    Text(
                        text = beneficiary.accountNumber,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = if (isDark) TextPrimaryDark else MaterialTheme.colorScheme.onSurface,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Sao chép số tài khoản",
                        tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp),
                    )
                }

                Surface(
                    onClick = onTransferClick,
                    shape = RoundedCornerShape(50),
                    color = if (isDark) ChampagneRose.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) ChampagneRose.copy(alpha = 0.45f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "Chuyển tiền",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) ChampagneRose else MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}
