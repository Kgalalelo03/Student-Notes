package com.example.studentnotes.ui.teacher

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentnotes.data.model.Note
import com.example.studentnotes.data.repository.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TeacherNotesViewModel @Inject constructor(
    private val notesRepository: NotesRepository
) : ViewModel() {

    fun getNotesByTeacher(teacherId: Int): LiveData<List<Note>> = notesRepository.getNotesByTeacher(teacherId)

    fun updateNote(note: Note) = viewModelScope.launch { notesRepository.updateNote(note) }
}
