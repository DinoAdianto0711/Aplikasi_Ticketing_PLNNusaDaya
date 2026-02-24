package com.example.employeeservicecenterpln_nusa_daya

import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.employeeservicecenterpln_nusa_daya.data.Technician
import com.example.employeeservicecenterpln_nusa_daya.data.Ticket
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.MaterialAutoCompleteTextView
import com.google.android.material.textview.MaterialTextView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailTiketActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private var ticketId: Int = 0
    private var currentTicket: Ticket? = null

    private lateinit var tvJudul: MaterialTextView
    private lateinit var tvInfo: MaterialTextView
    private lateinit var tvDeskripsi: MaterialTextView
    private lateinit var chipStatus: Chip

    private lateinit var spTechnician: MaterialAutoCompleteTextView
    private lateinit var btnAssign: MaterialButton
    private lateinit var btnMarkDone: MaterialButton
    private lateinit var btnClose: MaterialButton
    private lateinit var btnDelete: MaterialButton

    private var role: String = Roles.GUEST
    private var isAdmin: Boolean = false
    private var isTechnician: Boolean = false

    private var technicianList: List<Technician> = emptyList()
    private var selectedTech: Technician? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_tiket)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        db = AppDatabase.getDatabase(this)

        role = getSharedPreferences("session", MODE_PRIVATE)
            .getString("role", Roles.GUEST) ?: Roles.GUEST

        isAdmin = (role == Roles.ADMIN)
        isTechnician = (role == Roles.TEKNISI)

        ticketId = intent.getIntExtra("id", 0)
        if (ticketId == 0) {
            finish()
            return
        }

        bindViews()
        setupActions()
        loadTicket()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    private fun bindViews() {
        tvJudul = findViewById(R.id.tvJudul)
        tvInfo = findViewById(R.id.tvInfo)
        tvDeskripsi = findViewById(R.id.tvDeskripsi)
        chipStatus = findViewById(R.id.chipStatus)

        spTechnician = findViewById(R.id.spTechnician)
        btnAssign = findViewById(R.id.btnAssign)
        btnMarkDone = findViewById(R.id.btnMarkDone)
        btnClose = findViewById(R.id.btnClose)
        btnDelete = findViewById(R.id.btnDelete)
    }

    private fun setupActions() {

        // =========================
        // ENABLE / DISABLE by ROLE
        // =========================
        // Admin: semua tombol aktif
        // Teknisi: hanya mark done aktif
        // Guest/User biasa: semua nonaktif

        spTechnician.isEnabled = isAdmin
        btnAssign.isEnabled = isAdmin
        btnClose.isEnabled = isAdmin
        btnDelete.isEnabled = isAdmin

        btnMarkDone.isEnabled = (isAdmin || isTechnician)

        // paksa dropdown muncul
        spTechnician.setOnClickListener {
            if (isAdmin) spTechnician.showDropDown()
        }

        // =========================
        // ASSIGN TECHNICIAN (ADMIN)
        // =========================
        btnAssign.setOnClickListener {

            if (!isAdmin) {
                Toast.makeText(this, "Hanya admin yang bisa assign teknisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val tech = selectedTech
            val t = currentTicket

            if (t == null) {
                Toast.makeText(this, "Ticket belum loaded", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (tech == null) {
                Toast.makeText(this, "Pilih teknisi dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (t.status != TicketStatus.OPEN) {
                Toast.makeText(this, "Hanya tiket OPEN yang bisa di-assign", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                db.ticketDao().assignTechnician(t.id, tech.id)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DetailTiketActivity, "Teknisi ditugaskan", Toast.LENGTH_SHORT).show()
                    loadTicket()
                }
            }
        }

        // =========================
        // MARK DONE (TEKNISI/ADMIN)
        // =========================
        btnMarkDone.setOnClickListener {

            if (!(isAdmin || isTechnician)) {
                Toast.makeText(this, "Hanya teknisi/admin yang bisa tandai SELESAI", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val t = currentTicket
            if (t == null) {
                Toast.makeText(this, "Ticket belum loaded", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // optional rules:
            // - minimal harus OPEN
            if (t.status != TicketStatus.OPEN) {
                Toast.makeText(this, "Hanya tiket OPEN yang bisa ditandai SELESAI", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                db.ticketDao().updateStatus(t.id, TicketStatus.SELESAI)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DetailTiketActivity, "Tiket ditandai SELESAI", Toast.LENGTH_SHORT).show()
                    loadTicket()
                }
            }
        }

        // =========================
        // CLOSE TICKET (ADMIN)
        // =========================
        btnClose.setOnClickListener {

            if (!isAdmin) {
                Toast.makeText(this, "Hanya admin yang bisa tutup tiket", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val t = currentTicket
            if (t == null) {
                Toast.makeText(this, "Ticket belum loaded", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // rule umum: baru boleh close kalau sudah SELESAI
            if (t.status != TicketStatus.SELESAI) {
                Toast.makeText(this, "Tiket harus SELESAI dulu sebelum CLOSED", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch(Dispatchers.IO) {
                db.ticketDao().updateStatus(t.id, TicketStatus.CLOSED)

                withContext(Dispatchers.Main) {
                    Toast.makeText(this@DetailTiketActivity, "Tiket ditutup (CLOSED)", Toast.LENGTH_SHORT).show()
                    loadTicket()
                }
            }
        }

        // =========================
        // DELETE TICKET (ADMIN)
        // =========================
        btnDelete.setOnClickListener {

            if (!isAdmin) {
                Toast.makeText(this, "Hanya admin yang bisa hapus tiket", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val t = currentTicket
            if (t == null) {
                Toast.makeText(this, "Ticket belum loaded", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            MaterialAlertDialogBuilder(this)
                .setTitle("Hapus tiket?")
                .setMessage("Tiket akan dihapus permanen.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ ->
                    lifecycleScope.launch(Dispatchers.IO) {
                        db.ticketDao().delete(t)

                        withContext(Dispatchers.Main) {
                            Toast.makeText(this@DetailTiketActivity, "Tiket dihapus", Toast.LENGTH_SHORT).show()
                            finish()
                        }
                    }
                }
                .show()
        }
    }

    private fun loadTicket() {
        lifecycleScope.launch {
            val ticket = withContext(Dispatchers.IO) {
                db.ticketDao().getById(ticketId)
            }

            if (ticket == null) {
                finish()
                return@launch
            }

            currentTicket = ticket
            render(ticket)

            if (isAdmin) {
                loadTechniciansFor(ticket.kategori)
            }
        }
    }

    private fun loadTechniciansFor(kategori: String) {
        lifecycleScope.launch {

            val allTech = withContext(Dispatchers.IO) {
                seedTechniciansIfEmpty()
                db.technicianDao().getAll()
            }

            technicianList = allTech.filter {
                it.specialty.trim().equals(kategori.trim(), ignoreCase = true)
            }

            if (technicianList.isEmpty()) technicianList = allTech

            val adapter = ArrayAdapter(
                this@DetailTiketActivity,
                android.R.layout.simple_list_item_1,
                technicianList.map { "${it.name} (${it.specialty})" }
            )

            spTechnician.setAdapter(adapter)

            spTechnician.setOnItemClickListener { _, _, position, _ ->
                selectedTech = technicianList.getOrNull(position)
            }
        }
    }

    private suspend fun seedTechniciansIfEmpty() {
        if (db.technicianDao().count() > 0) return

        db.technicianDao().insertAll(
            listOf(
                // Aplikasi
                Technician(name = "Rizky Pratama", specialty = "Aplikasi"),
                Technician(name = "Andi Saputra", specialty = "Aplikasi"),
                Technician(name = "Nadya Lestari", specialty = "Aplikasi"),
                Technician(name = "Fajar Ramadhan", specialty = "Aplikasi"),

                // Hardware
                Technician(name = "Salsa Putri", specialty = "Hardware"),
                Technician(name = "Doni Wijaya", specialty = "Hardware"),
                Technician(name = "Bagas Mahendra", specialty = "Hardware"),

                // VPN / Jaringan
                Technician(name = "Dimas Kurniawan", specialty = "VPN"),
                Technician(name = "Rudi Hartono", specialty = "VPN"),
                Technician(name = "Nina Amelia", specialty = "Koneksi Internet"),
                Technician(name = "Agus Setiawan", specialty = "Koneksi Internet"),

                // Akun
                Technician(name = "Fajar Nugroho", specialty = "Reset Password"),
                Technician(name = "Tania Maharani", specialty = "Reset Password"),

                // Umum
                Technician(name = "Technical Support 1", specialty = "General"),
                Technician(name = "Technical Support 2", specialty = "General"),
            )
        )
    }

    private fun render(t: Ticket) {
        tvJudul.text = t.judul
        tvDeskripsi.text = t.deskripsi

        // enum -> tampilkan string
        chipStatus.text = t.status.name

        val assignee = t.assignedTechnicianId?.toString() ?: "-"

        tvInfo.text =
            "Nama: ${t.nama}\n" +
                    "Email: ${t.email}\n" +
                    "Lokasi: ${t.lokasi}\n" +
                    "Unit: ${t.unit}\n" +
                    "Kategori: ${t.kategori}\n" +
                    "Jenis: ${t.jenis}\n" +
                    "Tanggal: ${t.tanggal}\n" +
                    "Teknisi ID: $assignee"
    }
}