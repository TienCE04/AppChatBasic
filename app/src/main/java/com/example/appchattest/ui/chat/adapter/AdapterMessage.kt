package com.example.appchattest.ui.chat.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.appchattest.databinding.ItemTextLeftBinding
import com.example.appchattest.databinding.ItemTextRightBinding
import com.example.appchattest.ui.chat.model.Message

class AdapterMessage(
    private val currentUser: String,
    private val messages: MutableList<Message>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val TYPE_LEFT = 0
    private val TYPE_RIGHT = 1

    override fun getItemViewType(position: Int): Int {
        return if (messages[position].sender != currentUser) TYPE_LEFT else TYPE_RIGHT
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ) =
        if (viewType == TYPE_RIGHT) {
            ViewHolderTextRight(
                ItemTextRightBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        } else {
            ViewHolderTextLeft(
                ItemTextLeftBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }


    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val msg = messages[position]
        when (holder) {
            is ViewHolderTextRight -> holder.bind(msg)
            is ViewHolderTextLeft -> holder.bind(msg)
        }
    }

    override fun getItemCount(): Int {
        return messages.size
    }

    fun addMessage(message: Message) {
        messages.add(message)
        notifyItemInserted(messages.size - 1)
    }
}