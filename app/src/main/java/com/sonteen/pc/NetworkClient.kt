package com.sonteen.pc

import com.google.gson.Gson
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

data class AuthRequest(val key: String, val device_id: String)
data class AuthResponse(
    val success: Boolean,
    val valid: Boolean,
    val message: String,
    val expires_at: String?,
    val device_count: Int?,
    val device_limit: Int?
)

object NetworkClient {
    private val client = OkHttpClient()
    private val gson = Gson()
    private const val API_URL = "https://sonteen-auth.davekungch19.workers.dev/auth/verify"

    fun verifyKey(key: String, deviceId: String, callback: (Boolean, String) -> Unit) {
        val json = gson.toJson(AuthRequest(key, deviceId))
        val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        
        val request = Request.Builder()
            .url(API_URL)
            .post(body)
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(false, "Network error: ${e.message}")
            }

            override fun onResponse(call: Call, response: Response) {
                response.body?.string()?.let { resBody ->
                    try {
                        val authRes = gson.fromJson(resBody, AuthResponse::class.java)
                        if (authRes.valid) {
                            callback(true, authRes.message)
                        } else {
                            callback(false, authRes.message)
                        }
                    } catch (e: Exception) {
                        callback(false, "Parse error")
                    }
                } ?: callback(false, "Empty response")
            }
        })
    }
}
