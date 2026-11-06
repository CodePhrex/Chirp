package com.codephrex.chirp.auth

import com.codephrex.chirp.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChirpSession(
    val accessToken: String, val refreshToken: String, val expiresIn: Int,
    val userId: String, val chirpNumber: String, val displayName: String, val email: String?
)

object ChirpAuthApi {
    private val baseUrl get() = BuildConfig.CHIRP_API_BASE_URL.trimEnd('/')

    suspend fun register(displayName: String, email: String, password: String) =
        postSession("register", JSONObject().put("displayName", displayName).put("email", email).put("password", password))

    suspend fun login(email: String, password: String) =
        postSession("login", JSONObject().put("email", email).put("password", password))

    suspend fun googleLogin(idToken: String, nonce: String) =
        postSession("google", JSONObject().put("idToken", idToken).put("nonce", nonce))

    suspend fun facebookLogin(accessToken: String) =
        postSession("facebook", JSONObject().put("accessToken", accessToken))

    suspend fun telegramExchange(code: String, codeVerifier: String, nonce: String, redirectUri: String) =
        postSession("telegram/exchange", JSONObject()
            .put("code", code)
            .put("codeVerifier", codeVerifier)
            .put("nonce", nonce)
            .put("redirectUri", redirectUri))

    suspend fun refresh(refreshToken: String) =
        postSession("refresh", JSONObject().put("refreshToken", refreshToken))

    suspend fun logout(refreshToken: String) {
        withContext(Dispatchers.IO) { request("logout", JSONObject().put("refreshToken", refreshToken)) }
    }

    private suspend fun postSession(route: String, body: JSONObject): ChirpSession = withContext(Dispatchers.IO) {
        val json = request(route, body)
        val user = json.getJSONObject("user")
        ChirpSession(
            json.getString("accessToken"), json.getString("refreshToken"), json.getInt("expiresIn"),
            user.getString("id"), user.getString("chirpNumber"), user.getString("displayName"),
            user.optString("email").takeIf { it.isNotBlank() && it != "null" }
        )
    }

    private fun request(route: String, body: JSONObject): JSONObject {
        if (baseUrl.isBlank()) throw IllegalStateException("CHIRP API is not configured. Set CHIRP_API_BASE_URL in Gradle properties.")
        val connection = (URL("$baseUrl/v1/auth/$route").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12_000
            readTimeout = 15_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept", "application/json")
        }
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) {
                val error = runCatching { JSONObject(response).optString("error") }.getOrDefault("AUTH_REQUEST_FAILED")
                throw IllegalStateException(error.ifBlank { "AUTH_REQUEST_FAILED" })
            }
            return if (response.isBlank()) JSONObject() else JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }
}
