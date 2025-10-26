package com.example.appchattest.ui.chat.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.appchattest.retrofit.socket.ChatSocket

class ChatViewModelFactory(private val chatSocket: ChatSocket) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ChatViewModel(chatSocket) as T
        }else{
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}