package com.example.employeeservicecenterpln_nusa_daya.data

import androidx.room.*
import com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus

@Dao
interface TicketDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(ticket: Ticket)

    @Query("SELECT * FROM tickets ORDER BY id DESC")
    suspend fun getAllTickets(): List<Ticket>

    @Query("""
        SELECT * FROM tickets 
        WHERE judul LIKE '%' || :query || '%' 
        OR deskripsi LIKE '%' || :query || '%'
    """)
    suspend fun searchTickets(query: String): List<Ticket>

    @Query("UPDATE tickets SET status = :status WHERE id = :ticketId")
    suspend fun updateStatus(ticketId: Int, status: com.example.employeeservicecenterpln_nusa_daya.domain.model.TicketStatus)

    @Delete
    suspend fun delete(ticket: Ticket)

    @Query("SELECT * FROM tickets WHERE id = :id")
    suspend fun getById(id: Int): Ticket?

    @Query("UPDATE tickets SET assignedTechnicianId = :techId WHERE id = :ticketId")
    suspend fun assignTechnician(ticketId: Int, techId: Int)

    @Query("SELECT COUNT(*) FROM tickets WHERE status = :status")
    suspend fun countTicketsByStatus(status: String): Int

    @Query("SELECT * FROM tickets WHERE status = :status ORDER BY id DESC")
    suspend fun getTicketsByStatus(status: String): List<Ticket>
}