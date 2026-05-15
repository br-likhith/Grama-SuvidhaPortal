package com.keshava.gramasuvidha.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.keshava.gramasuvidha.domain.model.ComplaintSeverity

@Entity(tableName = "complaints")
data class ComplaintEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val complaintId: String = "",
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
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val isSynced: Boolean
)
