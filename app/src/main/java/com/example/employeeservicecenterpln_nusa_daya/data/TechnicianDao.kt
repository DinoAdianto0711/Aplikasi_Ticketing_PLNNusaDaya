package com.example.employeeservicecenterpln_nusa_daya.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface TechnicianDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<Technician>)

    @Query("SELECT * FROM technicians ORDER BY name ASC")
    suspend fun getAll(): List<Technician>

    @Query("SELECT * FROM technicians WHERE specialty = :specialty ORDER BY name ASC")
    suspend fun getBySpecialty(specialty: String): List<Technician>

    @Query("SELECT COUNT(*) FROM technicians")
    suspend fun count(): Int
}
