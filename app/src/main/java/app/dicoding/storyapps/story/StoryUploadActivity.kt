package app.dicoding.storyapps.story

import android.app.Activity
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import app.dicoding.storyapps.settings.AuthViewModel
import app.dicoding.storyapps.FragmentActivity
import app.dicoding.storyapps.R
import app.dicoding.storyapps.settings.SettingsPreferences
import app.dicoding.storyapps.databinding.ActivityStoryUploadBinding
import app.dicoding.storyapps.settings.lightStatusBar
import app.dicoding.storyapps.login.dataStore
import com.google.android.material.snackbar.Snackbar
import com.yalantis.ucrop.BuildConfig
import com.yalantis.ucrop.UCrop
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import id.zelory.compressor.Compressor
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream

@Suppress("NAME_SHADOWING")
class StoryUploadActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStoryUploadBinding
    private lateinit var prefen: SettingsPreferences
    private lateinit var token: String
    private var currentImageUri: Uri? = null
    private var getFileUriStory: File? = null
    private lateinit var fileimage: File
    private val timedelay: Long = 1000
    private val waktuInMillis: Long = System.currentTimeMillis()
    private val waktu: String =
        SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(waktuInMillis))
    private val viewModel: StoryUploadViewModel by lazy {
        ViewModelProvider(this)[StoryUploadViewModel::class.java]
    }

    private val launcherGallery = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            this.currentImageUri = uri
            binding.imagePreview.setImageURI(null)
            cropimage()
        } else {
            Snackbar.make(
                binding.root, getString(R.string.IMAGE_SHOW_FAILED), Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private val launcherIntentCamera = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { isSuccess ->
        if (isSuccess) {
            binding.imagePreview.setImageURI(null)
            cropimagecamera()
        } else {
            Snackbar.make(
                binding.root, getString(R.string.IMAGE_CAPTURE_FAILED), Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStoryUploadBinding.inflate(layoutInflater)
        lightStatusBar(window, true)
        setContentView(binding.root)
        prefen = SettingsPreferences.getInstance(dataStore)
        btnClick()

        val authViewModel =
            ViewModelProvider(this, StoryModelFactory(prefen))[AuthViewModel::class.java]
        authViewModel.getUserLoginToken().observe(this) {
            token = it
        }

        viewModel.isLoadinguploadStory.observe(this) {
            showLoading(it)
        }

        viewModel.uploadstorystatus.observe(this) { storyuploadstatus ->
            if (!storyuploadstatus.isNullOrEmpty() && storyuploadstatus == "Story created successfully") {
                Snackbar.make(binding.root, getString(R.string.IMAGE_UPLOAD_SUCCESS), Snackbar.LENGTH_SHORT).show()
                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(this@StoryUploadActivity, FragmentActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }, timedelay)
            } else if (viewModel.isErrorstoryupload && !storyuploadstatus.isNullOrEmpty()) {
                Snackbar.make(binding.root, storyuploadstatus, Snackbar.LENGTH_SHORT).show()
            }
        }
    }


        private fun showLoading(isLoading: Boolean) {
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun btnClick() {
        binding.apply {
            bckDetailStory.setOnClickListener {
                finish()
            }

            btnUploadImage.setOnClickListener {

                if (this@StoryUploadActivity.currentImageUri == null) {
                    Snackbar.make(
                        binding.root, getString(R.string.IMAGE_UPLOAD_EMPTY), Snackbar.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }

                val caption = binding.tvCaption.text.toString().trim()
                if (caption.isEmpty()) {
                    binding.tvCaption.error = resources.getString(R.string.CAPTION_UPLOAD_EMPTY)
                    return@setOnClickListener
                }

                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        val file = getFileUriStory as File

                        var compressedFile: File? = null
                        var compressedFileSize = file.length()
                        while (compressedFileSize > 1 * 1024 * 1024) {
                            compressedFile = withContext(Dispatchers.Default) {
                                Compressor.compress(applicationContext, file)
                            }
                            compressedFileSize = compressedFile.length()
                        }

                        fileimage = compressedFile ?: file

                    }

                    val imagecompressfile =
                        fileimage.asRequestBody("image/jpeg".toMediaTypeOrNull())
                    val image: MultipartBody.Part = MultipartBody.Part.createFormData(
                        "photo", fileimage.name, imagecompressfile
                    )
                    val caption = caption.toRequestBody("text/plain".toMediaType())
                    viewModel.uploadstory(token, image, caption)
                }
            }

            btnTakePhoto.setOnClickListener {
                startCamera()
            }
            btnChooseImage.setOnClickListener {
                startGallery()
            }
        }
    }


    private fun startGallery() {
        launcherGallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    private fun startCamera() {
        currentImageUri = createImageUri(this)
        launcherIntentCamera.launch(currentImageUri)
    }

    private fun showImage() {
        this.currentImageUri?.let {
            binding.imagePreview.setImageURI(it)
        }
    }

    private fun createtempFile(context: Context): File {
        val storageDir: File? = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        return File.createTempFile(waktu, ".jpg", storageDir)
    }

    private fun convertFile(image: Uri, context: Context): File {
        val contentResolver: ContentResolver = context.contentResolver
        val imagefile = createtempFile(context)
        val inputStream = contentResolver.openInputStream(image) as InputStream
        val outputStream: OutputStream = FileOutputStream(imagefile)
        val buf = ByteArray(1024)
        var len: Int
        while (inputStream.read(buf).also { len = it } > 0) outputStream.write(buf, 0, len)
        outputStream.close()
        inputStream.close()

        return imagefile
    }

    private fun cropimage() {
        val hasil = Uri.fromFile(File(cacheDir, "GALERY_$waktu.jpg"))
        this.currentImageUri?.let {
            UCrop.of(it, hasil).withOptions(UCrop.Options().apply {
                setCompressionFormat(Bitmap.CompressFormat.JPEG)
                setCompressionQuality(90)
            }).start(this)
        }
    }

    private fun cropimagecamera() {
        val hasil = Uri.fromFile(File(cacheDir, "CAM_$waktu.jpg"))
        currentImageUri?.let {
            UCrop.of(it, hasil)
                .withOptions(UCrop.Options().apply {
                    setCompressionFormat(Bitmap.CompressFormat.JPEG)
                    setCompressionQuality(90)
                })
                .start(this)
        }
    }

    private fun createImageUri(context: Context): Uri {
        var uri: Uri? = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "CAM_$waktu.jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/Camera/")
            }
            uri = context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )
        }
        return uri ?: getUri(this)
    }

    @Suppress("DEPRECATION")
    private fun getUri(context: Context): Uri {
        val filesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val imageFile = File(filesDir, "/Camera/$waktu.jpg")
        if (imageFile.parentFile?.exists() == false) imageFile.parentFile?.mkdir()
        return FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            imageFile
        )
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UCrop.REQUEST_CROP && resultCode == Activity.RESULT_OK) {
            val uri = data?.let { UCrop.getOutput(it) }
            currentImageUri = uri
            showImage()
            if (uri != null) {
                val myFile = convertFile(uri, this@StoryUploadActivity)
                getFileUriStory = myFile
            }
        } else if (resultCode == UCrop.RESULT_ERROR) {
            val cropError = data?.let { UCrop.getError(it) }
            Snackbar.make(binding.root, "$cropError", Snackbar.LENGTH_SHORT).show()
        } else if (resultCode == RESULT_CANCELED) {
            this.currentImageUri = null
            binding.imagePreview.setImageURI(null)
            binding.imagePreview.setImageResource(R.drawable.ic_place_holder)
        }
    }
}
