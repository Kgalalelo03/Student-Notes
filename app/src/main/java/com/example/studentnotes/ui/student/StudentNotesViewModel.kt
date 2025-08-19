package com.example.studentnotes.ui.student

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentnotes.data.model.Note
import com.example.studentnotes.data.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StudentNotesViewModel @Inject constructor(
    private val notesRepository: NotesRepository
) : ViewModel() {

    fun getNotes(studentId: Int): LiveData<List<Note>> = notesRepository.getNotesByStudent(studentId)

    fun addNote(note: Note) = viewModelScope.launch { notesRepository.insertNote(note) }
    fun updateNote(note: Note) = viewModelScope.launch { notesRepository.updateNote(note) }
    fun deleteNote(note: Note) = viewModelScope.launch { notesRepository.deleteNote(note) }
}
