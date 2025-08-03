package com.example.studentnotes.ui.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentnotes.data.model.Note
import com.example.studentnotes.databinding.FragmentTeacherHomeBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherHomeFragment : Fragment() {
    private var _binding: FragmentTeacherHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TeacherNotesViewModel by viewModels()
    private var noteAdapter: TeacherNoteAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeacherHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeNotes()
    }

    private fun setupRecyclerView() {
        noteAdapter = TeacherNoteAdapter(emptyList()) { note ->
            showMarkDialog(note)
        }
        binding.rvTeacherNotes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = noteAdapter
        }
    }

    private fun observeNotes() {
        viewModel.getAllNotes().observe(viewLifecycleOwner) { notes ->
            noteAdapter = TeacherNoteAdapter(notes) { note ->
                showMarkDialog(note)
            }
            binding.rvTeacherNotes.adapter = noteAdapter
        }
    }

    private fun showMarkDialog(note: Note) {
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
