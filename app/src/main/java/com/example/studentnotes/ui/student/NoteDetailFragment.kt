package com.example.studentnotes.ui.student

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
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

        val prefs = requireContext().getSharedPreferences("student_notes_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("auth_role", null)

        val note = args.note

        // Display note details
        binding.tvNoteTitle.text = note.title
        binding.tvNoteContent.text = note.content

        if (!note.photoPath.isNullOrEmpty()) {
            binding.ivNotePhoto.visibility = View.VISIBLE
            Glide.with(this)
                .load(note.photoPath)
                .centerCrop()
                .error(android.R.drawable.ic_menu_camera)
                .placeholder(android.R.drawable.ic_menu_camera)
                .into(binding.ivNotePhoto)
        } else {
            binding.ivNotePhoto.visibility = View.GONE
        }

        if (note.mark != null) {
            binding.tvNoteMark.text = "Mark: ${note.mark}"
            binding.tvNoteMark.visibility = View.VISIBLE
        } else {
            binding.tvNoteMark.visibility = View.GONE
        }

        // Student actions visible only to students
        if (role == "student") {
            binding.layoutStudentActions.visibility = View.VISIBLE
            binding.btnEditNote.setOnClickListener {
                Toast.makeText(requireContext(), "Edit functionality coming soon", Toast.LENGTH_SHORT).show()
            }
            binding.btnDeleteNote.setOnClickListener {
                showDeleteConfirmationDialog(note)
            }
            binding.btnMarkNote.visibility = View.GONE
        } else if (role == "teacher") {
            // Teacher can mark from detail screen
            binding.layoutStudentActions.visibility = View.GONE
            binding.btnMarkNote.visibility = View.VISIBLE
            binding.btnMarkNote.setOnClickListener {
                showMarkDialog(note)
            }
        } else {
            // Not logged in; redirect
            findNavController().navigate(com.example.studentnotes.R.id.userSelectionFragment)
            return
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

    private fun showMarkDialog(note: com.example.studentnotes.data.model.Note) {
        val editText = EditText(requireContext())
        editText.hint = "Enter mark"
        if (note.mark != null) editText.setText(note.mark.toString())
        AlertDialog.Builder(requireContext())
            .setTitle("Mark Note")
            .setView(editText)
            .setPositiveButton("Save") { _, _ ->
                val markStr = editText.text.toString()
                val mark = markStr.toIntOrNull()
                if (mark != null) {
                    val updatedNote = note.copy(mark = mark)
                    viewModel.updateNote(updatedNote)
                    Toast.makeText(requireContext(), "Mark saved", Toast.LENGTH_SHORT).show()
                    findNavController().popBackStack()
                } else {
                    Toast.makeText(requireContext(), "Invalid mark", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
