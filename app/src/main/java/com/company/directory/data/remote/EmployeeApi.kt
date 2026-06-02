package com.company.directory.data.remote

import retrofit2.http.GET

interface EmployeeApi {
    @GET("api/v1/employees")
    suspend fun getEmployees(): EmployeeResponse
}
