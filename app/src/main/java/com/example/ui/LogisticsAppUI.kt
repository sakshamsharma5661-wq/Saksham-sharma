package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BookingEntity
import com.example.data.UserEntity
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogisticsAppUI(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val allBookings by viewModel.allBookings.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    val registrationSuccess by viewModel.registrationSuccess.collectAsState()

    // Screen State Tracker
    // Decides if we are in "LOGIN" or "REGISTER_CUSTOMER" or "REGISTER_DRIVER" or "REGISTER_VENDOR"
    var currentScreen by remember { mutableStateOf("LOGIN") }

    // Navigation and dynamic role view tracker
    var activeTab by remember { mutableStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.LocalShipping,
                            contentDescription = "App Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ShipSent",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    if (currentUser != null) {
                        // Display user indicator
                        Text(
                            text = currentUser!!.name.take(12) + " (${currentUser!!.role})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        IconButton(
                            onClick = {
                                viewModel.logout()
                                currentScreen = "LOGIN"
                                activeTab = 0
                            },
                            modifier = Modifier.testTag("logout_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ExitToApp,
                                contentDescription = "Log out",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when {
                currentUser == null -> {
                    // Auth view
                    when (currentScreen) {
                        "LOGIN" -> LoginScreen(
                            viewModel = viewModel,
                            loginError = loginError,
                            onGoToRegisterCustomer = { currentScreen = "REG_CUSTOMER" },
                            onGoToRegisterDriver = { currentScreen = "REG_DRIVER" },
                            onGoToRegisterVendor = { currentScreen = "REG_VENDOR" }
                        )
                        "REG_CUSTOMER" -> RegisterCustomerScreen(
                            viewModel = viewModel,
                            registrationSuccess = registrationSuccess,
                            loginError = loginError,
                            onBackToLogin = {
                                currentScreen = "LOGIN"
                                viewModel.clearLoginError()
                            }
                        )
                        "REG_DRIVER" -> RegisterDriverScreen(
                            viewModel = viewModel,
                            registrationSuccess = registrationSuccess,
                            loginError = loginError,
                            onBackToLogin = {
                                currentScreen = "LOGIN"
                                viewModel.clearLoginError()
                            }
                        )
                        "REG_VENDOR" -> RegisterVendorScreen(
                            viewModel = viewModel,
                            registrationSuccess = registrationSuccess,
                            loginError = loginError,
                            onBackToLogin = {
                                currentScreen = "LOGIN"
                                viewModel.clearLoginError()
                            }
                        )
                    }
                }
                else -> {
                    // Dashboard views
                    val user = currentUser!!
                    when (user.role) {
                        "CUSTOMER" -> CustomerDashboard(
                            viewModel = viewModel,
                            user = user,
                            allBookings = allBookings,
                            activeTab = activeTab,
                            onTabSelected = { activeTab = it }
                        )
                        "DRIVER" -> DriverDashboard(
                            viewModel = viewModel,
                            user = user,
                            allBookings = allBookings,
                            activeTab = activeTab,
                            onTabSelected = { activeTab = it }
                        )
                        "VENDOR" -> VendorDashboard(
                            viewModel = viewModel,
                            user = user,
                            allBookings = allBookings,
                            activeTab = activeTab,
                            onTabSelected = { activeTab = it }
                        )
                        "ADMIN" -> AdminDashboard(
                            viewModel = viewModel,
                            user = user,
                            allBookings = allBookings,
                            allUsers = allUsers,
                            activeTab = activeTab,
                            onTabSelected = { activeTab = it }
                        )
                    }
                }
            }
        }
    }
}

// ================= AUTHENTICATION SCREENS =================

@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    loginError: String?,
    onGoToRegisterCustomer: () -> Unit,
    onGoToRegisterDriver: () -> Unit,
    onGoToRegisterVendor: () -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Display Icon & Tag
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalShipping,
                        contentDescription = "Delivery Truck icon",
                        modifier = Modifier.size(45.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Logistics Portal",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "FTL and TPL Shipment Booker (Indian Market Logistics)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Input Fields
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text("Email ID or Phone Number") },
                    leadingIcon = { Icon(Icons.Filled.Person, "user input credential") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("username_input")
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    leadingIcon = { Icon(Icons.Filled.Lock, "password entry lock") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("password_input")
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = loginError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { viewModel.loginUser(identifier, password) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Secure Sign In", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Divider(thickness = 1.dp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Don't have an account? Register as:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onGoToRegisterCustomer,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("customer_reg_tab"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Customer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onGoToRegisterDriver,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("driver_reg_tab"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Driver", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = onGoToRegisterVendor,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("vendor_reg_tab"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SteelNavy,
                            contentColor = HighwayGrey
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Vendor", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Useful guide for testing
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "💡 Quick Indian Test Access Setup",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Admin: admin@shipsent.com / admin123\n" +
                                   "Customer: customer@shipsent.com / customer123\n" +
                                   "Driver: driver@shipsent.com / driver123\n" +
                                   "Vendor: vendor@shipsent.com / vendor123",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RegisterCustomerScreen(
    viewModel: MainViewModel,
    registrationSuccess: Boolean?,
    loginError: String?,
    onBackToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("New Delhi") }
    var state by remember { mutableStateOf("Delhi") }
    var pincode by remember { mutableStateOf("") }
    var defaultLocation by remember { mutableStateOf("Sanjay Gandhi Transport Nagar, Delhi NCR") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToLogin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Customer Registration",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Filled.Person, "Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Phone Number") },
                    leadingIcon = { Icon(Icons.Filled.Phone, "Mobile Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email ID") },
                    leadingIcon = { Icon(Icons.Filled.Email, "Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Create Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, "Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        label = { Text("City") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = state,
                        onValueChange = { state = it },
                        label = { Text("State") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = pincode,
                    onValueChange = { pincode = it },
                    label = { Text("6-digit Indian PIN Code") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = defaultLocation,
                    onValueChange = { defaultLocation = it },
                    label = { Text("Default Address Location") },
                    leadingIcon = { Icon(Icons.Filled.LocationOn, "Location") },
                    modifier = Modifier.fillMaxWidth()
                )

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = loginError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (registrationSuccess == true) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Registration Successful! Click Back and Log in.",
                        color = AcceptedGreen,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank() && email.isNotBlank()) {
                            viewModel.registerCustomer(name, phone, email, password, city, state, pincode, defaultLocation)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Register Now", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RegisterDriverScreen(
    viewModel: MainViewModel,
    registrationSuccess: Boolean?,
    loginError: String?,
    onBackToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("TPL Mini Truck") }
    var vehicleNumber by remember { mutableStateOf("") }
    var vehicleCapacity by remember { mutableStateOf("") }
    var licenseFileChosen by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToLogin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Driver Registration",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                // Info Badge
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Text(
                        text = "⚠️ Driver accounts require Admin validation before login.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Driver Name") },
                    leadingIcon = { Icon(Icons.Filled.Person, "Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Phone") },
                    leadingIcon = { Icon(Icons.Filled.Phone, "Mobile") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Filled.Email, "Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, "Pass") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Vehicle Category Preference:",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.Start)
                )

                val types = listOf("TPL Mini Truck", "FTL Medium Cargo", "FTL Heavy Container")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    types.forEach { type ->
                        val isSelected = vehicleType == type
                        FilterChip(
                            selected = isSelected,
                            onClick = { vehicleType = type },
                            label = { Text(type, fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = vehicleNumber,
                    onValueChange = { vehicleNumber = it },
                    label = { Text("Vehicle Plate Number (e.g. MH-12-PQ-1234, DL-1C-A123)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = vehicleCapacity,
                    onValueChange = { vehicleCapacity = it },
                    label = { Text("Payload Capacity (e.g. 3.5 Tons)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Simulated File Upload
                Button(
                    onClick = { licenseFileChosen = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (licenseFileChosen) AcceptedGreen else MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = if (licenseFileChosen) Color.White else MaterialTheme.colorScheme.onTertiaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (licenseFileChosen) Icons.Filled.CheckCircle else Icons.Filled.CloudUpload,
                        contentDescription = "license upload"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (licenseFileChosen) "Driving License: SELECTED.png" else "Upload Driving License (PDF/PNG)")
                }

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = loginError, color = MaterialTheme.colorScheme.error)
                }

                if (registrationSuccess == true) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Registration Submitted! Accounts pending approval will be approved in the Admin Dashboard.",
                        color = AcceptedGreen,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank() && phone.isNotBlank() && vehicleNumber.isNotBlank()) {
                            viewModel.registerDriver(
                                name = name,
                                phone = phone,
                                email = email,
                                pass = password,
                                vehicleType = vehicleType,
                                vehicleNumber = vehicleNumber,
                                vehicleCapacity = vehicleCapacity
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Register Driver", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RegisterVendorScreen(
    viewModel: MainViewModel,
    registrationSuccess: Boolean?,
    loginError: String?,
    onBackToLogin: () -> Unit
) {
    var companyName by remember { mutableStateOf("") }
    var companyAddress by remember { mutableStateOf("") }
    var contactName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var numberOfVehicles by remember { mutableStateOf("5") }
    var manageMultiple by remember { mutableStateOf(true) }
    var gstUploaded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToLogin) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Vendor Registration",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Text(
                        text = "🔬 Fleet Owner / Logistics Company - Pending Admin Approval after registering.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = companyName,
                    onValueChange = { companyName = it },
                    label = { Text("Logistics Company / Fleet Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = companyAddress,
                    onValueChange = { companyAddress = it },
                    label = { Text("Registered Address") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = contactName,
                    onValueChange = { contactName = it },
                    label = { Text("Contact Person Name") },
                    leadingIcon = { Icon(Icons.Filled.Person, "Contact") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Mobile Phone Number") },
                    leadingIcon = { Icon(Icons.Filled.Phone, "Mobile Phone") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Corporate Email Address") },
                    leadingIcon = { Icon(Icons.Filled.Email, "Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Access Password") },
                    leadingIcon = { Icon(Icons.Filled.Lock, "Pass") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Number of Fleet Vehicles:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        Button(
                            onClick = { expanded = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                        ) {
                            Text(numberOfVehicles)
                        }
                        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "More").forEach { amt ->
                                DropdownMenuItem(
                                    text = { Text(amt) },
                                    onClick = {
                                        numberOfVehicles = amt
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Manage Multiple Trucks setting required by prompt: "Manage multiple trucks and drivers - yes or no"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Manage Multiple Gadi Trucks & Drivers?",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Enable consolidated driver routing and bulk allocations (Yes/No)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                    Switch(
                        checked = manageMultiple,
                        onCheckedChange = { manageMultiple = it }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Document selection
                Button(
                    onClick = { gstUploaded = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (gstUploaded) AcceptedGreen else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (gstUploaded) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (gstUploaded) Icons.Filled.CheckCircle else Icons.Filled.CloudUpload,
                        contentDescription = "GST"
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (gstUploaded) "GSTIN & Company Proofs: VERIFIED.pdf" else "Upload 15-digit GSTIN Certificate, PAN & Vehicle Docs (PDF)")
                }

                if (loginError != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = loginError, color = MaterialTheme.colorScheme.error)
                }

                if (registrationSuccess == true) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Registration Submitted! Admin will review details before activation.",
                        color = AcceptedGreen,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (companyName.isNotBlank() && phone.isNotBlank()) {
                            viewModel.registerVendor(
                                companyName = companyName,
                                companyAddress = companyAddress,
                                contactName = contactName,
                                phone = phone,
                                email = email,
                                pass = password,
                                numberOfVehicles = numberOfVehicles,
                                manageMultiple = manageMultiple
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Submit Vendor Application", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ================= CUSTOMER DASHBOARD =================

@Composable
fun CustomerDashboard(
    viewModel: MainViewModel,
    user: UserEntity,
    allBookings: List<BookingEntity>,
    activeTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val myBookings = allBookings.filter { it.customerPhone == user.phone }

    Column(modifier = Modifier.fillMaxSize()) {
        // Tab Headers
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { onTabSelected(0) },
                text = { Text("Book Cargo", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Filled.Add, "Book") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { onTabSelected(1) },
                text = { Text("My Shipments (${myBookings.size})", fontWeight = FontWeight.SemiBold) },
                icon = { Icon(Icons.Filled.LocalShipping, "Cargo status") }
            )
        }

        when (activeTab) {
            0 -> BookCargoTab(viewModel = viewModel, user = user)
            1 -> CustomerShipmentsTab(myBookings = myBookings, viewModel = viewModel)
        }
    }
}

@Composable
fun BookCargoTab(viewModel: MainViewModel, user: UserEntity) {
    var pickup by remember { mutableStateOf(viewModel.pickupLocations.first()) }
    var delivery by remember { mutableStateOf(viewModel.deliveryLocations.first()) }
    var cargoType by remember { mutableStateOf("TPL") } // "TPL" or "FTL"
    var cargoWeight by remember { mutableStateOf("80") } // kg
    var selectedPayment by remember { mutableStateOf("UPI") }

    var pickupExpanded by remember { mutableStateOf(false) }
    var deliveryExpanded by remember { mutableStateOf(false) }
    var bookingConfirmed by remember { mutableStateOf(false) }

    val fareVal = viewModel.estimateFare(cargoType, cargoWeight.toDoubleOrNull() ?: 1.0, pickup, delivery)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Request Dispatch Service",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Pickup location
                Text("Select Origin (Pickup):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Box {
                    OutlinedButton(
                        onClick = { pickupExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, "pickup", tint = SafetyOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(pickup, maxLines = 1)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, "expand")
                    }
                    DropdownMenu(expanded = pickupExpanded, onDismissRequest = { pickupExpanded = false }) {
                        viewModel.pickupLocations.forEach { loc ->
                            DropdownMenuItem(text = { Text(loc) }, onClick = { pickup = loc; pickupExpanded = false })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Delivery location
                Text("Select Destination (Delivery):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Box {
                    OutlinedButton(
                        onClick = { deliveryExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, "destination", tint = TechBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(delivery, maxLines = 1)
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, "expand")
                    }
                    DropdownMenu(expanded = deliveryExpanded, onDismissRequest = { deliveryExpanded = false }) {
                        viewModel.deliveryLocations.forEach { loc ->
                            DropdownMenuItem(text = { Text(loc) }, onClick = { delivery = loc; deliveryExpanded = false })
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Service type selection
                Text("Service Type Routing:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { cargoType = "TPL" }
                            .border(
                                width = if (cargoType == "TPL") 2.dp else 1.dp,
                                color = if (cargoType == "TPL") MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (cargoType == "TPL") MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("TPL Logistics", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Third-Party Shared Loader (Economic rate / weight based)", fontSize = 11.sp, lineHeight = 14.sp)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { cargoType = "FTL" }
                            .border(
                                width = if (cargoType == "FTL") 2.dp else 1.dp,
                                color = if (cargoType == "FTL") MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(8.dp)
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (cargoType == "FTL") MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else Color.Transparent
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("FTL Truck Load", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Text("Full Dedicated cargo truck load (Custom transit speeds)", fontSize = 11.sp, lineHeight = 14.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Enter Cargo Weight
                OutlinedTextField(
                    value = cargoWeight,
                    onValueChange = { cargoWeight = it },
                    label = { Text("Cargo Payload Mass (Total Weight in Kg)") },
                    leadingIcon = { Icon(Icons.Filled.Work, "Weight Icon") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Payment mode chooser
                Text("Payment Method Option:", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                val paymentOpts = listOf("UPI", "Card", "Wallet", "COD")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    paymentOpts.forEach { opt ->
                        FilterChip(
                            selected = selectedPayment == opt,
                            onClick = { selectedPayment = opt },
                            label = { Text(if (opt == "UPI") "UPI (Paytm/GPay/PhonePe)" else opt, fontWeight = FontWeight.SemiBold, fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fare Estimation Presentation Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SteelNavy),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Estimated Fare Quote",
                        fontWeight = FontWeight.Bold,
                        color = HighwayGrey,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "INR ₹${String.format("%.2f", fareVal)}",
                        fontWeight = FontWeight.ExtraBold,
                        color = SafetyOrange,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Includes fuel adjustments, base loading, road tolls, and standard admin commission. Rates are locked in.",
                    fontSize = 11.sp,
                    color = HighwayGrey.copy(alpha = 0.7f),
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (bookingConfirmed) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                colors = CardDefaults.cardColors(containerColor = AcceptedGreen.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CheckCircle, "success icon", tint = AcceptedGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Cargo request placed in system successfully! Registered carriers notified.",
                        fontSize = 12.sp,
                        color = AcceptedGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Button(
            onClick = {
                val weight = cargoWeight.toDoubleOrNull() ?: 1.0
                viewModel.placeBooking(pickup, delivery, cargoType, weight, selectedPayment)
                bookingConfirmed = true
                cargoWeight = "120"
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("submit_booking"),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(Icons.Filled.DirectionsTransit, "book vehicle")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Confirm & Book Truck", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CustomerShipmentsTab(myBookings: List<BookingEntity>, viewModel: MainViewModel) {
    var selectedBookingForTracking by remember { mutableStateOf<BookingEntity?>(null) }

    if (myBookings.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.LocalShipping,
                    contentDescription = "empty",
                    modifier = Modifier.size(64.dp),
                    tint = Color.Gray.copy(alpha = 0.4f)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "No Shipment Bookings Yet!",
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Text(
                    "Your completed and scheduled FTL/TPL transits appear here.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            if (selectedBookingForTracking != null) {
                // Tracking Details modal or custom view on top
                LiveTrackingPanel(
                    booking = selectedBookingForTracking!!,
                    onBack = { selectedBookingForTracking = null }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.0f)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text(
                            text = "Historical and Active Bookings",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                        )
                    }

                    items(myBookings) { booking ->
                        BookingItemCard(
                            booking = booking,
                            onTrackClicked = { selectedBookingForTracking = booking }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookingItemCard(
    booking: BookingEntity,
    onTrackClicked: () -> Unit
) {
    val statusColor = when (booking.status) {
        "PENDING" -> WarningAmber
        "ACCEPTED" -> AcceptedGreen
        "REJECTED" -> RejectedRed
        "TRAVELING" -> ProgressBlue
        "COMPLETED" -> Color.Gray
        else -> MaterialTheme.colorScheme.primary
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(statusColor)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = booking.status,
                        fontWeight = FontWeight.ExtraBold,
                        color = statusColor,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Text(
                    text = booking.serviceType + " Service",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, "pickup icon", modifier = Modifier.size(16.dp), tint = SafetyOrange)
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text("Pickup location", fontSize = 10.sp, color = Color.Gray)
                    Text(booking.pickupLocation, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, "delivery icon", modifier = Modifier.size(16.dp), tint = TechBlue)
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text("Delivery address", fontSize = 10.sp, color = Color.Gray)
                    Text(booking.deliveryLocation, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Divider(color = Color.Gray.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Total Gross weight: ${booking.weightKg} Kg", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        text = "Charged: INR ₹${String.format("%.2f", booking.estimatedFare)} · ${booking.paymentMethod}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }

                Button(
                    onClick = onTrackClicked,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Filled.Navigation, "track", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Track & Progress", fontSize = 11.sp)
                }
            }
        }
    }
}

// Simulated active Google Maps Canvas view requested in details
@Composable
fun LiveTrackingPanel(booking: BookingEntity, onBack: () -> Unit) {
    val statusColor = when (booking.status) {
        "PENDING" -> WarningAmber
        "ACCEPTED" -> AcceptedGreen
        "REJECTED" -> RejectedRed
        "TRAVELING" -> ProgressBlue
        "COMPLETED" -> Color.Gray
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Shipment Tracking ID: #SS-${booking.id + 1000}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Vector Simulated Maps Component using beautiful Canvas!
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFE5E9F0))
                .border(1.dp, Color.Gray.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Custom grid map roads
                val gridBrush = Brush.linearGradient(colors = listOf(Color(0xFFD8DEE9), Color(0xFFE5E9F0)))
                drawRect(brush = gridBrush)

                // Main Asphalt Motor Way
                drawLine(
                    color = Color(0xFF4C566A),
                    start = androidx.compose.ui.geometry.Offset(w * 0.1f, h * 0.5f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.9f, h * 0.5f),
                    strokeWidth = 14f
                )

                // Secondary Road links
                drawLine(
                    color = Color(0xFF4C566A),
                    start = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.1f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.25f, h * 0.9f),
                    strokeWidth = 8f
                )

                drawLine(
                    color = Color(0xFF4C566A),
                    start = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.1f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.9f),
                    strokeWidth = 8f
                )

                // Origin Circle Dot (Red pin center)
                drawCircle(
                    color = SafetyOrange,
                    radius = 20f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.15f, h * 0.5f)
                )

                // Destination Circle Dot (Blue pin center)
                drawCircle(
                    color = TechBlue,
                    radius = 20f,
                    center = androidx.compose.ui.geometry.Offset(w * 0.82f, h * 0.5f)
                )

                // Drawing Animated Truck placement inside maps route!
                val truckPosition = when (booking.status) {
                    "PENDING" -> w * 0.15f
                    "ACCEPTED" -> w * 0.32f
                    "TRAVELING" -> w * 0.55f
                    "COMPLETED" -> w * 0.82f
                    else -> w * 0.15f
                }

                drawRect(
                    color = AcceptedGreen,
                    topLeft = androidx.compose.ui.geometry.Offset(truckPosition - 15f, h * 0.5f - 10f),
                    size = androidx.compose.ui.geometry.Size(30f, 20f)
                )
            }

            // Legend indicators
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
                    .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    "🔴 Pickup -> 🚚 Active Truck Position -> 🔵 Delivery Base Center",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Booking step-by-step progress tracking indicator
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Booking Status Timeline", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))

                // Timeline states simulation
                val timeline = listOf("PENDING", "ACCEPTED", "TRAVELING", "COMPLETED")
                val activeIdx = timeline.indexOf(booking.status)

                timeline.forEachIndexed { index, step ->
                    val isDone = index <= activeIdx
                    val textLabel = when (step) {
                        "PENDING" -> "Request Placed & Verified"
                        "ACCEPTED" -> "Carrier Accepted & Dispatching"
                        "TRAVELING" -> "Cargo in Transit (Traveling)"
                        "COMPLETED" -> "Successfully Delivered"
                        else -> step
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                            contentDescription = step,
                            tint = if (isDone) AcceptedGreen else Color.Gray.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = textLabel,
                            fontWeight = if (booking.status == step) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 14.sp,
                            color = if (isDone) MaterialTheme.colorScheme.onSurface else Color.Gray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Associated Carrier and Fleet Information
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Assigned Logistics Team", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                if (booking.driverName != null) {
                    Text("Driver Personnel: ${booking.driverName}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Carrier Dispatch Board: ${booking.vendorCompanyName ?: "Independent Owner Operator"}", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Support Hotline: ${booking.driverPhone}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (booking.isTransferred) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SuggestionChip(
                            onClick = {},
                            label = { Text("Transfer Verified by SuperAdmin", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AcceptedGreen) }
                        )
                    }
                } else {
                    Text("Awaiting Carrier Pickup Acceptance", fontSize = 14.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                }
            }
        }
    }
}


// ================= DRIVER DASHBOARD =================

@Composable
fun DriverDashboard(
    viewModel: MainViewModel,
    user: UserEntity,
    allBookings: List<BookingEntity>,
    activeTab: Int,
    onTabSelected: (Int) -> Unit
) {
    // Show Pending bookings from customers where driverPhone is null for new dispatches, OR assignments of that driver
    val availableRequests = allBookings.filter { it.status == "PENDING" }
    val myActiveTrips = allBookings.filter { it.driverPhone == user.phone }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Your Driver Panel Status", fontWeight = FontWeight.Bold)
                    Text(
                        text = if (user.isOnline) "🟢 Online (Taking Cargo Loads)" else "🔴 Offline (Off duty)",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Switch(
                    checked = user.isOnline,
                    onCheckedChange = { viewModel.toggleDriverOnline(it) }
                )
            }
        }

        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { onTabSelected(0) },
                text = { Text("Cargo Dispatch Board", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Filled.LocalShipping, "Cargo Board") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { onTabSelected(1) },
                text = { Text("Earnings: INR ₹${String.format("%.1f", user.earnings)}", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Filled.TrendingUp, "Earnings Log") }
            )
        }

        when (activeTab) {
            0 -> DriverCargoRequests(
                viewModel = viewModel,
                driver = user,
                availableRequests = availableRequests,
                myActiveTrips = myActiveTrips
            )
            1 -> DriverEarningsLogs(driver = user, myActiveTrips = myActiveTrips)
        }
    }
}

@Composable
fun DriverCargoRequests(
    viewModel: MainViewModel,
    driver: UserEntity,
    availableRequests: List<BookingEntity>,
    myActiveTrips: List<BookingEntity>
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (!driver.isOnline) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = RejectedRed.copy(alpha = 0.1f))
                ) {
                    Text(
                        text = "Toggle ONLINE status above to start accepting customer shipments.",
                        modifier = Modifier.padding(16.dp),
                        color = RejectedRed,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        } else {
            // My Active Shipments
            item {
                Text(
                    text = "My Active Deliveries (${myActiveTrips.size})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (myActiveTrips.isEmpty()) {
                item {
                    Text(
                        "No ongoing deliveries.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            } else {
                items(myActiveTrips) { booking ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "SHIPMENT STATUS: ${booking.status}",
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Sender Client: ${booking.customerName}", fontSize = 13.sp)
                            Text("Pickup: ${booking.pickupLocation}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Delivery: ${booking.deliveryLocation}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Cargo Fare Payment: ₹${booking.estimatedFare} (${booking.paymentMethod})", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (booking.status == "ACCEPTED") {
                                    Button(
                                        onClick = { viewModel.updateBookingStatus(booking.id, "TRAVELING") },
                                        colors = ButtonDefaults.buttonColors(containerColor = ProgressBlue),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Begin Transit (Move)")
                                    }
                                } else if (booking.status == "TRAVELING") {
                                    Button(
                                        onClick = { viewModel.updateBookingStatus(booking.id, "COMPLETED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = AcceptedGreen),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Mark Delivered (Finish)")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Global Boards Available
            item {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Broker Dispatch Board (Incoming Requests)",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            if (availableRequests.isEmpty()) {
                item {
                    Text(
                        "All clear! No current pending cargo requests.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            } else {
                items(availableRequests) { booking ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = booking.serviceType + " Service Flight",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = "Est ₹${String.format("%.2f", booking.estimatedFare)}",
                                    fontWeight = FontWeight.Bold,
                                    color = AcceptedGreen
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Route: ${booking.pickupLocation} ➔ ${booking.deliveryLocation}", fontSize = 12.sp)
                            Text("Payload: ${booking.weightKg} Kg · Payload Category type", fontSize = 11.sp, color = Color.Gray)

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.acceptBookingRequest(booking.id, driver.phone, driver.name) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AcceptedGreen),
                                    modifier = Modifier.weight(1f).testTag("accept_button"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Accept Request", fontSize = 11.sp)
                                }

                                Button(
                                    onClick = { viewModel.rejectBookingRequest(booking.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = RejectedRed),
                                    modifier = Modifier.weight(1f).testTag("reject_button"),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Reject Ride", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverEarningsLogs(driver: UserEntity, myActiveTrips: List<BookingEntity>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SteelNavy)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Drivers Yield Balance Summary", color = HighwayGrey)
                Text(
                    text = "INR ₹${String.format("%.2f", driver.earnings)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = SafetyOrange
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Consolidated weekly earnings before tax. Admin commission (10%) and Vendor brokerage has been deducted automatically.",
                    fontSize = 10.sp,
                    color = HighwayGrey.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Driving Logs & Statistics", fontWeight = FontWeight.Bold)

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Shipments Routed", fontSize = 13.sp)
                    Text("${myActiveTrips.size + 1}", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Average Earning Per Job", fontSize = 13.sp)
                    Text("INR ₹15,500.00", fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Associated Truck Fleet Base", fontSize = 13.sp)
                    Text("National Highway Carriers India", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}


// ================= VENDOR DASHBOARD =================

@Composable
fun VendorDashboard(
    viewModel: MainViewModel,
    user: UserEntity,
    allBookings: List<BookingEntity>,
    activeTab: Int,
    onTabSelected: (Int) -> Unit
) {
    // Show stats and logs handled by vendor
    val myVendorBookings = allBookings.filter { it.vendorPhone == user.phone }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { onTabSelected(0) },
                text = { Text("Fleet & Docs", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Filled.Work, "Fleet & Docs") }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { onTabSelected(1) },
                text = { Text("Company Dashboard", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Filled.TrendingUp, "Company analytics") }
            )
        }

        when (activeTab) {
            0 -> VendorFleetTab(user = user)
            1 -> VendorAnalyticsTab(user = user, myVendorBookings = myVendorBookings)
        }
    }
}

@Composable
fun VendorFleetTab(user: UserEntity) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Vendor Company Credentials Status", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, "ok", tint = AcceptedGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Company Registered: ${user.companyName}", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, "ok", tint = AcceptedGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("GST Document & Incorporation Certificate", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, "ok", tint = AcceptedGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registered Multi-Vehicle Count Limit: ${user.numberOfVehicles} Trucks", fontSize = 13.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, "ok", tint = AcceptedGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Supports consolidated driver bookings: ${if (user.manageMultipleTrucks) "Yes" else "No"}", fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Vendor Dynamic Fleet Management (Active Trucks)", fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(8.dp))

        // Fleet List simulation (as yes/no choices specified, managing multiple trucks)
        val fleets = listOf(
            Triple("Transit Cruiser #A1", "DL-11C-8822 (Heavy container FTL)", "Driver Manny G."),
            Triple("Metro Loader #B4", "MH-02D-1400 (TPL mini truck)", "Driver Frank S."),
            Triple("Interstate Express #E9", "KA-51G-1992 (FTL Medium Freight)", "Driver Ross G.")
        )

        fleets.forEach { dispatch ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(dispatch.first, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(dispatch.second, fontSize = 11.sp, color = Color.Gray)
                        Text(dispatch.third, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }

                    Box(
                        modifier = Modifier
                            .background(AcceptedGreen.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Active (Online)", fontSize = 10.sp, color = AcceptedGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun VendorAnalyticsTab(user: UserEntity, myVendorBookings: List<BookingEntity>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SteelNavy)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Fleet Owner Profit Accrued (Brokerage)", color = HighwayGrey)
                Text(
                    text = "INR ₹${String.format("%.2f", user.earnings)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = SafetyOrange
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Commission model represents 10% gross revenue capture rate of all completed client runs from of assigned drivers company wide.",
                    fontSize = 11.sp,
                    color = HighwayGrey.copy(alpha = 0.6f)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Booking Dashboard Log (Accepted & Rejected visual keys)",
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (myVendorBookings.isEmpty()) {
            Text(
                "No fleet allocations yet. Registered drivers will receive dispatches on customer actions.",
                fontSize = 12.sp,
                color = Color.Gray
            )
        } else {
            myVendorBookings.forEach { booking ->
                val displayColor = when (booking.status) {
                    "ACCEPTED" -> AcceptedGreen   // (Green)
                    "REJECTED" -> RejectedRed       // (Red)
                    "COMPLETED" -> Color.Gray
                    else -> ProgressBlue
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Job ID: #SSB-${booking.id}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Delivery: ${booking.deliveryLocation}", fontSize = 11.sp, color = Color.Gray)
                            Text("Revenue: ₹${String.format("%.2f", booking.estimatedFare * 0.1)} (Our Margin)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SafetyOrange)
                        }

                        // Colors corresponding to booking outcomes
                        Box(
                            modifier = Modifier
                                .background(displayColor.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = booking.status,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = displayColor
                            )
                        }
                    }
                }
            }
        }
    }
}


// ================= ADMIN PANEL =================

@Composable
fun AdminDashboard(
    viewModel: MainViewModel,
    user: UserEntity,
    allBookings: List<BookingEntity>,
    allUsers: List<UserEntity>,
    activeTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { onTabSelected(0) },
                icon = { Icon(Icons.Filled.Settings, "Verify Registrations") },
                text = { Text("Approve Registrations", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { onTabSelected(1) },
                icon = { Icon(Icons.Filled.SwapHoriz, "Transfers") },
                text = { Text("Booking Transfers", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == 2,
                onClick = { onTabSelected(2) },
                icon = { Icon(Icons.Filled.Receipt, "Invoices") },
                text = { Text("Commission Invoice", fontSize = 10.sp, fontWeight = FontWeight.Bold) }
            )
        }

        when (activeTab) {
            0 -> AdminApprovalsTab(allUsers = allUsers, viewModel = viewModel)
            1 -> AdminTransfersTab(allBookings = allBookings, allUsers = allUsers, viewModel = viewModel)
            2 -> AdminInvoicesTab(allBookings = allBookings)
        }
    }
}

@Composable
fun AdminApprovalsTab(allUsers: List<UserEntity>, viewModel: MainViewModel) {
    val nonCustomers = allUsers.filter { it.role == "DRIVER" || it.role == "VENDOR" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = SteelNavy)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Carrier Audit & Access Center", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Supervise, activate or suspend critical Driver and Logistics Vendor registrations.", color = HighwayGrey, fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Registered Operators Checklists (${nonCustomers.size})", fontWeight = FontWeight.Bold)
        }

        items(nonCustomers) { operator ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(operator.name, fontWeight = FontWeight.Bold)
                            Text("System Role ID: ${operator.role} · Credential: ${operator.phone}", fontSize = 11.sp, color = Color.Gray)
                        }

                        // Badge status
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (operator.isApprovedByAdmin) AcceptedGreen.copy(alpha = 0.15f) else RejectedRed.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (operator.isApprovedByAdmin) "APPROVED" else "PENDING",
                                color = if (operator.isApprovedByAdmin) AcceptedGreen else RejectedRed,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (operator.role == "DRIVER") {
                        Text("Vehicle Assigned: ${operator.vehicleType} (${operator.vehicleNumber})", fontSize = 12.sp)
                        Text("Document Proof: Driver License (Simulated File Checked & Logged)", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    } else {
                        Text("LLC Company Name: ${operator.companyName}", fontSize = 12.sp)
                        Text("Registered multi trucks: ${operator.numberOfVehicles} Trucks limit enabled", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Approve/Reject actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.toggleUserApproval(operator.phoneOrEmail, true) },
                            colors = ButtonDefaults.buttonColors(containerColor = AcceptedGreen),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Approve / Unlock", fontSize = 11.sp)
                        }

                        Button(
                            onClick = { viewModel.toggleUserApproval(operator.phoneOrEmail, false) },
                            colors = ButtonDefaults.buttonColors(containerColor = RejectedRed),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Revoke Access", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTransfersTab(allBookings: List<BookingEntity>, allUsers: List<UserEntity>, viewModel: MainViewModel) {
    val activeBookings = allBookings.filter { it.status == "ACCEPTED" || it.status == "PENDING" || it.status == "TRAVELING" }
    val vendors = allUsers.filter { it.role == "VENDOR" }

    var selectedVendorToTransferTo by remember { mutableStateOf("") }
    var showSuccessMessageByTransferId by remember { mutableStateOf<Int?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "🔀 Logistics Transfer Control Panel",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Text(
                        text = "Admin overriding power: Re-allocate and transfer cargo bookings of TPL/FTL between registered logistics vendors to meet supply chain constraints.",
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text("Active System Bookings and Shipments (${activeBookings.size})", fontWeight = FontWeight.Bold)
        }

        if (activeBookings.isEmpty()) {
            item {
                Text(
                    "No shipments currently active for transfer.",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
        } else {
            items(activeBookings) { booking ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Shipment B-#${booking.id + 1000}", fontWeight = FontWeight.Bold)
                            Text(booking.status, fontWeight = FontWeight.Bold, color = SafetyOrange, fontSize = 12.sp)
                        }

                        Text("Pickup origin: ${booking.pickupLocation}", fontSize = 12.sp)
                        Text("Delivery target: ${booking.deliveryLocation}", fontSize = 12.sp)
                        Text("Assigned Vendor Company: ${booking.vendorCompanyName ?: "Awaiting Acceptance"}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)

                        if (booking.isTransferred) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                Icon(Icons.Filled.CheckCircle, "verified", tint = AcceptedGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Transferred Shipments Flag active", fontSize = 11.sp, color = AcceptedGreen, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Transfer target vendor drop selection
                        Text("Re-assign & Transfer to target Vendor:", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                        var expandedMenu by remember { mutableStateOf(false) }
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { expandedMenu = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (selectedVendorToTransferTo.isNotBlank()) selectedVendorToTransferTo else "Select Vendor Fleet Owner",
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.weight(1.0f))
                                Icon(Icons.Filled.ArrowDropDown, "down")
                            }

                            DropdownMenu(expanded = expandedMenu, onDismissRequest = { expandedMenu = false }) {
                                vendors.forEach { vend ->
                                    DropdownMenuItem(
                                        text = { Text("${vend.companyName} (${vend.phone})") },
                                        onClick = {
                                            selectedVendorToTransferTo = vend.phoneOrEmail
                                            expandedMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                if (selectedVendorToTransferTo.isNotBlank()) {
                                    viewModel.transferBooking(booking.id, selectedVendorToTransferTo)
                                    showSuccessMessageByTransferId = booking.id
                                    selectedVendorToTransferTo = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Filled.SwapHoriz, "Swap")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Execute Immediate Booking Transfer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        if (showSuccessMessageByTransferId == booking.id) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Success! Booking reallocated system-wide instantly.",
                                color = AcceptedGreen,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInvoicesTab(allBookings: List<BookingEntity>) {
    val completedBookings = allBookings.filter { it.status == "COMPLETED" || it.status == "TRAVELING" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SteelNavy)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Total System Gross Volume", color = HighwayGrey)
                val totalVolume = completedBookings.sumOf { it.estimatedFare }
                Text(
                    text = "INR ₹${String.format("%.2f", totalVolume)}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = SafetyOrange
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Admin takes 10%
                val commissionCollected = totalVolume * 0.10
                Text(
                    text = "Admin Commission Base Yield (10%): INR ₹${String.format("%.2f", commissionCollected)}",
                    color = AcceptedGreen,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Invoices and Trip Toll Settlements Ledger", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))

        completedBookings.forEach { booking ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cargo Invoice: #INV-SS-${booking.id + 7500}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(AcceptedGreen.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("PAID & SETTLED", fontSize = 9.sp, color = AcceptedGreen, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Billed Client: ${booking.customerName} (${booking.customerPhone})", fontSize = 12.sp)
                    Text("Logistics Owner Route: ${booking.pickupLocation} ➔ ${booking.deliveryLocation}", fontSize = 11.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Total Gross Amount Chargable: INR ₹${String.format("%.2f", booking.estimatedFare)}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "10% Platform Commission Collected: INR ₹${String.format("%.2f", booking.estimatedFare * 0.1)}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
