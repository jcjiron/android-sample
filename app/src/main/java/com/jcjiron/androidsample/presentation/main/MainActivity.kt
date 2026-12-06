package com.jcjiron.androidsample.presentation.main

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.jcjiron.androidsample.domain.repository.CharacterRepository
import com.jcjiron.androidsample.presentation.theme.AndroidSampleTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Ya solo pedimos el contrato del dominio: la Activity no sabe que existen Retrofit ni Room.
    // Prueba temporal: el próximo viernes esto lo hace el ViewModel.
    @Inject
    lateinit var repository: CharacterRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repository.observeCharacters().collect { characters ->
                Log.d("AndroidSample", "Personajes: ${characters.size}. Último: ${characters.lastOrNull()?.name}")
            }
        }
        lifecycleScope.launch {
            repository.fetchPage(page = 1)
                .onSuccess { hasMore -> Log.d("AndroidSample", "Página 1 lista. ¿Hay más? $hasMore") }
                .onFailure { error -> Log.e("AndroidSample", "Sin red; se queda lo guardado", error) }
            repository.fetchPage(page = 2)
                .onSuccess { hasMore -> Log.d("AndroidSample", "Página 2 lista. ¿Hay más? $hasMore") }
        }
        enableEdgeToEdge()
        setContent {
            AndroidSampleTheme {
                MainScaffold()
            }
        }
    }
}
