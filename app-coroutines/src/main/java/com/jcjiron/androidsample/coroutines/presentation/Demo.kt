package com.jcjiron.androidsample.coroutines.presentation

/** Cada demo que se puede ejecutar en la app. El código vive en [CoroutinesViewModel]. */
enum class Demo(val title: String, val description: String) {
    DISPATCHERS(
        title = "Dispatchers",
        description = "Main = hilo de la UI. IO = esperar red o disco. Default = cálculos pesados. " +
            "Unconfined = arranca en el hilo de quien lo llama y después de suspender sigue donde caiga.",
    ),
    WITH_CONTEXT(
        title = "withContext",
        description = "Cambia de hilo solo para un bloque y regresa con el resultado. " +
            "Así la UI nunca se congela: el cálculo pesado corre en Default y el resultado llega a Main.",
    ),
}
