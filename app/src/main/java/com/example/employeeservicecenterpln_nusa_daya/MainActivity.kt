package com.example.employeeservicecenterpln_nusa_daya

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var tvOpen: TextView
    private lateinit var tvClose: TextView
    private lateinit var tvRole: TextView

    private var role: String = Roles.GUEST
    private var isAdmin: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        role = getSharedPreferences("session", MODE_PRIVATE)
            .getString("role", null) ?: ""

        if (role.isBlank()) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        isAdmin = (role == Roles.ADMIN)

        setContentView(R.layout.activity_main)

        // ✅ Animasi masuk dashboard (fade + slide up)
        findViewById<android.view.View>(android.R.id.content).startAnimation(
            AnimationUtils.loadAnimation(this, R.anim.slide_in_up)
        )

        db = AppDatabase.getDatabase(this)

        val topAppBar = findViewById<MaterialToolbar>(R.id.topAppBar)
        tvOpen = findViewById(R.id.tvOpenCount)
        tvClose = findViewById(R.id.tvCloseCount)
        tvRole = findViewById(R.id.tvRole)

        val btnCreate = findViewById<MaterialButton>(R.id.btnCreateTicket)
        val btnCheck = findViewById<MaterialButton>(R.id.btnCheckStatus)

        tvRole.text = "Role: $role"

        // ✅ Hide menu Manage User kalau bukan admin
        topAppBar.menu.findItem(R.id.action_manage_user)?.isVisible = isAdmin

        // ✅ Safety: buat admin default kalau belum ada

        btnCreate.setOnClickListener {
            startActivity(Intent(this, BuatTiketActivity::class.java))
        }

        btnCheck.setOnClickListener {
            startActivity(Intent(this, ListTiketActivity::class.java))
        }

        topAppBar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_manage_user -> {
                    if (isAdmin) {
                        startActivity(Intent(this, ManageUserActivity::class.java))
                    } else {
                        Toast.makeText(this, "Akses ditolak", Toast.LENGTH_SHORT).show()
                    }
                    true
                }

                R.id.action_logout -> {
                    logout()
                    true
                }

                else -> false
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadDashboardData()
    }

    private fun loadDashboardData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val openCount = db.ticketDao().countTicketsByStatus(TicketStatus.OPEN)
            val closeCount = db.ticketDao().countTicketsByStatus(TicketStatus.SELESAI)

            withContext(Dispatchers.Main) {
                tvOpen.text = openCount.toString()
                tvClose.text = closeCount.toString()
            }
        }
    }

    private fun logout() {
        getSharedPreferences("session", MODE_PRIVATE)
            .edit()
            .clear()
            .apply()

        Toast.makeText(this, "Logout berhasil", Toast.LENGTH_SHORT).show()

        // ✅ Animasi keluar (fade out)
        val root = findViewById<android.view.View>(android.R.id.content)
        root.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_out))

        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)

        // biar fade out kebaca
        overridePendingTransition(0, R.anim.fade_out)
        finish()
    }
}
