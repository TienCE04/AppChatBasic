package com.example.appchattest.ui.chat.adapter

import androidx.recyclerview.widget.RecyclerView
import com.example.appchattest.databinding.ItemTextLeftBinding
import com.example.appchattest.ui.chat.model.Message

class ViewHolderTextLeft(private val binding: ItemTextLeftBinding) :
    RecyclerView.ViewHolder(binding.root) {
    fun bind(message: Message) {
        binding.tvTextReceive.text = message.text

        val displayMetrics = binding.root.context.resources.displayMetrics
        val maxWidth = (displayMetrics.widthPixels * 0.66).toInt()
        binding.tvTextReceive.maxWidth = maxWidth
    }
}