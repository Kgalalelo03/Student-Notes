package com.example.studentnotes.data.repository

import android.util.Log
import com.example.studentnotes.data.model.Teacher
import com.example.studentnotes.data.local.TeacherDao
import com.example.studentnotes.data.remote.ReqResUser
import com.example.studentnotes.data.remote.TeacherApi
import javax.inject.Inject

class TeacherRepository @Inject constructor(
    private val teacherApi: TeacherApi,
    private val teacherDao: TeacherDao
) {
    suspend fun getTeachers(): List<Teacher> {
        // Always get local teachers first
        val local = try { 
            teacherDao.getAll() 
        } catch (t: Throwable) { 
            emptyList() 
        }
        
        // Try to fetch remote teachers and store them in database
        val remote = try {
            Log.d("TeacherRepo", "Fetching teachers from ReqRes …")
            val response = teacherApi.getUsers()
            val mapped = response.data.map(::mapUserToTeacher)
            Log.d("TeacherRepo", "Fetched ${mapped.size} remote teachers")
            
            // Store remote teachers in database (REPLACE ensures no duplicates)
            teacherDao.insertAll(mapped)
            mapped
        } catch (e: Exception) {
            Log.w("TeacherRepo", "Failed to fetch remote teachers: ${e.message}")
            emptyList()
        }
        
        // Combine local and remote teachers
        val combined = buildList {
            addAll(local)
            addAll(remote)
        }
        
        Log.d("TeacherRepo", "Returning ${combined.size} teachers (local=${local.size}, remote=${remote.size})")
        return combined
    }

    suspend fun getAllTeachersForDropdown(): List<Teacher> {
        return try {
            teacherDao.getAll()
        } catch (e: Exception) {
            Log.w("TeacherRepo", "Failed to get teachers for dropdown: ${e.message}")
            emptyList()
        }
    }

    suspend fun getTeacherById(teacherId: Int): Teacher? {
        return try {
            teacherDao.findById(teacherId)
        } catch (e: Exception) {
            Log.w("TeacherRepo", "Failed to get teacher by ID: ${e.message}")
            null
        }
    }

    private fun mapUserToTeacher(user: ReqResUser): Teacher {
        val fullName = listOfNotNull(user.first_name, user.last_name).joinToString(" ").trim()
        val subject = user.email.substringBefore("@").replaceFirstChar { it.uppercase() }
        val username = user.email.substringBefore("@").lowercase()
        return Teacher(
            id = user.id,
            name = fullName.ifBlank { user.email },
            subject = subject.ifBlank { "General" },
            username = username,
            password = "password"
        )
    }
}
