package tn.rnu.isetr.eshop_pro.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import tn.rnu.isetr.eshop_pro.ui.profile.ProfileViewModel
import tn.rnu.isetr.eshop_pro.R
import tn.rnu.isetr.eshop_pro.ui.login.LoginActivity

class ProfileFragment : Fragment() {

    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView
    private lateinit var etProfileName: TextInputEditText
    private lateinit var etProfilePhone: TextInputEditText
    private lateinit var etProfileAddress: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnLogout: MaterialButton

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // Initialisation des vues (exactement comme avant)
        tvProfileName = view.findViewById(R.id.tv_profile_name)
        tvProfileEmail = view.findViewById(R.id.tv_profile_email)
        etProfileName = view.findViewById(R.id.et_profile_name)
        etProfilePhone = view.findViewById(R.id.et_profile_phone)
        etProfileAddress = view.findViewById(R.id.et_profile_address)
        btnSave = view.findViewById(R.id.btn_save_profile)
        btnLogout = view.findViewById(R.id.btn_logout)

        val prefs = requireActivity().getSharedPreferences("eshop_prefs", 0)
        val userId = prefs.getInt("user_id", 0)

        // Chargement du profil
        viewModel.loadProfile(userId)

        // Observers
        setupObservers()

        // Bouton sauvegarder
        btnSave.setOnClickListener {
            val fullName = etProfileName.text.toString().trim()
            val phone = etProfilePhone.text.toString().trim()
            val address = etProfileAddress.text.toString().trim()

            viewModel.saveProfile(userId, fullName, phone, address)
        }

        // Bouton déconnexion (inchangé)
        btnLogout.setOnClickListener {
            prefs.edit().clear().apply()
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            requireActivity().finish()
        }

        return view
    }

    private fun setupObservers() {
        viewModel.fullName.observe(viewLifecycleOwner) { name ->
            tvProfileName.text = name
            etProfileName.setText(name)
        }

        viewModel.email.observe(viewLifecycleOwner) { email ->
            tvProfileEmail.text = email
        }

        viewModel.phone.observe(viewLifecycleOwner) { phone ->
            etProfilePhone.setText(phone)
        }

        viewModel.address.observe(viewLifecycleOwner) { address ->
            etProfileAddress.setText(address)
        }

        viewModel.toastMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                viewModel.clearToast()
            }
        }

        // Optionnel : désactiver le bouton pendant le chargement
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            btnSave.isEnabled = !loading
        }
    }
}