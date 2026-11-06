package com.codephrex.chirp.auth

import androidx.activity.ComponentActivity
import android.content.Context
import android.content.ContextWrapper
import android.util.Base64
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.codephrex.chirp.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.security.SecureRandom

@Composable
fun ChirpAuthScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var registerMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val saved = remember { ChirpSessionStore.read(context) }
    var signedInName by remember { mutableStateOf(saved?.optString("displayName").orEmpty()) }
    var signedInNumber by remember { mutableStateOf(saved?.optString("chirpNumber").orEmpty()) }
    val signedIn = signedInNumber.isNotBlank()

    LaunchedEffect(Unit) {
        val cachedRefresh = saved?.optString("refreshToken").orEmpty()
        if (cachedRefresh.isNotBlank()) {
            runCatching { ChirpAuthApi.refresh(cachedRefresh) }
                .onSuccess { session ->
                    ChirpSessionStore.save(context, session)
                    signedInName = session.displayName
                    signedInNumber = session.chirpNumber
                }
                .onFailure { error ->
                    if (error.message == "REFRESH_TOKEN_INVALID") {
                        ChirpSessionStore.clear(context)
                        signedInName = ""
                        signedInNumber = ""
                    }
                }
        }
        ChirpTelegramLoginBridge.results.collect { result ->
            when (result) {
                is TelegramOAuthResult.Failure -> message = result.message
                is TelegramOAuthResult.Success -> {
                    busy = true
                    runCatching {
                        ChirpAuthApi.telegramExchange(result.code, result.verifier, result.nonce, result.redirectUri)
                    }.onSuccess { session ->
                        ChirpSessionStore.save(context, session)
                        signedInName = session.displayName
                        signedInNumber = session.chirpNumber
                        message = "Telegram sign-in successful. CHIRP Number: ${session.chirpNumber}"
                    }.onFailure { error ->
                        message = error.message ?: "Telegram sign-in failed."
                    }
                    busy = false
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF080E19))
            .verticalScroll(rememberScrollState()).padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("‹  Back to CHIRP") }
        Text("CHIRP ACCOUNT", color = Color(0xFF65DDF2), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(if (signedIn) "You're signed in" else if (registerMode) "Create your account" else "Welcome back", color = Color(0xFFF5F7FA), fontSize = 27.sp, fontWeight = FontWeight.Bold)

        if (signedIn) {
            AuthCard("Welcome, $signedInName", "Your permanent CHIRP Number is $signedInNumber.")
            Button(onClick = {
                scope.launch {
                    busy = true
                    val refresh = ChirpSessionStore.read(context)?.optString("refreshToken").orEmpty()
                    runCatching { if (refresh.isNotBlank()) ChirpAuthApi.logout(refresh) }
                    ChirpSessionStore.clear(context)
                    signedInName = ""
                    signedInNumber = ""
                    message = "Signed out of this device."
                    busy = false
                }
            }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text(if (busy) "Signing out…" else "Sign out") }
        } else {
            if (registerMode) {
                OutlinedTextField(value = displayName, onValueChange = { displayName = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Display name") })
            }
            OutlinedTextField(value = email, onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Email address") })
            OutlinedTextField(value = password, onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                visualTransformation = PasswordVisualTransformation(), label = { Text("Password") },
                supportingText = { if (registerMode) Text("Use at least 12 characters.") })
            Button(
                onClick = {
                    scope.launch {
                        busy = true
                        message = null
                        runCatching {
                            if (registerMode) ChirpAuthApi.register(displayName.trim(), email.trim(), password)
                            else ChirpAuthApi.login(email.trim(), password)
                        }.onSuccess { session ->
                            ChirpSessionStore.save(context, session)
                            signedInName = session.displayName
                            signedInNumber = session.chirpNumber
                            password = ""
                            message = "You're signed in. CHIRP Number: ${session.chirpNumber}"
                        }.onFailure { error ->
                            message = error.message ?: "Unable to complete sign-in."
                        }
                        busy = false
                    }
                },
                enabled = !busy && email.isNotBlank() && password.length >= (if (registerMode) 12 else 1) &&
                    (!registerMode || displayName.trim().length >= 2),
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (busy) "Please wait…" else if (registerMode) "Create CHIRP account" else "Sign in with email") }
            TextButton(onClick = { registerMode = !registerMode; message = null }) {
                Text(if (registerMode) "Already have an account? Sign in" else "New to CHIRP? Create an account")
            }
            Divider(color = Color(0xFF27364B))
            Text("OR CONTINUE WITH", color = Color(0xFF8294AD), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            OutlinedButton(
                onClick = {
                    scope.launch {
                        busy = true
                        message = null
                        runCatching { googleSignIn(context) }
                            .onSuccess { session ->
                                ChirpSessionStore.save(context, session)
                                signedInName = session.displayName
                                signedInNumber = session.chirpNumber
                                message = "Google sign-in successful. CHIRP Number: ${session.chirpNumber}"
                            }
                            .onFailure { error -> message = error.message ?: "Google sign-in failed." }
                        busy = false
                    }
                },
                enabled = !busy && BuildConfig.CHIRP_GOOGLE_SERVER_CLIENT_ID.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Continue with Google") }
            OutlinedButton(
                onClick = {
                    val activity = context.findComponentActivity()
                    if (activity == null) {
                        message = "Unable to start Facebook sign-in from this screen."
                    } else {
                        ChirpFacebookLoginBridge.start(
                            activity = activity,
                            onToken = { token ->
                                scope.launch {
                                    busy = true
                                    runCatching { ChirpAuthApi.facebookLogin(token) }
                                        .onSuccess { session ->
                                            ChirpSessionStore.save(context, session)
                                            signedInName = session.displayName
                                            signedInNumber = session.chirpNumber
                                            message = "Facebook sign-in successful. CHIRP Number: ${session.chirpNumber}"
                                        }
                                        .onFailure { error -> message = error.message ?: "Facebook sign-in failed." }
                                    busy = false
                                }
                            },
                            onError = { message = it }
                        )
                    }
                },
                enabled = !busy && BuildConfig.CHIRP_FACEBOOK_APP_ID.isNotBlank() && BuildConfig.CHIRP_FACEBOOK_CLIENT_TOKEN.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Continue with Facebook") }
            OutlinedButton(
                onClick = {
                    runCatching { ChirpTelegramLoginBridge.start(context) }
                        .onSuccess { message = "Complete the secure Telegram sign-in in your browser, then return to CHIRP." }
                        .onFailure { error -> message = error.message ?: "Unable to start Telegram sign-in." }
                },
                enabled = !busy && BuildConfig.CHIRP_TELEGRAM_CLIENT_ID.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Continue with Telegram") }
            AuthCard("Provider setup", "Email/password connects to the CHIRP API when CHIRP_API_BASE_URL is configured. Google uses Android Credential Manager when its server client ID is configured. Facebook uses the Login SDK when its App ID and Client Token are configured. Telegram uses the browser-based OIDC Authorization Code + PKCE flow when the bot client ID and redirect URI are configured.")
        }
        message?.let { Text(it, color = if (it.contains("signed in", true)) Color(0xFF71F0BE) else Color(0xFFFFC76A), fontSize = 12.sp) }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AuthCard(title: String, description: String) {
    Surface(color = Color(0xFF111B2B), shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Color(0xFFF5F7FA), fontWeight = FontWeight.SemiBold)
            Text(description, color = Color(0xFF94A3B8), fontSize = 12.sp)
        }
    }
}

private suspend fun googleSignIn(context: Context): ChirpSession {
    val clientId = BuildConfig.CHIRP_GOOGLE_SERVER_CLIENT_ID
    require(clientId.isNotBlank()) { "Google sign-in is not configured. Set CHIRP_GOOGLE_SERVER_CLIENT_ID." }
    val nonceBytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
    val nonce = Base64.encodeToString(nonceBytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    val option = GetGoogleIdOption.Builder()
        .setServerClientId(clientId)
        .setFilterByAuthorizedAccounts(false)
        .setAutoSelectEnabled(false)
        .setNonce(nonce)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(option)
        .build()
    val result = CredentialManager.create(context).getCredential(context, request)
    val credential = result.credential
    if (credential !is CustomCredential || credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
        throw IllegalStateException("Google did not return a supported ID token.")
    }
    val googleCredential = GoogleIdTokenCredential.createFrom(credential.data)
    return ChirpAuthApi.googleLogin(googleCredential.idToken, nonce)
}

private fun Context.findComponentActivity(): ComponentActivity? {
    var current: android.content.Context = this
    while (current is ContextWrapper) {
        if (current is ComponentActivity) return current
        current = current.baseContext
    }
    return current as? ComponentActivity
}
