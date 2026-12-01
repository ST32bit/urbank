package com.mebanking.app.ui.chatbot

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mebanking.app.MEbankingApplication
import com.mebanking.app.domain.model.ActionChip
import com.mebanking.app.ui.theme.CosmicActionBlue
import com.mebanking.app.ui.theme.CosmicActionGradient
import com.mebanking.app.ui.theme.CosmicBorderSubtle
import com.mebanking.app.ui.theme.CosmicCardSolid
import com.mebanking.app.ui.theme.CosmicCardSurface
import com.mebanking.app.ui.theme.CosmicControlBg
import com.mebanking.app.ui.theme.CosmicNavBarSurface
import com.mebanking.app.ui.theme.CosmicNebulaBackground
import com.mebanking.app.ui.theme.IceMist
import com.mebanking.app.ui.theme.MEbankingTheme
import com.mebanking.app.ui.theme.NebulaSapphire
import com.mebanking.app.ui.theme.PlatinumIce
import com.mebanking.app.ui.theme.SapphireGlow
import com.mebanking.app.ui.theme.StellarCyan
import com.mebanking.app.ui.theme.TextPrimaryDark
import com.mebanking.app.ui.theme.TextSecondaryDark
import com.mebanking.app.ui.theme.cosmicOutlinedTextFieldColors
import com.mebanking.app.ui.theme.rememberIsDarkTheme

