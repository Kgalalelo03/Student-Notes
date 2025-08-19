package com.example.studentnotes.data.local

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.studentnotes.data.model.Note
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Temporary in-memory implementation of NoteRepository for testing purposes.
 * This will be replaced with Room implementation later.
 */
@Singleton
class InMemoryNoteRepository @Inject constructor() : NoteRepository {
    private val notes = mutableListOf<Note>()

    override fun getNotesByStudent(studentId: Int): LiveData<List<Note>> {
        return MutableLiveData(notes.filter { it.studentId == studentId })
    }

    override fun getNotesByTeacher(teacherId: Int): LiveData<List<Note>> {
        return MutableLiveData(notes.filter { it.assignedTeacherId == teacherId })
    }

    override fun getAllNotes(): LiveData<List<Note>> {
        return MutableLiveData(notes.toList())
    }

    override suspend fun insertNote(note: Note) {
        notes.add(note)
    }

    override suspend fun updateNote(note: Note) {
        val index = notes.indexOfFirst { it.id == note.id }
        if (index != -1) {
            notes[index] = note
        }
    }

    override suspend fun deleteNote(note: Note) {
        notes.removeAll { it.id == note.id }
    }

    override suspend fun getNoteById(noteId: Int): Note? {
        return notes.find { it.id == noteId }
    }
}
