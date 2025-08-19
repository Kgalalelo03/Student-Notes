package com.example.studentnotes

import android.app.Application
import android.util.Log
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.studentnotes.data.local.AppDatabase
import com.example.studentnotes.data.model.Student
import com.example.studentnotes.data.model.Teacher
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class StudentNotesApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Pre-populate database with dummy users if empty
        // Use the same database instance as defined in AppDatabase.BuilderHolder
        appScope.launch {
            try {
                val database = AppDatabase.BuilderHolder.get(this@StudentNotesApp)
                if (database.studentDao().findByUsername("alice") == null) {
                    database.studentDao().insertAll(
                        listOf(
                            Student(name = "Alice Johnson", username = "alice", password = "1234"),
                            Student(name = "Bob Smith", username = "bob", password = "1234")
                        )
                    )
                }
                if (database.teacherDao().getAll().isEmpty()) {
                    database.teacherDao().insertAll(
                        listOf(
                            Teacher(id = 1, name = "Mr. Adams", subject = "Math", username = "adams", password = "1234"),
                            Teacher(id = 2, name = "Ms. Baker", subject = "Science", username = "baker", password = "1234")
                        )
                    )
                }
            } catch (t: Throwable) {
                Log.e("StudentNotesApp", "Failed to prepopulate db", t)
            }
        }
    }
}