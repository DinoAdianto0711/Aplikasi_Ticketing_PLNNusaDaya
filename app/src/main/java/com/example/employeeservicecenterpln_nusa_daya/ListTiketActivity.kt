package com.example.employeeservicecenterpln_nusa_daya

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.employeeservicecenterpln_nusa_daya.data.Ticket
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ListTiketActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var recyclerView: RecyclerView
    private lateinit var spinnerStatus: AutoCompleteTextView
    private lateinit var fabAdd: ExtendedFloatingActionButton

    private lateinit var adapter: TicketAdapter

    private var allTickets: List<Ticket> = emptyList()
    private var selectedFilter: String = "Semua"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_tiket)

        db = AppDatabase.getDatabase(this)

        recyclerView = findViewById(R.id.recyclerView)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        fabAdd = findViewById(R.id.fabAdd)

        setupRecycler()
        setupFilter()
        setupFab()

        loadAllTickets()
    }

    private fun setupRecycler() {
        recyclerView.layoutManager = LinearLayoutManager(this)

        adapter = TicketAdapter(
            tickets = emptyList(),
            onClick = { ticket ->
                val intent = Intent(this, DetailTiketActivity::class.java)
                intent.putExtra("id", ticket.id)
                startActivity(intent)
            },
            onDelete = { ticket ->
                // ✅ jangan langsung hapus, tampilkan warning dulu
                showDeleteConfirm(ticket)
            }
        )

        recyclerView.adapter = adapter
    }

    private fun setupFilter() {
        val items = listOf("Semua", "OPEN", "SELESAI", "CLOSED")

        val ddAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            items
        )
        spinnerStatus.setAdapter(ddAdapter)
        spinnerStatus.setText("Semua", false)

        spinnerStatus.setOnClickListener { spinnerStatus.showDropDown() }

        spinnerStatus.setOnItemClickListener { _, _, position, _ ->
            selectedFilter = items[position]
            applyFilter()
        }
    }

    private fun setupFab() {
        fabAdd.setOnClickListener {
            startActivity(Intent(this, BuatTiketActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        loadAllTickets()
    }

    private fun loadAllTickets() {
        lifecycleScope.launch {
            val tickets = withContext(Dispatchers.IO) {
                db.ticketDao().getAllTickets()
            }
            allTickets = tickets
            applyFilter()
        }
    }

    private fun applyFilter() {
        val filtered = when (selectedFilter) {
            "Semua" -> allTickets
            else -> allTickets.filter { it.status.name.equals(selectedFilter, ignoreCase = true) }
        }
        adapter.updateData(filtered)
    }

    // ✅ CONFIRM DIALOG HAPUS
    private fun showDeleteConfirm(ticket: Ticket) {
        AlertDialog.Builder(this)
            .setTitle("Hapus tiket?")
            .setMessage(
                "Kamu yakin ingin menghapus tiket ini?\n\n" +
                        "Judul: ${ticket.judul}\n" +
                        "Kategori: ${ticket.kategori}\n\n" +
                        "Tindakan ini tidak bisa dibatalkan."
            )
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .setPositiveButton("Hapus") { dialog, _ ->
                dialog.dismiss()
                deleteTicket(ticket)
            }
            .show()
    }

    private fun deleteTicket(ticket: Ticket) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                db.ticketDao().delete(ticket)
            }
            Toast.makeText(this@ListTiketActivity, "Tiket dihapus", Toast.LENGTH_SHORT).show()
            loadAllTickets()
        }
    }
}