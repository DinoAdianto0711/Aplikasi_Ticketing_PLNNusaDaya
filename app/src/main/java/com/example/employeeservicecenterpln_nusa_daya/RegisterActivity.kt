package com.example.employeeservicecenterpln_nusa_daya

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.employeeservicecenterpln_nusa_daya.data.User
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        db = AppDatabase.getDatabase(this)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnRegister = findViewById<Button>(R.id.btnRegister)

        btnRegister.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (nama.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val ok = withContext(Dispatchers.IO) {
                    // OPTIONAL: kalau kamu punya fungsi cek username, pakai itu.
                    // val exists = db.userDao().getByUsername(username) != null
                    // if (exists) return@withContext false

                    db.userDao().insert(
                        User(
                            nama = nama,
                            username = username,
                            password = password,
                            role = Roles.KARYAWAN
                        )
                    )
                    true
                }

                if (ok) {
                    Toast.makeText(this@RegisterActivity, "Berhasil daftar, silakan login", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}
