package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class SevaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = SevaRepository(db)

    // Current logged-in user state
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    // Current logged-in user's provider account state (if role is provider)
    private val _currentProvider = MutableStateFlow<ProviderEntity?>(null)
    val currentProvider: StateFlow<ProviderEntity?> = _currentProvider.asStateFlow()

    // Global Collections
    val categories: StateFlow<List<ServiceCategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val providers: StateFlow<List<ProviderEntity>> = repository.providers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<BookingEntity>> = repository.bookings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.users
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReviews: StateFlow<List<ReviewEntity>> = repository.reviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered flows
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    val filteredProviders: StateFlow<List<ProviderEntity>> = combine(providers, _selectedCategory) { provs, selectedCat ->
        if (selectedCat == null) {
            provs.filter { it.status == "approved" }
        } else {
            provs.filter { it.serviceCategory.equals(selectedCat, ignoreCase = true) && it.status == "approved" }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Notifications reactive for current user
    val userNotifications: StateFlow<List<NotificationEntity>> = _currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getNotificationsForUser(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Bookings for user or provider
    val userBookings: StateFlow<List<BookingEntity>> = combine(_currentUser, _currentProvider, allBookings) { user, provider, bookings ->
        if (user == null) {
            emptyList()
        } else {
            when (user.role) {
                "admin" -> bookings
                "provider" -> bookings.filter { it.providerId == (provider?.id ?: "") }
                else -> bookings.filter { it.customerId == user.id }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Automatically set Rohit Sharma (default Customer) as initial login to render UI immediately
        viewModelScope.launch {
            loginWithEmail("rohit@seva.com")
        }
    }

    fun selectCategory(catName: String?) {
        _selectedCategory.value = catName
    }

    suspend fun loginWithEmail(email: String): Boolean {
        val user = repository.getUserByEmail(email)
        return if (user != null) {
            _currentUser.value = user
            if (user.role == "provider") {
                _currentProvider.value = repository.getProviderByUserId(user.id)
            } else {
                _currentProvider.value = null
            }
            // Send feedback
            repository.addNotification(
                userId = user.id,
                title = "Logged in successfully",
                message = "Welcome back, ${user.name}! You are logged in as a ${user.role}."
            )
            true
        } else {
            false
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentProvider.value = null
    }

    // Interactive user registration
    fun registerNewUser(name: String, email: String, phone: String, role: String, address: String?, callback: (Boolean) -> Unit) {
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                callback(false)
                return@launch
            }

            val newUser = UserEntity(
                id = "user_" + UUID.randomUUID().toString().take(6),
                role = role,
                name = name,
                email = email,
                phone = phone,
                address = address
            )
            repository.saveUser(newUser)

            // If partner, also create provider registry pending approval
            if (role == "provider") {
                val newProvider = ProviderEntity(
                    id = "prov_" + UUID.randomUUID().toString().take(6),
                    userId = newUser.id,
                    serviceCategory = "Cleaning", // default, user can select/change
                    experience = 2,
                    serviceCharge = 300,
                    status = "pending", // require admin approval!
                    rating = 5.0f,
                    isAvailable = true
                )
                repository.saveProvider(newProvider)
            }

            // Automate login
            loginWithEmail(email)
            callback(true)
        }
    }

    // Customer books an appointment
    fun createBooking(provider: ProviderEntity, date: String, slot: String, notes: String?) {
        viewModelScope.launch {
            val customer = _currentUser.value ?: return@launch
            val booking = BookingEntity(
                id = "bk_" + UUID.randomUUID().toString().take(6),
                customerId = customer.id,
                providerId = provider.id,
                serviceCategory = provider.serviceCategory,
                bookingDate = date,
                timeSlot = slot,
                status = "pending",
                totalAmount = provider.serviceCharge,
                paymentStatus = "pending",
                notes = notes
            )
            repository.bookAppointment(booking)
        }
    }

    // Provider accepts/declines, Customer cancels, or Provider finishes status updates
    fun updateBookingStatus(bookingId: String, status: String) {
        viewModelScope.launch {
            repository.updateBookingStatus(bookingId, status)
        }
    }

    // Add Review & update rating
    fun submitReview(bookingId: String, providerId: String, rating: Float, comment: String) {
        viewModelScope.launch {
            val customer = _currentUser.value ?: return@launch
            val review = ReviewEntity(
                bookingId = bookingId,
                providerId = providerId,
                customerName = customer.name,
                rating = rating,
                comment = comment
            )
            repository.insertReviewAndRecalculateProviderRating(review)
            
            // Auto update booking payment or review tags if required
            // For feedback
            repository.addNotification(
                userId = customer.id,
                title = "Review submitted!",
                message = "Thank you for rating your service experience. Your feedback keeps DeepGo high quality."
            )
        }
    }

    // Admin updates Provider profile status ("approved", "rejected", "blocked")
    fun updateProviderStatus(providerId: String, newStatus: String) {
        viewModelScope.launch {
            repository.getProviderById(providerId)?.let { provider ->
                val updated = provider.copy(status = newStatus)
                repository.updateProvider(updated)
                
                // Notify provider of the status change
                repository.addNotification(
                    userId = provider.userId,
                    title = "Partner Account Status updated",
                    message = "Your provider registration is officially: ${newStatus.uppercase()}."
                )
            }
        }
    }

    // Mark notifications as read
    fun markNotificationAsRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    // Quick Switch Profile for demo ease
    fun quickSwitchProfile(user: UserEntity) {
        viewModelScope.launch {
            loginWithEmail(user.email)
        }
    }
}
