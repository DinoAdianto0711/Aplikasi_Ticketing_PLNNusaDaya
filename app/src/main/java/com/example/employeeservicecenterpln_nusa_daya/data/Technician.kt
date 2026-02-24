package com.example.employeeservicecenterpln_nusa_daya.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "technicians")
data class Technician(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val specialty: String
) {

    // Ini yang bikin dropdown tampil rapi
    override fun toString(): String {
        return "$name\nSpesialis $specialty"
    }
}
