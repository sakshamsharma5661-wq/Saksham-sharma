package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phoneOrEmail: String, // Acts as primary login credential / key
    val name: String,
    val phone: String,
    val email: String,
    val role: String, // "CUSTOMER", "DRIVER", "VENDOR", "ADMIN"
    val passwordHash: String, // Simulated hashing, simple check in demo
    val isApprovedByAdmin: Boolean = true, // Defaults to true for Customers/Admins, false for Drivers/Vendors until Admin approves
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
    val location: String = "", // Current or default location
    val isOnline: Boolean = false, // Drivers: availability status
    val vehicleType: String = "", // Drivers: type (e.g. "FTL Heavy Container", "TPL Mini Truck", "FTL Medium Cargo")
    val vehicleNumber: String = "", // Drivers: license plate
    val vehicleCapacity: String = "", // Drivers: cargo limit (e.g. "3 Tons")
    val licenseUploaded: Boolean = false, // Drivers: License uploaded state
    val companyName: String = "", // Vendors: Name of LLC / logistics company
    val contactName: String = "", // Vendors: Representative
    val companyAddress: String = "", // Vendors: Address
    val gstUploaded: Boolean = false, // Vendors: Tax documentation status
    val companyProofUploaded: Boolean = false, // Vendors: Registration paper
    val vehicleDocsUploaded: Boolean = false, // Vendors: Vehicle permits
    val numberOfVehicles: String = "1", // Vendors: fleet count (e.g., "1", "2-5", "6-10", "10+")
    val manageMultipleTrucks: Boolean = false, // Vendors: Multi management capability
    val earnings: Double = 0.0 // Drivers & Vendors: accumulated earnings dashboard
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val customerPhone: String,
    val pickupLocation: String,
    val deliveryLocation: String,
    val serviceType: String, // "TPL" (Third Party Logistics) or "FTL" (Full Truck Load)
    val weightKg: Double,
    val estimatedFare: Double,
    val paymentMethod: String, // "UPI", "Card", "Wallet", "COD"
    val paymentStatus: String = "PENDING", // "PENDING", "PAID"
    var status: String = "PENDING", // "PENDING" (yellow), "ACCEPTED" (green), "REJECTED" (red), "TRAVELING" (blue), "COMPLETED" (green/gray)
    val driverPhone: String? = null, // Which driver accepted this request (if any)
    val driverName: String? = null,
    val vendorPhone: String? = null, // Which vendor is handling this cargo (if any)
    val vendorCompanyName: String? = null,
    val isTransferred: Boolean = false, // Set to true if Admin has transferred it to another vendor
    val originalVendorPhone: String? = null, // Audit log for booking transfers
    val timestamp: Long = System.currentTimeMillis()
)
