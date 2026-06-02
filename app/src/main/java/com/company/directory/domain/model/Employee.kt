package com.company.directory.domain.model

data class Employee(
    val id: String,
    val fullName: String,
    val avatarUrl: String,
    val jobTitle: String,
    val department: String,
    val email: String,
    val phone: String,
    val office: String,
    val bio: String,
    val managerName: String,
    val skills: List<String>,
    val isFavorite: Boolean = false
)
