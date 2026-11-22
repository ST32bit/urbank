package com.mebanking.app.ui.lifestyle.shop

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mebanking.app.data.local.entity.lifestyle.ProductEntity
import java.text.NumberFormat
import java.util.Locale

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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("ME-Shop Công Nghệ") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) { Text("‹ Quay lại") }
                },
                actions = {
                    TextButton(onClick = viewModel::openCart) {
                        Text("🛒 ${if (uiState.totalItemCount > 0) "(${uiState.totalItemCount})" else ""}")
                    }
                },
            )
        },
        bottomBar = {
            if (uiState.totalItemCount > 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Giỏ hàng (${uiState.totalItemCount} sản phẩm)", style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${currencyFormat.format(uiState.totalCartAmount)} VND",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Button(onClick = viewModel::openCart) {
                            Text("Xem giỏ hàng")
                        }
                    }
                }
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
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = uiState.selectedCategory == cat,
                            onClick = { viewModel.onCategorySelected(cat) },
                            label = { Text(cat) },
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Sản phẩm công nghệ chính hãng (${uiState.products.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (uiState.isLoading && uiState.products.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else {
                items(uiState.products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        currencyFormat = currencyFormat,
                        quantityInCart = uiState.cartItems[product.id]?.second ?: 0,
                        onAddToCart = { viewModel.addToCart(product) },
                    )
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }

        // Cart Bottom Sheet
        if (uiState.isCartOpen) {
            ModalBottomSheet(
                onDismissRequest = viewModel::closeCart,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            ) {
                CartSheetContent(
                    uiState = uiState,
                    currencyFormat = currencyFormat,
                    onUpdateQuantity = viewModel::updateQuantity,
                    onAddressChanged = viewModel::onAddressChanged,
                    onPhoneChanged = viewModel::onPhoneChanged,
                    onAccountSelected = viewModel::onAccountSelected,
                    onCheckout = viewModel::checkout,
                    onClose = viewModel::closeCart,
                )
            }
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

        // Success Order Dialog
        uiState.successOrder?.let { order ->
            AlertDialog(
                onDismissRequest = viewModel::dismissSuccess,
                icon = { Text("🛍️", fontSize = 40.sp) },
                title = { Text("Đặt hàng thành công!") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Mã đơn hàng: ${order.orderCode}", fontWeight = FontWeight.Bold)
                        Text("Số lượng món: ${order.itemCount} sản phẩm")
                        Text("Tổng thanh toán: ${currencyFormat.format(order.totalAmount)} VND", fontWeight = FontWeight.SemiBold)
                        Text("Địa chỉ giao: ${order.shippingAddress}")
                        Text("SĐT liên hệ: ${order.contactPhone}")
                        Text("Trạng thái: ĐANG XỬ LÝ ĐƠN HÀNG", color = MaterialTheme.colorScheme.primary)
                        Text("Đơn hàng đã được thanh toán trực tiếp qua tài khoản MEbanking.")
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
private fun ProductCard(
    product: ProductEntity,
    currencyFormat: NumberFormat,
    quantityInCart: Int,
    onAddToCart: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(product.emoji, fontSize = 32.sp)
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(product.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(product.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = "${currencyFormat.format(product.price)} VND",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(Modifier.width(8.dp))

            Button(onClick = onAddToCart) {
                if (quantityInCart > 0) {
                    Text("+1 ($quantityInCart)")
                } else {
                    Text("Mua")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartSheetContent(
    uiState: ShopUiState,
    currencyFormat: NumberFormat,
    onUpdateQuantity: (Long, Int) -> Unit,
    onAddressChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onAccountSelected: (com.mebanking.app.domain.model.Account) -> Unit,
    onCheckout: () -> Unit,
    onClose: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Giỏ hàng của bạn", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onClose) { Text("Đóng") }
            }
        }

        if (uiState.cartItems.isEmpty()) {
            item {
                Text(
                    "Giỏ hàng đang trống. Hãy chọn thêm sản phẩm nhé!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            }
        } else {
            items(uiState.cartItems.values.toList(), key = { it.first.id }) { (prod, qty) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(prod.name, fontWeight = FontWeight.SemiBold)
                        Text("${currencyFormat.format(prod.price)} VND", style = MaterialTheme.typography.bodySmall)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { onUpdateQuantity(prod.id, -1) }) {
                            Text("➖")
                        }
                        Text("$qty", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                        TextButton(onClick = { onUpdateQuantity(prod.id, 1) }) {
                            Text("➕")
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.shippingAddress,
                    onValueChange = onAddressChanged,
                    label = { Text("Địa chỉ giao hàng") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                OutlinedTextField(
                    value = uiState.contactPhone,
                    onValueChange = onPhoneChanged,
                    label = { Text("Số điện thoại nhận hàng") },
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
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tổng thanh toán:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "${currencyFormat.format(uiState.totalCartAmount)} VND",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            item {
                Button(
                    onClick = onCheckout,
                    enabled = !uiState.isLoading && uiState.selectedAccount != null && uiState.totalItemCount > 0,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (uiState.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp)) else Text("Thanh toán 1-chạm MEbanking")
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
