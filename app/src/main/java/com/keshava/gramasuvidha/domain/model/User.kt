package com.keshava.gramasuvidha.domain.model

enum class UserRole { CITIZEN, VENDOR }

data class User(
    val userId: String,
    val name: String,
    val email: String,
    val password: String,
    val phone: String = "",
    val role: UserRole,
    val preferredLanguage: String = "kn",
    val panchayatName: String = ""
)
