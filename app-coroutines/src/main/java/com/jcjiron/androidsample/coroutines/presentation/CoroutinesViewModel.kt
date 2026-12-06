package com.jcjiron.androidsample.coroutines.presentation

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/** Una línea de la consola: cuándo pasó, en qué hilo y qué pasó. */
data class LogLine(val elapsedMillis: Long, val thread: String, val message: String)

@HiltViewModel
class CoroutinesViewModel @Inject constructor() : ViewModel() {

    private val _log = MutableStateFlow<List<LogLine>>(emptyList())
    val log: StateFlow<List<LogLine>> = _log.asStateFlow()

    private val _running = MutableStateFlow<Demo?>(null)
    val running: StateFlow<Demo?> = _running.asStateFlow()

    private var startedAt = 0L

    fun run(demo: Demo) {
        if (_running.value != null) return
        viewModelScope.launch {
            _running.value = demo
            _log.value = emptyList()
            startedAt = SystemClock.elapsedRealtime()
            log("▶ ${demo.title}")
            try {
                when (demo) {
                    Demo.DISPATCHERS -> dispatchers()
                    Demo.WITH_CONTEXT -> withContextDemo()
                }
                log("■ Fin")
            } finally {
                _running.value = null
            }
        }
    }

    // --- Demos -------------------------------------------------------------------------------
    // `coroutineScope { }` crea un scope hijo: la función no termina hasta que terminan
    // todas las coroutines que lanzó adentro (concurrencia estructurada).

    private suspend fun dispatchers() = coroutineScope {
        log("viewModelScope arranca en Main")
        listOf(
            launch(Dispatchers.Main) { log("Dispatchers.Main") },
            launch(Dispatchers.IO) { log("Dispatchers.IO") },
            launch(Dispatchers.Default) { log("Dispatchers.Default") },
            launch(Dispatchers.Unconfined) {
                log("Dispatchers.Unconfined antes de delay")
                delay(100)
                log("Dispatchers.Unconfined después de delay")
            },
        ).joinAll()
    }

    private suspend fun withContextDemo() {
        log("1. En Main: muestro el loading")
        val sum = withContext(Dispatchers.Default) {
            log("2. En Default: sumo 1..5,000,000")
            (1..5_000_000L).sum()
        }
        log("3. De vuelta en Main: resultado = $sum")
    }

    // --- Consola -----------------------------------------------------------------------------

    /** Seguro desde cualquier hilo: MutableStateFlow.update es atómico. */
    private fun log(message: String) {
        val line = LogLine(
            elapsedMillis = SystemClock.elapsedRealtime() - startedAt,
            thread = Thread.currentThread().name,
            message = message,
        )
        _log.update { it + line }
    }
}
