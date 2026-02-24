package com.example.employeeservicecenterpln_nusa_daya

import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.employeeservicecenterpln_nusa_daya.data.User
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ManageUserActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var topAppBar: MaterialToolbar
    private lateinit var recyclerView: RecyclerView
    private lateinit var emptyLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_user)

        db = AppDatabase.getDatabase(this)

        topAppBar = findViewById(R.id.topAppBarUser)
        recyclerView = findViewById(R.id.recyclerViewUser)
        emptyLayout = findViewById(R.id.layoutEmptyUser)

        setupToolbar()

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadUsers()
    }

    private fun setupToolbar() {
        topAppBar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    override fun onResume() {
        super.onResume()
        loadUsers()
    }

    private fun loadUsers() {
        lifecycleScope.launch {
            val users = withContext(Dispatchers.IO) {
                db.userDao().getAllUsers()
            }

            if (users.isEmpty()) {
                emptyLayout.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                emptyLayout.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
            }

            recyclerView.adapter = UserAdapter(
                users.toMutableList(),
                onDelete = { user -> showDeleteDialog(user) }
            )
        }
    }

    private fun showDeleteDialog(user: User) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus user?")
            .setMessage("User \"${user.username}\" akan dihapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        db.userDao().deleteUser(user.id)
                    }
                    Toast.makeText(this@ManageUserActivity, "User berhasil dihapus", Toast.LENGTH_SHORT).show()
                    loadUsers()
                }
            }
            .show()
    }
}
