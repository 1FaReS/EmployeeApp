package com.company.directory.data.remote

import com.google.gson.annotations.SerializedName

data class EmployeeDto(
    @SerializedName("id") val id: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("avatarUrl") val avatarUrl: String,
    @SerializedName("jobTitle") val jobTitle: String,
    @SerializedName("department") val department: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("office") val office: String,
    @SerializedName("bio") val bio: String,
    @SerializedName("managerName") val managerName: String,
    @SerializedName("skills") val skills: List<String>
)

data class EmployeeResponse(
    @SerializedName("employees") val employees: List<EmployeeDto>
)
