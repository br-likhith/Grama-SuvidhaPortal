package com.keshava.gramasuvidha.data.remote

import com.keshava.gramasuvidha.data.remote.dto.NotificationDto
import com.keshava.gramasuvidha.data.remote.dto.ProjectDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface GramaSuvidhaApi {
    @GET("projects")
    suspend fun getProjects(): Response<List<ProjectDto>>

    @GET("project/{id}")
    suspend fun getProjectById(@Path("id") id: String): Response<ProjectDto>

    @POST("ratings")
    suspend fun submitRating(@Body rating: Any): Response<Unit>

    @POST("complaints")
    suspend fun submitComplaint(@Body complaint: Any): Response<Unit>

    @GET("notifications")
    suspend fun getNotifications(): Response<List<NotificationDto>>
}
