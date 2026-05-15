package com.keshava.gramasuvidha.data.repository

import com.keshava.gramasuvidha.data.local.dao.UserDao
import com.keshava.gramasuvidha.data.local.dao.ComplaintDao
import com.keshava.gramasuvidha.data.local.dao.NotificationDao
import com.keshava.gramasuvidha.data.local.dao.ProjectDao
import com.keshava.gramasuvidha.data.local.entity.ComplaintEntity
import com.keshava.gramasuvidha.data.local.entity.NotificationEntity
import com.keshava.gramasuvidha.data.local.entity.ProjectEntity
import com.keshava.gramasuvidha.data.remote.GramaSuvidhaApi
import com.keshava.gramasuvidha.data.remote.dto.ProjectDto
import com.keshava.gramasuvidha.data.local.entity.UserEntity
import com.keshava.gramasuvidha.domain.model.User
import com.keshava.gramasuvidha.domain.model.Complaint
import com.keshava.gramasuvidha.domain.model.Notification
import com.keshava.gramasuvidha.domain.model.Project
import com.keshava.gramasuvidha.domain.model.ProjectStatus
import com.keshava.gramasuvidha.domain.model.Resource
import com.keshava.gramasuvidha.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ProjectRepositoryImpl @Inject constructor(
    private val api: GramaSuvidhaApi,
    private val dao: ProjectDao,
    private val complaintDao: ComplaintDao,
    private val notificationDao: NotificationDao,
    private val userDao: UserDao
) : ProjectRepository {

    override fun getProjects(): Flow<Resource<List<Project>>> = flow {
        emit(Resource.Loading())

        val count = dao.getProjectsCount()
        if (count == 0) {
            try {
                val remoteProjects = api.getProjects()
                if (remoteProjects.isSuccessful && remoteProjects.body() != null) {
                    dao.insertProjects(remoteProjects.body()!!.map { it.toProjectEntity() })
                }
            } catch (e: Exception) {
                emit(Resource.Error("Oops, something went wrong: ${e.localizedMessage}", emptyList()))
            }
        }
        
        emitAll(dao.getAllProjects().map { Resource.Success(it.map { entity -> entity.toProject() }) })
    }

    override fun getProjectById(id: String): Flow<Resource<Project>> = flow {
        emit(Resource.Loading())
        val cachedProject = dao.getProjectByIdDirect(id)
        if (cachedProject == null) {
            try {
                val remoteProject = api.getProjectById(id)
                if (remoteProject.isSuccessful && remoteProject.body() != null) {
                    dao.insertProjects(listOf(remoteProject.body()!!.toProjectEntity()))
                }
            } catch (e: Exception) {
                // Ignored
            }
        }
        emitAll(dao.getProjectById(id).map { it?.toProject()?.let { p -> Resource.Success(p) } ?: Resource.Error("Project not found") })
    }

    override fun searchProjects(query: String): Flow<List<Project>> {
        return dao.searchProjects(query).map { it.map { entity -> entity.toProject() } }
    }

    override suspend fun submitComplaint(complaint: Complaint): Resource<Unit> {
        return try {
            val entity = ComplaintEntity(
                userId = complaint.userId,
                projectId = complaint.projectId,
                title = complaint.title,
                description = complaint.description,
                aiFormattedText = complaint.aiFormattedText,
                photoUri = complaint.photoUri,
                location = complaint.location,
                severity = complaint.severity,
                latitude = complaint.latitude,
                longitude = complaint.longitude,
                timestamp = complaint.timestamp,
                address = complaint.address,
                category = complaint.category,
                isSynced = false
            )
            complaintDao.insertComplaint(entity)
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "An error occurred")
        }
    }

    override suspend fun refreshProjects() {
        try {
            val remoteProjects = api.getProjects()
            if (remoteProjects.isSuccessful && remoteProjects.body() != null) {
                dao.insertProjects(remoteProjects.body()!!.map { it.toProjectEntity() })
            }
        } catch (e: Exception) {
            // Error handling
        }
    }

    override fun getAllComplaints(): Flow<List<Complaint>> {
        return complaintDao.getAllComplaints().map { list ->
            list.map { entity ->
                Complaint(
                    id = entity.id.toString(),
                    userId = entity.userId,
                    projectId = entity.projectId,
                    title = entity.title,
                    description = entity.description,
                    aiFormattedText = entity.aiFormattedText,
                    photoUri = entity.photoUri,
                    location = entity.location,
                    severity = entity.severity,
                    latitude = entity.latitude,
                    longitude = entity.longitude,
                    timestamp = entity.timestamp,
                    address = entity.address,
                    category = entity.category
                )
            }
        }
    }

    override suspend fun addProject(project: Project) {
        dao.insertProjects(listOf(project.toProjectEntity()))
    }

    override suspend fun deleteProject(projectId: String) {
        dao.deleteProject(projectId)
    }

    override suspend fun updateProjectProgress(projectId: String, progress: Int) {
        val status = if (progress >= 100) ProjectStatus.COMPLETED else ProjectStatus.ONGOING
        dao.updateProjectProgress(projectId, progress, status)
    }

    override suspend fun deleteComplaint(id: String) {
        val intId = id.toIntOrNull() ?: return
        complaintDao.deleteComplaint(intId)
    }

    override fun getSavedProjects(): Flow<List<Project>> {
        return dao.getSavedProjects().map { it.map { entity -> entity.toProject() } }
    }

    override suspend fun toggleBookmark(projectId: String, isSaved: Boolean) {
        dao.updateSavedStatus(projectId, isSaved)
    }

    override fun getNotifications(): Flow<List<Notification>> {
        return notificationDao.getAllNotifications().map { it.map { entity -> entity.toNotification() } }
    }

    override suspend fun markNotificationAsRead(id: String) {
        notificationDao.markAsRead(id)
    }

    override suspend fun markAllNotificationsAsRead() {
        notificationDao.markAllAsRead()
    }

    override fun getUnreadNotificationsCount(): Flow<Int> {
        return notificationDao.getUnreadCount()
    }

    // Auth Implementation
    override suspend fun registerUser(user: User) {
        userDao.insertUser(user.toUserEntity())
    }

    override suspend fun loginUser(email: String, password: String): User? {
        return userDao.getUserByEmailAndPassword(email, password)?.toUser()
    }

    override fun getCurrentUser(): Flow<User?> {
        return userDao.getCurrentUser().map { it?.toUser() }
    }
}

