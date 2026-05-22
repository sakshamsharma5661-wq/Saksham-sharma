package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AppRepository(private val dao: AppDao) {

    // --- Users ---
    suspend fun getUserById(phoneOrEmail: String): UserEntity? = withContext(Dispatchers.IO) {
        dao.getUserById(phoneOrEmail)
    }

    suspend fun getUserByLogin(phoneOrEmail: String, passwordHash: String): UserEntity? = withContext(Dispatchers.IO) {
        dao.getUserByLogin(phoneOrEmail, passwordHash)
    }

    fun getAllUsers(): Flow<List<UserEntity>> = dao.getAllUsersFlow()

    fun getUsersByRole(role: String): Flow<List<UserEntity>> = dao.getUsersByRoleFlow(role)

    suspend fun registerUser(user: UserEntity) = withContext(Dispatchers.IO) {
        dao.insertUser(user)
    }

    suspend fun updateUser(user: UserEntity) = withContext(Dispatchers.IO) {
        dao.updateUser(user)
    }

    suspend fun deleteUser(phoneOrEmail: String) = withContext(Dispatchers.IO) {
        dao.deleteUser(phoneOrEmail)
    }

    // --- Bookings ---
    fun getAllBookings(): Flow<List<BookingEntity>> = dao.getAllBookingsFlow()

    fun getBookingsByCustomer(phone: String): Flow<List<BookingEntity>> = dao.getBookingsByCustomerFlow(phone)

    fun getBookingsByDriver(phone: String): Flow<List<BookingEntity>> = dao.getBookingsByDriverFlow(phone)

    fun getBookingsByVendor(phone: String): Flow<List<BookingEntity>> = dao.getBookingsByVendorFlow(phone)

    suspend fun getBookingById(id: Int): BookingEntity? = withContext(Dispatchers.IO) {
        dao.getBookingById(id)
    }

    suspend fun createBooking(booking: BookingEntity): Long = withContext(Dispatchers.IO) {
        dao.insertBooking(booking)
    }

    suspend fun updateBooking(booking: BookingEntity) = withContext(Dispatchers.IO) {
        dao.updateBooking(booking)
    }
}
