package app.dicoding.storyapps.splashscreen

import android.annotation.SuppressLint
import app.dicoding.storyapps.FragmentActivity
import app.dicoding.storyapps.R
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import app.dicoding.storyapps.settings.AuthViewModel
import app.dicoding.storyapps.settings.SettingsPreferences
import app.dicoding.storyapps.databinding.ActivitySplashScreenBinding
import app.dicoding.storyapps.settings.lightStatusBar
import app.dicoding.storyapps.login.dataStore
import app.dicoding.storyapps.welcome.WelcomeActivity

@SuppressLint("CustomSplashScreen")
class SplashScreenActivity : AppCompatActivity() {
    private var timedelay = 2000L
    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        lightStatusBar(window, true)
        setContentView(binding.root)
        binding.logoapp.setImageResource(R.drawable.image_logo)

        val prefen = SettingsPreferences.getInstance(dataStore)
        val authViewModel =
            ViewModelProvider(this, SplashScreenModelFactory(prefen))[AuthViewModel::class.java]

        authViewModel.getUserLoginSession().observe(this) { isLoggedIn ->
            if (isLoggedIn) {
                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(this@SplashScreenActivity, FragmentActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }, timedelay)
            } else {
                Handler(Looper.getMainLooper()).postDelayed({
                    val intent = Intent(this@SplashScreenActivity, WelcomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }, timedelay)
            }
        }
    }
}