package com.vivarepublica.loginsdk.foundation

import android.util.Log

private const val TAG = "TossSdkLog"

internal fun sdkDebugLog(message: String, loggingEnabled: Boolean = false) {
    if (loggingEnabled) {
        Log.d(TAG, message)
    }
}

internal fun sdkErrorLog(error: TossSdkError, loggingEnabled: Boolean) {
    if (loggingEnabled) {
        Log.e(TAG, "errorCode : ${error.code}, errorMessage : ${error.message}")
    }
}
