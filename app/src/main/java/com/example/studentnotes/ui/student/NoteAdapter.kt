package com.example.studentnotes.ui.student

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.studentnotes.data.model.Note
import com.example.studentnotes.databinding.ItemNoteBinding

class NoteAdapter(
    private val notes: List<Note>,
    private val onNoteClick: (Note) -> Unit
) : RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    inner class NoteViewHolder(val binding: ItemNoteBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(note: Note) {
            binding.tvNoteTitle.text = note.title
            binding.tvNoteContent.text = note.content
           /* if (note.mark != null) {
                binding.tvNoteMark.text = "Mark: ${note.mark}"
                binding.tvNoteMark.visibility = View.VISIBLE
            } else {
                binding.tvNoteMark.visibility = View.GONE
            }*/
            if (!note.photoPath.isNullOrEmpty()) {
                binding.ivNotePhoto.visibility = View.VISIBLE
                Glide.with(binding.root.context)
                    .load(note.photoPath)
                    .centerCrop()
                    .into(binding.ivNotePhoto)
            } else {
                binding.ivNotePhoto.visibility = View.GONE
            }
            binding.root.setOnClickListener { onNoteClick(note) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = ItemNoteBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        holder.bind(notes[position])
    }

    override fun getItemCount() = notes.size
}
