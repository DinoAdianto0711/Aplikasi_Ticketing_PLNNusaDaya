package com.example.employeeservicecenterpln_nusa_daya

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.employeeservicecenterpln_nusa_daya.data.User
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ tampilkan layout splash (logo PLN ada di sini)
        setContentView(R.layout.activity_splash)
        supportActionBar?.hide()

        val imgLogo = findViewById<ImageView>(R.id.imgLogo)
        val tvApp = findViewById<TextView>(R.id.tvAppName)
        val tvSub = findViewById<TextView>(R.id.tvSub)
        val progressBar = findViewById<View?>(R.id.progressBar)

        // ✅ animasi masuk (kalau file anim ada)
        runCatching {
            val anim = AnimationUtils.loadAnimation(this, R.anim.splash_logo_in)
            imgLogo.startAnimation(anim)
            tvApp.startAnimation(anim)
            tvSub.startAnimation(anim)
        }

        val db = AppDatabase.getDatabase(this)

        lifecycleScope.launch {

            // 1) seed admin di background
            val seedJob = async(Dispatchers.IO) {
                val admin = db.userDao().getAdmin()
                if (admin == null) {
                    db.userDao().insert(
                        User(
                            nama = "Administrator",
                            username = "admin",
                            password = "admin123",
                            role = Roles.ADMIN
                        )
                    )
                }
            }

            // 2) minimal splash tampil (biar nggak kedip)
            val minSplash = async { delay(3200) } // ubah durasi kalau mau

            seedJob.await()
            minSplash.await()

            // 3) routing
            val role = withContext(Dispatchers.IO) {
                getSharedPreferences("session", MODE_PRIVATE)
                    .getString("role", null)
                    .orEmpty()
            }

            val nextIntent = if (role.isBlank()) {
                Intent(this@SplashActivity, LoginActivity::class.java)
            } else if (role == Roles.ADMIN) {
                Intent(this@SplashActivity, AdminDashboardActivity::class.java)
            } else {
                Intent(this@SplashActivity, MainActivity::class.java)
            }

            nextIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(nextIntent)
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }
}
