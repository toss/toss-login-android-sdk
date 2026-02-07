package com.vivarepublica.loginsdk

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.vivarepublica.loginsdk.foundation.TossUrl
import com.vivarepublica.loginsdk.foundation.isTossInstalled

object TossLoginController {

    fun isLoginAvailable(context: Context): Boolean =
        isTossInstalled(context)

    fun moveToPlayStore(context: Context) {
        val intent = Intent(Intent.ACTION_VIEW, TossUrl.PLAY_STORE_URL.toUri())
        context.startActivity(intent)
    }
}
