package com.keshava.gramasuvidha.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.keshava.gramasuvidha.domain.model.UserRole

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    val role: UserRole,
    val preferredLanguage: String,
    val panchayatName: String
)
