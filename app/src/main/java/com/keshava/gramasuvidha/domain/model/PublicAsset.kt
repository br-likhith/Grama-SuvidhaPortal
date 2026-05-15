package com.keshava.gramasuvidha.domain.model

data class PublicAsset(
    val id: String,
    val name: String,
    val nameKn: String,
    val type: String,
    val location: String,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String,
    val description: String
)
