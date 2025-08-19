package com.example.studentnotes.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.studentnotes.data.model.Student

@Dao
interface StudentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(students: List<Student>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(student: Student)

    @Query("SELECT * FROM students WHERE username = :username AND password = :password LIMIT 1")
    suspend fun login(username: String, password: String): Student?

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun findById(studentId: Int): Student?

    @Query("SELECT * FROM students WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): Student?
}


