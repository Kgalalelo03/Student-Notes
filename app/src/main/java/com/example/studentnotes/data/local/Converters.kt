package com.example.studentnotes.data.local

import androidx.room.TypeConverter
import com.example.studentnotes.data.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromNote(note: Note?): String? {
        if (note == null) return null
        return gson.toJson(note)
    }

    @TypeConverter
    fun toNote(noteString: String?): Note? {
        if (noteString == null) return null
        val type = object : TypeToken<Note>() {}.type
        return gson.fromJson(noteString, type)
    }
}
