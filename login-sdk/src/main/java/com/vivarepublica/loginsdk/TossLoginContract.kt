package com.vivarepublica.loginsdk

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContract
import com.vivarepublica.loginsdk.activity.TossAuthCodeHandlerActivity
import com.vivarepublica.loginsdk.foundation.Constants
import com.vivarepublica.loginsdk.foundation.LoginError
import com.vivarepublica.loginsdk.foundation.TossUrl
import com.vivarepublica.loginsdk.foundation.appVersion
import com.vivarepublica.loginsdk.foundation.packageName
import com.vivarepublica.loginsdk.foundation.sdkDebugLog
import com.vivarepublica.loginsdk.model.TossLoginResult

data class TossLoginParams(
    val appKey: String,
    val policy: String? = null,
    val loggingEnabled: Boolean = false,
)

class TossLoginContract : ActivityResultContract<TossLoginParams, TossLoginResult>() {

    override fun createIntent(context: Context, input: TossLoginParams): Intent {
        val loginUrl = createLoginUrl(context, input.appKey, input.policy)
        sdkDebugLog("Launching Toss login: $loginUrl", input.loggingEnabled)
        return Intent(context, TossAuthCodeHandlerActivity::class.java).apply {
            putExtra(EXTRA_LOGIN_URL, loginUrl)
            putExtra(EXTRA_LOGGING_ENABLED, input.loggingEnabled)
        }
    }

    override fun parseResult(resultCode: Int, intent: Intent?): TossLoginResult {
        if (resultCode != Activity.RESULT_OK || intent == null) {
            return TossLoginResult.Cancelled
        }
        val authCode = intent.getStringExtra(EXTRA_AUTH_CODE)
        if (authCode != null) {
            return TossLoginResult.Success(authCode)
        }
        val errorCode = intent.getStringExtra(EXTRA_ERROR_CODE)
        if (errorCode != null) {
            val errorMessage = intent.getStringExtra(EXTRA_ERROR_MESSAGE) ?: "unknown"
            val errorUri = intent.getStringExtra(EXTRA_ERROR_URI)
            return TossLoginResult.Error(LoginError(errorCode, errorMessage, errorUri))
        }
        return TossLoginResult.Cancelled
    }

    companion object {
        internal const val EXTRA_LOGIN_URL = "extra_login_url"
        internal const val EXTRA_LOGGING_ENABLED = "extra_logging_enabled"
        internal const val EXTRA_AUTH_CODE = "extra_auth_code"
        internal const val EXTRA_ERROR_CODE = "extra_error_code"
        internal const val EXTRA_ERROR_MESSAGE = "extra_error_message"
        internal const val EXTRA_ERROR_URI = "extra_error_uri"
    }
}

internal fun createLoginUrl(
    context: Context,
    appKey: String,
    policy: String? = null,
): String {
    val redirectScheme = "${TossUrl.REDIRECT_SCHEME}$appKey"
    val redirectUri = "$redirectScheme://oauth"

    return Uri.Builder()
        .scheme(TossUrl.SERVICE_SCHEME)
        .authority("oauth2")
        .appendQueryParameter("clientId", appKey)
        .appendQueryParameter("redirect_uri", redirectUri)
        .appendQueryParameter("sdk_version", Constants.SDK_VERSION)
        .appendQueryParameter("device", "android-${Constants.OS_VERSION}")
        .appendQueryParameter("version", appVersion(context))
        .appendQueryParameter("origin", packageName(context))
        .apply {
            policy?.let {
                appendQueryParameter("oauth_policy", it)
            }
        }
        .build()
        .toString()
}
