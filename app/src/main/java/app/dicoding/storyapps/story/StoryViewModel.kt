package app.dicoding.storyapps.story

import android.app.Application
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import app.dicoding.storyapps.data.local.StoryEntity
import app.dicoding.storyapps.data.local.repository.StoryEntityRepository
import app.dicoding.storyapps.data.response.StoryListResponse
import app.dicoding.storyapps.data.response.StoryResponse
import app.dicoding.storyapps.data.retrofit.ApiConfig
import retrofit2.Call
import retrofit2.Response

class StoryViewModel(application: Application) : ViewModel() {

    var liststory: List<StoryListResponse> = listOf()

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoadingStory: LiveData<Boolean> = _isLoading

    private val _storyStatus = MutableLiveData<String>()
    val storyStatus: LiveData<String> = _storyStatus

    var isErrorStory: Boolean = false

    private val mStoryEntityRepository: StoryEntityRepository =
        StoryEntityRepository(application)

    fun getStory(token: String) {
        _isLoading.value = true
        val api = ApiConfig.getApiService().getStoryList("Bearer $token")
        api.enqueue(object : retrofit2.Callback<StoryResponse> {
            override fun onResponse(call: Call<StoryResponse>, response: Response<StoryResponse>) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    isErrorStory = false
                    val responseBody = response.body()
                    if (responseBody != null) {
                        liststory = responseBody.listStory
                    }
                    val storyEntities = convertToStoryEntities(liststory)
                    savedb(storyEntities)
                    _storyStatus.value = responseBody?.message.toString()

                } else {
                    isErrorStory = true
                    _storyStatus.value = response.message()
                }
            }

            override fun onFailure(call: Call<StoryResponse>, t: Throwable) {
                _isLoading.value = false
                isErrorStory = true
                _storyStatus.value = t.message.toString()
            }
        })
    }

    fun convertToStoryEntities(storyList: List<StoryListResponse>): List<StoryEntity> {
        val storyEntities = mutableListOf<StoryEntity>()
        for (storyListResponse in storyList) {
            val storyEntity = StoryEntity(
                id = storyListResponse.id.toString(),
                name = storyListResponse.name,
                createdAt = storyListResponse.createdAt,
                description = storyListResponse.description,
                lat = storyListResponse.lat,
                lon = storyListResponse.lon,
                photoUrl = storyListResponse.photoUrl
            )
            storyEntities.add(storyEntity)
        }
        return storyEntities
    }

    fun savedb(story: List<StoryEntity>) {
        mStoryEntityRepository.delete()
        mStoryEntityRepository.insert(story)
    }

}