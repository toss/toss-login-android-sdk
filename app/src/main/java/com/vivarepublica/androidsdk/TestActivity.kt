package com.vivarepublica.androidsdk

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.vivarepublica.androidsdk.databinding.ActivityTestBinding
import com.vivarepublica.loginsdk.TossLoginContract
import com.vivarepublica.loginsdk.TossLoginController
import com.vivarepublica.loginsdk.TossLoginParams
import com.vivarepublica.loginsdk.model.TossLoginResult

class TestActivity : ComponentActivity() {

    private lateinit var binding: ActivityTestBinding

    private val tossLogin = registerForActivityResult(TossLoginContract()) { result ->
        when (result) {
            is TossLoginResult.Success -> {
                binding.txtTossLogin.text = "Success: ${result.authCode}"
            }

            is TossLoginResult.Error -> {
                binding.txtTossLogin.text = "Error: ${result.error.message}"
            }

            is TossLoginResult.Cancelled -> {
                binding.txtTossLogin.text = "Cancelled"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val appKey = getString(R.string.toss_alpha_api_key)

        binding.btnTossLogin.setOnClickListener {
            tossLogin.launch(TossLoginParams(appKey = appKey, loggingEnabled = true))
        }

        binding.btnGoToPlaystore.setOnClickListener {
            TossLoginController.moveToPlayStore(context = this)
        }
    }
}
