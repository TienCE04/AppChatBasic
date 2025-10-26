package com.example.appchattest.ui.chat.adapter

import androidx.recyclerview.widget.RecyclerView
import com.example.appchattest.databinding.ItemTextRightBinding
import com.example.appchattest.ui.chat.model.Message

class ViewHolderTextRight(private val binding: ItemTextRightBinding) :
    RecyclerView.ViewHolder(binding.root) {

    fun bind(message: Message) {
        binding.tvTextSend.text = message.text

        val displayMetrics = binding.root.context.resources.displayMetrics
        val maxWidth = (displayMetrics.widthPixels * 0.66).toInt()
        binding.tvTextSend.maxWidth = maxWidth
    }
}
