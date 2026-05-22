package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.BookingEntity
import com.example.data.UserEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: AppRepository) : ViewModel() {

    // --- Active User System ---
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registrationSuccess = MutableStateFlow<Boolean?>(null)
    val registrationSuccess: StateFlow<Boolean?> = _registrationSuccess.asStateFlow()

    // --- Live DB Flux ---
    val allUsers: StateFlow<List<UserEntity>> = repository.getAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allBookings: StateFlow<List<BookingEntity>> = repository.getAllBookings()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Customer Pickup & Delivery Landmarks (Simulated Google Maps coordinate landmarks in India)
    val pickupLocations = listOf(
        "Sanjay Gandhi Transport Nagar, Delhi NCR",
        "JNPT Port Trust Hub, Navi Mumbai, MH",
        "Peenya Industrial Area, Bengaluru, KA",
        "Guindy Industrial Estate, Chennai, TN",
        "Kolkata Port Depot, West Bengal",
        "Chakan Multi-modal Logistics Hub, Pune, MH",
        "Patancheru Industrial Park, Hyderabad, TG",
        "Sanand GIDC Logistics Zone, Ahmedabad, GJ"
    )

    val deliveryLocations = listOf(
        "JNPT Port Trust Hub, Navi Mumbai, MH",
        "Sanjay Gandhi Transport Nagar, Delhi NCR",
        "Peenya Industrial Area, Bengaluru, KA",
        "Guindy Industrial Estate, Chennai, TN",
        "Kolkata Port Depot, West Bengal",
        "Patancheru Industrial Park, Hyderabad, TG",
        "Bhiwandi Warehousing Hub, Thane, MH"
    )

    init {
        // Seed database automatically on startup for seamless preview experience
        viewModelScope.launch {
            seedUserData()
        }
    }

    private suspend fun seedUserData() {
        // 1. Admin account
        val existingAdmin = repository.getUserById("admin@shipsent.com")
        if (existingAdmin == null) {
            repository.registerUser(
                UserEntity(
                    phoneOrEmail = "admin@shipsent.com",
                    name = "ShipSent India Root Admin",
                    phone = "9999999998",
                    email = "admin@shipsent.com",
                    role = "ADMIN",
                    passwordHash = "admin123",
                    isApprovedByAdmin = true
                )
            )
        }

        // 2. Sample Customer
        val existingCustomer = repository.getUserById("customer@shipsent.com")
        if (existingCustomer == null) {
            repository.registerUser(
                UserEntity(
                    phoneOrEmail = "customer@shipsent.com",
                    name = "Rahul Sharma",
                    phone = "9876543210",
                    email = "customer@shipsent.com",
                    role = "CUSTOMER",
                    passwordHash = "customer123",
                    isApprovedByAdmin = true,
                    city = "New Delhi",
                    state = "Delhi",
                    pincode = "110001",
                    location = "Sanjay Gandhi Transport Nagar, Delhi NCR"
                )
            )
        }

        // 3. Sample Driver
        val existingDriver = repository.getUserById("driver@shipsent.com")
        if (existingDriver == null) {
            repository.registerUser(
                UserEntity(
                    phoneOrEmail = "driver@shipsent.com",
                    name = "Kuldeep Singh (National Highway Carriers)",
                    phone = "9876543211",
                    email = "driver@shipsent.com",
                    role = "DRIVER",
                    passwordHash = "driver123",
                    isApprovedByAdmin = true,
                    city = "Chandigarh",
                    state = "Punjab",
                    pincode = "160017",
                    isOnline = true,
                    vehicleType = "FTL Heavy Container",
                    vehicleNumber = "HR-55-AB-7890",
                    vehicleCapacity = "16.5 Tons",
                    licenseUploaded = true,
                    earnings = 158000.00
                )
            )
        }

        // 4. Sample Vendor (Logistics Company)
        val existingVendor = repository.getUserById("vendor@shipsent.com")
        if (existingVendor == null) {
            repository.registerUser(
                UserEntity(
                    phoneOrEmail = "vendor@shipsent.com",
                    name = "Anand Vasant (Vasant Roadlines India)",
                    phone = "9876543212",
                    email = "vendor@shipsent.com",
                    role = "VENDOR",
                    passwordHash = "vendor123",
                    isApprovedByAdmin = true,
                    city = "Bengaluru",
                    state = "Karnataka",
                    pincode = "560058",
                    companyName = "Vasant Roadlines India Pvt Ltd",
                    contactName = "Anand Vasant",
                    companyAddress = "Building A4, Peenya Industrial Area, Bengaluru, KA",
                    gstUploaded = true,
                    companyProofUploaded = true,
                    vehicleDocsUploaded = true,
                    numberOfVehicles = "More", // 10+ trucks
                    manageMultipleTrucks = true,
                    earnings = 483500.00
                )
            )
        }

        // 5. Seed some initial sample bookings for rich charts & dashboard items
        val allB = repository.getAllBookings()
        // Wait, since Room getAllBookings returns flow, let's look query. If database table is empty, seed 3 bookings
        val currentBookings = repository.getBookingById(1)
        if (currentBookings == null) {
            repository.createBooking(
                BookingEntity(
                    customerName = "Rahul Sharma",
                    customerPhone = "9876543210",
                    pickupLocation = "Sanjay Gandhi Transport Nagar, Delhi NCR",
                    deliveryLocation = "JNPT Port Trust Hub, Navi Mumbai, MH",
                    serviceType = "FTL",
                    weightKg = 12000.0,
                    estimatedFare = 38500.0,
                    paymentMethod = "UPI",
                    paymentStatus = "PAID",
                    status = "TRAVELING", // Active booking
                    driverPhone = "9876543211",
                    driverName = "Kuldeep Singh (National Highway Carriers)",
                    vendorPhone = "9876543212",
                    vendorCompanyName = "Vasant Roadlines India Pvt Ltd"
                )
            )

            repository.createBooking(
                BookingEntity(
                    customerName = "Rahul Sharma",
                    customerPhone = "9876543210",
                    pickupLocation = "Peenya Industrial Area, Bengaluru, KA",
                    deliveryLocation = "Bhiwandi Warehousing Hub, Thane, MH",
                    serviceType = "TPL",
                    weightKg = 450.0,
                    estimatedFare = 8500.00,
                    paymentMethod = "UPI",
                    paymentStatus = "PAID",
                    status = "COMPLETED", // Completed booking
                    driverPhone = "9876543211",
                    driverName = "Kuldeep Singh (National Highway Carriers)",
                    vendorPhone = "9876543212",
                    vendorCompanyName = "Vasant Roadlines India Pvt Ltd"
                )
            )

            repository.createBooking(
                BookingEntity(
                    customerName = "Rahul Sharma",
                    customerPhone = "9876543210",
                    pickupLocation = "Guindy Industrial Estate, Chennai, TN",
                    deliveryLocation = "JNPT Port Trust Hub, Navi Mumbai, MH",
                    serviceType = "FTL",
                    weightKg = 9500.0,
                    estimatedFare = 24500.00,
                    paymentMethod = "COD",
                    paymentStatus = "PENDING",
                    status = "PENDING" // Freshly requested booking
                )
            )
        }
    }

    // --- Authentication & Registrations ---

    fun loginUser(phoneOrEmail: String, passwordHash: String) {
        viewModelScope.launch {
            _loginError.value = null
            val user = repository.getUserByLogin(phoneOrEmail, passwordHash)
            if (user != null) {
                if (user.isApprovedByAdmin) {
                    _currentUser.value = user
                } else {
                    _loginError.value = "Your account registration is of role ${user.role} and is currently pending Admin approval."
                }
            } else {
                _loginError.value = "Invalid username/email or password!"
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
        _registrationSuccess.value = null
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun registerCustomer(
        name: String,
        phone: String,
        email: String,
        pass: String,
        city: String,
        state: String,
        pincode: String,
        location: String
    ) {
        viewModelScope.launch {
            _registrationSuccess.value = null
            val existing = repository.getUserById(phone) ?: repository.getUserById(email)
            if (existing != null) {
                _loginError.value = "Account with this mobile number/email already exists!"
                return@launch
            }

            val newUser = UserEntity(
                phoneOrEmail = phone,
                name = name,
                phone = phone,
                email = email,
                role = "CUSTOMER",
                passwordHash = pass,
                isApprovedByAdmin = true, // Customers do not need admin approval to log into app
                city = city,
                state = state,
                pincode = pincode,
                location = location
            )
            repository.registerUser(newUser)
            _registrationSuccess.value = true
        }
    }

    fun registerDriver(
        name: String,
        phone: String,
        email: String,
        pass: String,
        vehicleType: String,
        vehicleNumber: String,
        vehicleCapacity: String
    ) {
        viewModelScope.launch {
            _registrationSuccess.value = null
            val existing = repository.getUserById(phone) ?: repository.getUserById(email)
            if (existing != null) {
                _loginError.value = "Account with this mobile number/email already exists!"
                return@launch
            }

            val newUser = UserEntity(
                phoneOrEmail = phone,
                name = name,
                phone = phone,
                email = email,
                role = "DRIVER",
                passwordHash = pass,
                isApprovedByAdmin = false, // Drivers require Admin approval as per details
                vehicleType = vehicleType,
                vehicleNumber = vehicleNumber,
                vehicleCapacity = vehicleCapacity,
                licenseUploaded = true // Simulated uploaded
            )
            repository.registerUser(newUser)
            _registrationSuccess.value = true
        }
    }

    fun registerVendor(
        companyName: String,
        companyAddress: String,
        contactName: String,
        phone: String,
        email: String,
        pass: String,
        numberOfVehicles: String,
        manageMultiple: Boolean
    ) {
        viewModelScope.launch {
            _registrationSuccess.value = null
            val existing = repository.getUserById(phone) ?: repository.getUserById(email)
            if (existing != null) {
                _loginError.value = "Account with this mobile number/email already exists!"
                return@launch
            }

            val newUser = UserEntity(
                phoneOrEmail = phone,
                name = contactName,
                phone = phone,
                email = email,
                role = "VENDOR",
                passwordHash = pass,
                isApprovedByAdmin = false, // Vendors require Admin approvals too
                companyName = companyName,
                companyAddress = companyAddress,
                contactName = contactName,
                gstUploaded = true,
                companyProofUploaded = true,
                vehicleDocsUploaded = true,
                numberOfVehicles = numberOfVehicles,
                manageMultipleTrucks = manageMultiple
            )
            repository.registerUser(newUser)
            _registrationSuccess.value = true
        }
    }

    // --- Customer Bookings ---

    fun estimateFare(serviceType: String, weightKg: Double, pickup: String, delivery: String): Double {
        // Base rate based on distance. Let's compute a mock distance from pickup and delivery hashes in kilometers
        val distFactor = Math.abs(pickup.hashCode() % 950) + 50.0 // 50km to 1000km range across states
        return if (serviceType == "TPL") {
            // TPL (Third Party Logistics): Shared vehicle, calculated by distance and weight in INR (Rupees)
            val baseFare = 350.0
            val weightRate = weightKg * 12.0 // ₹12 per Kg
            val distanceRate = distFactor * 15.0 // ₹15 per Km
            baseFare + weightRate + distanceRate
        } else {
            // FTL (Full Truck Load): Complete dedicated truck transport in INR
            val baseFare = 8500.0
            val weightPremium = if (weightKg > 8000.0) 9500.0 else 4500.0
            val distanceRate = distFactor * 48.0 // ₹48 per Km for complete container gadi
            baseFare + weightPremium + distanceRate
        }
    }

    fun placeBooking(
        pickup: String,
        delivery: String,
        serviceType: String,
        weightKg: Double,
        paymentMethod: String
    ) {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            val estimatedFare = estimateFare(serviceType, weightKg, pickup, delivery)
            val newBooking = BookingEntity(
                customerName = user.name,
                customerPhone = user.phone,
                pickupLocation = pickup,
                deliveryLocation = delivery,
                serviceType = serviceType,
                weightKg = weightKg,
                estimatedFare = estimatedFare,
                paymentMethod = paymentMethod,
                paymentStatus = if (paymentMethod == "COD") "PENDING" else "PAID",
                status = "PENDING" // Starting state (Pending)
            )
            repository.createBooking(newBooking)
        }
    }

    // --- Driver Controls ---

    fun toggleDriverOnline(isOnline: Boolean) {
        val user = _currentUser.value ?: return
        if (user.role != "DRIVER") return
        viewModelScope.launch {
            val updated = user.copy(isOnline = isOnline)
            repository.updateUser(updated)
            _currentUser.value = updated
        }
    }

    fun updateBookingStatus(bookingId: Int, newStatus: String) {
        viewModelScope.launch {
            val booking = repository.getBookingById(bookingId) ?: return@launch
            booking.status = newStatus

            // If completed, add earnings to current driver & vendor associated
            if (newStatus == "COMPLETED") {
                // Driver takes 80%, Vendor 10%, Admin 10% commission
                val fare = booking.estimatedFare
                booking.driverPhone?.let { dPhone ->
                    repository.getUserById(dPhone)?.let { driver ->
                        val updatedDriver = driver.copy(earnings = driver.earnings + (fare * 0.8))
                        repository.updateUser(updatedDriver)
                        if (_currentUser.value?.phoneOrEmail == dPhone) {
                            _currentUser.value = updatedDriver
                        }
                    }
                }
                booking.vendorPhone?.let { vPhone ->
                    repository.getUserById(vPhone)?.let { vendor ->
                        val updatedVendor = vendor.copy(earnings = vendor.earnings + (fare * 0.1))
                        repository.updateUser(updatedVendor)
                        if (_currentUser.value?.phoneOrEmail == vPhone) {
                            _currentUser.value = updatedVendor
                        }
                    }
                }
            }
            repository.updateBooking(booking)
        }
    }

    fun acceptBookingRequest(bookingId: Int, driverPhone: String, driverName: String) {
        viewModelScope.launch {
            val booking = repository.getBookingById(bookingId) ?: return@launch
            // Query first available Vendor in DB to auto-assign for bookkeeping, or leave null if none exists
            val vendorsInDb = repository.getUsersByRole("VENDOR").stateIn(viewModelScope).value
            val firstVendor = vendorsInDb.firstOrNull()

            val updated = booking.copy(
                status = "ACCEPTED", // Green display
                driverPhone = driverPhone,
                driverName = driverName,
                vendorPhone = firstVendor?.phone,
                vendorCompanyName = firstVendor?.companyName
            )
            repository.updateBooking(updated)
        }
    }

    fun rejectBookingRequest(bookingId: Int) {
        viewModelScope.launch {
            val booking = repository.getBookingById(bookingId) ?: return@launch
            val updated = booking.copy(
                status = "REJECTED" // Red display
            )
            repository.updateBooking(updated)
        }
    }

    // --- Admin Operations ---

    fun toggleUserApproval(phoneOrEmail: String, isApproved: Boolean) {
        viewModelScope.launch {
            val user = repository.getUserById(phoneOrEmail) ?: return@launch
            val updated = user.copy(isApprovedByAdmin = isApproved)
            repository.updateUser(updated)
        }
    }

    fun transferBooking(bookingId: Int, targetVendorPhoneOrEmail: String) {
        viewModelScope.launch {
            val booking = repository.getBookingById(bookingId) ?: return@launch
            val targetVendor = repository.getUserById(targetVendorPhoneOrEmail) ?: return@launch
            val updated = booking.copy(
                isTransferred = true,
                originalVendorPhone = booking.vendorPhone,
                vendorPhone = targetVendor.phone,
                vendorCompanyName = targetVendor.companyName
            )
            repository.updateBooking(updated)
        }
    }
}

class MainViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
