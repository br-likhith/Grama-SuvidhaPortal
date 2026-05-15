package com.keshava.gramasuvidha.di

import android.content.Context
import androidx.room.Room
import com.keshava.gramasuvidha.data.local.AppDatabase
import com.keshava.gramasuvidha.data.local.dao.ComplaintDao
import com.keshava.gramasuvidha.data.local.dao.NotificationDao
import com.keshava.gramasuvidha.data.local.dao.ProjectDao
import com.keshava.gramasuvidha.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "gramasuvidha_db"
        ).fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    @Singleton
    fun provideProjectDao(database: AppDatabase): ProjectDao {
        return database.projectDao
    }

    @Provides
    @Singleton
    fun provideUserDao(database: AppDatabase): UserDao {
        return database.userDao
    }

    @Provides
    @Singleton
    fun provideComplaintDao(database: AppDatabase): ComplaintDao {
        return database.complaintDao
    }

    @Provides
    @Singleton
    fun provideNotificationDao(database: AppDatabase): NotificationDao {
        return database.notificationDao
    }
}
