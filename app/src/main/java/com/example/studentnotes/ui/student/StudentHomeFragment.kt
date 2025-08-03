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

@AndroidEntryPoint
class StudentHomeFragment : Fragment() {
    private var _binding: FragmentStudentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StudentNotesViewModel by viewModels()
    private var noteAdapter: NoteAdapter? = null
    private val studentRollNo = "12345" // TODO: Replace with actual roll no logic

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStudentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeNotes()
        binding.fabAddNote.setOnClickListener {
            findNavController().navigate(
                com.example.studentnotes.R.id.action_studentHomeFragment_to_addNoteFragment
            )
        }
        binding.btnViewTeachers.setOnClickListener {
            findNavController().navigate(
                com.example.studentnotes.R.id.action_studentHomeFragment_to_teacherListFragment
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
        viewModel.getNotes(studentRollNo).observe(viewLifecycleOwner) { notes ->
            noteAdapter = NoteAdapter(notes) { note ->
                val action = StudentHomeFragmentDirections.actionStudentHomeFragmentToNoteDetailFragment(note)
                findNavController().navigate(action)
            }
            binding.rvNotes.adapter = noteAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
