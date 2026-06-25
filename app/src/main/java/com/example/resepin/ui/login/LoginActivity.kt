package com.example.resepin.ui.login

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.resepin.databinding.ActivityLoginBinding
import com.example.resepin.firebase.FirebaseManager
import com.example.resepin.ui.home.MainActivity
import com.example.resepin.ui.register.RegisterActivity
import com.example.resepin.util.gone
import com.example.resepin.util.toast
import com.example.resepin.util.visible
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var b: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Jika sudah login, langsung ke MainActivity
        if (FirebaseManager.isLoggedIn) {
            goToMain()
            return
        }

        b = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnLogin.setOnClickListener {
            val email    = b.etEmail.text.toString().trim()
            val password = b.etPassword.text.toString().trim()

            if (email.isBlank() || password.isBlank()) {
                toast("Email dan password wajib diisi")
                return@setOnClickListener
            }

            b.btnLogin.isEnabled = false
            b.progressBar.visible()

            lifecycleScope.launch {
                val result = FirebaseManager.login(email, password)
                b.progressBar.gone()
                b.btnLogin.isEnabled = true

                result.fold(
                    onSuccess = { goToMain() },
                    onFailure = { toast("Login gagal: ${it.message}") }
                )
            }
        }

        b.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
