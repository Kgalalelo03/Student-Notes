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
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.lifecycleScope
import com.example.studentnotes.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class TeacherHomeFragment : Fragment() {
    private var _binding: FragmentTeacherHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TeacherNotesViewModel by viewModels()
    private var noteAdapter: TeacherNoteAdapter? = null
    private var teacherId: Int = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeacherHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Check if user is logged in as teacher
        val prefs = requireContext().getSharedPreferences("student_notes_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("auth_role", null)
        if (role != "teacher") {
            findNavController().navigate(com.example.studentnotes.R.id.userSelectionFragment)
            return
        }
        
        resolveLoggedInTeacherAndObserve()
    }

    private fun setupRecyclerView() {
        noteAdapter = TeacherNoteAdapter(emptyList()) { note ->
            val action = com.example.studentnotes.R.id.action_teacherHomeFragment_to_noteDetailFragment
            val bundle = androidx.core.os.bundleOf("note" to note)
            findNavController().navigate(action, bundle)
        }
        binding.rvTeacherNotes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = noteAdapter
        }
    }

    private fun observeNotes() {
        viewModel.getNotesByTeacher(teacherId).observe(viewLifecycleOwner) { notes ->
            noteAdapter = TeacherNoteAdapter(notes) { note ->
                val action = com.example.studentnotes.R.id.action_teacherHomeFragment_to_noteDetailFragment
                val bundle = androidx.core.os.bundleOf("note" to note)
                findNavController().navigate(action, bundle)
            }
            binding.rvTeacherNotes.adapter = noteAdapter
        }
    }

    private fun resolveLoggedInTeacherAndObserve() {
        val prefs = requireContext().getSharedPreferences("student_notes_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("auth_role", null)
        val username = prefs.getString("auth_username", null)
        if (role == "teacher" && !username.isNullOrEmpty()) {
            // Query DB for the teacher's ID based on username
            lifecycleScope.launch(Dispatchers.IO) {
                val db = AppDatabase.BuilderHolder.get(requireContext())
                val teacher = db.teacherDao().login(username, "password") // Assuming default password
                val id = teacher?.id ?: teacherId
                withContext(Dispatchers.Main) {
                    teacherId = id
                    setupRecyclerView()
                    observeNotes()
                }
            }
        } else {
            setupRecyclerView()
            observeNotes()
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
