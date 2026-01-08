package tn.rnu.isetr.eshop_pro.ui.login

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import tn.rnu.isetr.eshop_pro.data.remote.ApiService
import tn.rnu.isetr.eshop_pro.data.remote.dto.LoginRequest
import tn.rnu.isetr.eshop_pro.data.remote.dto.LoginResponse
import tn.rnu.isetr.eshop_pro.domain.model.User

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val context: Context = application.applicationContext

    // LiveData pour observer l'état du chargement et les messages d'erreur
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _loginSuccess = MutableLiveData<User?>()
    val loginSuccess: LiveData<User?> get() = _loginSuccess

    private val _errorMessage = MutableLiveData<String>()
    val errorMessage: LiveData<String> get() = _errorMessage

    // Retrofit (initialisé une seule fois)
    private val apiService: ApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("http://10.0.2.2/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        retrofit.create(ApiService::class.java)
    }

    fun performLogin(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            _errorMessage.value = "Veuillez remplir tous les champs"
            return
        }

        _isLoading.value = true

        val loginRequest = LoginRequest(email, password)

        apiService.login(loginRequest).enqueue(object : Callback<LoginResponse> {
            override fun onResponse(call: Call<LoginResponse>, response: Response<LoginResponse>) {
                _isLoading.value = false

                if (response.isSuccessful) {
                    val result = response.body()
                    if (result?.success == true) {
                        val user = result.user
                        if (user != null) {
                            saveUserToPreferences(user)
                            _loginSuccess.value = user
                        } else {
                            _loginSuccess.value = null  // Connexion réussie mais pas d'user
                        }
                    } else {
                        _errorMessage.value = result?.message ?: "Échec de connexion"
                    }
                } else {
                    _errorMessage.value = "Erreur serveur: ${response.code()}"
                }
            }

            override fun onFailure(call: Call<LoginResponse>, t: Throwable) {
                _isLoading.value = false
                _errorMessage.value = "Erreur réseau: ${t.message}"
            }
        })
    }

    private fun saveUserToPreferences(user: User) {
        val sharedPref = context.getSharedPreferences("eshop_prefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putInt("user_id", user.id)
            putString("user_name", user.name)
            putString("user_email", user.email)
            putBoolean("is_logged_in", true)
            apply()
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun clearSuccess() {
        _loginSuccess.value = null
    }
}