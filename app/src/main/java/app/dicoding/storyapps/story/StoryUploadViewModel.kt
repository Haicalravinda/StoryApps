package app.dicoding.storyapps.story

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import app.dicoding.storyapps.data.response.StoryUploadResponse
import app.dicoding.storyapps.data.retrofit.ApiConfig
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class StoryUploadViewModel : ViewModel() {

    private val _uploadstorystatus = MutableLiveData<String>()
    val uploadstorystatus: LiveData<String> = _uploadstorystatus

    private val _isLoadinguploadStory = MutableLiveData<Boolean>()
    val isLoadinguploadStory: LiveData<Boolean> = _isLoadinguploadStory

    var isErrorstoryupload: Boolean = false

    fun uploadstory(token: String, photo: MultipartBody.Part, caption: RequestBody) {
        _isLoadinguploadStory.value = true
        val service = ApiConfig.getApiService().uploadStory(
            "Bearer $token", photo, caption
        )
        service.enqueue(object : Callback<StoryUploadResponse> {
            override fun onResponse(
                call: Call<StoryUploadResponse>,
                response: Response<StoryUploadResponse>
            ) {
                _isLoadinguploadStory.value = false
                if (response.isSuccessful) {
                    isErrorstoryupload = false
                    val responseBody = response.body()
                    if (responseBody != null && !responseBody.error) {
                        _uploadstorystatus.value = responseBody.message
                    }
                } else {
                    isErrorstoryupload = true
                    _uploadstorystatus.value = response.message()

                }
            }

            override fun onFailure(call: Call<StoryUploadResponse>, t: Throwable) {
                _isLoadinguploadStory.value = false
                isErrorstoryupload = true
                _uploadstorystatus.value = t.message
            }
        })
    }
}