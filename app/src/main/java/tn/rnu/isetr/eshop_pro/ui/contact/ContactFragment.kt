package tn.rnu.isetr.eshop_pro.ui.contact

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import tn.rnu.isetr.eshop_pro.R

class ContactFragment : Fragment() {

    private lateinit var etName: TextInputEditText
    private lateinit var etEmail: TextInputEditText
    private lateinit var etSubject: TextInputEditText
    private lateinit var etMessage: TextInputEditText
    private lateinit var btnSend: MaterialButton
    private lateinit var progressSend: ProgressBar

    private val viewModel: ContactViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_contact, container, false)

        // Liaison des vues (inchangée)
        etName = view.findViewById(R.id.et_name)
        etEmail = view.findViewById(R.id.et_email)
        etSubject = view.findViewById(R.id.et_subject)
        etMessage = view.findViewById(R.id.et_message)
        btnSend = view.findViewById(R.id.btn_send)
        progressSend = view.findViewById(R.id.progress_send)

        // Pré-remplir nom et email si connecté
        val prefs = requireActivity().getSharedPreferences("eshop_prefs", 0)
        etName.setText(prefs.getString("user_name", ""))
        etEmail.setText(prefs.getString("user_email", ""))

        // Observateurs
        setupObservers()

        // Clique sur envoyer
        btnSend.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val subject = etSubject.text.toString().trim()
            val message = etMessage.text.toString().trim()

            viewModel.sendMessage(name, email, subject, message)
        }

        return view
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            btnSend.isEnabled = !loading
            progressSend.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_LONG).show()
                viewModel.clearToast()
            }
        }

        viewModel.shouldClearForm.observe(viewLifecycleOwner) { clear ->
            if (clear == true) {
                etSubject.text?.clear()
                etMessage.text?.clear()
                viewModel.clearFormFlag()
            }
        }
    }
}