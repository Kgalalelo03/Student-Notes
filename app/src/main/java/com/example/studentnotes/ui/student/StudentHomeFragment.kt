package com.example.studentnotes.ui.student

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentnotes.databinding.FragmentStudentHomeBinding
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.lifecycleScope
import com.example.studentnotes.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class StudentHomeFragment : Fragment() {
    private var _binding: FragmentStudentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StudentNotesViewModel by viewModels()
    private var noteAdapter: NoteAdapter? = null
    private var studentId: Int = 1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Check if user is logged in as student
        val prefs = requireContext().getSharedPreferences("student_notes_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("auth_role", null)
        if (role != "student") {
            findNavController().navigate(com.example.studentnotes.R.id.userSelectionFragment)
            return
        }
        
        setupRecyclerView()
        resolveLoggedInStudentAndObserve()
        binding.fabAddNote.setOnClickListener {
            findNavController().navigate(
                com.example.studentnotes.R.id.action_studentHomeFragment_to_addNoteFragment
            )
        }
    }

    private fun setupRecyclerView() {
        noteAdapter = NoteAdapter(emptyList()) { note ->
            val action = StudentHomeFragmentDirections.actionStudentHomeFragmentToNoteDetailFragment(note)
            findNavController().navigate(action)
        }
        binding.rvNotes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = noteAdapter
        }
    }

    private fun observeNotes() {
        viewModel.getNotes(studentId).observe(viewLifecycleOwner) { notes ->
            noteAdapter = NoteAdapter(notes) { note ->
                val action = StudentHomeFragmentDirections.actionStudentHomeFragmentToNoteDetailFragment(note)
                findNavController().navigate(action)
            }
            binding.rvNotes.adapter = noteAdapter
        }
    }

    private fun resolveLoggedInStudentAndObserve() {
        val prefs = requireContext().getSharedPreferences("student_notes_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("auth_role", null)
        val username = prefs.getString("auth_username", null)
        if (role == "student" && !username.isNullOrEmpty()) {
            // Query DB for the student's ID based on username
            lifecycleScope.launch(Dispatchers.IO) {
                val db = AppDatabase.BuilderHolder.get(requireContext())
                val student = db.studentDao().findByUsername(username)
                val id = student?.id ?: studentId
                withContext(Dispatchers.Main) {
                    studentId = id
                    observeNotes()
                }
            }
        } else {
            observeNotes()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
