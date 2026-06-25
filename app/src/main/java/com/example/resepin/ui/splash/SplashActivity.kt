package com.example.resepin.ui.splash

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.example.resepin.R
import com.example.resepin.databinding.ActivitySplashBinding
import com.example.resepin.firebase.FirebaseManager
import com.example.resepin.ui.home.MainActivity
import com.example.resepin.ui.login.LoginActivity

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var b: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(b.root)

        // Animasi
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up)
        b.ivLogo.startAnimation(fadeIn)
        b.tvAppName.startAnimation(slideUp)
        b.tvTagline.startAnimation(slideUp)

        // Setelah 2.5 detik cek status login
        Handler(Looper.getMainLooper()).postDelayed({
            if (FirebaseManager.isLoggedIn) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
            finish()
        }, 2500)
    }
}