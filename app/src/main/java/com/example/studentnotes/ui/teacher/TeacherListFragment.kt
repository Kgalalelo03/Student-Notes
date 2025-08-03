package com.example.studentnotes.ui.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.studentnotes.databinding.FragmentTeacherListBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TeacherListFragment : Fragment() {
    private var _binding: FragmentTeacherListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TeacherViewModel by viewModels()
    private var teacherAdapter: TeacherAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeacherListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.rvTeachers.layoutManager = LinearLayoutManager(requireContext())
        teacherAdapter = TeacherAdapter(emptyList())
        binding.rvTeachers.adapter = teacherAdapter

        binding.progressBar.visibility = View.VISIBLE
        binding.tvTeacherError.visibility = View.GONE
        binding.rvTeachers.visibility = View.GONE

        viewModel.teachers.observe(viewLifecycleOwner) { teachers ->
            binding.progressBar.visibility = View.GONE
            binding.rvTeachers.visibility = View.VISIBLE
            teacherAdapter?.updateTeachers(teachers)
        }
        viewModel.error.observe(viewLifecycleOwner) { error ->
            binding.progressBar.visibility = View.GONE
            binding.tvTeacherError.visibility = if (error != null) View.VISIBLE else View.GONE
            binding.tvTeacherError.text = error ?: ""
        }
        viewModel.fetchTeachers()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
