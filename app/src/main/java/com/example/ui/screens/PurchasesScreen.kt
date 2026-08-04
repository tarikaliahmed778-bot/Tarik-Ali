package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.EmeraldPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchasesScreen(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf(0) }
    val allProducts by viewModel.allProducts.collectAsState()

    // Form state for manual entry
    var supplierName by remember { mutableStateOf("شركة التوريدات الوطنية") }
    var selectedProduct by remember { mutableStateOf(allProducts.firstOrNull()) }
    var purchaseQuantity by remember { mutableStateOf("50") }
    var wholesaleCost by remember { mutableStateOf("15.0") }
    var isExpandedProductMenu by remember { mutableStateOf(false) }

    // OCR Scan Simulator state
    var isScanning by remember { mutableStateOf(false) }
    var scannedInvoiceSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Tab row
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = EmeraldPrimary
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhotoCamera, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("📸 مسح ضوئي لفاتورة الشراء", fontWeight = FontWeight.Bold)
                    }
                },
                modifier = Modifier.testTag("tab_ocr_purchases")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("✋ إدخال فاتورة يدوي", fontWeight = FontWeight.Bold)
                    }
                },
                modifier = Modifier.testTag("tab_manual_purchases")
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedTab == 0) {
            // OCR Scan Tab Content
            Card(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(EmeraldPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DocumentScanner,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = EmeraldPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text("القارئ الذكي لفواتير المشتريات (OCR)", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "التقط صورة لفاتورة المشتريات الورقية أو ارفع ملف PDF ليقوم النظام باستخراج أسعار الجملة والكميات تلقائياً",
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 6.dp)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    if (isScanning) {
                        CircularProgressIndicator(color = EmeraldPrimary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("جاري تحليل وتدقيق الفاتورة الذكية...", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    } else {
                        Button(
                            onClick = {
                                isScanning = true
                                // simulate 2s scan delay
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(50.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("رفع صورة / التقاط فاتورة ورقية", fontWeight = FontWeight.Bold)
                        }
                    }

                    if (scannedInvoiceSuccess) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldPrimary.copy(alpha = 0.1f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("تم استخراج 5 منتجات مع أسعار الجملة بنجاح والتحديث بالمخزون!", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else {
            // Manual Purchase Form
            Card(
                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("إضافة توريد مخزون جديد", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = supplierName,
                        onValueChange = { supplierName = it },
                        label = { Text("اسم المورد / الشركة") },
                        leadingIcon = { Icon(Icons.Default.Business, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Product Dropdown Selection
                    ExposedDropdownMenuBox(
                        expanded = isExpandedProductMenu,
                        onExpandedChange = { isExpandedProductMenu = !isExpandedProductMenu }
                    ) {
                        OutlinedTextField(
                            value = selectedProduct?.name ?: "اختر المنتج المراد توريده",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("المنتج") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpandedProductMenu) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = isExpandedProductMenu,
                            onDismissRequest = { isExpandedProductMenu = false }
                        ) {
                            allProducts.forEach { product ->
                                DropdownMenuItem(
                                    text = { Text("${product.name} (المخزون الحالي: ${product.stock})") },
                                    onClick = {
                                        selectedProduct = product
                                        wholesaleCost = product.costPrice.toString()
                                        isExpandedProductMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = purchaseQuantity,
                            onValueChange = { purchaseQuantity = it },
                            label = { Text("الكمية الموردة") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )

                        OutlinedTextField(
                            value = wholesaleCost,
                            onValueChange = { wholesaleCost = it },
                            label = { Text("سعر تكلفة الجملة (ر.س)") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val prod = selectedProduct
                            val qty = purchaseQuantity.toIntOrNull() ?: 0
                            val cost = wholesaleCost.toDoubleOrNull() ?: 0.0
                            if (prod != null && qty > 0) {
                                viewModel.addProduct(
                                    name = prod.name,
                                    category = prod.category,
                                    price = prod.price,
                                    costPrice = cost,
                                    stock = prod.stock + qty,
                                    barcode = prod.barcode,
                                    requiresWeight = prod.requiresWeight
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("حفظ وتحديث رصيد المخزون", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }

    LaunchedEffect(isScanning) {
        if (isScanning) {
            kotlinx.coroutines.delay(2000)
            isScanning = false
            scannedInvoiceSuccess = true
        }
    }
}
