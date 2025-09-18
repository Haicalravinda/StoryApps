package app.dicoding.storyapps.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import app.dicoding.storyapps.data.response.LoginResponse
import app.dicoding.storyapps.data.retrofit.ApiConfig
import retrofit2.Call
import retrofit2.Response

class LoginViewModel : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoadingLogin: LiveData<Boolean> = _isLoading

    private val _loginStatus = MutableLiveData<String>()
    val loginStatus: LiveData<String> = _loginStatus

    var isErrorLogin: Boolean = false

    private val _login = MutableLiveData<LoginResponse>()
    val login: LiveData<LoginResponse> = _login


    fun login(email: String, password: String) {
        _isLoading.value = true
        val api = ApiConfig.getApiService().login(email, password)
        api.enqueue(object : retrofit2.Callback<LoginResponse> {
            override fun onResponse(
                call: Call<LoginResponse>,
                response: Response<LoginResponse>
            ) {
                val responseBody = response.body()
                _isLoading.value = false
                if (response.isSuccessful) {
                    isErrorLogin = false
                    _login.value = responseBody!!
                    _loginStatus.value = "Welcome ${_login.value!!.loginResult.name}, To Story Apps"
                } else {
                    isErrorLogin = true
                    when (response.code()) {
                        401 -> _loginStatus.value = "Unauthorized"
                        500 -> _loginStatus.value = "Server not found. Please try again later."
                        else -> {
                            _loginStatus.value = response.message()
                        }
                    }
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                isErrorLogin = true
                _isLoading.value = false
                _loginStatus.value = t.message.toString()
            }

        })
    }
}