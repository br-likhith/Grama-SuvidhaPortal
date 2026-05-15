package com.keshava.gramasuvidha.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.keshava.gramasuvidha.data.local.dao.ComplaintDao
import com.keshava.gramasuvidha.data.local.dao.NotificationDao
import com.keshava.gramasuvidha.data.local.dao.ProjectDao
import com.keshava.gramasuvidha.data.local.dao.UserDao
import com.keshava.gramasuvidha.data.local.entity.ComplaintEntity
import com.keshava.gramasuvidha.data.local.entity.NotificationEntity
import com.keshava.gramasuvidha.data.local.entity.ProjectEntity
import com.keshava.gramasuvidha.data.local.entity.UserEntity

@Database(
    entities = [ProjectEntity::class, UserEntity::class, ComplaintEntity::class, NotificationEntity::class],
    version = 8,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract val projectDao: ProjectDao
    abstract val userDao: UserDao
    abstract val complaintDao: ComplaintDao
    abstract val notificationDao: NotificationDao
}
