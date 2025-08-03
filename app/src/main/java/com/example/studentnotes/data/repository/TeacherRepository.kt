package com.example.studentnotes.data.repository

import com.example.studentnotes.data.model.Teacher
import com.example.studentnotes.data.remote.TeacherApi
import javax.inject.Inject

class TeacherRepository @Inject constructor(private val teacherApi: TeacherApi) {
    suspend fun getTeachers(): List<Teacher> = teacherApi.getTeachers()
}
