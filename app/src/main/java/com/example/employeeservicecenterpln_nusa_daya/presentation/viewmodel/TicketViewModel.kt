package com.example.employeeservicecenterpln_nusa_daya.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketModel
import com.example.employeeservicecenterpln_nusa_daya.domain.usecase.GetAllTicketsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TicketViewModel(
    private val getAllTicketsUseCase: GetAllTicketsUseCase
) : ViewModel() {

    private val _tickets = MutableStateFlow<List<TicketModel>>(emptyList())
    val tickets: StateFlow<List<TicketModel>> = _tickets

    fun loadTickets() {
        viewModelScope.launch {
            _tickets.value = getAllTicketsUseCase()
        }
    }
}