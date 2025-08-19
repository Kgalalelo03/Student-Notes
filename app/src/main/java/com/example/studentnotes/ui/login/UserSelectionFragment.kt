package com.example.studentnotes.ui.login

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.studentnotes.databinding.FragmentUserSelectionBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.example.studentnotes.data.repository.TeacherRepository

@AndroidEntryPoint
class gUserSelectionFragment : Fragment() {
    private var _binding: FragmentUserSelectionBinding? = null
    private val binding get() = _binding!!

    @Inject lateinit var teacherRepository: TeacherRepository

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Prefetch teachers to DB; repository handles dedupe via unique indices and upsert behavior
        lifecycleScope.launch {
            try {
                teacherRepository.getTeachers() // will fetch remote and insert, combining with local
            } catch (_: Exception) { /* ignore UI impact */ }
        }

        binding.btnStudent.setOnClickListener {
            findNavController().navigate(
                com.example.studentnotes.R.id.action_userSelectionFragment_to_studentLoginFragment
            )
        }
        binding.btnTeacher.setOnClickListener {
            findNavController().navigate(
                com.example.studentnotes.R.id.action_userSelectionFragment_to_teacherLoginFragment
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
