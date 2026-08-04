package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val price: Double,
    val costPrice: Double = 0.0,
    val stock: Int,
    val hasBarcode: Boolean = false,
    val barcode: String = "",
    val requiresWeight: Boolean = false,
    val expiryDate: String? = null,
    val productionDate: String? = null
)

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val debt: Double = 0.0,
    val isRegistered: Boolean = true,
    val lastPurchase: String = "",
    val totalPurchases: Int = 0
)

@Entity(tableName = "sales")
data class SaleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String = "",
    val customerId: Long? = null,
    val customerName: String = "عميل عام",
    val subtotal: Double,
    val tax: Double,
    val total: Double,
    val paymentMethod: String, // "نقد", "أجل", "بطاقة"
    val cashierName: String = "أحمد علي"
)

@Entity(tableName = "sale_items")
data class SaleItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val saleId: Long,
    val productId: Long,
    val productName: String,
    val quantity: Double,
    val unitPrice: Double,
    val total: Double
)

@Entity(tableName = "deleted_items")
data class DeletedItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productId: Long,
    val productName: String,
    val quantity: Double,
    val unitPrice: Double,
    val total: Double,
    val deletedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val pin: String,
    val role: String = "كاشير",
    val phone: String = "",
    val lastLogin: String? = null,
    val salesCount: Int = 0,
    val totalSales: Double = 0.0
)

@Entity(tableName = "settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String
)
