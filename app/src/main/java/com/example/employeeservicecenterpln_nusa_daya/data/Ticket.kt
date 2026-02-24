package com.example.employeeservicecenterpln_nusa_daya.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus

@Entity(tableName = "tickets")
data class Ticket(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val nama: String,
    val email: String,
    val lokasi: String,
    val unit: String,

    val judul: String,
    val kategori: String,
    val jenis: String,

    val deskripsi: String,
    val tanggal: String,

    val status: TicketStatus,

    val reporterId: Int,
    val assignedTechnicianId: Int?
)