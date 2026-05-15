package com.keshava.gramasuvidha.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.keshava.gramasuvidha.data.local.entity.ProjectEntity
import com.keshava.gramasuvidha.domain.model.ProjectStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects")
    fun getAllProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :projectId")
    fun getProjectById(projectId: String): Flow<ProjectEntity?>

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun getProjectsCount(): Int

    @Query("SELECT * FROM projects WHERE id = :projectId")
    suspend fun getProjectByIdDirect(projectId: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProjects(projects: List<ProjectEntity>)

    @Query("SELECT * FROM projects WHERE name LIKE '%' || :searchQuery || '%' OR nameKn LIKE '%' || :searchQuery || '%'")
    fun searchProjects(searchQuery: String): Flow<List<ProjectEntity>>

    @Query("DELETE FROM projects WHERE id = :projectId")
    suspend fun deleteProject(projectId: String)

    @Query("UPDATE projects SET progressPercent = :progress, status = :status WHERE id = :projectId")
    suspend fun updateProjectProgress(projectId: String, progress: Int, status: ProjectStatus)

    @Query("SELECT * FROM projects WHERE isSaved = 1")
    fun getSavedProjects(): Flow<List<ProjectEntity>>

    @Query("UPDATE projects SET isSaved = :isSaved WHERE id = :projectId")
    suspend fun updateSavedStatus(projectId: String, isSaved: Boolean)
}
