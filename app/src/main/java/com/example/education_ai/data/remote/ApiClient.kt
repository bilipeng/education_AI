package com.example.education_ai.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

object ApiClient {

    private const val DEFAULT_BASE_URL = "http://10.0.2.2:8000"

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    var baseUrl: String = DEFAULT_BASE_URL
    var authToken: String = ""

    @Serializable
    data class AuthResponse(
        val access_token: String,
        val token_type: String = "",
        val user: UserInfo? = null,
    )

    @Serializable
    data class UserInfo(
        val id: Long,
        val username: String,
        val nickname: String = "",
        val grade: String = "",
        val avatar_url: String = "",
        val is_vip: Boolean = false,
    )

    suspend fun register(
        username: String,
        password: String,
        nickname: String = "",
        grade: String = "",
    ): AuthResponse = withContext(Dispatchers.IO) {
        val body = """{"username":"$username","password":"$password","nickname":"$nickname","grade":"$grade"}"""
        post("$baseUrl/api/auth/register", body)
    }

    suspend fun login(username: String, password: String): AuthResponse = withContext(Dispatchers.IO) {
        val body = """{"username":"$username","password":"$password"}"""
        post("$baseUrl/api/auth/login", body)
    }

    suspend fun getMe(): UserInfo = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$baseUrl/api/auth/me")
            .addHeader("Authorization", "Bearer $authToken")
            .get()
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("空响应")

        if (!response.isSuccessful) {
            throw Exception("请求失败 (${response.code}): $responseBody")
        }

        json.decodeFromString(UserInfo.serializer(), responseBody)
    }

    private fun post(url: String, body: String): AuthResponse {
        val request = Request.Builder()
            .url(url)
            .addHeader("Content-Type", "application/json")
            .post(body.toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(request).execute()
        val responseBody = response.body?.string() ?: throw Exception("空响应")

        if (!response.isSuccessful) {
            throw Exception("请求失败 (${response.code}): $responseBody")
        }

        return json.decodeFromString(AuthResponse.serializer(), responseBody)
    }
}
