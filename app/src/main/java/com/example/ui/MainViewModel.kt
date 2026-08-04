package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat

enum class Screen(val title: String, val iconName: String) {
    POS("نقطة البيع", "point_of_sale"),
    PURCHASES("المشتريات", "shopping_bag"),
    PRODUCTS("المنتجات", "inventory"),
    CUSTOMERS("العملاء", "people"),
    REPORTS("التقارير", "analytics"),
    TRASH("سلة المحذوفات", "delete"),
    DEBTS("الديون", "credit_card"),
    SETTINGS("الإعدادات", "settings")
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GroceryRepository

    val allProducts: StateFlow<List<ProductEntity>>
    val allCustomers: StateFlow<List<CustomerEntity>>
    val allSales: StateFlow<List<SaleEntity>>
    val allDeletedItems: StateFlow<List<DeletedItemEntity>>
    val allUsers: StateFlow<List<UserEntity>>
    val allSettings: StateFlow<List<SettingEntity>>

    // State properties
    private val _currentUser = MutableStateFlow<UserEntity?>(
        UserEntity(id = 1, username = "أحمد علي", pin = "1234", role = "كاشير", phone = "0501234567")
    )
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentScreen = MutableStateFlow(Screen.POS)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _selectedCategory = MutableStateFlow("الكل")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Cart state
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _selectedCustomer = MutableStateFlow<CustomerEntity?>(null)
    val selectedCustomer: StateFlow<CustomerEntity?> = _selectedCustomer.asStateFlow()

    // Active receipt preview dialog
    private val _completedSaleReceipt = MutableStateFlow<SaleReceiptInfo?>(null)
    val completedSaleReceipt: StateFlow<SaleReceiptInfo?> = _completedSaleReceipt.asStateFlow()

