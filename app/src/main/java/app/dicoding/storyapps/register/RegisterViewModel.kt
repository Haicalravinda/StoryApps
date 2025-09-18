package app.dicoding.storyapps.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import app.dicoding.storyapps.data.response.RegisterResponse
import app.dicoding.storyapps.data.retrofit.ApiConfig
import retrofit2.Call
import retrofit2.Response

class RegisterViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoadingRegister: LiveData<Boolean> = _isLoading

    private val _registerStatus = MutableLiveData<String>()
    val registerStatus: LiveData<String> = _registerStatus

    var isErrorRegister: Boolean = false

    fun register(name: String, email: String, password: String) {
        _isLoading.value = true
        val api = ApiConfig.getApiService().register(name, email, password)
        api.enqueue(object : retrofit2.Callback<RegisterResponse> {
            override fun onResponse(
                call: Call<RegisterResponse>,
                response: Response<RegisterResponse>
            ) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    isErrorRegister = false
                    _registerStatus.value = "Account successfully created"
                } else {
                    isErrorRegister = true
                    when (response.code()) {
                        400 -> _registerStatus.value =
                            "Email is already taken"
                        408 -> _registerStatus.value =
                            "Your internet connection is slow, please try again"
                        500 -> _registerStatus.value =
                            "Server not found, please try again later"
                        else -> {
                            _registerStatus.value = response.message()
                        }
                    }
                }
            }

            override fun onFailure(call: Call<RegisterResponse>, t: Throwable) {
                isErrorRegister = true
                _isLoading.value = false
                _registerStatus.value = t.message.toString()
            }

        })
    }
}