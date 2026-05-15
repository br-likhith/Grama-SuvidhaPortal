package com.keshava.gramasuvidha.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.keshava.gramasuvidha.domain.model.ProjectStatus
import com.keshava.gramasuvidha.domain.model.UserRole
import com.keshava.gramasuvidha.domain.model.ComplaintSeverity

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromIntList(value: List<Int>?): String {
        return Gson().toJson(value)
    }

    @TypeConverter
    fun toIntList(value: String): List<Int> {
        val listType = object : TypeToken<List<Int>>() {}.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun toProjectStatus(value: String) = enumValueOf<ProjectStatus>(value)

    @TypeConverter
    fun fromProjectStatus(value: ProjectStatus) = value.name

    @TypeConverter
    fun toUserRole(value: String) = enumValueOf<UserRole>(value)

    @TypeConverter
    fun fromUserRole(value: UserRole) = value.name

    @TypeConverter
    fun toComplaintSeverity(value: String) = enumValueOf<ComplaintSeverity>(value)

    @TypeConverter
    fun fromComplaintSeverity(value: ComplaintSeverity) = value.name
}
