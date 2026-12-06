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
    LAUNCH_VS_ASYNC(
        title = "launch vs async",
        description = "launch = \"hazlo y no me regreses nada\". async = \"hazlo y dame el resultado con await()\". " +
            "Tres tareas de 700 ms: una tras otra tardan ~2.1 s; con async en paralelo, ~0.7 s.",
    ),
    ASYNC_API(
        title = "async con la API real",
        description = "Lo mismo pero con peticiones reales a la API de Rick and Morty: " +
            "3 páginas una tras otra contra 3 páginas al mismo tiempo con async.",
    ),
    CANCELLATION(
        title = "Cancelación",
        description = "Una coroutine que trabaja en ciclo se cancela a los 1.2 s. " +
            "delay() revisa si la cancelaron y el bloque finally siempre corre para limpiar.",
    ),
    JOB(
        title = "Job normal",
        description = "Tres hijos A, B y C. B falla a los 0.5 s. Con un Job normal el error sube al padre, " +
            "y el padre cancela a TODOS sus hijos: A y C no terminan.",
    ),
    SUPERVISOR_JOB(
        title = "SupervisorJob",
        description = "Los mismos tres hijos, pero con SupervisorJob. B falla y solo B muere: " +
            "A y C terminan bien. Es lo que usa viewModelScope por dentro.",
    ),
}
