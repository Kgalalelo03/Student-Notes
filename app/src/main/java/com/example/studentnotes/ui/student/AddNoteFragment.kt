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

@AndroidEntryPoint
class AddNoteFragment : Fragment() {
    private var _binding: FragmentAddNoteBinding? = null
    private val binding get() = _binding!!
    private val viewModel: StudentNotesViewModel by viewModels()
    private val studentRollNo = "12345" // TODO: Replace with actual roll no logic

    private var photoPath: String? = null
    private var imageUri: Uri? = null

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
        setupActivityResultLaunchers()
        binding.btnSaveNote.setOnClickListener { saveNote() }
        binding.btnAddPhoto.setOnClickListener { showImagePickerDialog() }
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
          //  if (granted) launchCamera() else showPermissionDeniedToast(getString(com.example.studentnotes.R.string.permission_camera_rationale))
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
       /* when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> launchCamera()
            else -> requestCameraPermission.launch(Manifest.permission.CAMERA)
        }*/
    }

    private fun checkStoragePermissionAndLaunch() {
        when {
            ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED -> launchGallery()
            else -> requestStoragePermission.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

  /*  private fun launchCamera() {
        val photoFile = createImageFile() ?: return
        imageUri = FileProvider.getUriForFile(
            requireContext(), "${BuildConfig.APPLICATION_ID}.fileprovider", photoFile
        )
        cameraLauncher.launch(imageUri)
    }*/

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
        val note = Note(
            title = title,
            content = content,
            photoPath = photoPath,
            studentRollNo = studentRollNo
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
        // For simplicity, just use uri.toString(); for production, handle file copy if needed
        return uri.toString()
    }
}
