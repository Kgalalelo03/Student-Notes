package com.example.studentnotes.ui.teacher

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.studentnotes.data.model.Teacher
import com.example.studentnotes.databinding.ItemTeacherBinding

class TeacherAdapter(private var teachers: List<Teacher>) : RecyclerView.Adapter<TeacherAdapter.TeacherViewHolder>() {
    inner class TeacherViewHolder(val binding: ItemTeacherBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(teacher: Teacher) {
            binding.tvTeacherName.text = teacher.name
            binding.tvTeacherSubject.text = teacher.subject
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeacherViewHolder {
        val binding = ItemTeacherBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TeacherViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TeacherViewHolder, position: Int) {
        holder.bind(teachers[position])
    }

    override fun getItemCount() = teachers.size

    fun updateTeachers(newTeachers: List<Teacher>) {
        this.teachers = newTeachers
        notifyDataSetChanged()
    }
}
