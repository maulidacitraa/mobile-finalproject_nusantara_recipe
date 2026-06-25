package com.example.resepin.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.resepin.databinding.FragmentProfileBinding
import com.example.resepin.firebase.FirebaseManager
import com.example.resepin.ui.admin.AdminActivity
import com.example.resepin.ui.login.LoginActivity
import com.example.resepin.util.ViewModelFactory
import com.example.resepin.util.gone
import com.example.resepin.util.toast
import com.example.resepin.util.visible
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    var name  = ""
    var email = ""

    fun loadProfile(onDone: (name: String, email: String) -> Unit) {
        viewModelScope.launch {
            val data = FirebaseManager.getUserProfile()
            name  = data?.get("name")  as? String ?: ""
            email = data?.get("email") as? String ?: ""
            onDone(name, email)
        }
    }

    fun saveProfile(name: String, email: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val result = FirebaseManager.updateProfile(name, email)
            result.fold(
                onSuccess = { onResult(true,  "Profil berhasil disimpan ✓") },
                onFailure = { onResult(false, it.message ?: "Gagal menyimpan") }
            )
        }
    }
}

class ProfileFragment : Fragment() {

    private var _b: FragmentProfileBinding? = null
    private val b get() = _b!!

    private val vm: ProfileViewModel by viewModels {
        ViewModelFactory { ProfileViewModel() }
    }

    private var isEditing = false

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _b = FragmentProfileBinding.inflate(i, c, false)
        return b.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        loadProfile()

        b.btnEdit.setOnClickListener {
            if (!isEditing) {
                // Masuk mode edit
                isEditing = true
                b.layoutDisplay.gone()
                b.layoutEdit.visible()
                b.btnEdit.text = "Simpan"
            } else {
                // Simpan
                val name  = b.etName.text.toString().trim()
                val email = b.etEmail.text.toString().trim()

                if (name.isBlank() || email.isBlank()) {
                    requireContext().toast("Nama dan email wajib diisi")
                    return@setOnClickListener
                }

                b.btnEdit.isEnabled = false
                vm.saveProfile(name, email) { success, msg ->
                    b.btnEdit.isEnabled = true
                    requireContext().toast(msg)
                    if (success) {
                        isEditing = false
                        b.tvName.text  = name
                        b.tvEmail.text = email
                        b.layoutDisplay.visible()
                        b.layoutEdit.gone()
                        b.btnEdit.text = "Edit Profil"
                    }
                }
            }
        }

        // Tombol Admin Panel - hanya tampil jika admin
        if (FirebaseManager.isAdmin) {
            b.btnAdminPanel.visible()
            b.btnAdminPanel.setOnClickListener {
                startActivity(Intent(requireContext(), AdminActivity::class.java))
            }
        } else {
            b.btnAdminPanel.gone()
        }

        // Logout
        b.btnLogout.setOnClickListener {
            FirebaseManager.logout()
            requireContext().toast("Berhasil keluar")
            startActivity(
                Intent(requireContext(), LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    private fun loadProfile() {
        vm.loadProfile { name, email ->
            b.tvName.text  = name.ifBlank { FirebaseManager.currentUser?.email ?: "-" }
            b.tvEmail.text = email.ifBlank { FirebaseManager.currentUser?.email ?: "-" }
            b.etName.setText(name)
            b.etEmail.setText(email)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _b = null }
    companion object { const val TAG = "ProfileFragment" }
}
