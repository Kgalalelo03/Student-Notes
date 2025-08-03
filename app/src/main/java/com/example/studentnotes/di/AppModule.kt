package com.example.studentnotes.di

import com.example.studentnotes.data.local.InMemoryNoteRepository
import com.example.studentnotes.data.local.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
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
}
