package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val role: String, // "customer", "provider", "admin"
    val name: String,
    val email: String,
    val phone: String,
    val address: String? = null,
    val joinedAt: String = System.currentTimeMillis().toString()
)

@Entity(tableName = "providers")
data class ProviderEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val serviceCategory: String,
    val experience: Int, // in years
    val serviceCharge: Int, // in Rupees or any currency
    val status: String, // "pending", "approved", "rejected", "blocked"
    val rating: Float = 5.0f,
    val isAvailable: Boolean = true
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val customerId: String,
    val providerId: String,
    val serviceCategory: String,
    val bookingDate: String, // "13th June, 2026"
    val timeSlot: String, // "10:00 AM - 12:00 PM"
    val status: String, // "pending", "approved", "completed", "cancelled_by_customer", "cancelled_by_provider"
    val totalAmount: Int,
    val paymentStatus: String, // "pending", "paid"
    val notes: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_categories")
data class ServiceCategoryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val iconName: String, // Material Icon name or descriptor
    val description: String,
    val basePrice: Int
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val bookingId: String,
    val providerId: String,
    val customerName: String,
    val rating: Float,
    val comment: String,
    val timestamp: Long = System.currentTimeMillis()
)
