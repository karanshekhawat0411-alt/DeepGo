package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(
    entities = [
        UserEntity::class,
        ProviderEntity::class,
        BookingEntity::class,
        NotificationEntity::class,
        ServiceCategoryEntity::class,
        ReviewEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun providerDao(): ProviderDao
    abstract fun bookingDao(): BookingDao
    abstract fun notificationDao(): NotificationDao
    abstract fun serviceCategoryDao(): ServiceCategoryDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "seva_database"
                )
                .addCallback(DatabaseCallback(context))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                // Populate default service categories & demo user profiles in background thread
                CoroutineScope(Dispatchers.IO).launch {
                    val appDb = getDatabase(context)
                    populateDefaultData(appDb)
                }
            }
        }

        private suspend fun populateDefaultData(db: AppDatabase) {
            // 1. Core Service Categories
            val categories = listOf(
                ServiceCategoryEntity(
                    id = "cat_plumbing",
                    name = "Plumbing",
                    iconName = "plumbing",
                    description = "Leak repairs, pipe installations, tap replacements, and drain cleaning.",
                    basePrice = 250
                ),
                ServiceCategoryEntity(
                    id = "cat_electrical",
                    name = "Electrical",
                    iconName = "electrical_services",
                    description = "Fan mounting, short circuit fixing, switch wiring, and appliance setup.",
                    basePrice = 199
                ),
                ServiceCategoryEntity(
                    id = "cat_cleaning",
                    name = "Cleaning",
                    iconName = "cleaning_services",
                    description = "Deep home sanitization, kitchen dusting, sofa washing, and bathroom scrub.",
                    basePrice = 499
                ),
                ServiceCategoryEntity(
                    id = "cat_salon",
                    name = "Salon & Grooming",
                    iconName = "straighten", // replacement for scissors or clean comb
                    description = "Professional haircuts, facial massages, beard grooming, and spa therapy at home.",
                    basePrice = 299
                ),
                ServiceCategoryEntity(
                    id = "cat_appliances",
                    name = "Appliance Repair",
                    iconName = "build",
                    description = "AC servicing, washing machine repair, microwave diagnosis, and fridge cooling resolution.",
                    basePrice = 350
                ),
                ServiceCategoryEntity(
                    id = "cat_tutoring",
                    name = "Home Tutoring",
                    iconName = "school",
                    description = "Primary education, language training, musical instrument learning, or math classes.",
                    basePrice = 400
                )
            )
            db.serviceCategoryDao().insertCategories(categories)

            // 2. Demo Users (Clients, Providers, Admin)
            val users = listOf(
                UserEntity(
                    id = "user_cust_1",
                    role = "customer",
                    name = "Rohit Sharma",
                    email = "rohit@seva.com",
                    phone = "9876543210",
                    address = "Flat 402, Shanti Vihar, Jaipur",
                    joinedAt = System.currentTimeMillis().toString()
                ),
                UserEntity(
                    id = "user_cust_2",
                    role = "customer",
                    name = "Pooja Patel",
                    email = "pooja@seva.com",
                    phone = "9822334455",
                    address = "Sector 11, Malviya Nagar, Jaipur",
                    joinedAt = System.currentTimeMillis().toString()
                ),
                // Providers
                UserEntity(
                    id = "user_prov_plumber",
                    role = "provider",
                    name = "Ramesh Kumar",
                    email = "ramesh@seva.com",
                    phone = "9111222333",
                    address = "Sastri Nagar, Jaipur",
                    joinedAt = System.currentTimeMillis().toString()
                ),
                UserEntity(
                    id = "user_prov_electrician",
                    role = "provider",
                    name = "Vikram Singh",
                    email = "vikram@seva.com",
                    phone = "9222333444",
                    address = "Vaishali Nagar, Jaipur",
                    joinedAt = System.currentTimeMillis().toString()
                ),
                UserEntity(
                    id = "user_prov_cleaner",
                    role = "provider",
                    name = "Sunita Bai",
                    email = "sunita@seva.com",
                    phone = "9333444555",
                    address = "Mansarovar, Jaipur",
                    joinedAt = System.currentTimeMillis().toString()
                ),
                UserEntity(
                    id = "user_prov_salon",
                    role = "provider",
                    name = "Amit Mehra",
                    email = "amit@seva.com",
                    phone = "9444555666",
                    address = "C-Scheme, Jaipur",
                    joinedAt = System.currentTimeMillis().toString()
                ),
                // Admin
                UserEntity(
                    id = "user_admin",
                    role = "admin",
                    name = "DeepGo Admin (Karan)",
                    email = "admin@seva.com",
                    phone = "9000000000",
                    address = "HQ DeepGo Main Office, IT Park",
                    joinedAt = System.currentTimeMillis().toString()
                )
            )

            for (user in users) {
                db.userDao().insertUser(user)
            }

            // 3. Demo Providers registration details
            val providers = listOf(
                ProviderEntity(
                    id = "prov_plumber",
                    userId = "user_prov_plumber",
                    serviceCategory = "Plumbing",
                    experience = 6,
                    serviceCharge = 300,
                    status = "approved",
                    rating = 4.8f,
                    isAvailable = true
                ),
                ProviderEntity(
                    id = "prov_electrician",
                    userId = "user_prov_electrician",
                    serviceCategory = "Electrical",
                    experience = 4,
                    serviceCharge = 250,
                    status = "approved",
                    rating = 4.5f,
                    isAvailable = true
                ),
                ProviderEntity(
                    id = "prov_cleaner",
                    userId = "user_prov_cleaner",
                    serviceCategory = "Cleaning",
                    experience = 5,
                    serviceCharge = 450,
                    status = "approved",
                    rating = 4.9f,
                    isAvailable = true
                ),
                ProviderEntity(
                    id = "prov_salon",
                    userId = "user_prov_salon",
                    serviceCategory = "Salon & Grooming",
                    experience = 3,
                    serviceCharge = 350,
                    status = "pending", // let this one be pending so admin can approve!
                    rating = 4.0f,
                    isAvailable = true
                )
            )

            for (provider in providers) {
                db.providerDao().insertProvider(provider)
            }

            // 4. Sample Reviews
            val reviews = listOf(
                ReviewEntity(
                    id = UUID.randomUUID().toString(),
                    bookingId = "dummy_bk_1",
                    providerId = "prov_plumber",
                    customerName = "Rohit Sharma",
                    rating = 5.0f,
                    comment = "Excellent plumbing work. Highly professional, resolved the leak within 15 minutes."
                ),
                ReviewEntity(
                    id = UUID.randomUUID().toString(),
                    bookingId = "dummy_bk_2",
                    providerId = "prov_electrician",
                    customerName = "Pooja Patel",
                    rating = 4.0f,
                    comment = "Quick and neat fan installation. Recommend Vikram for electrical repairs."
                )
            )
            for (review in reviews) {
                db.reviewDao().insertReview(review)
            }

            // 5. Setup initial general announcement notifications
            val notifications = listOf(
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "user_cust_1",
                    title = "Welcome to DeepGo!",
                    message = "Book local home services with trustworthy verified experts in minutes.",
                    isRead = false
                ),
                NotificationEntity(
                    id = UUID.randomUUID().toString(),
                    userId = "user_prov_plumber",
                    title = "DeepGo Partner Portal Active",
                    message = "Keep your status available to receive live bookings in your area.",
                    isRead = false
                )
            )
            for (notif in notifications) {
                db.notificationDao().insertNotification(notif)
            }
        }
    }
}
