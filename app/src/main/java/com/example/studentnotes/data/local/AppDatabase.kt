package com.example.studentnotes.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.studentnotes.data.model.Note
import com.example.studentnotes.data.model.Student
import com.example.studentnotes.data.model.Teacher

@Database(
    entities = [Note::class, Student::class, Teacher::class],
    version = 4, // Incremented version for indices and schema changes
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun studentDao(): StudentDao
    abstract fun teacherDao(): TeacherDao

    object BuilderHolder {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: android.content.Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "student_notes_db"
                )
                    .fallbackToDestructiveMigration() // This will recreate the database if schema changes
                    .build().also { instance = it }
            }
        }
    }
}