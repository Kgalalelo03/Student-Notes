package com.example.studentnotes.data.remote

import com.example.studentnotes.data.model.Teacher
import retrofit2.http.GET

// Maps ReqRes users to Teacher model with basic fields
data class ReqResListResponse<T>(
    val page: Int?,
    val per_page: Int?,
    val total: Int?,
    val total_pages: Int?,
    val data: List<T>
)

data class ReqResUser(
    val id: Int,
    val email: String,
    val first_name: String,
    val last_name: String,
    val avatar: String?
)

interface TeacherApi {
    @GET("api/users?page=1")
    suspend fun getUsers(): ReqResListResponse<ReqResUser>
}
