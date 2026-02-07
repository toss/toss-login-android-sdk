package com.vivarepublica.loginsdk.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.core.net.toUri
import com.vivarepublica.loginsdk.TossLoginContract
import com.vivarepublica.loginsdk.foundation.LoginError
import com.vivarepublica.loginsdk.model.TossLoginResult
import com.vivarepublica.loginsdk.model.toTossLoginResult

class TossAuthCodeHandlerActivity : ComponentActivity() {

    private var isLauncher = false
    private var waitingForResult = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val loginUrl = intent.getStringExtra(TossLoginContract.EXTRA_LOGIN_URL)

        if (loginUrl != null) {
            isLauncher = true

            onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    setResult(RESULT_CANCELED)
                    finish()
                }
            })

            if (savedInstanceState != null) {
                waitingForResult = savedInstanceState.getBoolean(KEY_WAITING_FOR_RESULT, false)
            } else {
                waitingForResult = true
                val tossIntent = Intent(Intent.ACTION_VIEW, loginUrl.toUri())
                startActivity(tossIntent)
            }
        } else {
            isLauncher = false
            pendingResult = intent.data.toTossLoginResult()
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        if (!isLauncher || isFinishing) return

        val result = pendingResult
        if (result != null) {
            val resultIntent = createResultIntent(result)
            val code = if (result is TossLoginResult.Cancelled) {
                RESULT_CANCELED
            } else {
                RESULT_OK
            }
            setResult(code, resultIntent)
            pendingResult = null
            finish()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_WAITING_FOR_RESULT, waitingForResult)
    }

    companion object {
        private const val KEY_WAITING_FOR_RESULT = "waiting_for_result"
        @Volatile
        internal var pendingResult: TossLoginResult? = null
    }
}

private fun createResultIntent(result: TossLoginResult): Intent {
    return Intent().apply {
        when (result) {
            is TossLoginResult.Success -> {
                putExtra(TossLoginContract.EXTRA_AUTH_CODE, result.authCode)
            }
            is TossLoginResult.Error -> {
                putExtra(TossLoginContract.EXTRA_ERROR_CODE, result.error.code)
                putExtra(TossLoginContract.EXTRA_ERROR_MESSAGE, result.error.message)
                if (result.error is LoginError) {
                    putExtra(TossLoginContract.EXTRA_ERROR_URI, result.error.url)
                }
            }
            is TossLoginResult.Cancelled -> {
                // No extras needed
            }
        }
    }
}
