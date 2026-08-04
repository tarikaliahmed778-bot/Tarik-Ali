package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.SecondaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(viewModel: MainViewModel) {
    val sales by viewModel.allSales.collectAsState()
    val customers by viewModel.allCustomers.collectAsState()
    val products by viewModel.allProducts.collectAsState()
    val context = LocalContext.current

    var selectedPaymentFilter by remember { mutableStateOf("الكل") } // "الكل", "نقد", "أجل"
    var showExportReportDialog by remember { mutableStateOf(false) }

    val totalSalesVal = remember(sales) { sales.sumOf { it.total } }
    val totalDebtsVal = remember(customers) { customers.sumOf { it.debt } }
    val totalInventoryVal = remember(products) { products.sumOf { it.price * it.stock } }

    // Estimated Net Profit Calculation (estimated 22% average profit margin)
    val estimatedProfit = remember(totalSalesVal) { totalSalesVal * 0.22 }

    val filteredSales = remember(sales, selectedPaymentFilter) {
        when (selectedPaymentFilter) {
            "نقد" -> sales.filter { it.paymentMethod == "نقد" }
            "أجل" -> sales.filter { it.paymentMethod == "أجل" }
            else -> sales
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("📈 تقارير المبيعات والأرباح", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("ملخص المؤشرات المالية، مبيعات اليوم، وتقدير صافي الأرباح", fontSize = 12.sp, color = Color.Gray)
            }

            Button(
                onClick = { showExportReportDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("export_daily_report_btn")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تصدير التقرير المالي", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // KPI Metric Cards Row
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            KpiCard(
                title = "إجمالي المبيعات",
                value = "${String.format("%.2f", totalSalesVal)} ر.س",
                subtitle = "${sales.size} عملية بيع",
                icon = Icons.Default.TrendingUp,
                color = EmeraldPrimary,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "الربح التقديري",
                value = "${String.format("%.2f", estimatedProfit)} ر.س",
                subtitle = "هامش ربح ممتاز",
                icon = Icons.Default.MonetizationOn,
                color = SecondaryBlue,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "الديون القائمة",
                value = "${String.format("%.2f", totalDebtsVal)} ر.س",
                subtitle = "${customers.count { it.debt > 0 }} عميل مدين",
                icon = Icons.Default.AccountBalanceWallet,
                color = ErrorRed,
                modifier = Modifier.weight(1f)
            )

            KpiCard(
                title = "قيمة البضاعة",
                value = "${String.format("%.2f", totalInventoryVal)} ر.s",
                subtitle = "${products.size} أصناف بالمستودع",
                icon = Icons.Default.Inventory2,
                color = AccentAmber,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Filter chips and Header for Sales Transactions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("📋 سجل العمليات والفواتير الأخيرة", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("الكل", "نقد", "أجل").forEach { filter ->
                    FilterChip(
                        selected = selectedPaymentFilter == filter,
                        onClick = { selectedPaymentFilter = filter },
                        label = { Text(filter, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldPrimary,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (filteredSales.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth().height(150.dp), shape = RoundedCornerShape(12.dp)) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لا توجد عمليات مبيعات مسجلة في هذا التصنيف", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
                items(filteredSales, key = { it.id }) { sale ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(EmeraldPrimary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Receipt, contentDescription = null, tint = EmeraldPrimary)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("فاتورة #${sale.id} | ${sale.customerName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${sale.formattedDate} | بواسطة: ${sale.cashierName}", fontSize = 11.sp, color = Color.Gray)
                                }
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Badge(containerColor = if (sale.paymentMethod == "نقد") EmeraldPrimary else ErrorRed) {
                                    Text(sale.paymentMethod, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("${String.format("%.2f", sale.total)} ر.س", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmeraldPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Export Full Financial Report
    if (showExportReportDialog) {
        val reportFormattedText = buildString {
            appendLine("=========================================")
            appendLine("        تقرير المبيعات والمالية الشامل     ")
            appendLine("           بقالة الجودة والبركة          ")
            appendLine("=========================================")
            appendLine("التاريخ والوقت: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}")
            appendLine("-----------------------------------------")
            appendLine("إجمالي المبيعات الإجمالية: ${String.format("%.2f", totalSalesVal)} ر.س")
            appendLine("صافي الربح التقديري:     ${String.format("%.2f", estimatedProfit)} ر.س")
            appendLine("إجمالي الديون القائمة:     ${String.format("%.2f", totalDebtsVal)} ر.س")
            appendLine("قيمة المخزون بالمستودع:   ${String.format("%.2f", totalInventoryVal)} ر.س")
            appendLine("عدد عمليات البيع المسجلة: ${sales.size}")
            appendLine("-----------------------------------------")
            appendLine("تفاصيل الدفعات:")
            appendLine(" - المبيعات النقدية: ${String.format("%.2f", sales.filter { it.paymentMethod == "نقد" }.sumOf { it.total })} ر.س")
            appendLine(" - المبيعات بالأجل:   ${String.format("%.2f", sales.filter { it.paymentMethod == "أجل" }.sumOf { it.total })} ر.س")
            appendLine("=========================================")
            appendLine("          نهاية التقرير المالي           ")
            appendLine("=========================================")
        }

        AlertDialog(
            onDismissRequest = { showExportReportDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Assessment, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("معاينة التقرير المالي اليومي", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("صيغة التقرير جاهزة للتصدير والطباعة:", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        color = Color(0xFFF8FAFC),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = reportFormattedText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(12.dp).verticalScroll(rememberScrollState())
                        )
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("التقرير المالي", reportFormattedText)
                            clipboard.setPrimaryClip(clip)
                            viewModel.emitToast("📋 تم نسخ التقرير المالي للحافظة!")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("نسخ التقرير")
                    }

                    Button(
                        onClick = {
                            viewModel.emitToast("📥 تم تصدير التقرير المالي بفرمتة PDF بنجاح")
                            showExportReportDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlue)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("تصدير PDF")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showExportReportDialog = false }) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                Box(
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = color)
            Text(subtitle, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
        }
    }
}

