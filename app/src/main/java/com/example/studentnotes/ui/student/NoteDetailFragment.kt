package com.example.studentnotes.ui.student

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.example.studentnotes.databinding.FragmentNoteDetailBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NoteDetailFragment : Fragment() {
    private var _binding: FragmentNoteDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StudentNotesViewModel by viewModels()
    private val args: NoteDetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNoteDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        val note = args.note
        
        // Display note details
        binding.tvNoteTitle.text = note.title
        binding.tvNoteContent.text = note.content
        
        // Show photo if available
        if (!note.photoPath.isNullOrEmpty()) {
            binding.ivNotePhoto.visibility = View.VISIBLE
            Glide.with(this)
                .load(note.photoPath)
                .centerCrop()
                .into(binding.ivNotePhoto)
        } else {
            binding.ivNotePhoto.visibility = View.GONE
        }
        
        // Show mark if available
        if (note.mark != null) {
            binding.tvNoteMark.text = "Mark: ${note.mark}"
            binding.tvNoteMark.visibility = View.VISIBLE
        } else {
            binding.tvNoteMark.visibility = View.GONE
        }
        
        // Handle button clicks
        binding.btnEditNote.setOnClickListener {
            // TODO: Navigate to edit note fragment
            Toast.makeText(requireContext(), "Edit functionality coming soon", Toast.LENGTH_SHORT).show()
        }
        
        binding.btnDeleteNote.setOnClickListener {
            showDeleteConfirmationDialog(note)
        }
    }
    
    private fun showDeleteConfirmationDialog(note: com.example.studentnotes.data.model.Note) {
        AlertDialog.Builder(requireContext())
            .setTitle("Delete Note")
            .setMessage("Are you sure you want to delete this note?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteNote(note)
                Toast.makeText(requireContext(), "Note deleted", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
