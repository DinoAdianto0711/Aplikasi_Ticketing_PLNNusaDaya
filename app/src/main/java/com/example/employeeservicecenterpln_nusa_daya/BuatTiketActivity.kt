package com.example.employeeservicecenterpln_nusa_daya

import android.os.Bundle
import android.util.TypedValue
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.employeeservicecenterpln_nusa_daya.data.local.AppDatabase
import com.example.employeeservicecenterpln_nusa_daya.data.repository.TicketRepositoryImpl
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketModel
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BuatTiketActivity : AppCompatActivity() {

    private lateinit var repository: TicketRepositoryImpl

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buat_tiket)

        // ====== FIX tombol X di toolbar ======
        val toolbar = findViewById<MaterialToolbar>(R.id.topAppBarCreate)
        toolbar.setNavigationOnClickListener { finish() }

        // samakan back HP dengan tombol X
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = finish()
        })

        val db = AppDatabase.getDatabase(this)
        repository = TicketRepositoryImpl(db.ticketDao())

        // ====== Views ======
        val actKategori = findViewById<AutoCompleteTextView>(R.id.actKategori)
        val actJenis = findViewById<AutoCompleteTextView>(R.id.actJenis)
        val actLokasi = findViewById<AutoCompleteTextView>(R.id.actLokasi)

        val etNama = findViewById<TextInputEditText>(R.id.etNama)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)
        val etDeskripsi = findViewById<TextInputEditText>(R.id.etDeskripsi)
        val btnSubmit = findViewById<MaterialButton>(R.id.btnSubmit)

        // ====== FIX tampilan biar nggak "dempet" (tanpa ubah XML) ======
        applyNiceSpacing(actKategori)
        applyNiceSpacing(actJenis)
        applyNiceSpacing(actLokasi)
        applyNiceSpacing(etNama)
        applyNiceSpacing(etEmail)
        applyNiceSpacing(etDeskripsi, isMultiline = true)

        // ====== DROPDOWN DATA ======
        val kategoriList = listOf(
            "Hardware",
            "Aplikasi",
            "VPN",
            "Koneksi Internet",
            "Reset Password"
        )

        val jenisList = listOf(
            "Tidak Bisa Login",
            "Aplikasi Error",
            "Lambat",
            "Tidak Terkoneksi",
            "Lainnya"
        )

        val lokasiList = listOf(
            "Kantor Pusat",
            "UP3 Jakarta",
            "UP3 Bandung",
            "UP3 Surabaya",
            "UP3 Medan"
        )

        actKategori.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, kategoriList))
        actJenis.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, jenisList))
        actLokasi.setAdapter(ArrayAdapter(this, android.R.layout.simple_list_item_1, lokasiList))

        // biar dropdown selalu muncul ketika field diklik
        actKategori.setOnClickListener { actKategori.showDropDown() }
        actJenis.setOnClickListener { actJenis.showDropDown() }
        actLokasi.setOnClickListener { actLokasi.showDropDown() }

        // ====== SUBMIT ======
        btnSubmit.setOnClickListener {

            val kategori = actKategori.text.toString().trim()
            val jenisRaw = actJenis.text.toString().trim() // optional
            val lokasi = actLokasi.text.toString().trim()
            val nama = etNama.text?.toString()?.trim().orEmpty()
            val email = etEmail.text?.toString()?.trim().orEmpty()
            val deskripsi = etDeskripsi.text?.toString()?.trim().orEmpty()

            if (kategori.isEmpty() || lokasi.isEmpty() || nama.isEmpty() || email.isEmpty() || deskripsi.isEmpty()) {
                Toast.makeText(this, "Field bertanda * wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val jenis = if (jenisRaw.isBlank()) "(Tanpa Jenis)" else jenisRaw

            val tanggal = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())

            val ticket = TicketModel(
                nama = nama,
                email = email,
                lokasi = lokasi,
                unit = lokasi,
                judul = "$kategori - $jenis",
                kategori = kategori,
                jenis = jenisRaw, // simpan apa adanya (boleh kosong kalau memang optional)
                deskripsi = deskripsi,
                tanggal = tanggal,
                status = TicketStatus.OPEN,
                reporterId = 1,
                assignedTechnicianId = null
            )

            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    repository.insertTicket(ticket)
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@BuatTiketActivity, "Tiket berhasil dibuat", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@BuatTiketActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    // ====== Helper biar padding/minHeight lebih enak dilihat ======
    private fun applyNiceSpacing(view: android.view.View, isMultiline: Boolean = false) {
        val horizontal = dp(14)
        val vertical = if (isMultiline) dp(14) else dp(12)

        view.setPadding(horizontal, vertical, horizontal, vertical)
        view.minimumHeight = dp(56)

        // optional: kecilin kemungkinan teks "nabrak" hint
        if (view is AutoCompleteTextView) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        }
        if (view is TextInputEditText) {
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
}