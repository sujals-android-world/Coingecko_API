package com.example.coingeckoapi.data.roomdb.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = false)
    val id: Int = 1,
    val name: String,
    val email: String,
    val password : String,
    val amount : Double
)