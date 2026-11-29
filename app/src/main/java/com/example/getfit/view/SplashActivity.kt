package com.example.getfit.view

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.getfit.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Afficher le splash screen pendant 2 secondes
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, AccueilActivity::class.java))
            finish()
        }, 2000)
    }
}