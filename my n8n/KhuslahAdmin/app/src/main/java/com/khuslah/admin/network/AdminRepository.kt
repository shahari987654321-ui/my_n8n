package com.khuslah.admin.network

import com.khuslah.admin.model.AdminCommandRequest
import com.khuslah.admin.model.AdminCommandResponse
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository layer that wraps the Retrofit service.
 * Returns a sealed [ApiResult] so the ViewModel never touches raw HTTP types.
 */
@Singleton
class AdminRepository @Inject constructor(
    private val api: AdminApiService,
) {
    suspend fun sendCommand(request: AdminCommandRequest): ApiResult<AdminCommandResponse> {
        return try {
            val response = api.sendCommand(request)
            if (response.isSuccessful && response.body() != null) {
                ApiResult.Success(response.body()!!)
            } else {
                ApiResult.Error("HTTP ${response.code()}: ${response.message()}")
            }
        } catch (e: Exception) {
            ApiResult.Error(e.localizedMessage ?: "Unknown network error")
        }
    }
}

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String) : ApiResult<Nothing>()
    object Loading : ApiResult<Nothing>()
}
