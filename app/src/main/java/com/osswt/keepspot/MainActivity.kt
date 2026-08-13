package com.osswt.keepspot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.osswt.keepspot.ui.KeepSpotApp
import com.osswt.keepspot.ui.KeepSpotViewModel
import com.osswt.keepspot.ui.theme.KeepSpotTheme

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<KeepSpotViewModel> {
        KeepSpotViewModel.Factory((application as KeepSpotApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KeepSpotTheme {
                KeepSpotApp(viewModel)
            }
        }
    }
}
