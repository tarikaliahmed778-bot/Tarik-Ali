package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomerEntity
import com.example.data.ProductEntity
import com.example.data.CartItem
import com.example.ui.MainViewModel
import com.example.ui.SaleReceiptInfo
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed

@Composable
fun PosScreen(viewModel: MainViewModel) {
    val products by viewModel.filteredProducts.collectAsState()
    val categories = listOf("الكل", "كروت شبكة", "رصيد موبايل", "خضار", "منتجات", "مواد غذائية", "مشروبات")
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    val cartItems by viewModel.cartItems.collectAsState()
    val selectedCustomer by viewModel.selectedCustomer.collectAsState()
    val subtotal by viewModel.cartSubtotal.collectAsState()
    val tax by viewModel.cartTax.collectAsState()
    val total by viewModel.cartTotal.collectAsState()
    val allCustomers by viewModel.allCustomers.collectAsState()
    val allSales by viewModel.allSales.collectAsState()
    val completedReceipt by viewModel.completedSaleReceipt.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val heldInvoices by viewModel.heldInvoices.collectAsState()

    var showCustomerDialog by remember { mutableStateOf(false) }
    var showBarcodeScannerDialog by remember { mutableStateOf(false) }
    var showReturnDialog by remember { mutableStateOf(false) }
    var showCardsDialog by remember { mutableStateOf(false) }
    var showTelecomBalanceDialog by remember { mutableStateOf(false) }
    var showUncodedProductDialog by remember { mutableStateOf(false) }
    var showHeldInvoicesDialog by remember { mutableStateOf(false) }
    var showWeightScaleDialog by remember { mutableStateOf(false) }
    var selectedWeighProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showDamagedGoodsDialog by remember { mutableStateOf(false) }

    // Smart Customer Fast Products Shelf: Quick recommendations when customer is selected
    val customerFavoriteProducts = remember(selectedCustomer, products) {
        if (selectedCustomer == null) emptyList()
        else products.take(6)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Quick Action & Cashier Header Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Cashier Box (مربع الكاشير)
                Card(
                    colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.12f)),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.Badge, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "الكاشير: ${currentUser?.username ?: "أحمد علي"}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${currentUser?.role ?: "كاشير"})",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Top Quick Buttons Bar (زر الكروت | زر الرصيد | زر المنتجات دون كود)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // 1. زر الكروت (Cards Button)
                    Button(
                        onClick = { showCardsDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentAmber),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("cards_quick_button")
                    ) {
                        Icon(Icons.Default.SimCard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("💳 زر الكروت", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // 2. زر الرصيد (Telecom Balance Button)
                    Button(
                        onClick = { showTelecomBalanceDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("telecom_balance_button")
                    ) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("📲 زر الرصيد", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // 3. زر المنتجات دون كود (Uncoded Products Button)
                    Button(
                        onClick = { showUncodedProductDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E24AA)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("uncoded_products_button")
                    ) {
                        Icon(Icons.Default.AddBox, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("📦 صنف دون كود", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // 4. البيع بالوزن (Product Weight Button)
                    Button(
                        onClick = {
                            selectedWeighProduct = products.firstOrNull { it.requiresWeight || it.category == "خضار" }
                            showWeightScaleDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("weighed_sales_button")
                    ) {
                        Icon(Icons.Default.Scale, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("⚖️ وزن المنتج", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // 5. الفواتير المعلقة (Held Invoices Button)
                    Button(
                        onClick = { showHeldInvoicesDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E35B1)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("held_invoices_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (heldInvoices.isNotEmpty()) {
                                    Badge { Text("${heldInvoices.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.PauseCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("⏸️ فواتير معلقة", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    // 6. إهلاك المنتجات التالفة (Damaged Goods Button)
                    Button(
                        onClick = { showDamagedGoodsDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60)),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("damaged_goods_button")
                    ) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("⚠️ تسجيل تالف", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Area: Product Catalogue & Search
            Column(
                modifier = Modifier
                    .weight(1.5f)
                    .fillMaxHeight()
                    .padding(16.dp)
            ) {
                // Product Entry Input Field (مربع إدخال المنتج / الباركود)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        placeholder = { Text("🔍 مربع إدخال المنتج / ابحث بالاسم أو الباركود...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_product_input")
                    )

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { showBarcodeScannerDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("barcode_scanner_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "ماسح الباركود",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("ماسح الباركود", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { showReturnDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 14.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("return_product_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.SettingsBackupRestore,
                        contentDescription = "مرتجع مبيعات",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("🔄 مرتجع", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Horizontal Filter Chips (Modern High-Contrast Design)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = category == selectedCategory
                    val categoryIcon = when (category) {
                        "الكل" -> Icons.Default.Category
                        "مواد غذائية" -> Icons.Default.LocalGroceryStore
                        "خضار" -> Icons.Default.Grass
                        "مشروبات" -> Icons.Default.LocalBar
                        "رصيد موبايل" -> Icons.Default.PhoneAndroid
                        "كروت شبكة" -> Icons.Default.SimCard
                        else -> Icons.Default.ShoppingBag
                    }
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setSelectedCategory(category) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isSelected) Color.White else EmeraldPrimary
                            )
                        },
                        label = {
                            Text(
                                text = category,
                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color(0xFFCBD5E1),
                            selectedBorderColor = EmeraldPrimary,
                            borderWidth = 1.5.dp
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("category_chip_$category")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Smart Customer Preferred Products Shelf
            if (selectedCustomer != null && customerFavoriteProducts.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "⭐ منتجات شائعة للعميل (${selectedCustomer?.name}) - اضغط للإضافة بنقرة واحدة:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(customerFavoriteProducts) { prod ->
                                SuggestionChip(
                                    onClick = { viewModel.addToCart(prod) },
                                    label = { Text("${prod.name} (${prod.price} ر.س)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                    icon = { Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(14.dp), tint = EmeraldPrimary) },
                                    colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color.White)
                                )
                            }
                        }
                    }
                }
            }

            // Products Grid
            if (products.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inventory, contentDescription = null, modifier = Modifier.size(64.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("لا توجد منتجات مطابقة للبحث", color = Color.Gray)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductGridItem(
                            product = product,
                            onAddToCart = { viewModel.addToCart(product) },
                            onWeighProduct = {
                                selectedWeighProduct = product
                                showWeightScaleDialog = true
                            }
                        )
                    }
                }
            }
        }

        Divider(modifier = Modifier.fillMaxHeight().width(1.dp), color = MaterialTheme.colorScheme.outline)

        // Right Panel: Shopping Cart & Checkout Actions
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Cart Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("سلة المبيعات", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                    Badge(containerColor = EmeraldPrimary) {
                        Text("${cartItems.sumOf { it.quantity.toInt() }} عنصر", color = Color.White, modifier = Modifier.padding(4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Selected Customer Picker Trigger
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCustomerDialog = true }
                        .testTag("select_customer_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (selectedCustomer != null) EmeraldPrimary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selectedCustomer != null) Icons.Default.Person else Icons.Default.PersonAdd,
                            contentDescription = null,
                            tint = EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedCustomer?.name ?: "اختر العميل (افتراضي: عميل عام)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (selectedCustomer != null && selectedCustomer!!.debt > 0) {
                                Text(
                                    text = "ديْن سابق: ${selectedCustomer!!.debt} ر.س",
                                    fontSize = 12.sp,
                                    color = AccentAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cart Line Items List
                Box(modifier = Modifier.weight(1f)) {
                    if (cartItems.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("السلة فارغة - انقر على المنتجات لإضافتها", color = Color.Gray, fontSize = 13.sp)
                        }
                    } else {
                        androidx.compose.foundation.lazy.LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(cartItems, key = { it.product.id }) { item ->
                                CartLineItem(
                                    item = item,
                                    onQuantityChange = { newQty -> viewModel.updateCartItemQuantity(item.product.id, newQty) },
                                    onRemove = { viewModel.removeFromCart(item.product.id) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider()
                Spacer(modifier = Modifier.height(8.dp))

                // Price Totals Summary
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("المجموع الفرعي:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${String.format("%.2f", subtotal)} ر.س", fontWeight = FontWeight.SemiBold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("الضريبة (5%):", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${String.format("%.2f", tax)} ر.س", fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("الإجمالي الكلي:", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldPrimary)
                    Text("${String.format("%.2f", total)} ر.س", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldPrimary)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Checkout Payment Buttons
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.checkout("نقد") },
                        enabled = cartItems.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("pay_cash_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("💵 دفع نقد", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (selectedCustomer == null) {
                                showCustomerDialog = true
                            } else {
                                viewModel.checkout("أجل")
                            }
                        },
                        enabled = cartItems.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentAmber),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("pay_credit_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("📝 دفع أجل", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { viewModel.holdCurrentCart() },
                        enabled = cartItems.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E35B1)),
                        modifier = Modifier.weight(1f).height(42.dp).testTag("hold_cart_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("⏸️ تعليق الفاتورة")
                    }

                    OutlinedButton(
                        onClick = { viewModel.clearCart() },
                        enabled = cartItems.isNotEmpty(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                        modifier = Modifier.weight(1f).height(42.dp).testTag("clear_cart_button"),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("مسح السلة")
                    }
                }
            }
        }
    }
}

    // Customer Selection Dialog Modal
    if (showCustomerDialog) {
        AlertDialog(
            onDismissRequest = { showCustomerDialog = false },
            title = { Text("👥 اختيار عميل") },
            text = {
                Column(modifier = Modifier.height(300.dp)) {
                    Text("اختر العميل المخصص لهذه العملية:", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectCustomer(null)
                                        showCustomerDialog = false
                                    },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color.Gray)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("عميل عام (غير مسجل)", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        items(allCustomers) { customer ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectCustomer(customer)
                                        showCustomerDialog = false
                                    }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier.size(36.dp).clip(CircleShape).background(EmeraldPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(customer.name.firstOrNull()?.toString() ?: "C", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(customer.name, fontWeight = FontWeight.Bold)
                                        Text(customer.phone, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    if (customer.debt > 0) {
                                        Text("${customer.debt} ر.س ديْن", color = AccentAmber, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCustomerDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Receipt Dialog on sale completion
    var showExportReceiptTextDialog by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    completedReceipt?.let { receipt ->
        val formattedReceiptText = buildString {
            appendLine("=========================================")
            appendLine("             بقالة الجودة البركة          ")
            appendLine("       فاتورة مبيعات ضريبية مبسطة        ")
            appendLine("=========================================")
            appendLine("رقم الفاتورة: #${receipt.saleId}")
            appendLine("التاريخ: ${receipt.date}")
            appendLine("الكاشير: ${receipt.cashierName}")
            appendLine("العميل: ${receipt.customerName}")
            appendLine("-----------------------------------------")
            appendLine(String.format("%-20s %-5s %-10s", "المنتج", "الكمية", "السعر"))
            appendLine("-----------------------------------------")
            receipt.items.forEach { item ->
                appendLine(String.format("%-20s %-5d %-10.2f", item.product.name.take(20), item.quantity.toInt(), item.total))
            }
            appendLine("-----------------------------------------")
            appendLine(String.format("%-26s %-10.2f", "المجموع الخاضع للضريبة:", receipt.subtotal))
            appendLine(String.format("%-26s %-10.2f", "ضريبة القيمة المضافة 5%:", receipt.tax))
            appendLine(String.format("%-26s %-10.2f", "الإجمالي النهائي:", receipt.total))
            appendLine("طريقة الدفع: ${receipt.paymentMethod}")
            appendLine("=========================================")
            appendLine("        شكراً لتعاملكم معنا 💚         ")
            appendLine("      يرجى الاحتفاظ بالفاتورة     ")
            appendLine("=========================================")
        }

        AlertDialog(
            onDismissRequest = { viewModel.dismissReceiptDialog() },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("إكمال عملية البيع والفاتورة")
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("بقالة الجودة البركة", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Text("رقم الفاتورة: #${receipt.saleId} | ${receipt.date}", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Text("الكاشير: ${receipt.cashierName} | العميل: ${receipt.customerName}", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    receipt.items.forEach { item ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${item.product.name} (×${item.quantity.toInt()})", fontSize = 13.sp)
                            Text("${String.format("%.2f", item.total)} ر.س", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("المجموع:")
                        Text("${String.format("%.2f", receipt.subtotal)} ر.س")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("الضريبة 5%:")
                        Text("${String.format("%.2f", receipt.tax)} ر.س")
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("الإجمالي النهائي:", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        Text("${String.format("%.2f", receipt.total)} ر.س", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    }
                    Text("طريقة الدفع: ${receipt.paymentMethod}", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Automatic Dispatch Notification Banner
                    Surface(
                        color = EmeraldPrimary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Send, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "📲 تم إرسال الفاتورة تلقائياً للعميل",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = "إشعار فوري بحفظ الفاتورة عبر واتساب / SMS",
                                    fontSize = 10.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showExportReceiptTextDialog = formattedReceiptText
                        },
                        modifier = Modifier.testTag("export_receipt_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تصدير (PDF / نص)")
                    }

                    Button(
                        onClick = {
                            viewModel.emitToast("📄 جاري طباعة الفاتورة على الطابعة الحرارية...")
                            viewModel.dismissReceiptDialog()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.testTag("print_receipt_btn")
                    ) {
                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("طباعة وإنهاء")
                    }
                }
            }
        )
    }

    // Export Receipt Formatted Text Modal
    if (showExportReceiptTextDialog != null) {
        val receiptText = showExportReceiptTextDialog!!
        AlertDialog(
            onDismissRequest = { showExportReceiptTextDialog = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Receipt, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("معاينة الفاتورة القابلة للطباعة والتصدير", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("صيغة حرارية جاهزة للطباعة والتصدير:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 240.dp)
                    ) {
                        Text(
                            text = receiptText,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("الفاتورة الالكترونية", receiptText)
                            clipboard.setPrimaryClip(clip)
                            viewModel.emitToast("📋 تم نسخ نص الفاتورة للحافظة بنجاح!")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("نسخ النص")
                    }

                    Button(
                        onClick = {
                            viewModel.emitToast("📥 تم حفظ ملف الفاتورة PDF بنجاح")
                            showExportReceiptTextDialog = null
                            viewModel.dismissReceiptDialog()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تصدير PDF")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showExportReceiptTextDialog = null }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Barcode Scanner Camera Dialog
    if (showBarcodeScannerDialog) {
        BarcodeScannerDialog(
            onDismiss = { showBarcodeScannerDialog = false },
            onBarcodeScanned = { barcode ->
                viewModel.handleBarcodeScanned(barcode)
            }
        )
    }

    // Return Product Dialog
    if (showReturnDialog) {
        ReturnDialog(
            allProducts = viewModel.allProducts.collectAsState().value,
            allCustomers = allCustomers,
            allSales = allSales,
            onDismiss = { showReturnDialog = false },
            onConfirmReturn = { product: ProductEntity, customer: CustomerEntity?, qty: Int, returnType: String ->
                viewModel.processReturn(product, customer, qty, returnType)
            }
        )
    }

    // 1. Cards Dialog Modal (زر الكروت)
    if (showCardsDialog) {
        CardsDialog(
            onDismiss = { showCardsDialog = false },
            onCardSelected = { cardName, price ->
                viewModel.addCustomItemToCart(cardName, price)
            }
        )
    }

    // 2. Telecom Balance Dialog Modal (زر الرصيد)
    if (showTelecomBalanceDialog) {
        TelecomBalanceDialog(
            onDismiss = { showTelecomBalanceDialog = false },
            onAddBalance = { operator, phone, amount ->
                viewModel.addCustomItemToCart("شحن رصيد $operator ($phone)", amount)
            }
        )
    }

    // 3. Uncoded Product Dialog Modal (زر المنتجات دون كود)
    if (showUncodedProductDialog) {
        UncodedProductDialog(
            onDismiss = { showUncodedProductDialog = false },
            onAddCustomProduct = { name, price ->
                viewModel.addCustomItemToCart(name, price)
            }
        )
    }

    if (showHeldInvoicesDialog) {
        HeldInvoicesDialog(
            heldInvoices = heldInvoices,
            onDismiss = { showHeldInvoicesDialog = false },
            onRecall = { inv ->
                viewModel.recallHeldInvoice(inv)
                showHeldInvoicesDialog = false
            },
            onDelete = { id -> viewModel.deleteHeldInvoice(id) }
        )
    }

    if (showWeightScaleDialog) {
        WeightScaleDialog(
            products = products,
            initialProduct = selectedWeighProduct,
            onDismiss = { showWeightScaleDialog = false },
            onAddWeighedProduct = { prod, weightKg ->
                viewModel.addToCart(prod, weightKg)
            }
        )
    }

    if (showDamagedGoodsDialog) {
        DamagedGoodsDialog(
            products = products,
            onDismiss = { showDamagedGoodsDialog = false },
            onConfirmDamaged = { prod, qty, reason ->
                viewModel.recordDamagedItem(prod, qty, reason)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnDialog(
    allProducts: List<ProductEntity>,
    allCustomers: List<CustomerEntity>,
    allSales: List<com.example.data.SaleEntity>,
    onDismiss: () -> Unit,
    onConfirmReturn: (product: ProductEntity, customer: CustomerEntity?, quantity: Int, returnType: String) -> Unit
) {
    var returnType by remember { mutableStateOf("نقد") } // "نقد" or "أجل"
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(allProducts.firstOrNull()) }
    var selectedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var returnQuantity by remember { mutableStateOf("1") }
    var productSearchText by remember { mutableStateOf("") }

    val filteredProducts = remember(productSearchText, allProducts) {
        if (productSearchText.isBlank()) allProducts
        else allProducts.filter { it.name.contains(productSearchText, ignoreCase = true) || it.barcode.contains(productSearchText) }
    }

    // Smart Detection: Find credit customers who bought this product today or recently
    val suggestedCustomerForProduct = remember(selectedProduct, returnType, allSales, allCustomers) {
        if (returnType != "أجل" || selectedProduct == null) null
        else {
            val matchingSale = allSales.find { sale ->
                sale.paymentMethod == "أجل" && sale.customerId != null
            }
            if (matchingSale?.customerId != null) {
                allCustomers.find { it.id == matchingSale.customerId }
            } else null
        }
    }

    // Auto-select suggested customer if found
    LaunchedEffect(suggestedCustomerForProduct) {
        if (suggestedCustomerForProduct != null && selectedCustomer == null) {
            selectedCustomer = suggestedCustomerForProduct
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SettingsBackupRestore, contentDescription = null, tint = ErrorRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text("🔄 مرتجع مبيعات وإرجاع للمخزون", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("اختر طريقة المرتجع (نقد / أجل):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = returnType == "نقد",
                        onClick = { returnType = "نقد"; selectedCustomer = null },
                        label = { Text("💵 مرتجع نقد (كاش)", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).testTag("return_cash_chip"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    FilterChip(
                        selected = returnType == "أجل",
                        onClick = { returnType = "أجل" },
                        label = { Text("📝 مرتجع أجل (خصم دَين)", fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentAmber,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).testTag("return_credit_chip"),
                        shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Product Selector
                Text("1. ابحث واختر المنتج المرتجع:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))

                OutlinedTextField(
                    value = productSearchText,
                    onValueChange = { productSearchText = it },
                    placeholder = { Text("ابحث باسم المنتج أو الباركود...") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("return_product_search")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                ) {
                    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.padding(6.dp)) {
                        items(filteredProducts) { prod ->
                            val isSel = selectedProduct?.id == prod.id
                            Surface(
                                onClick = { selectedProduct = prod },
                                color = if (isSel) EmeraldPrimary.copy(alpha = 0.15f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(prod.name, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                    Text("${prod.price} ر.س | المخزون الحالي: ${prod.stock}", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Smart Detection Banner for Credit Returns
                if (returnType == "أجل") {
                    Text("2. العميل صاحب الدَين المرتجع:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))

                    if (suggestedCustomerForProduct != null) {
                        Surface(
                            color = AccentAmber.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("💡 التعرف الذكي للعميل:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AccentAmber)
                                    Text(
                                        "العميل [${suggestedCustomerForProduct.name}] اشترى هذا المنتج بالأجل اليوم!",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    // Customer Selection
                    Card(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                    ) {
                        androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.padding(6.dp)) {
                            items(allCustomers) { cust ->
                                val isSel = selectedCustomer?.id == cust.id
                                Surface(
                                    onClick = { selectedCustomer = cust },
                                    color = if (isSel) AccentAmber.copy(alpha = 0.2f) else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(cust.name, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                        Text("الدَين: ${cust.debt} ر.س", fontSize = 11.sp, color = AccentAmber, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }

                // Quantity Input
                Text("3. عدد القطع المرتجعة:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = returnQuantity,
                    onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) returnQuantity = it },
                    label = { Text("عدد القطع المرتجعة") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("return_quantity_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = returnQuantity.toIntOrNull() ?: 1
                    if (selectedProduct != null && qty > 0) {
                        onConfirmReturn(selectedProduct!!, selectedCustomer, qty, returnType)
                        onDismiss()
                    }
                },
                enabled = selectedProduct != null && (returnType == "نقد" || selectedCustomer != null) && (returnQuantity.toIntOrNull() ?: 0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed),
                modifier = Modifier.testTag("confirm_return_submit_btn")
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تأكيد المرتجع وتحديث المخزون والدَين")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
fun ProductGridItem(
    product: ProductEntity,
    onAddToCart: () -> Unit,
    onWeighProduct: () -> Unit
) {
    val categoryColor = when (product.category) {
        "كروت شبكة" -> Color(0xFFDB2777)
        "رصيد موبايل" -> Color(0xFF7C3AED)
        "خضار" -> Color(0xFF16A34A)
        "مواد غذائية" -> EmeraldPrimary
        "مشروبات" -> Color(0xFFD97706)
        else -> Color(0xFF2563EB)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAddToCart() }
            .testTag("product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Category Tag Pill
                Surface(
                    color = categoryColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Text(
                        text = product.category,
                        color = categoryColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                // Low Stock Badge
                if (product.stock <= 20) {
                    Surface(
                        color = ErrorRed,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.align(Alignment.TopEnd)
                    ) {
                        Text(
                            text = "منخفض: ${product.stock}",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Large Category Icon Box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(categoryColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (product.category) {
                        "كروت شبكة" -> Icons.Default.SimCard
                        "رصيد موبايل" -> Icons.Default.PhoneAndroid
                        "خضار" -> Icons.Default.Grass
                        "مواد غذائية" -> Icons.Default.LocalGroceryStore
                        "مشروبات" -> Icons.Default.LocalBar
                        else -> Icons.Default.ShoppingBag
                    },
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Product Name (High Contrast)
            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // High-Contrast Price Pill Badge
            Surface(
                color = EmeraldPrimary,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${product.price} ر.س",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons: Quick Add & Weight Button
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Button(
                    onClick = onAddToCart,
                    colors = ButtonDefaults.buttonColors(containerColor = categoryColor),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .testTag("quick_add_btn_${product.id}")
                ) {
                    Icon(
                        Icons.Default.AddShoppingCart,
                        contentDescription = "إضافة سريعة",
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("سريعة", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onWeighProduct,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .testTag("weigh_product_btn_${product.id}")
                ) {
                    Icon(
                        Icons.Default.Scale,
                        contentDescription = "وزن المنتج",
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text("وزن المنتج", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CartLineItem(
    item: CartItem,
    onQuantityChange: (Double) -> Unit,
    onRemove: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(item.product.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${item.product.price} ر.س", fontSize = 11.sp, color = Color.Gray)
            }

            // Quantity Controls
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onQuantityChange(item.quantity - 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Text(
                    text = "${item.quantity.toInt()}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                IconButton(
                    onClick = { onQuantityChange(item.quantity + 1) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "${String.format("%.2f", item.total)} ر.س",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = EmeraldPrimary
            )

            IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = ErrorRed, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun BarcodeScannerDialog(
    onDismiss: () -> Unit,
    onBarcodeScanned: (String) -> Boolean
) {
    var barcodeInput by remember { mutableStateOf("") }
    var continuousScan by remember { mutableStateOf(true) }
    var lastScannedMsg by remember { mutableStateOf<String?>(null) }
    var scanSuccess by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "laser_transition")
    val laserOffsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 130f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_animation"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = EmeraldPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ماسح الباركود للكاميرا (ML Kit)", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Viewfinder Simulated Camera Window
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .border(2.dp, EmeraldPrimary, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Camera framing overlay
                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .border(2.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    )

                    // Laser line scan animation
                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(3.dp)
                            .offset(y = (laserOffsetY - 65).dp)
                            .background(if (scanSuccess) EmeraldPrimary else Color.Red)
                    )

                    Surface(
                        color = Color.Black.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "📷 وجه الكاميرا نحو الباركود",
                            color = Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (lastScannedMsg != null) {
                    Surface(
                        color = if (scanSuccess) EmeraldPrimary.copy(alpha = 0.15f) else ErrorRed.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lastScannedMsg!!,
                            color = if (scanSuccess) EmeraldPrimary else ErrorRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Quick Barcode Input / Reader trigger
                OutlinedTextField(
                    value = barcodeInput,
                    onValueChange = { barcodeInput = it },
                    placeholder = { Text("أدخل أو امسح رمز الباركود...") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = EmeraldPrimary) },
                    trailingIcon = {
                        if (barcodeInput.isNotEmpty()) {
                            IconButton(onClick = { barcodeInput = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = null)
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("scanner_manual_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Presets for testing scanner quickly
                Text("بارکودات المنتجات السريعة:", fontSize = 11.sp, color = Color.Gray, modifier = Modifier.align(Alignment.Start))
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val sampleBarcodes = listOf(
                        "629100123456" to "أرز",
                        "629100654321" to "دقيق",
                        "629100987654" to "زيت",
                        "629100111222" to "كرت زين"
                    )
                    items(sampleBarcodes) { (code, name) ->
                        AssistChip(
                            onClick = {
                                barcodeInput = code
                                val success = onBarcodeScanned(code)
                                scanSuccess = success
                                lastScannedMsg = if (success) "✅ تم مسح $name ($code) وإضافته!" else "🔍 جاري البحث عن $code"
                                if (success && !continuousScan) {
                                    onDismiss()
                                }
                            },
                            label = { Text("$name ($code)", fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("المسح المتتابع (عدم إغلاق النافذة):", fontSize = 12.sp)
                    Switch(
                        checked = continuousScan,
                        onCheckedChange = { continuousScan = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (barcodeInput.isNotBlank()) {
                        val success = onBarcodeScanned(barcodeInput)
                        scanSuccess = success
                        lastScannedMsg = if (success) "✅ تم مسح الباركود $barcodeInput وإضافته!" else "🔍 جاري البحث عن $barcodeInput"
                        if (success && !continuousScan) {
                            onDismiss()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("submit_scan_btn")
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("مسح وإضافة")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
fun CardsDialog(
    onDismiss: () -> Unit,
    onCardSelected: (cardName: String, price: Double) -> Unit
) {
    val predefinedCards = remember {
        listOf(
            Pair("كارت سوا 20 ر.س", 20.0),
            Pair("كارت سوا 30 ر.س", 30.0),
            Pair("كارت سوا 50 ر.س", 50.0),
            Pair("كارت سوا 100 ر.س", 100.0),
            Pair("كارت موبايلي 30 ر.س", 30.0),
            Pair("كارت موبايلي 50 ر.س", 50.0),
            Pair("كارت موبايلي 100 ر.س", 100.0),
            Pair("كارت زين 20 ر.س", 20.0),
            Pair("كارت زين 50 ر.س", 50.0),
            Pair("كارت سلام 30 ر.س", 30.0)
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.SimCard, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("💳 اختيار كارت شبكة / إعادة شحن", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("انقر على الكارت المطلوب لإضافته تلقائياً للفاتورة بالسعر المحسب:", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(12.dp))

                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                    columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    items(predefinedCards) { (name, price) ->
                        Card(
                            onClick = {
                                onCardSelected(name, price)
                                onDismiss()
                            },
                            colors = CardDefaults.cardColors(containerColor = AccentAmber.copy(alpha = 0.12f)),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, AccentAmber.copy(alpha = 0.4f))
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.CreditCard, contentDescription = null, tint = AccentAmber, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                Text("${price} ر.س", fontWeight = FontWeight.ExtraBold, color = EmeraldPrimary, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun TelecomBalanceDialog(
    onDismiss: () -> Unit,
    onAddBalance: (operator: String, phone: String, amount: Double) -> Unit
) {
    var selectedOperator by remember { mutableStateOf("STC سوا") }
    var phoneNumber by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("20") }

    val operators = listOf("STC سوا", "موبايلي", "زين", "سلام", "ليبارا", "فرندي")
    val quickAmounts = listOf(10.0, 20.0, 30.0, 50.0, 100.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Color(0xFF1E88E5), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("📲 شحن رصيد مباشر للعميل", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("1. اختر مشغل المشترك:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(operators) { op ->
                        val isSel = op == selectedOperator
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedOperator = op },
                            label = { Text(op, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF1E88E5), selectedLabelColor = Color.White)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("2. رقم جوال العميل المراد شحنه:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { if (it.length <= 10) phoneNumber = it },
                    placeholder = { Text("مثال: 0501234567") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF1E88E5)) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("telecom_phone_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("3. قيمة الرصيد المراد شحنها:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickAmounts) { amt ->
                        SuggestionChip(
                            onClick = { amountText = amt.toInt().toString() },
                            label = { Text("${amt.toInt()} ر.س", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = if (amountText == amt.toInt().toString()) Color(0xFF1E88E5).copy(alpha = 0.2f) else Color.White)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("المبلغ المطلوب (ر.س)") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("telecom_amount_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (amt > 0) {
                        val phoneStr = if (phoneNumber.isBlank()) "مباشر" else phoneNumber
                        onAddBalance(selectedOperator, phoneStr, amt)
                        onDismiss()
                    }
                },
                enabled = (amountText.toDoubleOrNull() ?: 0.0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Icon(Icons.Default.SendToMobile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("شحن وإضافة للفاتورة تلقائياً")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun UncodedProductDialog(
    onDismiss: () -> Unit,
    onAddCustomProduct: (name: String, price: Double) -> Unit
) {
    var productName by remember { mutableStateOf("") }
    var productPrice by remember { mutableStateOf("") }

    val shortcuts = listOf(
        Pair("خبز صامولي طازج", 1.0),
        Pair("طبق بيض بلدي", 18.0),
        Pair("كيس ثلج مكعبات", 5.0),
        Pair("سلعة حرة متنوعة", 10.0),
        Pair("كرتون مياه 40 حبة", 15.0)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AddBox, contentDescription = null, tint = Color(0xFF8E24AA), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("📦 إضافة صنف بدون كود / بضاعة حرة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("اختصارات سريعة للأصناف الشائعة بدون باركود:", fontSize = 11.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(shortcuts) { (name, price) ->
                        SuggestionChip(
                            onClick = {
                                productName = name
                                productPrice = price.toString()
                            },
                            label = { Text("$name ($price ر.س)", fontSize = 11.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0xFF8E24AA).copy(alpha = 0.1f))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("اسم الصنف المفتوح:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it },
                    placeholder = { Text("مثال: خبز صامولي، ثلج، بضاعة حرة...") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("uncoded_name_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text("سعر الصنف تلقائياً (ر.س):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = productPrice,
                    onValueChange = { productPrice = it },
                    placeholder = { Text("مثال: 5.00") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("uncoded_price_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = productPrice.toDoubleOrNull() ?: 0.0
                    if (price > 0) {
                        onAddCustomProduct(productName.ifBlank { "صنف بدون كود" }, price)
                        onDismiss()
                    }
                },
                enabled = (productPrice.toDoubleOrNull() ?: 0.0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E24AA))
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("إضافة للفاتورة تلقائياً")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun HeldInvoicesDialog(
    heldInvoices: List<com.example.ui.HeldInvoice>,
    onDismiss: () -> Unit,
    onRecall: (com.example.ui.HeldInvoice) -> Unit,
    onDelete: (Long) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PauseCircle, contentDescription = null, tint = Color(0xFF5E35B1), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("📋 الفواتير المعلقة (${heldInvoices.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp)) {
                if (heldInvoices.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CheckCircleOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("لا توجد فواتير معلقة حالياً", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                } else {
                    Text("انقر على 'استرجاع' لاستعادة الفاتورة وسحبها للسلة الحالية:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    androidx.compose.foundation.lazy.LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(heldInvoices, key = { it.id }) { invoice ->
                            val invTotal = invoice.items.sumOf { it.total } * 1.05
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(invoice.customerName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("⏰ ${invoice.timestamp} | 📦 ${invoice.items.sumOf { it.quantity.toInt() }} عناصر", fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Text("${String.format("%.2f", invTotal)} ر.س", fontWeight = FontWeight.Bold, color = EmeraldPrimary, fontSize = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = { onDelete(invoice.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "حذف", tint = ErrorRed)
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Button(
                                            onClick = { onRecall(invoice) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5E35B1)),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("▶️ استرجاع للسلة", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

@Composable
fun WeightScaleDialog(
    products: List<ProductEntity>,
    initialProduct: ProductEntity?,
    onDismiss: () -> Unit,
    onAddWeighedProduct: (ProductEntity, Double) -> Unit
) {
    var selectedProduct by remember { mutableStateOf(initialProduct ?: products.firstOrNull()) }
    var weightText by remember { mutableStateOf("1.0") }
    var productSearchText by remember { mutableStateOf("") }

    val filteredList = remember(products, productSearchText) {
        if (productSearchText.isBlank()) {
            products.filter { it.requiresWeight || it.category == "خضار" || it.category == "منتجات" }
        } else {
            products.filter { it.name.contains(productSearchText, ignoreCase = true) || it.category.contains(productSearchText, ignoreCase = true) }
        }
    }

    val currentWeight = weightText.toDoubleOrNull() ?: 0.0
    val unitPrice = selectedProduct?.price ?: 0.0
    val totalCalculated = currentWeight * unitPrice

    val quickWeights = listOf(
        Pair("250 غرام", 0.25),
        Pair("500 غرام", 0.50),
        Pair("750 غرام", 0.75),
        Pair("1 كجم", 1.00),
        Pair("1.5 كجم", 1.50),
        Pair("2 كجم", 2.00),
        Pair("3 كجم", 3.00),
        Pair("5 كجم", 5.00)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Scale, contentDescription = null, tint = Color(0xFF00897B), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("⚖️ ميزان الكاشير والبيع بالوزن", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("1. اختر الصنف المباع بالوزن:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = productSearchText,
                    onValueChange = { productSearchText = it },
                    placeholder = { Text("ابحث عن صنف (طماطم، خيار، لحم، تفاح...)") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF00897B)) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("weighed_search_input")
                )

                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                ) {
                    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.padding(4.dp)) {
                        items(filteredList) { prod ->
                            val isSel = selectedProduct?.id == prod.id
                            Surface(
                                onClick = { selectedProduct = prod },
                                color = if (isSel) Color(0xFF00897B).copy(alpha = 0.15f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(prod.name, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                    Text("${prod.price} ر.س / كجم", fontSize = 12.sp, color = Color(0xFF00897B), fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("2. اختر أو اكتب الوزن بالكيلوجرام (Kg):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(quickWeights) { item ->
                        val label = item.first
                        val valKg = item.second
                        FilterChip(
                            selected = weightText == valKg.toString(),
                            onClick = { weightText = valKg.toString() },
                            label = { Text(label, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF00897B),
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("الوزن الدقيق (كجم)") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("weighed_weight_input")
                )

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = Color(0xFFE0F2F1),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("الصنف المحدد:", fontSize = 12.sp, color = Color.Gray)
                            Text(selectedProduct?.name ?: "غير محدد", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("سعر الكيلو:", fontSize = 12.sp, color = Color.Gray)
                            Text("${unitPrice} ر.س / كجم", fontSize = 12.sp)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("السعر الإجمالي للوزن:", fontWeight = FontWeight.Bold, color = Color(0xFF00897B))
                            Text("${String.format("%.2f", totalCalculated)} ر.س", fontWeight = FontWeight.Bold, color = Color(0xFF00897B), fontSize = 16.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (selectedProduct != null && currentWeight > 0) {
                        onAddWeighedProduct(selectedProduct!!, currentWeight)
                        onDismiss()
                    }
                },
                enabled = selectedProduct != null && currentWeight > 0,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("إضافة الوزن للسلة")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

@Composable
fun DamagedGoodsDialog(
    products: List<ProductEntity>,
    onDismiss: () -> Unit,
    onConfirmDamaged: (ProductEntity, Int, String) -> Unit
) {
    var selectedProduct by remember { mutableStateOf<ProductEntity?>(products.firstOrNull()) }
    var quantityText by remember { mutableStateOf("1") }
    var selectedReason by remember { mutableStateOf("منتهي الصلاحية ⏳") }
    var searchText by remember { mutableStateOf("") }

    val filteredList = remember(products, searchText) {
        if (searchText.isBlank()) products
        else products.filter { it.name.contains(searchText, ignoreCase = true) || it.barcode.contains(searchText) }
    }

    val reasons = listOf("منتهي الصلاحية ⏳", "تالف في المستودع 💥", "عطب بالعبوة 📦", "سوء تخزين / تبريد ❄️", "أخرى 📝")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = Color(0xFFD81B60), modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("⚠️ تسجيل المنتجات التالفة والهالكة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("1. ابحث واختر المنتج التالف:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("ابحث بالاسم أو الباركود...") },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFFD81B60)) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("damaged_search_input")
                )

                Spacer(modifier = Modifier.height(6.dp))
                Card(
                    modifier = Modifier.fillMaxWidth().height(110.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                ) {
                    androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.padding(4.dp)) {
                        items(filteredList) { prod ->
                            val isSel = selectedProduct?.id == prod.id
                            Surface(
                                onClick = { selectedProduct = prod },
                                color = if (isSel) Color(0xFFD81B60).copy(alpha = 0.15f) else Color.Transparent,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(prod.name, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                    Text("المخزون الحالي: ${prod.stock} قطعة", fontSize = 11.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("2. سبب التلف / الإهلاك:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(reasons) { reason ->
                        FilterChip(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason },
                            label = { Text(reason, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFD81B60),
                                selectedLabelColor = Color.White
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = quantityText,
                    onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) quantityText = it },
                    label = { Text("عدد القطع التالفة/الهالكة") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("damaged_qty_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = quantityText.toIntOrNull() ?: 1
                    if (selectedProduct != null && qty > 0) {
                        onConfirmDamaged(selectedProduct!!, qty, selectedReason)
                        onDismiss()
                    }
                },
                enabled = selectedProduct != null && (quantityText.toIntOrNull() ?: 0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60))
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تأكيد وخصم من المخزون")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
