package com.mebanking.app.ui.lifestyle.shop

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.PhoneIphone
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
                title = {
                    Column {
                        Text("ME-Shop Công Nghệ", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(
                            text = "Chính hãng VN/A · Trả góp 0%",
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
                actions = {
                    Surface(
                        onClick = viewModel::openCart,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.padding(end = 12.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingCart,
                                contentDescription = "Giỏ hàng",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                            if (uiState.totalItemCount > 0) {
                                Text(
                                    text = "${uiState.totalItemCount}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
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
                        val isSelected = uiState.selectedCategory == cat
                        Surface(
                            onClick = { viewModel.onCategorySelected(cat) },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = if (isSelected) 1.dp else 0.8.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f),
                            ),
                        ) {
                            Text(
                                text = cat,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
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
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.ShoppingBag,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp),
                    )
                },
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
    val (productIcon, accentColor) = remember(product.category, product.name) {
        when {
            product.category.equals("Audio", ignoreCase = true) ||
                product.name.contains("WH-", ignoreCase = true) ||
                product.name.contains("AirPods", ignoreCase = true) ->
                Icons.Rounded.Headphones to Color(0xFFA855F7)
            product.category.equals("Tablet", ignoreCase = true) ||
                product.name.contains("iPad", ignoreCase = true) ->
                Icons.Rounded.TabletMac to Color(0xFF06B6D4)
            product.category.equals("Laptop", ignoreCase = true) ||
                product.name.contains("MacBook", ignoreCase = true) ->
                Icons.Rounded.LaptopMac to Color(0xFF3B82F6)
            product.category.equals("Smartphone", ignoreCase = true) ||
                product.name.contains("iPhone", ignoreCase = true) ||
                product.name.contains("Galaxy", ignoreCase = true) ->
                Icons.Rounded.PhoneIphone to Color(0xFF6366F1)
            else -> Icons.Rounded.Devices to Color(0xFFF59E0B)
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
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
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.22f),
                                accentColor.copy(alpha = 0.08f),
                            ),
                        ),
                    )
                    .border(0.8.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = productIcon,
                    contentDescription = product.category,
                    tint = accentColor,
                    modifier = Modifier.size(34.dp),
                )
            }

            Spacer(Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.14f),
                    ) {
                        Text(
                            text = product.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = "Chính hãng VN/A",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Text(
                    text = product.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = product.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp,
                )

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${currencyFormat.format(product.price)} ₫",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF34D399),
                    )

                    Surface(
                        onClick = onAddToCart,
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
                                imageVector = Icons.Rounded.AddShoppingCart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (quantityInCart > 0) "+1 ($quantityInCart)" else "Mua",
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
                        IconButton(onClick = { onUpdateQuantity(prod.id, -1) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Giảm", modifier = Modifier.size(18.dp))
                        }
                        Text("$qty", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp))
                        IconButton(onClick = { onUpdateQuantity(prod.id, 1) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Tăng", modifier = Modifier.size(18.dp))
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
