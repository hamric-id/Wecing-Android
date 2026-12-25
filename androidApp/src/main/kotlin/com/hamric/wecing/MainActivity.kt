package com.hamric.wecing

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.hamric.wecing.core.ui.WecingTheme
import com.hamric.wecing.feature.auth.AuthViewModel
import com.hamric.wecing.feature.auth.LoginScreen
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        if (BuildConfig.ENABLE_FLAG_SECURE) {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
        }

        setContent {
            WecingTheme {
                val viewModel: AuthViewModel = koinViewModel()
                LoginScreen(
                    viewModel = viewModel,
                    logoResId = R.drawable.wecing_logo,
                    googleWebClientId = BuildConfig.GID_CLIENT_ID_WEB
                )
            }
        }
    }
}
