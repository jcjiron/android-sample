package com.jcjiron.androidsample

/**
 * Configuración de la app que se reparte con Hilt.
 * La URL del servidor sale del `buildConfigField` de cada build type.
 */
data class AppConfig(
    val baseUrl: String,
    val isDebug: Boolean,
)
