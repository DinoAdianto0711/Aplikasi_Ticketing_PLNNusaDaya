package com.example.employeeservicecenterpln_nusa_daya.domain.model

data class TicketModel(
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