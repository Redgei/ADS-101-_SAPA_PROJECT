package com.example.sapa

import android.content.Intent
import android.os.Bundle
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var sapaText: TextView
    private lateinit var logoImage: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        // Initialize views
        sapaText = findViewById(R.id.sapa_text)
        logoImage = findViewById(R.id.logo_image)

        // Load animations
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        val waveTranslate = AnimationUtils.loadAnimation(this, R.anim.translate_wave)
        val scaleUp = AnimationUtils.loadAnimation(this, R.anim.scale_up)

        // Start the fade-in animation for both the logo and text
        logoImage.visibility = ImageView.VISIBLE
        sapaText.visibility = TextView.VISIBLE
        logoImage.startAnimation(fadeIn)
        sapaText.startAnimation(fadeIn)

        // Set listeners to chain the animations for smooth transition
        fadeIn.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                // Once fade-in ends, start the translate animation (wave effect)
                logoImage.startAnimation(waveTranslate)
                sapaText.startAnimation(waveTranslate)
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })

        // Set another listener for the wave translate animation to scale the logo and text
        waveTranslate.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                // After translation ends, start scaling the logo and text
                logoImage.startAnimation(scaleUp)
                sapaText.startAnimation(scaleUp)
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })

        // Set another listener for the scale-up animation to navigate to LoginActivity
        scaleUp.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation?) {}

            override fun onAnimationEnd(animation: Animation?) {
                // After scaling, navigate to LoginActivity
                navigateToLogin()
            }

            override fun onAnimationRepeat(animation: Animation?) {}
        })
    }

    // Function to navigate to LoginActivity
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish() // Close the OnboardingActivity
    }
}
