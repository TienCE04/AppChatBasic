package com.example.appchattest.retrofit

import com.example.appchattest.retrofit.model.Message
import com.example.appchattest.ui.home.model.Profile
import com.example.appchattest.ui.users.model.InfoLogIn
import com.example.appchattest.ui.users.model.InfoSignUp
import com.example.appchattest.ui.users.model.UsersResponse
import retrofit2.Response
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiServer {
    @GET("user/getAllUsers")
    suspend fun getListUsers(@Header("authorization") token: String): UsersResponse

    @GET("user/getMyProfile")
    suspend fun getMyProfile(@Header("authorization") token: String): Profile

    @POST("auth/register")
    suspend fun registerAccount(@Body infoSignUp: InfoSignUp): Response<Message>

    @POST("auth/login")
    suspend fun loginAccount(@Body userAccount: InfoLogIn): Response<Message>

    @GET("message/getMessage")
    suspend fun getMessage(
        @Query("sender") sender: String,
        @Query("receiver") receiver: String,
        @Header("authorization") token: String
    ): MutableList<com.example.appchattest.ui.chat.model.Message>
}

//retrofit builder
object RetrofitInstance {
    private const val BASE_URL = "http://10.0.2.2:5001/api/"
    const val BASE_URL_SERVER = "http://10.0.2.2:5001"
    val api: ApiServer by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiServer::class.java)
    }
}