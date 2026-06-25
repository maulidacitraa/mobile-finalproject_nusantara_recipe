package com.example.resepin.ui.register

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.resepin.databinding.ActivityRegisterBinding
import com.example.resepin.firebase.FirebaseManager
import com.example.resepin.ui.home.MainActivity
import com.example.resepin.util.gone
import com.example.resepin.util.toast
import com.example.resepin.util.visible
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var b: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnBack.setOnClickListener { finish() }

        b.btnRegister.setOnClickListener {
            val name     = b.etName.text.toString().trim()
            val email    = b.etEmail.text.toString().trim()
            val password = b.etPassword.text.toString().trim()
            val confirm  = b.etConfirmPassword.text.toString().trim()

            when {
                name.isBlank()            -> toast("Nama wajib diisi")
                email.isBlank()           -> toast("Email wajib diisi")
                password.length < 6       -> toast("Password minimal 6 karakter")
                password != confirm       -> toast("Konfirmasi password tidak cocok")
                else -> {
                    b.btnRegister.isEnabled = false
                    b.progressBar.visible()

                    lifecycleScope.launch {
                        val result = FirebaseManager.register(name, email, password)
                        b.progressBar.gone()
                        b.btnRegister.isEnabled = true

                        result.fold(
                            onSuccess = {
                                toast("Registrasi berhasil! Selamat datang 🎉")
                                startActivity(Intent(this@RegisterActivity, MainActivity::class.java)
                                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK))
                            },
                            onFailure = { toast("Registrasi gagal: ${it.message}") }
                        )
                    }
                }
            }
        }
    }
}
