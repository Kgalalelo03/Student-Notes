package com.example.studentnotes.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentnotes.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UserLoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _loginSuccess = MutableLiveData<Boolean>()
    val loginSuccess: LiveData<Boolean> = _loginSuccess
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loginStudent(username: String, password: String) {
        viewModelScope.launch {
            val user = authRepository.loginStudent(username, password)
            if (user != null) {
                _loginSuccess.value = true
                _errorMessage.value = null
            } else {
                _loginSuccess.value = false
                _errorMessage.value = "Invalid credentials"
            }
        }
    }

    fun loginTeacher(username: String, password: String) {
        viewModelScope.launch {
            val user = authRepository.loginTeacher(username, password)
            if (user != null) {
                _loginSuccess.value = true
                _errorMessage.value = null
            } else {
                _loginSuccess.value = false
                _errorMessage.value = "Invalid credentials"
            }
        }
    }
}


