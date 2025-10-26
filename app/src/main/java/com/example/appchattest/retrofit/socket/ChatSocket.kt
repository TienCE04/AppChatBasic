package com.example.appchattest.retrofit.socket

import android.util.Log
import com.example.appchattest.retrofit.RetrofitInstance
import com.example.appchattest.ui.chat.model.Message
import com.example.appchattest.ui.login.NickName
import io.socket.client.IO
import org.json.JSONObject
import io.socket.client.Socket

class ChatSocket(private val token: String) {
    private var socket: Socket? = null
    private var onMessageReceived: ((Message) -> Unit)? = null
    private var onConnected: (() -> Unit)? = null

    fun connect() {
        try {
            val options = IO.Options().apply {
                forceNew = true
                reconnection = true
                auth = mapOf("token" to token)
                reconnectionAttempts = 5
                reconnectionDelay = 1000
            }

            socket = IO.socket(RetrofitInstance.BASE_URL_SERVER, options)

            socket?.on(Socket.EVENT_CONNECT) {
                Log.d("ChatSocket", "Connected to server")
                onConnected?.invoke()
            }

            socket?.on("receive_message") { args ->
                val data = args[0] as JSONObject
                val msg = Message(
                    sender = data.optString("sender", "unknown"),
                    receiver = data.optString("receiver"),
                    text = data.optString("text")
                )

                onMessageReceived?.invoke(msg)

            }

            //mất kết nối từ server
            socket?.on(Socket.EVENT_DISCONNECT) {
                Log.d("ChatSocket", "Disconnected from server")
            }

            //lỗi socket từ client
            socket?.on(Socket.EVENT_CONNECT_ERROR) { args ->
                Log.d("ChatSocket", "Connect error: ${args.firstOrNull()}")
            }

            socket?.connect()

        } catch (e: Exception) {
            Log.e("ChatSocket", "Error: ${e.message}")
        }
    }

    fun sendMessage(receive: String, text: String) {
        if (socket?.connected() == true) {
            socket?.emit("send_message", receive, text)
            Log.d("ChatSocket", "Sent: $text-> $receive")
        } else {
            Log.d("ChatSocket", "Socket not connected!")
        }
    }

    fun onMessage(listener: (Message) -> Unit) {
        onMessageReceived = listener
    }

    fun onConnected(listener: () -> Unit) {
        onConnected = listener
    }

    fun disconnect() {
        socket?.disconnect()
        socket = null
    }
}