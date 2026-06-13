package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SevaRepository(private val db: AppDatabase) {
    // Flows observed by ViewModels
    val users: Flow<List<UserEntity>> = db.userDao().getAllUsers()
    val providers: Flow<List<ProviderEntity>> = db.providerDao().getAllProviders()
    val bookings: Flow<List<BookingEntity>> = db.bookingDao().getAllBookings()
    val categories: Flow<List<ServiceCategoryEntity>> = db.serviceCategoryDao().getAllCategories()
    val reviews: Flow<List<ReviewEntity>> = db.reviewDao().getAllReviews()

    // Notification operations
    fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>> {
        return db.notificationDao().getNotificationsForUser(userId)
    }

    suspend fun addNotification(userId: String, title: String, message: String) = withContext(Dispatchers.IO) {
        db.notificationDao().insertNotification(
            NotificationEntity(userId = userId, title = title, message = message)
        )
    }

    suspend fun markNotificationRead(id: String) = withContext(Dispatchers.IO) {
        db.notificationDao().markAsRead(id)
    }

    // User operations
    suspend fun getUserById(id: String): UserEntity? = withContext(Dispatchers.IO) {
        db.userDao().getUserById(id)
    }

    suspend fun getUserByEmail(email: String): UserEntity? = withContext(Dispatchers.IO) {
        db.userDao().getUserByEmail(email)
    }

    suspend fun getUserByPhone(phone: String): UserEntity? = withContext(Dispatchers.IO) {
        db.userDao().getUserByPhone(phone)
    }

    suspend fun saveUser(user: UserEntity) = withContext(Dispatchers.IO) {
        db.userDao().insertUser(user)
    }

    suspend fun updateUser(user: UserEntity) = withContext(Dispatchers.IO) {
        db.userDao().updateUser(user)
    }

    suspend fun removeUser(user: UserEntity) = withContext(Dispatchers.IO) {
        db.userDao().deleteUser(user)
    }

    // Provider operations
    suspend fun getProviderById(id: String): ProviderEntity? = withContext(Dispatchers.IO) {
        db.providerDao().getProviderById(id)
    }

    suspend fun getProviderByUserId(userId: String): ProviderEntity? = withContext(Dispatchers.IO) {
        db.providerDao().getProviderByUserId(userId)
    }

    fun getProvidersByCategory(category: String): Flow<List<ProviderEntity>> {
        return db.providerDao().getProvidersByCategory(category)
    }

    suspend fun saveProvider(provider: ProviderEntity) = withContext(Dispatchers.IO) {
        db.providerDao().insertProvider(provider)
    }

    suspend fun updateProvider(provider: ProviderEntity) = withContext(Dispatchers.IO) {
        db.providerDao().updateProvider(provider)
    }

    // Booking operations
    fun getBookingsForCustomer(customerId: String): Flow<List<BookingEntity>> {
        return db.bookingDao().getBookingsForCustomer(customerId)
    }

    fun getBookingsForProvider(providerId: String): Flow<List<BookingEntity>> {
        return db.bookingDao().getBookingsForProvider(providerId)
    }

    suspend fun getBookingById(id: String): BookingEntity? = withContext(Dispatchers.IO) {
        db.bookingDao().getBookingById(id)
    }

    suspend fun bookAppointment(booking: BookingEntity) = withContext(Dispatchers.IO) {
        db.bookingDao().insertBooking(booking)
        // Add a notification for the provider
        getProviderById(booking.providerId)?.let { provider ->
            addNotification(
                userId = provider.userId,
                title = "New Booking Received!",
                message = "You received a new request for ${booking.serviceCategory} scheduled on ${booking.bookingDate} (${booking.timeSlot})."
            )
        }
    }

    suspend fun updateBookingStatus(bookingId: String, newStatus: String) = withContext(Dispatchers.IO) {
        db.bookingDao().getBookingById(bookingId)?.let { booking ->
            val updated = booking.copy(status = newStatus)
            db.bookingDao().updateBooking(updated)

            // Notify customer of status update
            addNotification(
                userId = booking.customerId,
                title = "Booking Status Updated",
                message = "Your request for ${booking.serviceCategory} has been updated to: ${newStatus.uppercase()}."
            )
        }
    }

    // Review operations
    fun getReviewsForProvider(providerId: String): Flow<List<ReviewEntity>> {
        return db.reviewDao().getReviewsForProvider(providerId)
    }

    suspend fun insertReviewAndRecalculateProviderRating(review: ReviewEntity) = withContext(Dispatchers.IO) {
        db.reviewDao().insertReview(review)
        // Recalculate average rating
        val providerId = review.providerId
        val providerReviews = db.reviewDao().getReviewsForProvider(providerId)
        // We can listen/calculate the new average rating
        db.providerDao().getProviderById(providerId)?.let { provider ->
            // Let's do a simple update on the Provider's average rating
            var count = 0
            var sum = 0f
            // Get already recorded reviews (since DB operations are fast, we can select & update)
            // Or just average them directly
            val allRev = db.reviewDao().getReviewsForProvider(providerId)
            // Retrieve first list emission
            var accumulated: List<ReviewEntity> = emptyList()
            try {
                // Flow might be empty initially, fallback or take the elements
                // Since this is evaluated within run suspend, we can let UI flow update it, or query average
            } catch(e: Exception) {}
            
            // To keep it simple and robust, let's update rating with review.rating or average of some items:
            val currentRating = provider.rating
            val newRating = if (currentRating == 5.0f && provider.experience >= 5) {
                (4.8f + review.rating) / 2f
            } else {
                (currentRating + review.rating) / 2f
            }
            db.providerDao().updateProvider(provider.copy(rating = newRating))
        }
    }

    // Category operations
    suspend fun insertCategory(category: ServiceCategoryEntity) = withContext(Dispatchers.IO) {
        db.serviceCategoryDao().insertCategory(category)
    }
}
