package com.example.studentnotes.data.repository

import androidx.lifecycle.LiveData
import com.example.studentnotes.data.local.NoteDao
import com.example.studentnotes.data.local.NoteRepository
import com.example.studentnotes.data.model.Note
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotesRepository @Inject constructor(private val noteDao: NoteDao) : NoteRepository {
    override fun getNotesByStudent(studentId: Int): LiveData<List<Note>> = noteDao.getNotesByStudent(studentId)
    override fun getNotesByTeacher(teacherId: Int): LiveData<List<Note>> = noteDao.getNotesByTeacher(teacherId)
    override fun getAllNotes(): LiveData<List<Note>> = noteDao.getAllNotes()
    override suspend fun insertNote(note: Note) { noteDao.insertNote(note) }
    override suspend fun updateNote(note: Note) { noteDao.updateNote(note) }
    override suspend fun deleteNote(note: Note) { noteDao.deleteNote(note) }
    override suspend fun getNoteById(noteId: Int): Note? = noteDao.getNoteById(noteId)
}
