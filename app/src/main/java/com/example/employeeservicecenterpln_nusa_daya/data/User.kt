package com.example.employeeservicecenterpln_nusa_daya.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nama: String,
    val username: String,
    val password: String,
    val role: String
)
