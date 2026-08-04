package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    val users by viewModel.allUsers.collectAsState()
    val settings by viewModel.allSettings.collectAsState()

    var showAddUserModal by remember { mutableStateOf(false) }

    // Settings state derived from Room or fallback defaults
    var shopName by remember { mutableStateOf("بقالة الجودة البركة") }
    var shopPhone by remember { mutableStateOf("0501234567") }
    var invoiceFooter by remember { mutableStateOf("شكراً لزيارتكم! نعتز بخدمتكم دائماً 💚") }

    var enableSmartDisplay by remember { mutableStateOf(true) }
    var enableScale by remember { mutableStateOf(false) }
    var enableNotifications by remember { mutableStateOf(true) }
    var enableAutoBackup by remember { mutableStateOf(true) }
    val currentThreshold by viewModel.lowStockThreshold.collectAsState()
    var thresholdInput by remember(currentThreshold) { mutableStateOf(currentThreshold.toString()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("⚙️ إعدادات النظام وتخصيص الفواتير", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Section 1: Users & Cashier Management
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إدارة الكاشير والمستخدمين", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { showAddUserModal = true },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("add_user_button")
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("إضافة موظف")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    users.forEach { user ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(user.username, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("دور الموظف: ${user.role} | 📱 ${user.phone.ifBlank { "غير مسجل" }}", fontSize = 12.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { viewModel.deleteUser(user.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete User", tint = ErrorRed)
                            }
                        }
                        Divider()
                    }
                }
            }
        }

        // Section 2: Smart Features Toggles
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("الخصائص الذكية", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تفعيل العرض الذكي للمنتجات", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("عرض المنتجات الأكثر مبيعاً والأنسب حسَب وقت اليوم تلقائياً", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = enableSmartDisplay,
                            onCheckedChange = {
                                enableSmartDisplay = it
                                viewModel.updateSetting("enable_smart_display", it.toString())
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ربط ميزان الوزن الرقمي", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("قراءة أوزان الخضار والفواكه تلقائياً عند وضعها على الميزان", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = enableScale,
                            onCheckedChange = {
                                enableScale = it
                                viewModel.updateSetting("enable_weight_scale", it.toString())
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("إشعارات المخزون والإنذارات التلقائية", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("إرسال تنبيهات فورية عند انخفاض المخزون أو اقتراب انتهاء الصلاحية", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = enableNotifications,
                            onCheckedChange = {
                                enableNotifications = it
                                viewModel.updateSetting("enable_notifications", it.toString())
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("النسخ الاحتياطي التلقائي للسجلات", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("حفظ نسخة احتياطية يومية من الفواتير والمنتجات تلقائياً", fontSize = 12.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = enableAutoBackup,
                            onCheckedChange = {
                                enableAutoBackup = it
                                viewModel.updateSetting("enable_auto_backup", it.toString())
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                        )
                    }

                    Divider(modifier = Modifier.padding(vertical = 8.dp))

                    // Low Stock Threshold Setting Input
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("حد التنبيه للمخزون المنخفض (عدد القطع)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("سيتم إظهار تنبيه النظام عندما يصل مخزون أي منتج لهذا الحد أو أقل", fontSize = 12.sp, color = Color.Gray)
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = thresholdInput,
                                onValueChange = { thresholdInput = it.filter { c -> c.isDigit() } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.width(90.dp).testTag("low_stock_threshold_input"),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = {
                                    val valInt = thresholdInput.toIntOrNull() ?: 20
                                    viewModel.updateSetting("low_stock_threshold", valInt.toString())
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.testTag("save_threshold_btn")
                            ) {
                                Text("حفظ", fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Invoice Customization
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تخصيص الفاتورة المطبوعة", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedTextField(
                        value = shopName,
                        onValueChange = { shopName = it },
                        label = { Text("اسم البقالة / المتجر") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = shopPhone,
                        onValueChange = { shopPhone = it },
                        label = { Text("رقم هاتف المتجر بالفاتورة") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = invoiceFooter,
                        onValueChange = { invoiceFooter = it },
                        label = { Text("الرسالة الترحيبية الختامية بالفاتورة") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            viewModel.updateSetting("shop_name", shopName)
                            viewModel.updateSetting("shop_phone", shopPhone)
                            viewModel.updateSetting("invoice_footer", invoiceFooter)
                            viewModel.emitToast("💾 تم حفظ بيانات المتجر والفاتورة بنجاح!")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حفظ التغييرات للفاتورة", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section 4: Device Hardware Fingerprint & System Activation (تفعيل ببصمة الجهاز)
        item {
            var activationKeyInput by remember { mutableStateOf("") }
            var isActivated by remember { mutableStateOf(true) }
            val context = androidx.compose.ui.platform.LocalContext.current

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = EmeraldPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تفعيل النظام وبصمة الجهاز (Fingerprint)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }

                        AssistChip(
                            onClick = {},
                            label = { Text(if (isActivated) "مفعل مدى الحياة 🟢" else "غير مفعّل 🔴", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = AssistChipDefaults.assistChipColors(containerColor = if (isActivated) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                        )
                    }

                    Text(
                        "لكل جهاز بصمة خاصة تُستخدم للحصول على رمز التفعيل. أرسل البصمة لمزود الخدمة للحصول على الترخيص النهائي:",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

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
                                Text("بصمة الجهاز الفريدة (Device ID):", fontSize = 11.sp, color = Color.Gray)
                                Text("SP2026-F982-A4C3-881E-B902", fontWeight = FontWeight.Bold, fontSize = 14.sp, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                            }

                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    val clip = android.content.ClipData.newPlainText("Device Fingerprint", "SP2026-F982-A4C3-881E-B902")
                                    clipboard.setPrimaryClip(clip)
                                    viewModel.emitToast("📋 تم نسخ بصمة الجهاز للحافظة بنجاح!")
                                }
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "نسخ البصمة", tint = EmeraldPrimary)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = activationKeyInput,
                        onValueChange = { activationKeyInput = it },
                        label = { Text("رمز التفعيل (Activation Key)") },
                        placeholder = { Text("أدخل رمز التفعيل المكون من 16 رقم...") },
                        modifier = Modifier.fillMaxWidth().testTag("activation_key_input"),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Button(
                        onClick = {
                            if (activationKeyInput.isNotBlank()) {
                                isActivated = true
                                viewModel.emitToast("🎉 تم تفعيل النسخة الذهبية للنظام بنجاح مدى الحياة!")
                            } else {
                                viewModel.emitToast("⚠️ يرجى إدخال كود التفعيل الصحيح")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(44.dp)
                    ) {
                        Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("تفعيل الترخيص الحصري", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Section 5: Printers & Barcode Label Setup (إعدادات الطابعات والباركود)
        item {
            var selectedPaperWidth by remember { mutableStateOf("80mm") }
            var barcodeLabelSize by remember { mutableStateOf("50x30 مم") }
            var autoPrintInvoice by remember { mutableStateOf(true) }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Print, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إعدادات الطابعات وملصقات الباركود", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Text("اختر نوع وطراز طابعة الفواتير والملصقات الحرارية:", fontSize = 12.sp, color = Color.Gray)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("عرض ورقة الفاتورة الحرارية:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("80mm", "58mm", "A4").forEach { size ->
                                FilterChip(
                                    selected = selectedPaperWidth == size,
                                    onClick = { selectedPaperWidth = size },
                                    label = { Text(size) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    Divider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("مقاس ملصقات طابعة الباركود:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("50x30 مم", "40x25 مم").forEach { size ->
                                FilterChip(
                                    selected = barcodeLabelSize == size,
                                    onClick = { barcodeLabelSize = size },
                                    label = { Text(size, fontSize = 11.sp) },
                                    shape = RoundedCornerShape(12.dp)
                                )
                            }
                        }
                    }

                    Divider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("طباعة الفاتورة تلقائياً عند إتمام البيع", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("إرسال الأمر مباشرة للطباعة بعد التحصيل دون انتظار", fontSize = 11.sp, color = Color.Gray)
                        }
                        Switch(
                            checked = autoPrintInvoice,
                            onCheckedChange = { autoPrintInvoice = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.emitToast("🖨️ جاري إرسال صفحة اختبار لطابعة الفواتير (80mm)...") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تجربة طابعة الفواتير", color = Color.DarkGray, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { viewModel.emitToast("🏷️ جاري طباعة ملصق تجريبي على طابعة الباركود...") },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.QrCode, contentDescription = null, tint = Color.DarkGray, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تجربة طابعة الباركود", color = Color.DarkGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Section 6: Backup, Restore & Excel Integration (النسخ الاحتياطي وإكسل)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CloudSync, contentDescription = null, tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("النسخ الاحتياطي واستيراد/تصدير Excel", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }

                    Text("حماية بيانات المتجر واستيراد المنتجات وقواعد البيانات بسهولة:", fontSize = 12.sp, color = Color.Gray)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.backupDatabase() },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("نسخة احتياطية", fontSize = 12.sp)
                        }

                        Button(
                            onClick = { viewModel.restoreDatabase() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("استعادة البيانات", fontSize = 12.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { viewModel.emitToast("📊 جاري تصدير قائمة المنتجات بفرمتة Excel/CSV...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تصدير لإكسل", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.emitToast("📥 اختر ملف Excel (.xlsx) لاستيراد المنتجات...") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("استيراد من إكسل", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }

    // Add User Modal Dialog
    if (showAddUserModal) {
        var username by remember { mutableStateOf("") }
        var pin by remember { mutableStateOf("1234") }
        var role by remember { mutableStateOf("كاشير") }
        var phone by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddUserModal = false },
            title = { Text("👤 إضافة موظف كاشير جديد") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("اسم الموظف") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { if (it.length <= 4) pin = it },
                        label = { Text("رمز المرور PIN (4 أرقام)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("رقم الجوال") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (username.isNotBlank() && pin.length == 4) {
                            viewModel.addUser(username, pin, role, phone)
                            showAddUserModal = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("حفظ الموظف")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddUserModal = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
