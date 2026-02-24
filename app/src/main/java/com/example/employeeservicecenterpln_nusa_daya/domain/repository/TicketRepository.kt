package com.example.employeeservicecenterpln_nusa_daya.domain.repository

import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketModel
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus

interface TicketRepository {
    suspend fun insertTicket(ticket: TicketModel)
    suspend fun getAllTickets(): List<TicketModel>
    suspend fun updateStatus(ticketId: Int, status: TicketStatus)
}