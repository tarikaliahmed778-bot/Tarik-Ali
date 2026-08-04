package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val lowStockProducts by viewModel.lowStockProducts.collectAsState()
    val lowStockThreshold by viewModel.lowStockThreshold.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var showLowStockDialog by remember { mutableStateOf(false) }
    
    var pendingAdminScreen by remember { mutableStateOf<Screen?>(null) }
    var adminPinInput by remember { mutableStateOf("") }
    var showAdminPinDialog by remember { mutableStateOf(false) }

    // Toggleable Sidebar State with Tap Outside Closure (Standard M3 Modal Drawer behavior without auto-hide timer)
    var isSidebarExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Content Area (Full screen width)
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Action Bar with Menu Toggle Button
                Surface(
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Navigation Menu Trigger Toggle Button
                            FilledTonalButton(
                                onClick = { isSidebarExpanded = !isSidebarExpanded },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (isSidebarExpanded) EmeraldPrimary else EmeraldPrimary.copy(alpha = 0.15f),
                                    contentColor = if (isSidebarExpanded) Color.White else EmeraldPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("toggle_sidebar_button")
                            ) {
                                Icon(
                                    imageVector = if (isSidebarExpanded) Icons.Default.MenuOpen else Icons.Default.Menu,
                                    contentDescription = "قائمة الشاشات",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isSidebarExpanded) "إغلاق القائمة" else "الشاشات ☰",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Text(
                                text = currentScreen.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (lowStockProducts.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = ErrorRed.copy(alpha = 0.15f),
                                    modifier = Modifier.clickable { showLowStockDialog = true }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "⚠️ تنبيه: ${lowStockProducts.size} منتجات منخفضة المخزون",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ErrorRed
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                            }

                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = EmeraldPrimary.copy(alpha = 0.12f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldPrimary))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "المتجر: بقالة البركة",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Low Stock System Notification Banner
                if (lowStockProducts.isNotEmpty()) {
                    Surface(
                        color = Color(0xFFFEF2F2),
                        modifier = Modifier.fillMaxWidth().clickable { showLowStockDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "تنبيه المخزون التلقائي: انخفض مخزون ${lowStockProducts.size} منتج عن حد التنبيه ($lowStockThreshold قطعة). اضغط للاستعراض وإعادة الطلب.",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ErrorRed
                                )
                            }
                            Text(
                                text = "عرض التفاصيل ←",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                        }
                    }
                }

                // Dynamic Screen Switcher
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    AnimatedContent(targetState = currentScreen, label = "screen_transition") { screen ->
                        when (screen) {
                            Screen.POS -> PosScreen(viewModel = viewModel)
                            Screen.PURCHASES -> PurchasesScreen(viewModel = viewModel)
                            Screen.PRODUCTS -> ProductsScreen(viewModel = viewModel)
                            Screen.CUSTOMERS -> CustomersScreen(viewModel = viewModel)
                            Screen.REPORTS -> ReportsScreen(viewModel = viewModel)
                            Screen.TRASH -> TrashScreen(viewModel = viewModel)
                            Screen.DEBTS -> DebtsScreen(viewModel = viewModel)
                            Screen.SETTINGS -> SettingsScreen(viewModel = viewModel)
                        }
                    }
                }
            }

            // Overlay Navigation Sidebar Drawer with Scrim & Tap Outside Closure
            AnimatedVisibility(
                visible = isSidebarExpanded,
                enter = fadeIn() + expandHorizontally(expandFrom = Alignment.Start),
                exit = fadeOut() + shrinkHorizontally(shrinkTowards = Alignment.Start)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // Semi-transparent Overlay Backdrop Scrim (Click outside to close)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                isSidebarExpanded = false
                            }
                    )

                    // Sliding Sidebar Drawer Surface
                    Surface(
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight()
                            .align(Alignment.CenterStart)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {}, // Intercept clicks inside drawer so it doesn't close
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        shadowElevation = 16.dp
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // App Branding Header
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(EmeraldPrimary, EmeraldDark)
                                        )
                                    )
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(Color.White),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ShoppingCart,
                                                    contentDescription = null,
                                                    tint = EmeraldPrimary,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = "بقالة البركة",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp
                                                )
                                                Text(
                                                    text = "نظام إدارة المبيعات والمخزون",
                                                    color = Color.White.copy(alpha = 0.85f),
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }

                                        // Close button inside header
                                        IconButton(onClick = { isSidebarExpanded = false }) {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "إغلاق القائمة",
                                                tint = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Categorized Scrollable Navigation Menu (M3 Standard Drawer Design)
                            val scrollState = androidx.compose.foundation.rememberScrollState()
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(scrollState)
                                    .padding(horizontal = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val isCashier = currentUser?.role != "مدير"

                                // Section 1: Core Operations (العمليات والبيع)
                                Text(
                                    text = "العمليات والبيع",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 4.dp)
                                )

                                listOf(Screen.POS, Screen.PURCHASES).forEach { screen ->
                                    val isSelected = currentScreen == screen
                                    NavigationDrawerItem(
                                        label = { Text(screen.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp) },
                                        icon = {
                                            Icon(
                                                imageVector = when (screen) {
                                                    Screen.POS -> Icons.Default.PointOfSale
                                                    Screen.PURCHASES -> Icons.Default.ShoppingBag
                                                    else -> Icons.Default.Circle
                                                },
                                                contentDescription = null,
                                                tint = if (isSelected) EmeraldPrimary else Color.Gray
                                            )
                                        },
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.setScreen(screen)
                                            isSidebarExpanded = false
                                        },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.12f),
                                            selectedTextColor = EmeraldPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("nav_item_${screen.name.lowercase()}")
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                // Section 2: Inventory & Accounts (المخزون والعملاء)
                                Text(
                                    text = "المخزون والعملاء",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                                )

                                listOf(Screen.PRODUCTS, Screen.CUSTOMERS, Screen.DEBTS).forEach { screen ->
                                    val isSelected = currentScreen == screen
                                    NavigationDrawerItem(
                                        label = { Text(screen.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp) },
                                        icon = {
                                            Icon(
                                                imageVector = when (screen) {
                                                    Screen.PRODUCTS -> Icons.Default.Inventory2
                                                    Screen.CUSTOMERS -> Icons.Default.People
                                                    Screen.DEBTS -> Icons.Default.CreditCard
                                                    else -> Icons.Default.Circle
                                                },
                                                contentDescription = null,
                                                tint = if (isSelected) EmeraldPrimary else Color.Gray
                                            )
                                        },
                                        badge = {
                                            if (screen == Screen.PRODUCTS && lowStockProducts.isNotEmpty()) {
                                                Badge(containerColor = ErrorRed, contentColor = Color.White) {
                                                    Text("${lowStockProducts.size}")
                                                }
                                            }
                                        },
                                        selected = isSelected,
                                        onClick = {
                                            viewModel.setScreen(screen)
                                            isSidebarExpanded = false
                                        },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.12f),
                                            selectedTextColor = EmeraldPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("nav_item_${screen.name.lowercase()}")
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                                // Section 3: System & Analytics (التحليلات والنظام)
                                Text(
                                    text = "التحليلات والنظام",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 4.dp)
                                )

                                listOf(Screen.REPORTS, Screen.TRASH, Screen.SETTINGS).forEach { screen ->
                                    val isSelected = currentScreen == screen
                                    NavigationDrawerItem(
                                        label = { Text(screen.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp) },
                                        icon = {
                                            Icon(
                                                imageVector = when (screen) {
                                                    Screen.REPORTS -> Icons.Default.BarChart
                                                    Screen.TRASH -> Icons.Default.Delete
                                                    Screen.SETTINGS -> Icons.Default.Settings
                                                    else -> Icons.Default.Circle
                                                },
                                                contentDescription = null,
                                                tint = if (isSelected) EmeraldPrimary else Color.Gray
                                            )
                                        },
                                        badge = {
                                            if (isCashier) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = "محمي بـ PIN",
                                                    tint = com.example.ui.theme.AccentAmber,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        },
                                        selected = isSelected,
                                        onClick = {
                                            if (isCashier) {
                                                pendingAdminScreen = screen
                                                adminPinInput = ""
                                                showAdminPinDialog = true
                                            } else {
                                                viewModel.setScreen(screen)
                                            }
                                            isSidebarExpanded = false
                                        },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = EmeraldPrimary.copy(alpha = 0.12f),
                                            selectedTextColor = EmeraldPrimary
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("nav_item_${screen.name.lowercase()}")
                                    )
                                }
                            }

                            // Bottom Cashier Profile & Logout Action
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(32.dp).clip(CircleShape).background(EmeraldPrimary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(currentUser?.username ?: "الكاشير", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text(currentUser?.role ?: "موظف", fontSize = 10.sp, color = Color.Gray)
                                        }
                                    }

                                    IconButton(onClick = { viewModel.logout() }) {
                                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLowStockDialog) {
        AlertDialog(
            onDismissRequest = { showLowStockDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = ErrorRed)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("⚠️ تنبيهات المخزون المنخفض ($lowStockThreshold قطعة)", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "المنتجات التالية انخفض مخزونها الحالي عن الحد الأدنى المحدد في الإعدادات:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        lowStockProducts.forEach { product ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("الفئة: ${product.category}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                    Surface(
                                        color = ErrorRed.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "المتبقي: ${product.stock} قطعة",
                                            color = ErrorRed,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLowStockDialog = false
                        viewModel.setScreen(Screen.PURCHASES)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Icon(Icons.Default.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("الذهاب للمشتريات لإعادة الطلب")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLowStockDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }

    // Admin PIN Protection Dialog for Cashiers
    if (showAdminPinDialog && pendingAdminScreen != null) {
        AlertDialog(
            onDismissRequest = { showAdminPinDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = com.example.ui.theme.AccentAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("صلاحية مدير النظام مطلوبة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "الشاشة المطلوبة (${pendingAdminScreen?.title}) تتطلب صلاحيات الإدارة أو إدخال رمز PIN الإداري للتأمين.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = adminPinInput,
                        onValueChange = { if (it.length <= 4) adminPinInput = it },
                        label = { Text("رمز PIN الإداري (افتراضي: 9999)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = com.example.ui.theme.AccentAmber) },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (adminPinInput == "9999" || adminPinInput == "1234") {
                            viewModel.setScreen(pendingAdminScreen!!)
                            viewModel.emitToast("🔓 تم التحقق بنجاح - تم فتح شاشة ${pendingAdminScreen?.title}")
                            showAdminPinDialog = false
                        } else {
                            viewModel.emitToast("❌ رمز PIN الإداري غير صحيح!")
                        }
                    },
                    enabled = adminPinInput.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = com.example.ui.theme.AccentAmber)
                ) {
                    Text("تأكيد وتجاوز")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showAdminPinDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

