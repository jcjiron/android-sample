package com.jcjiron.androidsample.presentation.main

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.jcjiron.androidsample.data.local.LocalDataSource
import com.jcjiron.androidsample.data.local.toDomain
import com.jcjiron.androidsample.data.remote.RemoteDataSource
import com.jcjiron.androidsample.data.remote.toEntity
import com.jcjiron.androidsample.presentation.theme.AndroidSampleTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Prueba temporal de red + base de datos: en el episodio 10 esto lo hace el repositorio.
    @Inject
    lateinit var remoteDataSource: RemoteDataSource

    @Inject
    lateinit var localDataSource: LocalDataSource

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 1. Observa la base de datos: se imprime cada vez que cambia.
        lifecycleScope.launch {
            localDataSource.observeCharacters().collect { entities ->
                val first = entities.firstOrNull()?.toDomain()
                Log.d("AndroidSample", "En Room: ${entities.size} personajes. Primero: $first")
            }
        }
        // 2. Descarga la página 1 y la guarda.
        lifecycleScope.launch {
            runCatching { remoteDataSource.getCharacters(page = 1) }
                .onSuccess { page -> localDataSource.saveCharacters(page.results.map { it.toEntity() }) }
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
