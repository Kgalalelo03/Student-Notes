package com.example.studentnotes.ui.student

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.studentnotes.data.model.Note
import com.example.studentnotes.databinding.FragmentAddNoteBinding
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import android.util.Log
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.studentnotes.data.local.AppDatabase
import com.example.studentnotes.data.model.Teacher
import com.example.studentnotes.data.repository.TeacherRepository
import com.example.studentnotes.data.remote.TeacherApi
import android.widget.ArrayAdapter
import javax.inject.Inject

@AndroidEntryPoint
class AddNoteFragment : Fragment() {
    private var _binding: FragmentAddNoteBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StudentNotesViewModel by viewModels()
    private var studentId: Int = 1 // default demo; will align with logged-in user later

    private var photoPath: String? = null
    private var imageUri: Uri? = null
    private var selectedTeacherId: Int = 1 // default to first teacher
    private var teachers: List<Teacher> = emptyList()

    @Inject
    lateinit var teacherRepository: TeacherRepository

    private lateinit var cameraLauncher: ActivityResultLauncher<Uri>
    private lateinit var galleryLauncher: ActivityResultLauncher<String>
    private lateinit var requestCameraPermission: ActivityResultLauncher<String>
    private lateinit var requestStoragePermission: ActivityResultLauncher<String>

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddNoteBinding.inflate(inflater, container, false)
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
        
        setupActivityResultLaunchers()
        binding.btnSaveNote.setOnClickListener { saveNote() }
        binding.btnAddPhoto.setOnClickListener { showImagePickerDialog() }
        // Try to resolve logged-in student's ID if available
        resolveLoggedInStudentId()
        // Load teachers for dropdown
        loadTeachersForDropdown()
    }

    private fun setupActivityResultLaunchers() {
        cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && imageUri != null) {
                photoPath = imageUri?.path
                Glide.with(this).load(imageUri).into(binding.ivPhotoPreview)
            }
        }
        galleryLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                photoPath = getPathFromUri(requireContext(), it)
                Glide.with(this).load(it).into(binding.ivPhotoPreview)
            }
        }
        requestCameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) launchCamera() else showPermissionDeniedToast(getString(com.example.studentnotes.R.string.permission_camera_rationale))
        }
        requestStoragePermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) launchGallery() else showPermissionDeniedToast(getString(com.example.studentnotes.R.string.permission_storage_rationale))
        }
    }

    private fun showImagePickerDialog() {
        val options = arrayOf(getString(com.example.studentnotes.R.string.take_photo), getString(com.example.studentnotes.R.string.choose_from_gallery))
        AlertDialog.Builder(requireContext())
            .setTitle(getString(com.example.studentnotes.R.string.add_photo))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> checkCameraPermissionAndLaunch()
                    1 -> checkStoragePermissionAndLaunch()
                }
            }.show()
    }

    private fun checkCameraPermissionAndLaunch() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> launchCamera()
            else -> requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun checkStoragePermissionAndLaunch() {
        // On Android 13+ we must request READ_MEDIA_IMAGES; on older versions READ_EXTERNAL_STORAGE
        val isTiramisuOrAbove = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU
        val permission = if (isTiramisuOrAbove) android.Manifest.permission.READ_MEDIA_IMAGES else android.Manifest.permission.READ_EXTERNAL_STORAGE
        when {
            ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED -> launchGallery()
            else -> requestStoragePermission.launch(permission)
        }
    }

    private fun launchCamera() {
        val photoFile = createImageFile() ?: return
        val authority = "${requireContext().packageName}.fileprovider"
        imageUri = FileProvider.getUriForFile(requireContext(), authority, photoFile)
        imageUri?.let { cameraLauncher.launch(it) }
    }

    private fun launchGallery() {
        galleryLauncher.launch("image/*")
    }

    private fun createImageFile(): File? {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir: File? = requireContext().getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return try {
            File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
        } catch (ex: IOException) {
            Toast.makeText(requireContext(), "${getString(com.example.studentnotes.R.string.error_generic)}: ${ex.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }

    private fun showPermissionDeniedToast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show()
    }

    private fun saveNote() {
        val title = binding.etNoteTitle.text?.toString()?.trim()
        val content = binding.etNoteContent.text?.toString()?.trim()
        if (title.isNullOrEmpty()) {
            binding.tilNoteTitle.error = getString(com.example.studentnotes.R.string.error_empty_title)
            return
        } else {
            binding.tilNoteTitle.error = null
        }
        if (content.isNullOrEmpty()) {
            binding.tilNoteContent.error = getString(com.example.studentnotes.R.string.error_empty_content)
            return
        } else {
            binding.tilNoteContent.error = null
        }
        if (teachers.isEmpty()) {
            Toast.makeText(requireContext(), "No teachers available", Toast.LENGTH_SHORT).show()
            return
        }
        
        val note = Note(
            title = title,
            content = content,
            photoPath = photoPath,
            studentId = studentId,
            assignedTeacherId = selectedTeacherId
        )
        viewModel.addNote(note)
        Toast.makeText(requireContext(), getString(com.example.studentnotes.R.string.note_saved_successfully), Toast.LENGTH_SHORT).show()
        findNavController().popBackStack()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun getPathFromUri(context: Context, uri: Uri): String? {
        return try {
            // For content URIs, try to get the actual file path
            when (uri.scheme) {
                "file" -> uri.path
                "content" -> {
                    // For content URIs, copy the file to app's private directory
                    val inputStream = context.contentResolver.openInputStream(uri)
                    val fileName = "img_${System.currentTimeMillis()}.jpg"
                    val file = File(context.filesDir, fileName)
                    
                    inputStream?.use { input ->
                        file.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    file.absolutePath
                }
                else -> uri.toString()
            }
        } catch (e: Exception) {
            // Fallback to URI string if path resolution fails
            uri.toString()
        }
    }

    private fun resolveLoggedInStudentId() {
        // Avoid additional dependencies by reading SharedPreferences directly
        val prefs = requireContext().getSharedPreferences("student_notes_prefs", android.content.Context.MODE_PRIVATE)
        val role = prefs.getString("auth_role", null)
        val username = prefs.getString("auth_username", null)
        if (role == "student" && !username.isNullOrEmpty()) {
            // Best-effort map: common demo usernames to IDs; real app would query DB asynchronously
            // Keep it simple to avoid DAO dependency here.
            when (username) {
                "alice" -> studentId = 1
                "bob" -> studentId = 2
            }
        }
    }

    private fun loadTeachersForDropdown() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                teachers = teacherRepository.getAllTeachersForDropdown()
                
                withContext(Dispatchers.Main) {
                    setupTeacherSpinner()
                }
            } catch (e: Exception) {
                Log.e("AddNoteFragment", "Failed to load teachers", e)
            }
        }
    }

    private fun setupTeacherSpinner() {
        if (teachers.isNotEmpty()) {
            val teacherNames = teachers.map { "${it.name} (${it.subject})" }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, teacherNames)
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerTeacher.adapter = adapter
            
            binding.spinnerTeacher.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    selectedTeacherId = teachers[position].id
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
        }
    }
}
