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
    private var nextId = 1
    private val notesLiveData = MutableLiveData<List<Note>>()

    init {
        updateLiveData()
    }

    override fun getNotesByStudent(rollNo: String): LiveData<List<Note>> {
        return MutableLiveData(notes.filter { it.studentRollNo == rollNo })
    }

    override fun getAllNotes(): LiveData<List<Note>> {
        return notesLiveData
    }

    override suspend fun insertNote(note: Note) {
        val newNote = note.copy(id = nextId++)
        notes.add(newNote)
        updateLiveData()
    }

    override suspend fun updateNote(note: Note) {
        val index = notes.indexOfFirst { it.id == note.id }
        if (index >= 0) {
            notes[index] = note
            updateLiveData()
        }
    }

    override suspend fun deleteNote(note: Note) {
        if (notes.remove(note)) {
            updateLiveData()
        }
    }

    override suspend fun getNoteById(noteId: Int): Note? {
        return notes.find { it.id == noteId }
    }

    private fun updateLiveData() {
        notesLiveData.postValue(notes.toList())
    }
}
