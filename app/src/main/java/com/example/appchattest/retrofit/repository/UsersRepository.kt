package com.example.appchattest.retrofit.repository

import com.example.appchattest.retrofit.ApiServer
import com.example.appchattest.ui.chat.model.Message
import com.example.appchattest.ui.users.model.UsersResponse

class UsersRepository(private val api: ApiServer) {
    suspend fun getAllUsers(token: String): UsersResponse {
        return api.getListUsers("Bearer $token")
    }

    suspend fun getMessage(sender: String, receiver: String, token: String): MutableList<Message> {
        return api
            .getMessage(sender, receiver, "Bearer $token")
    }

}