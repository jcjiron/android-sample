package com.jcjiron.androidsample.presentation.main

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.jcjiron.androidsample.data.remote.RemoteDataSource
import com.jcjiron.androidsample.presentation.theme.AndroidSampleTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Prueba temporal de la red: en el episodio 11 esto lo hace el ViewModel.
    @Inject
    lateinit var remoteDataSource: RemoteDataSource

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            runCatching { remoteDataSource.getCharacters(page = 1) }
                .onSuccess { page ->
                    Log.d("AndroidSample", "${page.info.count} personajes en ${page.info.pages} páginas")
                    Log.d("AndroidSample", "El primero: ${page.results.first().name}")
                }
                .onFailure { error -> Log.e("AndroidSample", "Falló la red", error) }
        }
        enableEdgeToEdge()
        setContent {
            AndroidSampleTheme {
                MainScaffold()
            }
        }
    }
}
