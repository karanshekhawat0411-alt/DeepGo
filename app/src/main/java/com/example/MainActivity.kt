package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.data.*
import com.example.ui.SevaViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("seva_main_scaffold")
                ) { innerPadding ->
                    SevaAppContainer(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SevaAppContainer(
    modifier: Modifier = Modifier,
    viewModel: SevaViewModel = viewModel()
) {
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    var showProfileSwitcher by remember { mutableStateOf(false) }
    var showRegisterDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Header Bar
        Surface(
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Logo & Branding
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Build,
                        contentDescription = "DeepGo Logo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "DeepGo",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Instant Local Services",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Active Profile Display & Switching Control
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable { showProfileSwitcher = !showProfileSwitcher }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = when (currentUser?.role) {
                            "admin" -> Icons.Default.Settings
                            "provider" -> Icons.Default.Face
                            else -> Icons.Default.Person
                        },
                        contentDescription = "User Icon",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = currentUser?.name ?: "Guest",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 100.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (showProfileSwitcher) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Arrow",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Expanded Profile Switcher Panel
        AnimatedVisibility(
            visible = showProfileSwitcher,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Surface(
                tonalElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Demo Identity Switcher",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Switch between customer, provider, and administrator roles to test corresponding dashboards safely",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // User profiles list
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        items(allUsers) { user ->
                            val isSelected = currentUser?.id == user.id
                            Card(
                                onClick = {
                                    viewModel.quickSwitchProfile(user)
                                    showProfileSwitcher = false
                                },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                modifier = Modifier
                                    .width(150.dp)
                                    .testTag("switch_user_${user.id}")
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = user.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = user.role.uppercase(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Light,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = user.email,
                                        fontSize = 10.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.logout()
                                showProfileSwitcher = false
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.testTag("logout_btn")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Exit", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Logout", fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                showRegisterDialog = true
                                showProfileSwitcher = false
                            },
                            modifier = Modifier.testTag("register_user_btn")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add user", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Register Account", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Main Dashboard View depending on the active user role
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            if (currentUser == null) {
                // Empty state or login prompt
                SevaLoggedOutScreen(
                    onRegister = { showRegisterDialog = true },
                    onQuickLogin = { email ->
                        coroutineScope.launch { viewModel.loginWithEmail(email) }
                    },
                    demoUsers = allUsers
                )
            } else {
                when (currentUser?.role) {
                    "admin" -> SevaAdminDashboard(viewModel = viewModel)
                    "provider" -> SevaProviderDashboard(viewModel = viewModel)
                    else -> SevaCustomerDashboard(viewModel = viewModel)
                }
            }
        }
    }

    // Interactive user registration dialog overlay
    if (showRegisterDialog) {
        SevaRegisterDialog(
            onDismiss = { showRegisterDialog = false },
            onSubmit = { name, email, phone, role, address ->
                viewModel.registerNewUser(name, email, phone, role, address) { success ->
                    if (success) showRegisterDialog = false
                }
            }
        )
    }
}

@Composable
fun SevaLoggedOutScreen(
    onRegister: () -> Unit,
    onQuickLogin: (String) -> Unit,
    demoUsers: List<UserEntity>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Build,
            contentDescription = "DeepGo",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Welcome to DeepGo",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Reliable on-demand maintenance, grooming, plumbing, electrical, and education experts right at your doorstep.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Quick Demo Access (Select below)",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Demo login shortcuts
        demoUsers.forEach { user ->
            Card(
                onClick = { onQuickLogin(user.email) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("quick_login_${user.id}"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(user.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    SuggestionChip(
                        onClick = {},
                        label = { Text(user.role.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onRegister,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_register_screen"),
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Register a New Account")
        }
    }
}

@Composable
fun SevaRegisterDialog(
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("customer") } // customer, provider
    var address by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register DeepGo Account") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_name")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_email")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_phone")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Full Home Address") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reg_address")
                )

                Text(
                    text = "Register as:",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = role == "customer",
                            onClick = { role = "customer" },
                            modifier = Modifier.testTag("select_cust_role")
                        )
                        Text("Customer")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = role == "provider",
                            onClick = { role = "provider" },
                            modifier = Modifier.testTag("select_prov_role")
                        )
                        Text("Service Provider")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty() && email.isNotEmpty() && phone.isNotEmpty()) {
                        onSubmit(name, email, phone, role, address.ifEmpty { null })
                    }
                },
                modifier = Modifier.testTag("confirm_register_btn")
            ) {
                Text("Sign Up")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Map Dynamic icon names safely into core Material icons to assure 100% successful building
fun mapCategoryIcon(iconName: String): ImageVector {
    return when (iconName.lowercase()) {
        "plumbing" -> Icons.Default.Build
        "electrical_services" -> Icons.Default.Settings
        "cleaning_services" -> Icons.Default.Refresh
        "straighten" -> Icons.Default.Face
        "build" -> Icons.Default.Lock
        "school" -> Icons.Default.Edit
        else -> Icons.Default.Info
    }
}

@Composable
fun SevaCustomerDashboard(viewModel: SevaViewModel) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val filteredProviders by viewModel.filteredProviders.collectAsStateWithLifecycle()
    val userBookings by viewModel.userBookings.collectAsStateWithLifecycle()
    val notifications by viewModel.userNotifications.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("explore") } // explore, bookings, notifications
    var bookingProviderTarget by remember { mutableStateOf<ProviderEntity?>(null) }
    var reviewBookingTarget by remember { mutableStateOf<BookingEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Upper Content Workspace
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "explore" -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Category Header Carousel
                        Surface(
                            shadowElevation = 2.dp,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Select Service Category",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        FilterChip(
                                            selected = selectedCategory == null,
                                            onClick = { viewModel.selectCategory(null) },
                                            label = { Text("All Services") },
                                            modifier = Modifier.testTag("cat_chip_all")
                                        )
                                    }
                                    items(categories) { category ->
                                        val isSelected = selectedCategory?.lowercase() == category.name.lowercase()
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { viewModel.selectCategory(category.name) },
                                            label = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = mapCategoryIcon(category.iconName),
                                                        contentDescription = null,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(category.name)
                                                }
                                            },
                                            modifier = Modifier.testTag("cat_chip_${category.id}")
                                        )
                                    }
                                }
                            }
                        }

                        // Providers List
                        if (filteredProviders.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(52.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "No approved service providers found.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Try switching categories or registering a new provider partner",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(filteredProviders) { provider ->
                                    val usersState by viewModel.allUsers.collectAsStateWithLifecycle()
                                    val pUser = usersState.find { it.id == provider.userId }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("provider_card_${provider.id}"),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Circular initials representation
                                            Box(
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(28.dp))
                                                    .background(MaterialTheme.colorScheme.primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = (pUser?.name ?: "P").take(2).uppercase(),
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 18.sp
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(16.dp))

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = pUser?.name ?: "Verified Partner",
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Text(
                                                    text = provider.serviceCategory,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 12.sp
                                                )

                                                Spacer(modifier = Modifier.height(4.dp))

                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        Icons.Filled.Star,
                                                        contentDescription = "Rating",
                                                        tint = Color(0xFFFFD700),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "%.1f".format(provider.rating),
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Icon(
                                                        Icons.Default.Info,
                                                        contentDescription = "Experience",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "${provider.experience} yrs exp",
                                                        fontSize = 12.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Service Charge: ₹${provider.serviceCharge}",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            Button(
                                                onClick = { bookingProviderTarget = provider },
                                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                                shape = RoundedCornerShape(20.dp),
                                                modifier = Modifier.testTag("book_provider_${provider.id}")
                                            ) {
                                                Text("Book")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "bookings" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = "Your Appointment Records",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (userBookings.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No bookings scheduled yet. Start booking in Explore!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            ) {
                                items(userBookings) { booking ->
                                    val providersState by viewModel.providers.collectAsStateWithLifecycle()
                                    val usersState by viewModel.allUsers.collectAsStateWithLifecycle()
                                    val provider = providersState.find { it.id == booking.providerId }
                                    val pUser = usersState.find { it.id == (provider?.userId ?: "") }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("booking_card_${booking.id}"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        text = booking.serviceCategory,
                                                        fontWeight = FontWeight.Bold,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                    Text(
                                                        text = "Expert: ${pUser?.name ?: "Verified Partner"}",
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }

                                                // Service Booking status badge
                                                SuggestionChip(
                                                    onClick = {},
                                                    label = {
                                                        Text(
                                                            text = booking.status.uppercase(),
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 10.sp
                                                        )
                                                    }
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "Date: ${booking.bookingDate}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                    Text(
                                                        text = "Slot: ${booking.timeSlot}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontSize = 11.sp
                                                    )
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text(text = "Amount Paid", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    Text(
                                                        text = "₹${booking.totalAmount}",
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                            }

                                            if (booking.notes?.isNotEmpty() == true) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "Instructions: \"${booking.notes}\"",
                                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            // Action items based on state
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                if (booking.status == "pending") {
                                                    TextButton(
                                                        onClick = {
                                                            viewModel.updateBookingStatus(booking.id, "cancelled_by_customer")
                                                        },
                                                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                        modifier = Modifier.testTag("cancel_booking_${booking.id}")
                                                    ) {
                                                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Cancel Appointment", fontSize = 12.sp)
                                                    }
                                                }

                                                if (booking.status == "approved") {
                                                    // Allow direct complete simulation
                                                    Button(
                                                        onClick = {
                                                            viewModel.updateBookingStatus(booking.id, "completed")
                                                        },
                                                        modifier = Modifier.testTag("verify_complete_${booking.id}")
                                                    ) {
                                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Recieved Work", fontSize = 12.sp)
                                                    }
                                                }

                                                if (booking.status == "completed") {
                                                    // Prompt user for ratings
                                                    OutlinedButton(
                                                        onClick = { reviewBookingTarget = booking },
                                                        modifier = Modifier.testTag("review_booking_btn_${booking.id}")
                                                    ) {
                                                        Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Review Service", fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "notifs" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = "Live Notifications",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (notifications.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No new alerts. Book a service to monitor status changes here",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            ) {
                                items(notifications) { alert ->
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("notif_alert_${alert.id}"),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (alert.isRead) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f) else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (alert.isRead) Icons.Default.CheckCircle else Icons.Default.Notifications,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(alert.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(alert.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                                            }

                                            if (!alert.isRead) {
                                                IconButton(
                                                    onClick = { viewModel.markNotificationAsRead(alert.id) },
                                                    modifier = Modifier.testTag("read_notif_${alert.id}")
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = "Done")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Customer Bottom Navigation Tab-Row
        NavigationBar {
            NavigationBarItem(
                selected = activeTab == "explore",
                onClick = { activeTab = "explore" },
                icon = { Icon(Icons.Default.Home, contentDescription = null) },
                label = { Text("Explore") },
                modifier = Modifier.testTag("tab_explore")
            )
            NavigationBarItem(
                selected = activeTab == "bookings",
                onClick = { activeTab = "bookings" },
                icon = { Icon(Icons.Default.List, contentDescription = null) },
                label = { Text("Bookings") },
                modifier = Modifier.testTag("tab_bookings")
            )
            NavigationBarItem(
                selected = activeTab == "notifs",
                onClick = { activeTab = "notifs" },
                icon = { Icon(Icons.Default.Notifications, contentDescription = null) },
                label = { Text("Inbox") },
                modifier = Modifier.testTag("tab_notifs")
            )
        }
    }

    // Step-by-step Interactive Appointment Reservation overlay sheet box
    if (bookingProviderTarget != null) {
        val target = bookingProviderTarget!!
        var bookingDate by remember { mutableStateOf("15th June, 2026") }
        var timeSlot by remember { mutableStateOf("10:00 AM - 12:00 PM") }
        var notesInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { bookingProviderTarget = null },
            title = { Text("Confirm Booking details") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Scheduling appointment with local expert of DeepGo platform.", fontSize = 12.sp)

                    Text(
                        text = "Expert Name: ${target.serviceCategory}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Charge: ₹${target.serviceCharge}", fontWeight = FontWeight.SemiBold)

                    OutlinedTextField(
                        value = bookingDate,
                        onValueChange = { bookingDate = it },
                        label = { Text("Appointment Date") },
                        modifier = Modifier.fillMaxWidth().testTag("bk_date_field")
                    )

                    OutlinedTextField(
                        value = timeSlot,
                        onValueChange = { timeSlot = it },
                        label = { Text("Preferred Time Slot") },
                        modifier = Modifier.fillMaxWidth().testTag("bk_slot_field")
                    )

                    OutlinedTextField(
                        value = notesInput,
                        onValueChange = { notesInput = it },
                        label = { Text("Special instructions (optional)") },
                        modifier = Modifier.fillMaxWidth().testTag("bk_instructions_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.createBooking(target, bookingDate, timeSlot, notesInput.ifEmpty { null })
                        bookingProviderTarget = null
                    },
                    modifier = Modifier.testTag("submit_booking_confirm")
                ) {
                    Text("Submit Booking")
                }
            },
            dismissButton = {
                TextButton(onClick = { bookingProviderTarget = null }) {
                    Text("Back")
                }
            }
        )
    }

    // Feedbacks & Service rating review popup dialog
    if (reviewBookingTarget != null) {
        val booking = reviewBookingTarget!!
        var starSelected by remember { mutableStateOf(5) }
        var commentField by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { reviewBookingTarget = null },
            title = { Text("Review service delivery") },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Rate your experience with ${booking.serviceCategory} work.", fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        for (i in 1..5) {
                            IconButton(
                                onClick = { starSelected = i },
                                modifier = Modifier.testTag("star_selection_$i")
                            ) {
                                Icon(
                                    imageVector = if (i <= starSelected) Icons.Filled.Star else Icons.Outlined.Star,
                                    contentDescription = "Star $i",
                                    tint = if (i <= starSelected) Color(0xFFFFD700) else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = commentField,
                        onValueChange = { commentField = it },
                        label = { Text("Write your review / comment") },
                        modifier = Modifier.fillMaxWidth().testTag("review_comments")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitReview(
                            bookingId = booking.id,
                            providerId = booking.providerId,
                            rating = starSelected.toFloat(),
                            comment = commentField
                        )
                        // Auto flag booking complete
                        viewModel.updateBookingStatus(booking.id, "reviewed")
                        reviewBookingTarget = null
                    },
                    modifier = Modifier.testTag("submit_review_action")
                ) {
                    Text("Submit Review")
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewBookingTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SevaProviderDashboard(viewModel: SevaViewModel) {
    val currentProvider by viewModel.currentProvider.collectAsStateWithLifecycle()
    val userBookings by viewModel.userBookings.collectAsStateWithLifecycle()
    val notifications by viewModel.userNotifications.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("dashboard") } // dashboard, queue, notifications
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "dashboard" -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Provider Business Console",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        // Online availability toggler
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Work Status", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(
                                        text = if (currentProvider?.isAvailable == true) "Receiving new service bookings in your area" else "Offline - No new bookings will reach you",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = currentProvider?.isAvailable == true,
                                    onCheckedChange = { isOnline ->
                                        currentProvider?.let {
                                            viewModel.updateProviderStatus(it.id, if (isOnline) "approved" else "blocked")
                                            // Actually updating availability is straightforward
                                            scope.launch {
                                                viewModel.quickSwitchProfile(viewModel.currentUser.value!!)
                                            }
                                        }
                                    },
                                    modifier = Modifier.testTag("prov_online_switch")
                                )
                            }
                        }

                        // Business summary cards
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Card(modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Rating Indicator", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "%.1f".format(currentProvider?.rating ?: 5.0f),
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Card(modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("Total Earnings", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "₹${userBookings.filter { it.status == "completed" || it.status == "reviewed" }.sumOf { it.totalAmount }}",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Pending Requests alert
                        val pendingAmount = userBookings.filter { it.status == "pending" }.size
                        if (pendingAmount > 0) {
                            Button(
                                onClick = { activeTab = "queue" },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier.fillMaxWidth().testTag("pending_alert_btn")
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("You have $pendingAmount pending client booking requests!")
                            }
                        }

                        // Status registration summary
                        Card {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text("Partner Registration status", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (currentProvider?.status == "approved") Icons.Default.CheckCircle else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = if (currentProvider?.status == "approved") Color(0xFF4CAF50) else Color(0xFFFF9800)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = currentProvider?.status?.uppercase() ?: "PENDING",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp
                                    )
                                }
                                Text(
                                    text = "Category: ${currentProvider?.serviceCategory} | Experience: ${currentProvider?.experience} years | Charge: ₹${currentProvider?.serviceCharge}",
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(top = 8.dp)
                                )
                            }
                        }
                    }
                }

                "queue" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = "Assigned Booking Requests",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (userBookings.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No client orders received yet. Make sure status is Online",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(userBookings) { booking ->
                                    val usersState by viewModel.allUsers.collectAsStateWithLifecycle()
                                    val pUser = usersState.find { it.id == booking.customerId }

                                    Card(modifier = Modifier.fillMaxWidth().testTag("prov_booking_card_${booking.id}")) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text(
                                                        text = "Client: ${pUser?.name ?: "Rohit Sharma"}",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    )
                                                    Text("Contact: ${pUser?.phone ?: "Not supplied"}", fontSize = 11.sp)
                                                    Text("Address: ${pUser?.address ?: "Not supplied"}", fontSize = 11.sp)
                                                }

                                                SuggestionChip(
                                                    onClick = {},
                                                    label = { Text(booking.status.uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Black) }
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))
                                            Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                            Spacer(modifier = Modifier.height(8.dp))

                                            Text("Scheduled: ${booking.bookingDate} (${booking.timeSlot})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            if (booking.notes?.isNotEmpty() == true) {
                                                Text("Instruction: \"${booking.notes}\"", fontSize = 11.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            // Action buttons
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                            ) {
                                                if (booking.status == "pending") {
                                                    OutlinedButton(
                                                        onClick = { viewModel.updateBookingStatus(booking.id, "cancelled_by_provider") },
                                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                        modifier = Modifier.testTag("prov_reject_${booking.id}")
                                                    ) {
                                                        Text("Reject", fontSize = 12.sp)
                                                    }
                                                    Button(
                                                        onClick = { viewModel.updateBookingStatus(booking.id, "approved") },
                                                        modifier = Modifier.testTag("prov_accept_${booking.id}")
                                                    ) {
                                                        Text("Accept Job", fontSize = 12.sp)
                                                    }
                                                }

                                                if (booking.status == "approved") {
                                                    Button(
                                                        onClick = { viewModel.updateBookingStatus(booking.id, "completed") },
                                                        modifier = Modifier.testTag("prov_complete_${booking.id}"),
                                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                                                    ) {
                                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Mark Completed", fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "notifications" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = "Partner Alerts Feed",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (notifications.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No alerts yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(notifications) { alert ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (alert.isRead) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Notifications,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.width(16.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(alert.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                Text(alert.message, fontSize = 11.sp)
                                            }
                                            if (!alert.isRead) {
                                                IconButton(onClick = { viewModel.markNotificationAsRead(alert.id) }) {
                                                    Icon(Icons.Default.Check, contentDescription = "Read")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        NavigationBar {
            NavigationBarItem(
                selected = activeTab == "dashboard",
                onClick = { activeTab = "dashboard" },
                icon = { Icon(Icons.Default.Home, contentDescription = "Console") },
                label = { Text("Console") },
                modifier = Modifier.testTag("prov_tab_dashboard")
            )
            NavigationBarItem(
                selected = activeTab == "queue",
                onClick = { activeTab = "queue" },
                icon = { Icon(Icons.Default.List, contentDescription = "Requests") },
                label = { Text("Requests") },
                modifier = Modifier.testTag("prov_tab_queue")
            )
            NavigationBarItem(
                selected = activeTab == "notifications",
                onClick = { activeTab = "notifications" },
                icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                label = { Text("Alerts") },
                modifier = Modifier.testTag("prov_tab_alerts")
            )
        }
    }
}

@Composable
fun SevaAdminDashboard(viewModel: SevaViewModel) {
    val providers by viewModel.providers.collectAsStateWithLifecycle()
    val allBookings by viewModel.allBookings.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allReviews by viewModel.allReviews.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf("approve") } // approve, users, ledger

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when (activeTab) {
                "approve" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = "Verify Provider Applications",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val pendingPartners = providers.filter { it.status == "pending" }
                        if (pendingPartners.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No pending partner registrations in verification queue.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            ) {
                                items(pendingPartners) { provider ->
                                    val applicant = allUsers.find { it.id == provider.userId }

                                    Card(modifier = Modifier.fillMaxWidth().testTag("admin_verify_${provider.id}")) {
                                        Column(modifier = Modifier.padding(14.dp)) {
                                            Text(
                                                text = applicant?.name ?: "Unknown Applicant",
                                                fontWeight = FontWeight.Bold,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text("Category Requested: ${provider.serviceCategory}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Text("Email: ${applicant?.email ?: ""}", fontSize = 11.sp)
                                            Text("Experience claimed: ${provider.experience} years", fontSize = 11.sp)
                                            Text("Standard Pricing charge requested: ₹${provider.serviceCharge}", fontSize = 11.sp)

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                            ) {
                                                OutlinedButton(
                                                    onClick = { viewModel.updateProviderStatus(provider.id, "rejected") },
                                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                    modifier = Modifier.testTag("admin_reject_${provider.id}")
                                                ) {
                                                    Text("Decline", fontSize = 12.sp)
                                                }

                                                Button(
                                                    onClick = { viewModel.updateProviderStatus(provider.id, "approved") },
                                                    modifier = Modifier.testTag("admin_approve_${provider.id}")
                                                ) {
                                                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Approve Partner", fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "users" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = "Core Platform Users Ledger",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        ) {
                            items(allUsers) { user ->
                                Card(modifier = Modifier.fillMaxWidth().testTag("admin_user_card_${user.id}")) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(user.email, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            Text("Phone: ${user.phone}", fontSize = 11.sp)
                                        }

                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text(user.role.uppercase(), fontWeight = FontWeight.Bold, fontSize = 10.sp) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "ledger" -> {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        Text(
                            text = "Global Transactions Ledger",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "Total System Bookings: ${allBookings.size} | Complete: ₹${allBookings.filter { it.status == "completed" || it.status == "reviewed" }.sumOf { it.totalAmount }}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        if (allBookings.isEmpty()) {
                            Box(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No transactions recorded on DeepGo database.", style = MaterialTheme.typography.bodyMedium)
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            ) {
                                items(allBookings) { booking ->
                                    val client = allUsers.find { it.id == booking.customerId }
                                    val provider = providers.find { it.id == booking.providerId }
                                    val partnerUser = allUsers.find { it.id == (provider?.userId ?: "") }

                                    Card(
                                        modifier = Modifier.fillMaxWidth().testTag("admin_booking_${booking.id}"),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column {
                                                    Text(booking.serviceCategory, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                                    Text("Client: ${client?.name ?: "Rohit"}", fontSize = 11.sp)
                                                    Text("Partner: ${partnerUser?.name ?: "Ramesh"}", fontSize = 11.sp)
                                                }
                                                Column(horizontalAlignment = Alignment.End) {
                                                    Text("₹${booking.totalAmount}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                    SuggestionChip(
                                                        onClick = {},
                                                        label = { Text(booking.status.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        NavigationBar {
            NavigationBarItem(
                selected = activeTab == "approve",
                onClick = { activeTab = "approve" },
                icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Verify Applications") },
                label = { Text("Verify Applications") },
                modifier = Modifier.testTag("admin_tab_verify")
            )
            NavigationBarItem(
                selected = activeTab == "users",
                onClick = { activeTab = "users" },
                icon = { Icon(Icons.Default.Person, contentDescription = "Users Ledger") },
                label = { Text("Users") },
                modifier = Modifier.testTag("admin_tab_users")
            )
            NavigationBarItem(
                selected = activeTab == "ledger",
                onClick = { activeTab = "ledger" },
                icon = { Icon(Icons.Default.List, contentDescription = "Bookings Ledger") },
                label = { Text("Global Ledger") },
                modifier = Modifier.testTag("admin_tab_ledger")
            )
        }
    }
}
