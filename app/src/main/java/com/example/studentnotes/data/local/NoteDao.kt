package com.example.studentnotes.data.local

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.studentnotes.data.model.Note

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes WHERE studentRollNo = :rollNo ORDER BY id DESC")
    fun getNotesByStudent(rollNo: String): LiveData<List<Note>>

    @Query("SELECT * FROM notes ORDER BY id DESC")
    fun getAllNotes(): LiveData<List<Note>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertNote(note: Note): Long

    @Update
    fun updateNote(note: Note): Int

    @Delete
    fun deleteNote(note: Note): Int

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    fun getNoteById(noteId: Int): Note?
}
