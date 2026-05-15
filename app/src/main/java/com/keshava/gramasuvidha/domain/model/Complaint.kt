package com.keshava.gramasuvidha.domain.model

enum class ComplaintSeverity { LOW, MEDIUM, HIGH, CRITICAL }

data class Complaint(
    val id: String = "",
    val userId: String,
    val projectId: String,
    val title: String,
    val description: String,
    val aiFormattedText: String,
    val photoUri: String,
    val location: String,
    val address: String = "",
    val category: String = "",
    val severity: ComplaintSeverity,
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false
)
