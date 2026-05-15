package com.keshava.gramasuvidha.di

import com.keshava.gramasuvidha.data.local.dao.ComplaintDao
import com.keshava.gramasuvidha.data.local.dao.NotificationDao
import com.keshava.gramasuvidha.data.local.dao.ProjectDao
import com.keshava.gramasuvidha.data.remote.GramaSuvidhaApi
import com.keshava.gramasuvidha.data.repository.ProjectRepositoryImpl
import com.keshava.gramasuvidha.domain.repository.ProjectRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import com.keshava.gramasuvidha.data.local.dao.UserDao

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideProjectRepository(
        api: GramaSuvidhaApi,
        dao: ProjectDao,
        complaintDao: ComplaintDao,
        notificationDao: NotificationDao,
        userDao: UserDao
    ): ProjectRepository {
        return ProjectRepositoryImpl(api, dao, complaintDao, notificationDao, userDao)
    }
}
