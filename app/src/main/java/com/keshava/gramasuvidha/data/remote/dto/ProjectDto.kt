package com.keshava.gramasuvidha.data.remote.dto

import com.keshava.gramasuvidha.domain.model.ProjectStatus

data class ProjectDto(
    val id: String,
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
    val longitude: Double = 0.0
)
