package com.keshava.gramasuvidha.domain.repository

import com.keshava.gramasuvidha.domain.model.Complaint
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.domain.model.Resource
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun getProjects(): Flow<Resource<List<Project>>>
    fun getProjectById(id: String): Flow<Resource<Project>>
    fun searchProjects(query: String): Flow<List<Project>>
    suspend fun submitComplaint(complaint: Complaint): Resource<Unit>
    fun getAllComplaints(): Flow<List<Complaint>>
    suspend fun addProject(project: Project)
    suspend fun deleteProject(projectId: String)
    suspend fun updateProjectProgress(projectId: String, progress: Int)
    suspend fun deleteComplaint(id: String)
    suspend fun refreshProjects()
    
    // Saved Projects
    fun getSavedProjects(): Flow<List<Project>>
    suspend fun toggleBookmark(projectId: String, isSaved: Boolean)

    // Notifications
    fun getNotifications(): Flow<List<com.keshava.gramasuvidha.domain.model.Notification>>
    suspend fun markNotificationAsRead(id: String)
    suspend fun markAllNotificationsAsRead()
    fun getUnreadNotificationsCount(): Flow<Int>

    // Auth
    suspend fun registerUser(user: com.keshava.gramasuvidha.domain.model.User)
    suspend fun loginUser(email: String, password: String): com.keshava.gramasuvidha.domain.model.User?
    fun getCurrentUser(): Flow<com.keshava.gramasuvidha.domain.model.User?>
}
