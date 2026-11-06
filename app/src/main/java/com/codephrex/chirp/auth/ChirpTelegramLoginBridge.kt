package com.codephrex.chirp.auth

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Base64
import com.codephrex.chirp.BuildConfig
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import java.security.MessageDigest
import java.security.SecureRandom

sealed interface TelegramOAuthResult {
    data class Success(val code: String, val verifier: String, val nonce: String, val redirectUri: String) : TelegramOAuthResult
    data class Failure(val message: String) : TelegramOAuthResult
}

object ChirpTelegramLoginBridge {
    private val events = Channel<TelegramOAuthResult>(Channel.BUFFERED)
    val results = events.receiveAsFlow()

    fun start(context: Context) {
        val clientId = BuildConfig.CHIRP_TELEGRAM_CLIENT_ID
        require(clientId.isNotBlank()) { "Telegram Login is not configured. Set CHIRP_TELEGRAM_CLIENT_ID." }
        val redirectUri = BuildConfig.CHIRP_TELEGRAM_REDIRECT_URI
        val state = randomValue()
        val nonce = randomValue()
        val verifier = randomValue()
        val challenge = Base64.encodeToString(
            MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII)),
            Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
        )
        ChirpSessionStore.savePendingTelegram(context, state, verifier, nonce)
        val authUri = Uri.parse("https://oauth.telegram.org/auth").buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("redirect_uri", redirectUri)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("scope", "openid profile")
            .appendQueryParameter("state", state)
            .appendQueryParameter("nonce", nonce)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .build()
        context.startActivity(Intent(Intent.ACTION_VIEW, authUri))
    }

    fun handleIntent(context: Context, intent: Intent?): Boolean {
        val uri = intent?.data ?: return false
        if (uri.scheme != "chirp" || uri.host != "auth" || uri.path != "/telegram/callback") return false
        val pending = ChirpSessionStore.consumePendingTelegram(context)
        if (pending == null) {
            events.trySend(TelegramOAuthResult.Failure("Telegram sign-in expired. Please try again."))
            return true
        }
        val expectedState = pending.optString("state")
        val returnedState = uri.getQueryParameter("state").orEmpty()
        if (expectedState.isBlank() || returnedState != expectedState) {
            events.trySend(TelegramOAuthResult.Failure("Telegram sign-in could not be verified. Please try again."))
            return true
        }
        val providerError = uri.getQueryParameter("error")
        if (providerError != null) {
            events.trySend(TelegramOAuthResult.Failure("Telegram sign-in was not completed: $providerError"))
            return true
        }
        val code = uri.getQueryParameter("code")
        if (code.isNullOrBlank()) {
            events.trySend(TelegramOAuthResult.Failure("Telegram did not return an authorization code."))
            return true
        }
        events.trySend(
            TelegramOAuthResult.Success(
                code = code,
                verifier = pending.getString("verifier"),
                nonce = pending.getString("nonce"),
                redirectUri = BuildConfig.CHIRP_TELEGRAM_REDIRECT_URI
            )
        )
        return true
    }

    private fun randomValue(): String {
        val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }
}
