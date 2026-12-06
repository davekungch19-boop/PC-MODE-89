package com.sonteen.pc

import com.google.gson.JsonParser
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

data class AuthRequest(val key: String, val device_id: String)

object NetworkClient {
    private val client = OkHttpClient()
    private val gson = com.google.gson.Gson()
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
                val resBody = response.body?.string()
                if (resBody.isNullOrEmpty()) {
                    callback(false, "Empty response from server")
                    return
                }
                
                try {
                    // ใช้ JsonParser อ่านค่าตรงๆ ไม่ต้องพึ่ง Data Class
                    val jsonObject = JsonParser.parseString(resBody).asJsonObject
                    
                    val isValid = if (jsonObject.has("valid") && !jsonObject.get("valid").isJsonNull) {
                        jsonObject.get("valid").asBoolean
                    } else false
                    
                    val message = if (jsonObject.has("message") && !jsonObject.get("message").isJsonNull) {
                        jsonObject.get("message").asString
                    } else "Unknown error"

                    if (isValid) {
                        callback(true, message)
                    } else {
                        callback(false, message)
                    }
                } catch (e: Exception) {
                    callback(false, "Parse error: ${e.message}")
                }
            }
        })
    }
}
