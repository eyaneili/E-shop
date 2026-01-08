package tn.rnu.isetr.eshop_pro.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tn.rnu.isetr.eshop_pro.domain.model.BasicResponse
import tn.rnu.isetr.eshop_pro.data.remote.RetrofitClient
import tn.rnu.isetr.eshop_pro.data.remote.dto.ProfileResponse
import tn.rnu.isetr.eshop_pro.data.remote.dto.UpdateProfileRequest

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _fullName = MutableLiveData<String>()
    val fullName: LiveData<String> get() = _fullName

    private val _email = MutableLiveData<String>()
    val email: LiveData<String> get() = _email

    private val _phone = MutableLiveData<String>()
    val phone: LiveData<String> get() = _phone

    private val _address = MutableLiveData<String>()
    val address: LiveData<String> get() = _address

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> get() = _toastMessage

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> get() = _isLoading

    fun loadProfile(userId: Int) {
        if (userId == 0) {
            _toastMessage.value = "Utilisateur non connecté"
            return
        }

        _isLoading.value = true

        val request = mapOf("user_id" to userId)

        RetrofitClient.api.getProfile(request).enqueue(object : Callback<ProfileResponse> {
            override fun onResponse(call: Call<ProfileResponse>, response: Response<ProfileResponse>) {
                _isLoading.value = false

                if (response.isSuccessful && response.body()?.success == true) {
                    val user = response.body()!!.user
                    val name = "${user?.firstname ?: ""} ${user?.lastname ?: ""}".trim()

                    _fullName.value = name
                    _email.value = user?.email ?: ""
                    _phone.value = user?.phone ?: ""
                    _address.value = user?.address ?: ""
                } else {
                    _toastMessage.value = "Erreur de chargement du profil"
                }
            }

            override fun onFailure(call: Call<ProfileResponse>, t: Throwable) {
                _isLoading.value = false
                _toastMessage.value = "Erreur réseau: ${t.message}"
            }
        })
    }

    fun saveProfile(userId: Int, fullNameInput: String, phoneInput: String, addressInput: String) {
        val nameParts = fullNameInput.trim().split(" ", limit = 2)
        val firstname = nameParts.getOrNull(0) ?: ""
        val lastname = nameParts.getOrNull(1) ?: ""

        if (firstname.isEmpty() || lastname.isEmpty()) {
            _toastMessage.value = "Veuillez entrer un nom complet"
            return
        }

        val currentEmail = _email.value ?: ""

        val request = UpdateProfileRequest(
            user_id = userId,
            firstname = firstname,
            lastname = lastname,
            email = currentEmail,
            phone = phoneInput,
            address = addressInput
        )

        _isLoading.value = true

        RetrofitClient.api.updateProfile(request).enqueue(object : Callback<BasicResponse> {
            override fun onResponse(call: Call<BasicResponse>, response: Response<BasicResponse>) {
                _isLoading.value = false

                if (response.isSuccessful && response.body()?.success == true) {
                    _toastMessage.value = "Profil mis à jour !"
                    // Met à jour l'affichage du nom après sauvegarde
                    _fullName.value = fullNameInput.trim()
                } else {
                    _toastMessage.value = "Erreur de mise à jour"
                }
            }

            override fun onFailure(call: Call<BasicResponse>, t: Throwable) {
                _isLoading.value = false
                _toastMessage.value = "Erreur réseau: ${t.message}"
            }
        })
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}