fun ProjectEntity.toProject(): Project {
    return Project(
        id = id,
        name = name,
        nameKn = nameKn,
        category = category,
        progressPercent = progressPercent,
        status = status,
        budget = budget,
        spentBudget = spentBudget,
        location = location,
        contractorId = contractorId,
        startDate = startDate,
        expectedCompletion = expectedCompletion,
        description = description,
        imageUrl = imageUrl,
        beforeImages = beforeImages,
        afterImages = afterImages,
        ratings = ratings,
        latitude = latitude,
        longitude = longitude,
        isSaved = isSaved
    )
}

fun ProjectDto.toProjectEntity(): ProjectEntity {
    return ProjectEntity(
        id = id,
        name = name,
        nameKn = nameKn,
        category = category,
        progressPercent = progressPercent,
        status = status,
        budget = budget,
        spentBudget = spentBudget,
        location = location,
        contractorId = contractorId,
        startDate = startDate,
        expectedCompletion = expectedCompletion,
        description = description,
        imageUrl = imageUrl,
        beforeImages = beforeImages,
        afterImages = afterImages,
        ratings = ratings,
        latitude = latitude,
        longitude = longitude,
        isSaved = false
    )
}

fun Project.toProjectEntity(): ProjectEntity {
    return ProjectEntity(
        id = id,
        name = name,
        nameKn = nameKn,
        category = category,
        progressPercent = progressPercent,
        status = status,
        budget = budget,
        spentBudget = spentBudget,
        location = location,
        contractorId = contractorId,
        startDate = startDate,
        expectedCompletion = expectedCompletion,
        description = description,
        imageUrl = imageUrl,
        beforeImages = beforeImages,
        afterImages = afterImages,
        ratings = ratings,
        latitude = latitude,
        longitude = longitude,
        isSaved = isSaved
    )
}

fun NotificationEntity.toNotification(): Notification {
    return Notification(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        isRead = isRead,
        type = type
    )
}

fun Notification.toNotificationEntity(): NotificationEntity {
    return NotificationEntity(
        id = id,
        title = title,
        message = message,
        timestamp = timestamp,
        isRead = isRead,
        type = type
    )
}

fun UserEntity.toUser(): User {
    return User(
        userId = userId,
        name = name,
        email = email,
        password = password,
        phone = phone,
        role = role,
        preferredLanguage = preferredLanguage,
        panchayatName = panchayatName
    )
}

fun User.toUserEntity(): UserEntity {
    return UserEntity(
        userId = userId,
        name = name,
        email = email,
        password = password,
        phone = phone,
        role = role,
        preferredLanguage = preferredLanguage,
        panchayatName = panchayatName
    )
}
