package com.example.studentnotes.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "teachers",
    indices = [
        Index(value = ["id"], unique = true),
        Index(value = ["username"], unique = true)
    ]
)
data class Teacher(
    @PrimaryKey(autoGenerate = true) val localId: Int = 0,
    val id: Int = 0,
    val name: String,
    val subject: String,
    val username: String = name.lowercase().replace(" ", ""),
    val password: String = "password"
)
