package com.keshava.gramasuvidha.data.remote.dto

data class NotificationDto(
    val id: String,
    val title: String,
    val message: String,
    val projectId: String,
    val timestamp: Long,
    val isRead: Boolean
)