@Composable
fun ChatbotScreen(
    onBack: () -> Unit,
    onNavigateToTarget: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ChatbotViewModel = viewModel(
        factory = (LocalContext.current.applicationContext as MEbankingApplication).container.viewModelFactory,
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ChatbotContent(
        uiState = uiState,
        onBack = onBack,
        onSend = viewModel::send,
        onNavigateToTarget = onNavigateToTarget,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotContent(
    uiState: ChatbotUiState,
    onBack: () -> Unit,
    onSend: (String) -> Unit,
    onNavigateToTarget: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val isDark = rememberIsDarkTheme()
    val primaryInk = if (isDark) TextPrimaryDark else Color(0xFF0F172A)
    val secondaryInk = if (isDark) TextSecondaryDark else Color(0xFF64748B)
    val accentBlue = if (isDark) StellarCyan else CosmicActionBlue

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.lastIndex)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (isDark) {
            CosmicNebulaBackground(modifier = Modifier.fillMaxSize())
        }
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDark) Color.Transparent else Color(0xFFF1F5F9),
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = if (isDark) CosmicCardSolid else Color.White,
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) CosmicControlBg else CosmicActionBlue)
                                    .border(
                                        width = 1.dp,
                                        color = if (isDark) SapphireGlow.copy(alpha = 0.35f) else Color.Transparent,
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.Rounded.SmartToy,
                                    contentDescription = "ME-Assistant AI",
                                    tint = if (isDark) IceMist else Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column {
                                Text(
                                    text = "ME-Assistant AI",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = primaryInk,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10B981)),
                                    )
                                    Text(
                                        text = "Trợ lý tài chính 24/7",
                                        fontSize = 11.sp,
                                        color = secondaryInk,
                                    )
                                }
                            }
                        }
                    },
                    navigationIcon = {
                        TextButton(onClick = onBack) {
                            Text("‹ Quay lại", fontWeight = FontWeight.SemiBold, color = accentBlue)
                        }
                    },
                )
            },
            bottomBar = {
                Surface(
                    color = if (isDark) CosmicNavBarSurface else Color.White,
                    tonalElevation = if (isDark) 0.dp else 4.dp,
                    shadowElevation = if (isDark) 0.dp else 6.dp,
                    border = if (isDark) BorderStroke(0.8.dp, CosmicBorderSubtle) else null,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SUGGESTIONS) { suggestion ->
                                AssistChip(
                                    onClick = {
                                        input = ""
                                        onSend(suggestion)
                                    },
                                    label = {
                                        Text(
                                            text = suggestion,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                        )
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (isDark) CosmicControlBg else CosmicActionBlue.copy(alpha = 0.08f),
                                        labelColor = if (isDark) PlatinumIce else CosmicActionBlue,
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDark) SapphireGlow.copy(alpha = 0.28f) else CosmicActionBlue.copy(alpha = 0.22f),
                                    ),
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = input,
                                onValueChange = { input = it },
                                placeholder = { Text("Hỏi ME-Assistant về số dư, hóa đơn, chuyển tiền…", fontSize = 13.sp) },
                                maxLines = 3,
                                enabled = !uiState.isSending,
                                shape = RoundedCornerShape(24.dp),
                                colors = if (isDark) cosmicOutlinedTextFieldColors() else OutlinedTextFieldDefaults.colors(),
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = {
                                    if (input.isNotBlank()) {
                                        onSend(input)
                                        input = ""
                                    }
                                },
                                enabled = input.isNotBlank() && !uiState.isSending,
                                shape = RoundedCornerShape(24.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) NebulaSapphire else CosmicActionBlue,
                                    contentColor = Color.White,
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Gửi",
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Gửi", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(uiState.messages, key = { it.id }) { message ->
                    ChatBubble(
                        message = message,
                        onNavigateToTarget = onNavigateToTarget,
                    )
                }
                if (uiState.isSending) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isDark) CosmicCardSurface else Color.White,
                            border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = accentBlue,
                                )
                                Text(
                                    text = "ME-AI đang trả lời…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = secondaryInk,
                                )
                            }
                        }
                    }
                }
                if (uiState.errorMessage != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    onNavigateToTarget: (String) -> Unit,
) {
    val isDark = rememberIsDarkTheme()
    val bubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (message.fromUser) 18.dp else 4.dp,
        bottomEnd = if (message.fromUser) 4.dp else 18.dp,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start,
    ) {
        if (message.fromUser) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .clip(bubbleShape)
                    .background(
                        if (isDark) {
                            CosmicActionGradient
                        } else {
                            Brush.linearGradient(listOf(CosmicActionBlue, Color(0xFF1D4ED8)))
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Column {
                    Text(
                        text = "Bạn",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) IceMist else Color(0xFFBFDBFE),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                    )
                }
            }
        } else {
            Surface(
                shape = bubbleShape,
                color = if (isDark) CosmicCardSurface else Color.White,
                border = BorderStroke(1.dp, if (isDark) CosmicBorderSubtle else Color(0xFFE2E8F0)),
                shadowElevation = if (isDark) 0.dp else 1.dp,
                modifier = Modifier.fillMaxWidth(0.88f),
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = if (isDark) StellarCyan else CosmicActionBlue,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "ME-Assistant AI",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) StellarCyan else CosmicActionBlue,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = message.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isDark) TextPrimaryDark else Color(0xFF0F172A),
                    )
                    if (message.chips.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(message.chips) { chip ->
                                AssistChip(
                                    onClick = { onNavigateToTarget(chip.targetScreen) },
                                    label = {
                                        Text(
                                            text = "${chip.label} →",
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                        )
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = if (isDark) CosmicControlBg else CosmicActionBlue.copy(alpha = 0.10f),
                                        labelColor = if (isDark) IceMist else CosmicActionBlue,
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDark) SapphireGlow.copy(alpha = 0.35f) else CosmicActionBlue.copy(alpha = 0.25f),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val SUGGESTIONS = listOf(
    "Kiểm tra số dư",
    "Chuyển tiền",
    "Thanh toán hóa đơn",
    "Tìm ATM gần nhất",
)

@Preview(showBackground = true)
@Composable
private fun ChatbotPreview() {
    MEbankingTheme {
        ChatbotContent(
            uiState = ChatbotUiState(
                messages = listOf(
                    ChatMessage(0, false, "Xin chào! Tôi là trợ lý ảo M.Ebanking."),
                    ChatMessage(1, true, "Chuyển tiền"),
                    ChatMessage(
                        2,
                        false,
                        "Bạn muốn chuyển tiền đến tài khoản nội bộ hay liên ngân hàng?",
                        listOf(ActionChip("Chuyển tiền", "transfer")),
                    ),
                ),
            ),
            onBack = {},
            onSend = {},
            onNavigateToTarget = {},
        )
    }
}
