package com.example.employeeservicecenterpln_nusa_daya

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        db = AppDatabase.getDatabase(this)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnGuest = findViewById<Button>(R.id.btnGuest)
        val btnRegister = findViewById<TextView>(R.id.btnRegister)

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan Password harus diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val user = withContext(Dispatchers.IO) {
                    db.userDao().login(username, password)
                }

                if (user != null) {

                    val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
                    sharedPref.edit()
                        .putInt("user_id", user.id)
                        .putString("username", user.username)
                        .putString("role", user.role)
                        .apply()

                    val nextIntent = when (user.role) {
                        Roles.ADMIN -> Intent(this@LoginActivity, AdminDashboardActivity::class.java)
                        else -> Intent(this@LoginActivity, MainActivity::class.java)
                    }

                    nextIntent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(nextIntent)

                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        "Login gagal, cek username/password",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        btnGuest.setOnClickListener {
            val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
            sharedPref.edit()
                .putString("role", Roles.GUEST)
                .apply()

            val intent = Intent(this, MainActivity::class.java)
            intent.flags =
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
