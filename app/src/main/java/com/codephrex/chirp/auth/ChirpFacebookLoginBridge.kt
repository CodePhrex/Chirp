package com.codephrex.chirp.auth

import androidx.activity.ComponentActivity
import com.facebook.CallbackManager
import com.facebook.FacebookSdk
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult

object ChirpFacebookLoginBridge {
    private val callbackManager: CallbackManager by lazy { CallbackManager.Factory.create() }

    @Suppress("DEPRECATION")
    fun start(
        activity: ComponentActivity,
        onToken: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        if (com.codephrex.chirp.BuildConfig.CHIRP_FACEBOOK_APP_ID.isBlank()) {
            onError("Facebook sign-in is not configured. Set CHIRP_FACEBOOK_APP_ID and CHIRP_FACEBOOK_CLIENT_TOKEN.")
            return
        }
        if (!FacebookSdk.isInitialized()) {
            FacebookSdk.setApplicationId(com.codephrex.chirp.BuildConfig.CHIRP_FACEBOOK_APP_ID)
            FacebookSdk.setClientToken(com.codephrex.chirp.BuildConfig.CHIRP_FACEBOOK_CLIENT_TOKEN)
            FacebookSdk.sdkInitialize(activity.applicationContext)
        }
        FacebookSdk.fullyInitialize()
        LoginManager.getInstance().registerCallback(callbackManager, object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) {
                onToken(result.accessToken.token)
            }
            override fun onCancel() {
                onError("Facebook sign-in was cancelled.")
            }
            override fun onError(error: FacebookException) {
                onError(error.localizedMessage ?: "Facebook sign-in failed.")
            }
        })
        LoginManager.getInstance().logInWithReadPermissions(
            activity,
            callbackManager,
            listOf("public_profile", "email")
        )
    }

    fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        callbackManager.onActivityResult(requestCode, resultCode, data)
    }
}
