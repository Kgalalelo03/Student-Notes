package com.example.studentnotes.di

import android.content.Context
import android.content.SharedPreferences
import com.example.studentnotes.data.local.InMemoryNoteRepository
import com.example.studentnotes.data.local.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {
    @Binds
    @Singleton
    abstract fun bindNoteRepository(
        inMemoryNoteRepository: InMemoryNoteRepository
    ): NoteRepository

    companion object {
        @Provides
        @Singleton
        fun provideSharedPreferences(@ApplicationContext appContext: Context): SharedPreferences =
            appContext.getSharedPreferences("student_notes_prefs", Context.MODE_PRIVATE)
    }
}
