package com.keshava.gramasuvidha.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.keshava.gramasuvidha.domain.model.ProjectStatus

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameKn: String,
    val category: String,
    val progressPercent: Int,
    val status: ProjectStatus,
    val budget: String,
    val spentBudget: String,
    val location: String,
    val contractorId: String,
    val startDate: String,
    val expectedCompletion: String,
    val description: String,
    val imageUrl: String,
    val beforeImages: List<String>,
    val afterImages: List<String>,
    val ratings: List<Int> = emptyList(),
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val isSaved: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis()
)
