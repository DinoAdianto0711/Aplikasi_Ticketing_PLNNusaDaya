package com.example.employeeservicecenterpln_nusa_daya.data.local.util

import androidx.room.TypeConverter
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus

class Converters {

    @TypeConverter
    fun fromStatus(status: TicketStatus): String {
        return status.name
    }

    @TypeConverter
    fun toStatus(value: String): TicketStatus {
        return TicketStatus.valueOf(value)
    }
}