package com.example.studentnotes.data.repository

import android.content.SharedPreferences
import com.example.studentnotes.data.local.StudentDao
import com.example.studentnotes.data.local.TeacherDao
import com.example.studentnotes.data.model.Student
import com.example.studentnotes.data.model.Teacher
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val studentDao: StudentDao,
    private val teacherDao: TeacherDao,
    private val prefs: SharedPreferences
) {
    companion object {
        private const val KEY_ROLE = "auth_role" // student or teacher
        private const val KEY_USERNAME = "auth_username"
    }

    suspend fun loginStudent(username: String, password: String): Student? {
        val student = studentDao.login(username, password)
        student?.let {
            prefs.edit().putString(KEY_ROLE, "student").putString(KEY_USERNAME, it.username).apply()
        }
        return student
    }

    suspend fun loginTeacher(username: String, password: String): Teacher? {
        val teacher = teacherDao.login(username, password)
        teacher?.let {
            prefs.edit().putString(KEY_ROLE, "teacher").putString(KEY_USERNAME, it.username).apply()
        }
        return teacher
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun getCurrentRole(): String? = prefs.getString(KEY_ROLE, null)
    fun getCurrentUsername(): String? = prefs.getString(KEY_USERNAME, null)
}


