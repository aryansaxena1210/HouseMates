package com.example.androidexample.features.user.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.androidexample.R

@SuppressLint("CustomSplashScreen")
class SplashActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
    }

    fun openLogin(@Suppress("UNUSED_PARAMETER") v: View) {
        startActivity(Intent(this, loginpage::class.java))
    }

    fun openSignup(@Suppress("UNUSED_PARAMETER") v: View) {
        startActivity(Intent(this, SignUp::class.java))
    }
}