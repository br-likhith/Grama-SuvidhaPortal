package com.keshava.gramasuvidha.domain.model

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: Long,
    val isRead: Boolean = false,
    val type: NotificationType = NotificationType.GENERAL
)

enum class NotificationType {
    GENERAL, PROJECT_UPDATE, COMPLAINT_STATUS
}
