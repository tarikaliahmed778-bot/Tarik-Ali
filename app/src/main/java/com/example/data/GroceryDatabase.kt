package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ProductEntity::class,
        CustomerEntity::class,
        SaleEntity::class,
        SaleItemEntity::class,
        DeletedItemEntity::class,
        UserEntity::class,
        SettingEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class GroceryDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun customerDao(): CustomerDao
    abstract fun saleDao(): SaleDao
    abstract fun deletedItemDao(): DeletedItemDao
    abstract fun userDao(): UserDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile
        private var INSTANCE: GroceryDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): GroceryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GroceryDatabase::class.java,
                    "smart_grocery_db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(GroceryDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class GroceryDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(db: GroceryDatabase) {
            // Seed initial products from the prompt/user context
            val productDao = db.productDao()
            productDao.insertAll(
                listOf(
                    ProductEntity(name = "كرت زين 50", category = "كروت شبكة", price = 50.0, costPrice = 47.0, stock = 100, hasBarcode = false),
                    ProductEntity(name = "كرت أوريدو 50", category = "كروت شبكة", price = 50.0, costPrice = 47.0, stock = 80, hasBarcode = false),
                    ProductEntity(name = "كرت إتصالات 50", category = "كروت شبكة", price = 50.0, costPrice = 47.0, stock = 60, hasBarcode = false),
                    ProductEntity(name = "رصيد زين 10", category = "رصيد موبايل", price = 10.0, costPrice = 9.5, stock = 150, hasBarcode = false),
                    ProductEntity(name = "رصيد أوريدو 10", category = "رصيد موبايل", price = 10.0, costPrice = 9.5, stock = 120, hasBarcode = false),
                    ProductEntity(name = "أرز بسمتي 5 كجم", category = "منتجات", price = 45.0, costPrice = 38.0, stock = 50, hasBarcode = true, barcode = "629110001"),
                    ProductEntity(name = "دقيق أبيض ممتاز 10 كجم", category = "منتجات", price = 25.0, costPrice = 20.0, stock = 40, hasBarcode = true, barcode = "629110002"),
                    ProductEntity(name = "طماطم طازجة (كجم)", category = "خضار", price = 12.0, costPrice = 8.0, stock = 100, requiresWeight = true),
                    ProductEntity(name = "خيار بلدي (كجم)", category = "خضار", price = 8.0, costPrice = 5.0, stock = 80, requiresWeight = true),
                    ProductEntity(name = "بطاطس (كجم)", category = "خضار", price = 6.0, costPrice = 3.5, stock = 120, requiresWeight = true),
                    ProductEntity(name = "حليب كامل الدسم 1 ليتر", category = "مواد غذائية", price = 7.5, costPrice = 5.5, stock = 60, hasBarcode = true, barcode = "629110003"),
                    ProductEntity(name = "زيت طبخ نقي 1.5 ليتر", category = "مواد غذائية", price = 18.0, costPrice = 14.0, stock = 35, hasBarcode = true, barcode = "629110004"),
                    ProductEntity(name = "مياه معدنية 6×1.5 ليتر", category = "مشروبات", price = 12.0, costPrice = 9.0, stock = 90, hasBarcode = true, barcode = "629110005"),
                    ProductEntity(name = "عصير برتقال طبيعي 1 ليتر", category = "مشروبات", price = 9.0, costPrice = 6.5, stock = 45, hasBarcode = true, barcode = "629110006")
                )
            )

            // Seed initial customers
            val customerDao = db.customerDao()
            customerDao.insertAll(
                listOf(
                    CustomerEntity(name = "أحمد محمد", phone = "0501234567", debt = 150.0, isRegistered = true, lastPurchase = "قبل 4 أيام"),
                    CustomerEntity(name = "فاطمة علي", phone = "0502345678", debt = 75.0, isRegistered = true, lastPurchase = "قبل يومين"),
                    CustomerEntity(name = "علي سالم", phone = "0503456789", debt = 200.0, isRegistered = true, lastPurchase = "قبل 7 أيام"),
                    CustomerEntity(name = "خالد عبدالله", phone = "0504567890", debt = 0.0, isRegistered = true, lastPurchase = "اليوم")
                )
            )

            // Seed initial cashiers/users
            val userDao = db.userDao()
            userDao.insertAll(
                listOf(
                    UserEntity(username = "أحمد علي", pin = "1234", role = "كاشير", phone = "0501234567", lastLogin = "اليوم 10:30"),
                    UserEntity(username = "فاطمة محمد", pin = "1234", role = "كاشير", phone = "0502345678", lastLogin = "اليوم 11:00"),
                    UserEntity(username = "مدير النظام", pin = "0000", role = "مدير", phone = "0509999999", lastLogin = "أمس")
                )
            )

            // Seed initial settings
            val settingDao = db.settingDao()
            settingDao.insertSetting(SettingEntity("enable_smart_display", "true"))
            settingDao.insertSetting(SettingEntity("enable_weight_scale", "false"))
            settingDao.insertSetting(SettingEntity("weight_scale_type", "manual"))
            settingDao.insertSetting(SettingEntity("shop_name", "بقالة الجودة البركة"))
            settingDao.insertSetting(SettingEntity("shop_phone", "0501234567"))
            settingDao.insertSetting(SettingEntity("invoice_footer", "شكراً لزيارتكم! نعتز بخدمتكم دائماً 💚"))
        }
    }
}
