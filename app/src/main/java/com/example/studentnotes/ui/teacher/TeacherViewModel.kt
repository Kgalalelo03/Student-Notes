package com.example.studentnotes.ui.teacher

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.util.Log
import com.example.studentnotes.data.model.Teacher
import com.example.studentnotes.data.repository.TeacherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TeacherViewModel @Inject constructor(
    private val teacherRepository: TeacherRepository
) : ViewModel() {
    private val _teachers = MutableLiveData<List<Teacher>>()
    val teachers: LiveData<List<Teacher>> = _teachers
    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun fetchTeachers() {
        viewModelScope.launch {
            try {
                Log.d("TeacherVM", "Fetching teachers…")
                _teachers.value = teacherRepository.getTeachers()
                _error.value = null
            } catch (e: Exception) {
                Log.e("TeacherVM", "Failed to fetch teachers", e)
                _error.value = "Failed to load teachers: ${e.message}"
            }
        }
    }
}
