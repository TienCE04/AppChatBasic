package com.example.appchattest.ui.users.adapter

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appchattest.R

class ViewHolderUsers(val itemView: View) : RecyclerView.ViewHolder(itemView) {
    val avt: ImageView = itemView.findViewById<ImageView>(R.id.img_avt)
    val nameUser: TextView = itemView.findViewById<TextView>(R.id.tv_name)
    val emailUser: TextView = itemView.findViewById<TextView>(R.id.tv_email)
}
