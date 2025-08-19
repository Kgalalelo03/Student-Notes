package com.example.studentnotes.data.local

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.studentnotes.data.model.Note

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE studentId = :studentId ORDER BY id DESC")
    fun getNotesByStudent(studentId: Int): LiveData<List<Note>>

    @Query("SELECT * FROM notes WHERE assignedTeacherId = :teacherId ORDER BY id DESC")
    fun getNotesByTeacher(teacherId: Int): LiveData<List<Note>>

    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): LiveData<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Update
    suspend fun updateNote(note: Note): Int

    @Delete
    suspend fun deleteNote(note: Note): Int

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: Int): Note?
}
