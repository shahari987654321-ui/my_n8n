package com.khuslah.admin.network

import com.khuslah.admin.model.AdminCommandRequest
import com.khuslah.admin.model.AdminCommandResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Single-endpoint Retrofit interface that posts every admin command
 * to the n8n webhook URL configured in BuildConfig.
 */
interface AdminApiService {
    @POST(".")   // The base URL already points at the webhook; POST to root
    suspend fun sendCommand(
        @Body request: AdminCommandRequest,
    ): Response<AdminCommandResponse>
}
