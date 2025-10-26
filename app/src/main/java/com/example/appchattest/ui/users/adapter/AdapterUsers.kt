package com.example.appchattest.ui.users.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.appchattest.R
import com.example.appchattest.ui.users.model.Account

class AdapterUsers(val listUsers: List<Account>,private val onItemClick:(Account) ->Unit) : RecyclerView.Adapter<ViewHolderUsers>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolderUsers {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_user, parent, false)
        return ViewHolderUsers(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolderUsers,
        position: Int
    ) {
        val user = listUsers[position]
        holder.nameUser.text = user.fullName
        holder.emailUser.text = user.email
        holder.itemView.setOnClickListener {
            onItemClick(user)
        }
    }

    override fun getItemCount(): Int {
        return listUsers.size
    }
}