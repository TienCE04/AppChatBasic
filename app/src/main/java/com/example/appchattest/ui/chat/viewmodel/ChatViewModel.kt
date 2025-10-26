package com.example.appchattest.ui.chat.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.appchattest.retrofit.socket.ChatSocket
import com.example.appchattest.ui.chat.model.Message

class ChatViewModel(private val chatSocket: ChatSocket) : ViewModel() {

    private val _messages = MutableLiveData<MutableList<Message>>(mutableListOf())
    val messages: LiveData<MutableList<Message>> get() = _messages

    fun connect(receiver:String) {
        chatSocket.onConnected {
            //emit tới server rằng tôi đang online trong đoạn chat đó
        }

        chatSocket.onMessage { msg ->
            if(msg.sender==receiver || msg.receiver==receiver ){
                val update = _messages.value ?: mutableListOf()
                update.add(msg)
                _messages.postValue(update)
            }
            //trường hợp nhắn tin với chính mk thì sẽ nhận đc 2 tin nhắn :))
        }

        chatSocket.connect()
    }

    fun addMessage(message: Message) {
        _messages.value?.add(message)
    }

    fun sendMessage(receiver: String, text: String) {
        chatSocket.sendMessage(receiver, text)
        //nếu muốn cập nhật ngay mà ko đợi server trả về cần xử lý trùng
        //val selfMsg = Message(sender = "test1", receiver = receiver, text = text)
    }

    override fun onCleared() {
        super.onCleared()
        chatSocket.disconnect()
    }
}