package com.example.employeeservicecenterpln_nusa_daya.domain.usecase

import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketModel
import com.example.employeeservicecenterpln_nusa_daya.domain.repository.TicketRepository

class GetAllTicketsUseCase(
    private val repository: TicketRepository
) {

    suspend operator fun invoke(): List<TicketModel> {
        return repository.getAllTickets()
    }
}