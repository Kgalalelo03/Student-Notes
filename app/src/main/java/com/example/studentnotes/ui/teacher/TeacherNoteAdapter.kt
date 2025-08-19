package com.example.studentnotes.ui.teacher

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.studentnotes.data.model.Note
import com.example.studentnotes.databinding.ItemNoteTeacherBinding

class TeacherNoteAdapter(
    private val notes: List<Note>,
    private val onMarkClick: (Note) -> Unit
) : RecyclerView.Adapter<TeacherNoteAdapter.TeacherNoteViewHolder>() {

    inner class TeacherNoteViewHolder(val binding: ItemNoteTeacherBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: Note) {
            binding.tvNoteTitle.text = note.title
            binding.tvNoteContent.text = note.content
            binding.tvStudentRollNo.text = "Student ID: ${note.studentId}"
            if (note.mark != null) {
                binding.tvNoteMark.text = "Mark: ${note.mark}"
                binding.tvNoteMark.visibility = View.VISIBLE
                binding.btnMarkNote.text = "Edit Mark"
            } else {
                binding.tvNoteMark.visibility = View.GONE
                binding.btnMarkNote.text = "Mark"
            }
            if (!note.photoPath.isNullOrEmpty()) {
                binding.ivNotePhoto.visibility = View.VISIBLE
                Glide.with(binding.root.context)
                    .load(note.photoPath)
                    .centerCrop()
                    .error(android.R.drawable.ic_menu_camera)
                    .placeholder(android.R.drawable.ic_menu_camera)
                    .into(binding.ivNotePhoto)
            } else {
                binding.ivNotePhoto.visibility = View.GONE
            }
            binding.btnMarkNote.setOnClickListener { onMarkClick(note) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TeacherNoteViewHolder {
        val binding = ItemNoteTeacherBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TeacherNoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TeacherNoteViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    override fun getItemCount() = notes.size
}
