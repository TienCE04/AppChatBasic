package com.example.appchattest.ui.chat.model

data class Message(
    val sender: String,
    val receiver: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
) {
}