package com.keshava.gramasuvidha.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.keshava.gramasuvidha.domain.model.NotificationType

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean,
    val type: NotificationType
)