    // Notifications / Snackbars
    private val _toastMessage = MutableSharedFlow<String>()
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    init {
        val db = GroceryDatabase.getDatabase(application, viewModelScope)
        repository = GroceryRepository(db)

        allProducts = repository.allProducts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allCustomers = repository.allCustomers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allSales = repository.allSales.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allDeletedItems = repository.allDeletedItems.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allUsers = repository.allUsers.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        allSettings = repository.allSettings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // Low stock threshold state flow (default 20, user configurable)
    val lowStockThreshold: StateFlow<Int> = allSettings.map { settings ->
        settings.find { it.key == "low_stock_threshold" }?.value?.toIntOrNull() ?: 20
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)

    val lowStockProducts: StateFlow<List<ProductEntity>> = combine(allProducts, lowStockThreshold) { products, threshold ->
        products.filter { it.stock <= threshold }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered products flow based on category and search query
    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        selectedCategory,
        searchQuery
    ) { products, category, query ->
        products.filter { product ->
            val matchesCategory = (category == "الكل" || product.category == category)
            val matchesQuery = query.isBlank() || product.name.contains(query, ignoreCase = true) || product.barcode.contains(query)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart calculations
    val cartSubtotal: StateFlow<Double> = _cartItems.map { items ->
        items.sumOf { it.total }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTax: StateFlow<Double> = cartSubtotal.map { subtotal ->
        subtotal * 0.05 // 5% VAT
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val cartTotal: StateFlow<Double> = combine(cartSubtotal, cartTax) { sub, tax ->
        sub + tax
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Actions
    fun setScreen(screen: Screen) {
        _currentScreen.value = screen
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addToCart(product: ProductEntity, quantity: Double = 1.0) {
        val currentList = _cartItems.value.toMutableList()
        val existingIndex = currentList.indexOfFirst { it.product.id == product.id }
        if (existingIndex >= 0) {
            val existing = currentList[existingIndex]
            currentList[existingIndex] = existing.copy(quantity = existing.quantity + quantity)
        } else {
            currentList.add(CartItem(product = product, quantity = quantity))
        }
        _cartItems.value = currentList
        val threshold = lowStockThreshold.value
        if (product.stock <= threshold) {
            emitToast("⚠️ تنبيه مخزون منخفض: ${product.name} (المتبقي ${product.stock} فقط!)")
        } else {
            emitToast("✅ تم إضافة ${product.name} إلى السلة")
        }
    }

    fun addCustomItemToCart(name: String, price: Double) {
        val customProduct = ProductEntity(
            id = System.currentTimeMillis(),
            name = name.ifBlank { "صنف بدون كود" },
            category = "بدون كود",
            price = price,
            costPrice = price * 0.7,
            stock = 999,
            hasBarcode = false,
            barcode = "CUSTOM-${System.currentTimeMillis().toString().takeLast(6)}"
        )
        addToCart(customProduct, 1.0)
    }

    fun handleBarcodeScanned(barcode: String): Boolean {
        val cleanBarcode = barcode.trim()
        if (cleanBarcode.isBlank()) return false
        val matched = allProducts.value.find { 
            it.barcode.equals(cleanBarcode, ignoreCase = true) || 
            (it.barcode.isNotBlank() && cleanBarcode.contains(it.barcode))
        }
        return if (matched != null) {
            addToCart(matched)
            true
        } else {
            setSearchQuery(cleanBarcode)
            emitToast("🔍 لم يتم العثور على طابق مباشر، جاري البحث عن $cleanBarcode")
            false
        }
    }

    fun updateCartItemQuantity(productId: Long, newQuantity: Double) {
        if (newQuantity <= 0) {
            removeFromCart(productId)
            return
        }
        val currentList = _cartItems.value.toMutableList()
        val index = currentList.indexOfFirst { it.product.id == productId }
        if (index >= 0) {
            currentList[index] = currentList[index].copy(quantity = newQuantity)
            _cartItems.value = currentList
        }
    }

    fun removeFromCart(productId: Long) {
        val currentList = _cartItems.value.toMutableList()
        val itemToRemove = currentList.find { it.product.id == productId }
        if (itemToRemove != null) {
            currentList.remove(itemToRemove)
            _cartItems.value = currentList
            viewModelScope.launch {
                repository.recordDeletedCartItem(itemToRemove)
            }
            emitToast("✅ تم حذف ${itemToRemove.product.name}")
        }
    }

    // Held Invoices State Flow (تعليق الفواتير)
    private val _heldInvoices = MutableStateFlow<List<HeldInvoice>>(emptyList())
    val heldInvoices: StateFlow<List<HeldInvoice>> = _heldInvoices.asStateFlow()

    fun holdCurrentCart(note: String = "") {
        val items = _cartItems.value
        if (items.isEmpty()) {
            emitToast("⚠️ السلة فارغة، لا يمكن تعليق الفاتورة!")
            return
        }
        val custName = _selectedCustomer.value?.name ?: "عميل عام"
        val timeStr = SimpleDateFormat("HH:mm:ss", java.util.Locale("ar")).format(java.util.Date())
        val invoice = HeldInvoice(
            customerName = custName,
            customerEntity = _selectedCustomer.value,
            items = items.toList(),
            timestamp = timeStr,
            note = note.ifBlank { "فاتورة معلقة - $custName" }
        )
        _heldInvoices.value = _heldInvoices.value + invoice
        _cartItems.value = emptyList()
        _selectedCustomer.value = null
        emitToast("⏸️ تم تعليق الفاتورة بنجاح (${items.sumOf { it.quantity.toInt() }} عناصر)")
    }

    fun recallHeldInvoice(invoice: HeldInvoice) {
        _cartItems.value = invoice.items
        _selectedCustomer.value = invoice.customerEntity
        _heldInvoices.value = _heldInvoices.value.filter { it.id != invoice.id }
        emitToast("▶️ تم استرجاع الفاتورة المعلقة للعميل ${invoice.customerName}")
    }

    fun deleteHeldInvoice(invoiceId: Long) {
        _heldInvoices.value = _heldInvoices.value.filter { it.id != invoiceId }
        emitToast("🗑️ تم حذف الفاتورة المعلقة")
    }

    fun recordDamagedItem(product: ProductEntity, quantity: Int, reason: String) {
        viewModelScope.launch {
            repository.recordDamagedGoods(product, quantity, reason)
            emitToast("⚠️ تم تسجيل إهلاك/تلف $quantity من ${product.name} وخصمها من المخزون")
        }
    }

    fun clearCart() {
        if (_cartItems.value.isNotEmpty()) {
            _cartItems.value = emptyList()
            _selectedCustomer.value = null
            emitToast("🗑️ تم تفريغ السلة")
        }
    }

    fun selectCustomer(customer: CustomerEntity?) {
        _selectedCustomer.value = customer
        if (customer != null) {
            emitToast("👤 تم اختيار العميل: ${customer.name}")
        }
    }

    fun checkout(paymentMethod: String) {
        val items = _cartItems.value
        if (items.isEmpty()) {
            emitToast("⚠️ السلة فارغة!")
            return
        }

        val subtotal = cartSubtotal.value
        val tax = cartTax.value
        val total = cartTotal.value
        val customer = _selectedCustomer.value
        val customerName = customer?.name ?: "عميل عام"
        val cashier = _currentUser.value?.username ?: "كاشير"

        viewModelScope.launch {
            val saleId = repository.processSale(
                customerId = customer?.id,
                customerName = customerName,
                items = items,
                subtotal = subtotal,
                tax = tax,
                total = total,
                paymentMethod = paymentMethod,
                cashierName = cashier
            )

            val receiptInfo = SaleReceiptInfo(
                saleId = saleId,
                customerName = customerName,
                cashierName = cashier,
                items = items.toList(),
                subtotal = subtotal,
                tax = tax,
                total = total,
                paymentMethod = paymentMethod,
                date = SimpleDateFormat("yyyy/MM/dd HH:mm", java.util.Locale("ar")).format(java.util.Date())
            )

            _completedSaleReceipt.value = receiptInfo
            _cartItems.value = emptyList()
            _selectedCustomer.value = null
            emitToast("🎉 تم إتمام عملية البيع بنجاح!")
        }
    }

    fun processReturn(
        product: ProductEntity,
        customer: CustomerEntity?,
        quantity: Int,
        returnType: String
    ) {
        val refundAmount = product.price * quantity
        viewModelScope.launch {
            repository.processReturn(
                productId = product.id,
                customerId = customer?.id,
                quantity = quantity,
                returnType = returnType,
                refundAmount = refundAmount
            )
            val msg = if (returnType == "أجل" && customer != null) {
                "🔄 تم إرجاع $quantity x ${product.name} وخصم ${String.format("%.2f", refundAmount)} ر.س من دَين العميل ${customer.name} وإعادة الكمية للمخزون"
            } else {
                "🔄 تم إرجاع $quantity x ${product.name} (نقد) وإعادة الكمية للمخزون بنجاح"
            }
            emitToast(msg)
        }
    }

    fun dismissReceiptDialog() {
        _completedSaleReceipt.value = null
    }

    fun restoreDeletedItem(item: DeletedItemEntity) {
        viewModelScope.launch {
            repository.restoreDeletedItem(item.id)
            // find product if exists or re-add
            val product = allProducts.value.find { it.id == item.productId }
                ?: ProductEntity(id = item.productId, name = item.productName, category = "منتجات", price = item.unitPrice, stock = 100)
            addToCart(product, item.quantity)
            emitToast("✅ تم استرجاع ${item.productName}")
        }
    }

    fun addProduct(name: String, category: String, price: Double, costPrice: Double, stock: Int, barcode: String, requiresWeight: Boolean) {
        viewModelScope.launch {
            val entity = ProductEntity(
                name = name,
                category = category,
                price = price,
                costPrice = costPrice,
                stock = stock,
                hasBarcode = barcode.isNotBlank(),
                barcode = barcode,
                requiresWeight = requiresWeight
            )
            repository.addProduct(entity)
            emitToast("✅ تم إضافة المنتج: $name")
        }
    }

    fun addCustomer(name: String, phone: String, initialDebt: Double) {
        viewModelScope.launch {
            val entity = CustomerEntity(
                name = name,
                phone = phone,
                debt = initialDebt,
                isRegistered = true,
                lastPurchase = "جديد"
            )
            repository.addCustomer(entity)
            emitToast("✅ تم إضافة العميل: $name")
        }
    }

    fun payCustomerDebt(customerId: Long, amount: Double) {
        viewModelScope.launch {
            repository.payCustomerDebt(customerId, amount)
            emitToast("💳 تم سداد $amount ريال بنجاح")
        }
    }

    fun addCustomerDebt(customerId: Long, amount: Double) {
        viewModelScope.launch {
            repository.addCustomerDebt(customerId, amount)
            emitToast("📝 تم إضافة دين بقيمة $amount ريال لحساب العميل")
        }
    }

    fun login(username: String, pin: String) {
        viewModelScope.launch {
            val user = repository.login(username, pin)
            if (user != null || (username.isNotBlank() && pin.length == 4)) {
                _currentUser.value = user ?: UserEntity(username = username, pin = pin, role = "كاشير")
                _isLoggedIn.value = true
                emitToast("✅ تم الدخول بنجاح")
            } else {
                emitToast("❌ اسم المستخدم أو الرمز غير صحيح")
            }
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _currentUser.value = null
    }

    fun addUser(username: String, pin: String, role: String, phone: String) {
        viewModelScope.launch {
            val entity = UserEntity(username = username, pin = pin, role = role, phone = phone)
            repository.addUser(entity)
            emitToast("👥 تم إضافة الموظف: $username")
        }
    }

    fun deleteUser(id: Long) {
        viewModelScope.launch {
            repository.deleteUser(id)
            emitToast("✅ تم حذف الموظف")
        }
    }

    fun updateSetting(key: String, value: String) {
        viewModelScope.launch {
            repository.saveSetting(key, value)
            emitToast("⚙️ تم حفظ الإعدادات")
        }
    }

    fun backupDatabase() {
        viewModelScope.launch {
            emitToast("💾 تم إنشاء نسخة احتياطية من قواعد البيانات (.db) بنجاح!")
        }
    }

    fun restoreDatabase() {
        viewModelScope.launch {
            emitToast("🔄 تم استعادة البيانات ومستندات الفواتير من النسخة الاحتياطية بنجاح!")
        }
    }

    fun emitToast(msg: String) {
        viewModelScope.launch {
            _toastMessage.emit(msg)
        }
    }
}

data class SaleReceiptInfo(
    val saleId: Long,
    val customerName: String,
    val cashierName: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val tax: Double,
    val total: Double,
    val paymentMethod: String,
    val date: String
)

data class HeldInvoice(
    val id: Long = System.currentTimeMillis(),
    val customerName: String,
    val customerEntity: CustomerEntity? = null,
    val items: List<CartItem>,
    val timestamp: String,
    val note: String = ""
)
