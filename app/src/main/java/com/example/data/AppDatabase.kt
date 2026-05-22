package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // --- User Queries ---
    @Query("SELECT * FROM users WHERE phoneOrEmail = :phoneOrEmail LIMIT 1")
    suspend fun getUserById(phoneOrEmail: String): UserEntity?

    @Query("SELECT * FROM users WHERE phoneOrEmail = :phoneOrEmail AND passwordHash = :password LIMIT 1")
    suspend fun getUserByLogin(phoneOrEmail: String, password: String): UserEntity?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRoleFlow(role: String): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE phoneOrEmail = :phoneOrEmail")
    suspend fun deleteUser(phoneOrEmail: String)

    // --- Booking Queries ---
    @Query("SELECT * FROM bookings ORDER BY timestamp DESC")
    fun getAllBookingsFlow(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE customerPhone = :phone ORDER BY timestamp DESC")
    fun getBookingsByCustomerFlow(phone: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE driverPhone = :phone ORDER BY timestamp DESC")
    fun getBookingsByDriverFlow(phone: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE vendorPhone = :phone ORDER BY timestamp DESC")
    fun getBookingsByVendorFlow(phone: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    suspend fun getBookingById(id: Int): BookingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Update
    suspend fun updateBooking(booking: BookingEntity)
}

@Database(entities = [UserEntity::class, BookingEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): AppDao
}
