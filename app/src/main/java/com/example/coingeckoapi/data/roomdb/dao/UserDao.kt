package com.example.coingeckoapi.data.roomdb.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.example.coingeckoapi.data.roomdb.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Upsert
    suspend fun createUser(user: UserEntity)

    @Query("SELECT * FROM users LIMIT 1")
    fun getUserDetail(): Flow<UserEntity?>

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun deleteAllUsers()

    @Query("SELECT amount FROM users LIMIT 1")
    fun getUserBalance(): Flow<Double>

    @Query("UPDATE users SET amount = amount - :amount WHERE id = 0")
    suspend fun minusAmount(amount: Double)

    @Query("UPDATE users SET amount = amount + :amount WHERE id = 0")
    suspend fun addAmount(amount: Double)
}