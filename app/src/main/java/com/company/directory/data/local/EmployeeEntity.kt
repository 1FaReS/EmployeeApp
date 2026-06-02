package com.company.directory.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "full_name") val fullName: String,
    @ColumnInfo(name = "avatar_url") val avatarUrl: String,
    @ColumnInfo(name = "job_title") val jobTitle: String,
    val department: String,
    val email: String,
    val phone: String,
    val office: String,
    val bio: String,
    @ColumnInfo(name = "manager_name") val managerName: String,
    val skills: String,
    @ColumnInfo(name = "is_favorite", defaultValue = "0") val isFavorite: Boolean = false
)
