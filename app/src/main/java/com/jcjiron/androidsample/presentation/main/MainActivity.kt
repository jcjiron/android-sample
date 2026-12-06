package com.jcjiron.androidsample.presentation.main

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jcjiron.androidsample.AppConfig
import com.jcjiron.androidsample.presentation.theme.AndroidSampleTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Hilt la llena antes de onCreate: nadie escribe `AppConfig(...)` a mano.
    @Inject
    lateinit var appConfig: AppConfig

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("AndroidSample", "Hilt inyectó: $appConfig")
        enableEdgeToEdge()
        setContent {
            AndroidSampleTheme {
                MainScaffold()
            }
        }
    }
}
