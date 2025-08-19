package com.example.studentnotes.data.local

import androidx.lifecycle.LiveData
import com.example.studentnotes.data.model.Note

/**
 * Repository interface for managing Note data operations.
 */
interface NoteRepository {
    fun getNotesByStudent(studentId: Int): LiveData<List<Note>>
    fun getNotesByTeacher(teacherId: Int): LiveData<List<Note>>
    fun getAllNotes(): LiveData<List<Note>>
    suspend fun insertNote(note: Note)
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun getNoteById(noteId: Int): Note?
}
