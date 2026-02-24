package com.example.employeeservicecenterpln_nusa_daya

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.employeeservicecenterpln_nusa_daya.data.Ticket
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip

class TicketAdapter(
    private var tickets: List<Ticket>,
    private val onClick: (Ticket) -> Unit,
    private val onDelete: (Ticket) -> Unit
) : RecyclerView.Adapter<TicketAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvJudul: TextView = itemView.findViewById(R.id.tvJudul)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggal)
        val chipStatus: Chip = itemView.findViewById(R.id.chipStatus)

        // ✅ FIX: btnDelete di XML kamu adalah MaterialButton, BUKAN ImageView
        val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ticket, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = tickets.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val ticket = tickets[position]

        holder.tvJudul.text = ticket.judul
        holder.tvKategori.text = ticket.kategori
        holder.tvTanggal.text = ticket.tanggal

        // Kalau status kamu Enum -> pakai .name
        // Kalau status kamu String -> ganti jadi holder.chipStatus.text = ticket.status
        holder.chipStatus.text = ticket.status.name

        // Klik card -> buka detail
        holder.itemView.setOnClickListener { onClick(ticket) }

        // Klik icon delete (MaterialButton iconButton) -> hapus
        holder.btnDelete.setOnClickListener { onDelete(ticket) }
    }

    fun updateData(newTickets: List<Ticket>) {
        tickets = newTickets
        notifyDataSetChanged()
    }
}