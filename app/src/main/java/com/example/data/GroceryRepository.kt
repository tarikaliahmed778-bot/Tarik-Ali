package com.example.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GroceryRepository(private val db: GroceryDatabase) {

    val allProducts: Flow<List<ProductEntity>> = db.productDao().getAllProducts()
    val allCustomers: Flow<List<CustomerEntity>> = db.customerDao().getAllCustomers()
    val allSales: Flow<List<SaleEntity>> = db.saleDao().getAllSales()
    val allDeletedItems: Flow<List<DeletedItemEntity>> = db.deletedItemDao().getAllDeletedItems()
    val allUsers: Flow<List<UserEntity>> = db.userDao().getAllUsers()
    val allSettings: Flow<List<SettingEntity>> = db.settingDao().getAllSettings()

    fun getProductsByCategory(category: String): Flow<List<ProductEntity>> {
        return if (category == "الكل") {
            db.productDao().getAllProducts()
        } else {
            db.productDao().getProductsByCategory(category)
        }
    }

    suspend fun addProduct(product: ProductEntity): Long {
        return db.productDao().insertProduct(product)
    }

    suspend fun updateProduct(product: ProductEntity) {
        db.productDao().updateProduct(product)
    }

    suspend fun deleteProduct(id: Long) {
        db.productDao().deleteProduct(id)
    }

    suspend fun addCustomer(customer: CustomerEntity): Long {
        return db.customerDao().insertCustomer(customer)
    }

    suspend fun payCustomerDebt(customerId: Long, amount: Double) {
        db.customerDao().payDebt(customerId, amount)
    }

    suspend fun addCustomerDebt(customerId: Long, amount: Double) {
        db.customerDao().addDebt(customerId, amount)
    }

    suspend fun processSale(
        customerId: Long?,
        customerName: String,
        items: List<CartItem>,
        subtotal: Double,
        tax: Double,
        total: Double,
        paymentMethod: String,
        cashierName: String
    ): Long {
        val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale("ar"))
        val formattedDate = dateFormat.format(Date())

        val sale = SaleEntity(
            timestamp = System.currentTimeMillis(),
            formattedDate = formattedDate,
            customerId = customerId,
            customerName = customerName,
            subtotal = subtotal,
            tax = tax,
            total = total,
            paymentMethod = paymentMethod,
            cashierName = cashierName
        )
        val saleId = db.saleDao().insertSale(sale)

        val saleItems = items.map {
            SaleItemEntity(
                saleId = saleId,
                productId = it.product.id,
                productName = it.product.name,
                quantity = it.quantity,
                unitPrice = it.product.price,
                total = it.total
            )
        }
        db.saleDao().insertSaleItems(saleItems)

        // Update product stock
        items.forEach { cartItem ->
            db.productDao().reduceStock(cartItem.product.id, cartItem.quantity.toInt().coerceAtLeast(1))
        }

        // If debt payment, record debt on customer account
        if (paymentMethod == "أجل" && customerId != null) {
            db.customerDao().addDebt(customerId, total)
        }

        return saleId
    }

    suspend fun processReturn(
        productId: Long,
        customerId: Long?,
        quantity: Int,
        returnType: String,
        refundAmount: Double
    ) {
        db.productDao().addStock(productId, quantity)
        if (returnType == "أجل" && customerId != null) {
            db.customerDao().payDebt(customerId, refundAmount)
        }
    }

    suspend fun recordDeletedCartItem(item: CartItem) {
        val deleted = DeletedItemEntity(
            productId = item.product.id,
            productName = item.product.name,
            quantity = item.quantity,
            unitPrice = item.product.price,
            total = item.total
        )
        db.deletedItemDao().insertDeletedItem(deleted)
    }

    suspend fun recordDamagedGoods(product: ProductEntity, quantity: Int, reason: String) {
        db.productDao().reduceStock(product.id, quantity)
        val deletedItem = DeletedItemEntity(
            productId = product.id,
            productName = "${product.name} [تالف/هالك: $reason]",
            quantity = quantity.toDouble(),
            unitPrice = product.price,
            total = product.price * quantity
        )
        db.deletedItemDao().insertDeletedItem(deletedItem)
    }

    suspend fun restoreDeletedItem(deletedId: Long) {
        db.deletedItemDao().removeDeletedItem(deletedId)
    }

    suspend fun clearTrash() {
        db.deletedItemDao().clearAll()
    }

    suspend fun login(username: String, pin: String): UserEntity? {
        return db.userDao().login(username, pin)
    }

    suspend fun addUser(user: UserEntity): Long {
        return db.userDao().insertUser(user)
    }

    suspend fun deleteUser(id: Long) {
        db.userDao().deleteUser(id)
    }

    suspend fun saveSetting(key: String, value: String) {
        db.settingDao().insertSetting(SettingEntity(key, value))
    }
}

data class CartItem(
    val product: ProductEntity,
    var quantity: Double = 1.0
) {
    val total: Double get() = quantity * product.price
}
