package com.example.studentnotes.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Entity(
    tableName = "notes"
)
@Parcelize
data class Note(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val content: String,
    val photoPath: String? = null,
    val studentId: Int,
    val assignedTeacherId: Int,
    val mark: Int? = null
) : Parcelable {
    // Room will use this to check instance equality
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        
        other as Note
        
        if (id != other.id) return false
        if (title != other.title) return false
        if (content != other.content) return false
        if (photoPath != other.photoPath) return false
        if (studentId != other.studentId) return false
        if (assignedTeacherId != other.assignedTeacherId) return false
        if (mark != other.mark) return false
        
        return true
    }
    
    override fun hashCode(): Int {
        var result = id
        result = 31 * result + title.hashCode()
        result = 31 * result + content.hashCode()
        result = 31 * result + (photoPath?.hashCode() ?: 0)
        result = 31 * result + studentId
        result = 31 * result + assignedTeacherId
        result = 31 * result + (mark ?: 0)
        return result
    }
}
