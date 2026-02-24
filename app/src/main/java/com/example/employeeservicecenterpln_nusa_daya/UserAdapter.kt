package com.example.employeeservicecenterpln_nusa_daya

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.employeeservicecenterpln_nusa_daya.data.User
import com.google.android.material.button.MaterialButton

class UserAdapter(
    private val list: MutableList<User>,
    private val onDelete: (User) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    inner class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tvNamaUser)
        val tvUsername: TextView = view.findViewById(R.id.tvUsernameUser)
        val tvRole: TextView = view.findViewById(R.id.tvRoleUser)
        val btnDelete: MaterialButton = view.findViewById(R.id.btnDeleteUser)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = list[position]

        holder.tvNama.text = user.nama
        holder.tvUsername.text = user.username
        holder.tvRole.text = user.role

        holder.btnDelete.setOnClickListener {
            onDelete(user)
        }
    }
}
