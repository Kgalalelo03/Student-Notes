package com.example.studentnotes.data.remote

import com.example.studentnotes.data.model.Teacher
import retrofit2.http.GET

interface TeacherApi {
    @GET("teachers")
    suspend fun getTeachers(): List<Teacher>
}
