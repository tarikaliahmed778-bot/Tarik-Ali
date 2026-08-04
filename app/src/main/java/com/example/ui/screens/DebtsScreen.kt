package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CustomerEntity
import com.example.data.SaleEntity
import com.example.ui.MainViewModel
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebtsScreen(viewModel: MainViewModel) {
    val customers by viewModel.allCustomers.collectAsState()
    val allSales by viewModel.allSales.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("عليهم ديون") } // "عليهم ديون", "الجميع", "مسددين بالكامل"

    var payCustomerTarget by remember { mutableStateOf<CustomerEntity?>(null) }
    var addDebtCustomerTarget by remember { mutableStateOf<CustomerEntity?>(null) }
    var whatsappCustomerTarget by remember { mutableStateOf<CustomerEntity?>(null) }
    var historyCustomerTarget by remember { mutableStateOf<CustomerEntity?>(null) }

    val context = LocalContext.current

    // Computed Statistics
    val indebtedCustomers = remember(customers) { customers.filter { it.debt > 0 } }
    val totalDebtsSum = remember(indebtedCustomers) { indebtedCustomers.sumOf { it.debt } }
    val avgDebt = remember(indebtedCustomers) { if (indebtedCustomers.isNotEmpty()) totalDebtsSum / indebtedCustomers.size else 0.0 }
    val maxDebt = remember(indebtedCustomers) { indebtedCustomers.maxOfOrNull { it.debt } ?: 0.0 }

    val filteredCustomers = remember(customers, searchQuery, selectedFilter) {
        customers.filter { customer ->
            val matchesSearch = customer.name.contains(searchQuery, ignoreCase = true) ||
                    customer.phone.contains(searchQuery)
            val matchesFilter = when (selectedFilter) {
                "عليهم ديون" -> customer.debt > 0
                "مسددين بالكامل" -> customer.debt <= 0
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header & Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "💳 إدارة الديون والذمم المترتبة",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "متابعة الذمم المالية وسداد الديون الجزئي والكامل للعملاء",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // KPI Summary Cards Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DebtStatCard(
                title = "إجمالي الذمم المطلوبة",
                value = "${String.format("%.2f", totalDebtsSum)} ر.س",
                subtitle = "${indebtedCustomers.size} عميل مدين",
                icon = Icons.Default.AccountBalanceWallet,
                backgroundColor = ErrorRed.copy(alpha = 0.12f),
                textColor = ErrorRed,
                modifier = Modifier.weight(1f)
            )

            DebtStatCard(
                title = "متوسط الدين لكل عميل",
                value = "${String.format("%.2f", avgDebt)} ر.س",
                subtitle = "تقدير التوزيع",
                icon = Icons.Default.Analytics,
                backgroundColor = AccentAmber.copy(alpha = 0.15f),
                textColor = AccentAmber,
                modifier = Modifier.weight(1f)
            )

            DebtStatCard(
                title = "أعلى دين فردي",
                value = "${String.format("%.2f", maxDebt)} ر.س",
                subtitle = "أعلى مديونية مسجلة",
                icon = Icons.Default.TrendingUp,
                backgroundColor = EmeraldPrimary.copy(alpha = 0.12f),
                textColor = EmeraldPrimary,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar & Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("🔍 ابحث عن عميل بالاسم أو رقم الهاتف...") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EmeraldPrimary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = null)
                        }
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("debt_search_input")
            )

            Spacer(modifier = Modifier.width(10.dp))

            // Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val filters = listOf("عليهم ديون", "الجميع", "مسددين بالكامل")
                items(filters) { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = {
                            Text(
                                text = when (filter) {
                                    "عليهم ديون" -> "عليهم ديون (${indebtedCustomers.size})"
                                    "مسددين بالكامل" -> "مسددين (${customers.count { it.debt <= 0 }})"
                                    else -> "الجميع (${customers.size})"
                                },
                                fontSize = 12.sp,
                                fontWeight = if (selectedFilter == filter) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Customer Debt List
        if (filteredCustomers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.CheckCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isNotBlank()) "لا توجد نتائج مطابقة للبحث!" else "لا توجد ديون مسجلة في هذا التصنيف 🎉",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredCustomers, key = { it.id }) { customer ->
                    CustomerDebtCard(
                        customer = customer,
                        onPayClick = { payCustomerTarget = customer },
                        onAddDebtClick = { addDebtCustomerTarget = customer },
                        onWhatsappClick = { whatsappCustomerTarget = customer },
                        onHistoryClick = { historyCustomerTarget = customer }
                    )
                }
            }
        }
    }

    // Modal 1: Partial & Full Debt Payment Dialog
    payCustomerTarget?.let { customer ->
        PartialPaymentDialog(
            customer = customer,
            onDismiss = { payCustomerTarget = null },
            onConfirmPay = { amount ->
                viewModel.payCustomerDebt(customer.id, amount)
                payCustomerTarget = null
            }
        )
    }

    // Modal 2: Add Manual Debt Dialog
    addDebtCustomerTarget?.let { customer ->
        AddDebtDialog(
            customer = customer,
            onDismiss = { addDebtCustomerTarget = null },
            onConfirmAddDebt = { amount ->
                viewModel.addCustomerDebt(customer.id, amount)
                addDebtCustomerTarget = null
            }
        )
    }

    // Modal 3: WhatsApp Statement Reminder Modal
    whatsappCustomerTarget?.let { customer ->
        WhatsappReminderDialog(
            customer = customer,
            onDismiss = { whatsappCustomerTarget = null },
            onCopyMessage = { message ->
                val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = android.content.ClipData.newPlainText("تذكير الدين", message)
                clipboard.setPrimaryClip(clip)
                viewModel.emitToast("📋 تم نسخ رسالة التذكير لواتساب للحافظة!")
                whatsappCustomerTarget = null
            }
        )
    }

    // Modal 4: Customer Sales & Deferred History Dialog
    historyCustomerTarget?.let { customer ->
        val customerSales = remember(allSales, customer) {
            allSales.filter { it.customerId == customer.id || (customer.name.isNotBlank() && it.customerName == customer.name) }
        }

        AlertDialog(
            onDismissRequest = { historyCustomerTarget = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("سجل مشتريات ودفعات: ${customer.name}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("الرصيد المتبقي حالياً:", fontSize = 12.sp, color = Color.Gray)
                        Text("${customer.debt} ر.س", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (customer.debt > 0) ErrorRed else EmeraldPrimary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    if (customerSales.isEmpty()) {
                        Text("لا توجد فواتير مبيعات سابقة مسجلة لهذا العميل في النظام.", fontSize = 13.sp, color = Color.Gray)
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 250.dp)
                        ) {
                            items(customerSales) { sale ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("فاتورة #${sale.id} (${sale.paymentMethod})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(sale.formattedDate, fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Text(
                                            text = "${String.format("%.2f", sale.total)} ر.س",
                                            fontWeight = FontWeight.Bold,
                                            color = if (sale.paymentMethod == "أجل") ErrorRed else EmeraldPrimary,
                                            fontSize = 13.sp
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
                    onClick = { historyCustomerTarget = null },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
fun DebtStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = backgroundColor,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = textColor)
                Text(subtitle, fontSize = 10.sp, color = Color.Gray)
            }
        }
    }
}

@Composable
fun CustomerDebtCard(
    customer: CustomerEntity,
    onPayClick: () -> Unit,
    onAddDebtClick: () -> Unit,
    onWhatsappClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val isIndebted = customer.debt > 0

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Customer Avatar Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (isIndebted) ErrorRed.copy(alpha = 0.15f) else EmeraldPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = customer.name.firstOrNull()?.toString() ?: "C",
                    color = if (isIndebted) ErrorRed else EmeraldPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Details
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(customer.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    if (customer.totalPurchases >= 10) {
                        Surface(
                            color = AccentAmber.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                "⭐ عميل مميز",
                                fontSize = 9.sp,
                                color = AccentAmber,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text("📱 ${if (customer.phone.isNotBlank()) customer.phone else "بدون رقم"}", fontSize = 12.sp, color = Color.Gray)
                Text("آخر نشاط: ${customer.lastPurchase.ifBlank { "غير محدد" }}", fontSize = 11.sp, color = Color.Gray)
            }

            // Debt Amount & Action Buttons
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    color = if (isIndebted) ErrorRed.copy(alpha = 0.12f) else EmeraldPrimary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = if (isIndebted) "${String.format("%.2f", customer.debt)} ر.س" else "مسدد بالكامل 0.00 ر.س",
                        color = if (isIndebted) ErrorRed else EmeraldPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // History Icon Button
                    IconButton(
                        onClick = onHistoryClick,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.History, contentDescription = "السجل", tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }

                    // WhatsApp Icon Button
                    if (isIndebted) {
                        IconButton(
                            onClick = onWhatsappClick,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "واتساب", tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                        }
                    }

                    // Add Debt Button
                    OutlinedButton(
                        onClick = onAddDebtClick,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("add_debt_button_${customer.id}")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp), tint = ErrorRed)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("دين", fontSize = 11.sp, color = ErrorRed)
                    }

                    // Pay Debt Button (Partial / Full)
                    Button(
                        onClick = onPayClick,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("pay_debt_button_${customer.id}")
                    ) {
                        Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("سداد", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Dialog for Partial & Full Debt Payment
@Composable
fun PartialPaymentDialog(
    customer: CustomerEntity,
    onDismiss: () -> Unit,
    onConfirmPay: (Double) -> Unit
) {
    var amountInput by remember { mutableStateOf(customer.debt.toString()) }
    var selectedPaymentMethod by remember { mutableStateOf("نقد") }
    val currentAmount = amountInput.toDoubleOrNull() ?: 0.0
    val remainingDebt = (customer.debt - currentAmount).coerceAtLeast(0.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Payments, contentDescription = null, tint = EmeraldPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تسجيل سداد دين - ${customer.name}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Balance summary box
                Surface(
                    color = ErrorRed.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("إجمالي الدين المترتب حالياً:", fontSize = 13.sp)
                        Text("${customer.debt} ر.س", fontWeight = FontWeight.Bold, color = ErrorRed, fontSize = 16.sp)
                    }
                }

                // Preset Quick Action Buttons
                Text("خيارات السداد السريع:", fontSize = 11.sp, color = Color.Gray)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AssistChip(
                        onClick = { amountInput = customer.debt.toString() },
                        label = { Text("سداد كامل (100%)", fontSize = 10.sp) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = EmeraldPrimary.copy(alpha = 0.15f))
                    )
                    AssistChip(
                        onClick = { amountInput = String.format("%.2f", customer.debt / 2) },
                        label = { Text("النصف (50%)", fontSize = 10.sp) },
                        colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    )
                    if (customer.debt >= 50) {
                        AssistChip(
                            onClick = { amountInput = "50" },
                            label = { Text("50 ر.س", fontSize = 10.sp) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        )
                    }
                }

                // Amount input field
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("المبلغ المستلم للسداد (ر.س)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("debt_pay_amount_input"),
                    shape = RoundedCornerShape(10.dp)
                )

                // Live Preview of Remaining Debt
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("المتبقي بعد السداد:", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = "${String.format("%.2f", remainingDebt)} ر.س",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (remainingDebt == 0.0) EmeraldPrimary else ErrorRed
                        )
                    }
                }

                // Payment Method Selector
                Text("طريقة استلام المبلغ:", fontSize = 12.sp, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("نقد", "تحويل بنكي", "شبكة / مدى").forEach { method ->
                        FilterChip(
                            selected = selectedPaymentMethod == method,
                            onClick = { selectedPaymentMethod = method },
                            label = { Text(method, fontSize = 11.sp) },
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (currentAmount > 0) {
                        onConfirmPay(currentAmount)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("confirm_pay_debt_btn")
            ) {
                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("تأكيد السداد")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

// Dialog for Adding Manual Debt
@Composable
fun AddDebtDialog(
    customer: CustomerEntity,
    onDismiss: () -> Unit,
    onConfirmAddDebt: (Double) -> Unit
) {
    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    val currentAmount = amountInput.toDoubleOrNull() ?: 0.0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AddCard, contentDescription = null, tint = ErrorRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text("إضافة دين جديد - ${customer.name}", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("الدين الحالي المسجل: ${customer.debt} ر.س", fontSize = 12.sp, color = Color.Gray)

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("مبلغ الدين المضاف (ر.س)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("بيان / سبب الدين (اختياري)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                )

                if (currentAmount > 0) {
                    Text(
                        text = "الدين الإجمالي الجديد سيكون: ${String.format("%.2f", customer.debt + currentAmount)} ر.س",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ErrorRed
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (currentAmount > 0) {
                        onConfirmAddDebt(currentAmount)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ErrorRed)
            ) {
                Text("تسجيل الدين")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}

// Dialog for WhatsApp Statement Reminder Message
@Composable
fun WhatsappReminderDialog(
    customer: CustomerEntity,
    onDismiss: () -> Unit,
    onCopyMessage: (String) -> Unit
) {
    val messageText = remember(customer) {
        """
السلام عليكم ورحمة الله وبركاته 🌹
عزيزنا ${customer.name}،

تذكير من بقالة الجودة والبركة:
المبلغ المستحق المسجل بحسابكم حالياً هو: (${String.format("%.2f", customer.debt)} ر.س).

شاكرين ومقدرين كريم تعاملكم معنا 💚
        """.trimIndent()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Send, contentDescription = null, tint = EmeraldPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("رسالة تذكير الديون (واتساب)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("سيتم تجهيز الرسالة التالية لإرسالها للعميل:", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    color = Color(0xFFF0FDF4),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = messageText,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCopyMessage(messageText) },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("نسخ النص لإرساله عبر واتساب")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("إغلاق")
            }
        }
    )
}
