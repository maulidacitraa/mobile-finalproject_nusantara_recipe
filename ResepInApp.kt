package com.example.resepin

import android.app.Application
import com.example.resepin.local.AppDatabase

class ResepInApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
}
