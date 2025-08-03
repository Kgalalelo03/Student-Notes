package com.example.studentnotes.data.repository

import androidx.lifecycle.LiveData
import com.example.studentnotes.data.local.NoteDao
import com.example.studentnotes.data.model.Note
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotesRepository @Inject constructor(private val noteDao: NoteDao) {
    fun getNotesByStudent(rollNo: String): LiveData<List<Note>> = noteDao.getNotesByStudent(rollNo)
    fun getAllNotes(): LiveData<List<Note>> = noteDao.getAllNotes()
    suspend fun insertNote(note: Note) = noteDao.insertNote(note)
    suspend fun updateNote(note: Note) = noteDao.updateNote(note)
    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)
    suspend fun getNoteById(noteId: Int): Note? = noteDao.getNoteById(noteId)
}
