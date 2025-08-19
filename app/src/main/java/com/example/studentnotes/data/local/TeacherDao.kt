package com.example.studentnotes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.studentnotes.data.model.Teacher

@Dao
interface TeacherDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(teachers: List<Teacher>)

    @Query("SELECT * FROM teachers")
    suspend fun getAll(): List<Teacher>

    @Query("SELECT * FROM teachers WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): Teacher?

    @Query("SELECT * FROM teachers WHERE id = :teacherId LIMIT 1")
    suspend fun findById(teacherId: Int): Teacher?
}


