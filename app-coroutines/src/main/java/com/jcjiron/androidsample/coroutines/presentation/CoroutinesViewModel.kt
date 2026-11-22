package com.jcjiron.androidsample.coroutines.presentation

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jcjiron.androidsample.core.domain.repository.CharacterRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.system.measureTimeMillis

/** Una línea de la consola: cuándo pasó, en qué hilo y qué pasó. */
data class LogLine(val elapsedMillis: Long, val thread: String, val message: String)

@HiltViewModel
class CoroutinesViewModel @Inject constructor(
    private val repository: CharacterRepository,
) : ViewModel() {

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
                    Demo.LAUNCH_VS_ASYNC -> launchVsAsync()
                    Demo.ASYNC_API -> asyncWithApi()
                    Demo.CANCELLATION -> cancellation()
                    Demo.JOB -> family(supervisor = false)
                    Demo.SUPERVISOR_JOB -> family(supervisor = true)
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

    private suspend fun launchVsAsync() = coroutineScope {
        val sequential = measureTimeMillis {
            repeat(3) { fakeRequest(it + 1) }
        }
        log("Secuencial: $sequential ms")
        val parallel = measureTimeMillis {
            (1..3).map { async { fakeRequest(it) } }.awaitAll()
        }
        log("Paralelo con async: $parallel ms")
    }

    private suspend fun fakeRequest(id: Int) {
        log("Tarea $id empieza")
        delay(FAKE_REQUEST_MILLIS)
        log("Tarea $id termina")
    }

    private suspend fun asyncWithApi() = coroutineScope {
        val pages = 2..4
        val sequential = measureTimeMillis {
            pages.forEach { page -> log("Página $page: ${repository.fetchPage(page).label()}") }
        }
        log("Secuencial: $sequential ms")
        val parallel = measureTimeMillis {
            pages.map { page -> async { page to repository.fetchPage(page) } }
                .awaitAll()
                .forEach { (page, result) -> log("Página $page: ${result.label()}") }
        }
        log("Paralelo con async: $parallel ms")
    }

    private fun Result<Boolean>.label() = if (isSuccess) "ok" else "error (${exceptionOrNull()?.javaClass?.simpleName})"

    private suspend fun cancellation() = coroutineScope {
        val worker = launch(Dispatchers.Default) {
            try {
                var step = 0
                while (isActive) {
                    log("Trabajando… paso ${++step}")
                    delay(300)
                }
            } finally {
                log("finally: limpio recursos aunque me cancelen")
            }
        }
        delay(1_200)
        log("Cancelo el job")
        worker.cancelAndJoin()
        log("job.isCancelled = ${worker.isCancelled}")
    }

    /**
     * Tres hijos en un scope propio. Con [Job] el error de B cancela a todos;
     * con [SupervisorJob] solo muere B. El handler atrapa el error para que la app no truene.
     */
    private suspend fun family(supervisor: Boolean) {
        val handler = CoroutineExceptionHandler { _, error -> log("Handler atrapó: ${error.message}") }
        val parent = if (supervisor) SupervisorJob() else Job()
        val scope = CoroutineScope(parent + Dispatchers.Default + handler)
        log(if (supervisor) "Padre: SupervisorJob()" else "Padre: Job()")

        listOf(
            scope.launch { child("A", 1_500) },
            scope.launch {
                log("B: empiezo")
                delay(500)
                log("B: ¡fallo!")
                error("B explotó")
            },
            scope.launch { child("C", 1_000) },
        ).joinAll()

        log("¿Padre sigue activo? ${parent.isActive}")
        scope.cancel()
    }

    private suspend fun child(name: String, millis: Long) {
        try {
            log("$name: empiezo")
            delay(millis)
            log("$name: terminé ✅")
        } catch (e: CancellationException) {
            log("$name: me cancelaron ❌")
            throw e
        }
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

    private companion object {
        const val FAKE_REQUEST_MILLIS = 700L
    }
}
