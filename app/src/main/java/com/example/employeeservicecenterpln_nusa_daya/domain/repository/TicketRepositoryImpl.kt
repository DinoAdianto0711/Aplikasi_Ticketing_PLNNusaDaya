package com.example.employeeservicecenterpln_nusa_daya.data.repository

import com.example.employeeservicecenterpln_nusa_daya.data.Ticket
import com.example.employeeservicecenterpln_nusa_daya.data.TicketDao
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketModel
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus
import com.example.employeeservicecenterpln_nusa_daya.domain.repository.TicketRepository

class TicketRepositoryImpl(
    private val ticketDao: TicketDao
) : TicketRepository {

    override suspend fun insertTicket(ticket: TicketModel) {
        ticketDao.insert(
            Ticket(
                id = ticket.id,
                nama = ticket.nama,
                email = ticket.email,
                lokasi = ticket.lokasi,
                unit = ticket.unit,
                judul = ticket.judul,
                kategori = ticket.kategori,
                jenis = ticket.jenis,
                deskripsi = ticket.deskripsi,
                tanggal = ticket.tanggal,
                status = ticket.status,
                reporterId = ticket.reporterId,
                assignedTechnicianId = ticket.assignedTechnicianId
            )
        )
    }

    override suspend fun getAllTickets(): List<TicketModel> {
        return ticketDao.getAllTickets().map {
            TicketModel(
                id = it.id,
                nama = it.nama,
                email = it.email,
                lokasi = it.lokasi,
                unit = it.unit,
                judul = it.judul,
                kategori = it.kategori,
                jenis = it.jenis,
                deskripsi = it.deskripsi,
                tanggal = it.tanggal,
                status = it.status,
                reporterId = it.reporterId,
                assignedTechnicianId = it.assignedTechnicianId
            )
        }
    }

    override suspend fun updateStatus(ticketId: Int, status: TicketStatus) {
        ticketDao.updateStatus(ticketId, status)
    }
}