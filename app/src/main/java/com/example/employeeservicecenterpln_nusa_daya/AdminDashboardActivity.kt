package com.example.employeeservicecenterpln_nusa_daya

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class AdminDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_dashboard)

        val btnKelolaTiket = findViewById<Button>(R.id.btnKelolaTiket)
        val btnKelolaAkun = findViewById<Button>(R.id.btnKelolaUser)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // ✅ Admin lihat semua tiket
        btnKelolaTiket.setOnClickListener {
            startActivity(Intent(this, ListTiketActivity::class.java))
        }

        // ✅ Admin kelola akun karyawan
        btnKelolaAkun.setOnClickListener {
            startActivity(Intent(this, ManageUserActivity::class.java))
        }

        // ✅ Logout + Hapus Session
        btnLogout.setOnClickListener {

            val sharedPref = getSharedPreferences("session", MODE_PRIVATE)
            sharedPref.edit().clear().apply()

            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
