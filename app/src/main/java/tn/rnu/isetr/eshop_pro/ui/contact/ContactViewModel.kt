package tn.rnu.isetr.eshop_pro.ui.contact

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import tn.rnu.isetr.eshop_pro.ui.contact.ContactRequest
import tn.rnu.isetr.eshop_pro.ui.contact.ContactResponse
import tn.rnu.isetr.eshop_pro.data.remote.RetrofitClient

class ContactViewModel(application: Application) : AndroidViewModel(application) {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _toastMessage = MutableLiveData<String?>()
    val toastMessage: LiveData<String?> get() = _toastMessage

    private val _shouldClearForm = MutableLiveData<Boolean>()
    val shouldClearForm: LiveData<Boolean> get() = _shouldClearForm

    fun sendMessage(name: String, email: String, subject: String, message: String) {
        if (name.isEmpty() || email.isEmpty() || subject.isEmpty() || message.isEmpty()) {
            _toastMessage.value = "Veuillez remplir tous les champs"
            return
        }

        _isLoading.value = true

        val request = ContactRequest(name, email, subject, message)

        RetrofitClient.api.sendMessage(request).enqueue(object : Callback<ContactResponse> {
            override fun onResponse(call: Call<ContactResponse>, response: Response<ContactResponse>) {
                _isLoading.value = false

                if (response.isSuccessful && response.body()?.success == true) {
                    _toastMessage.value = response.body()?.message ?: "Message envoyé !"
                    _shouldClearForm.value = true
                } else {
                    _toastMessage.value = "Erreur d'envoi. Réessayez."
                }
            }

            override fun onFailure(call: Call<ContactResponse>, t: Throwable) {
                _isLoading.value = false
                _toastMessage.value = "Erreur réseau : ${t.message}"
            }
        })
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun clearFormFlag() {
        _shouldClearForm.value = false
    }
}