package com.tuapp.productividad.data

/**
 * ETAPA 1: Gestor de reglas que facilita la configuración.
 * Centraliza la lógica de lectura/escritura de reglas.
 */
class RuleManager(private val config: ConfigPreferences) {

    /**
     * Obtiene las reglas de tiempo (etapas) configuradas.
     */
    suspend fun obtenerReglas(): List<Stage> = config.getStages()

    /**
     * Agrega una nueva regla de tiempo.
     */
    suspend fun agregarRegla(
        tiempoSegundos: Int,
        mensaje: String,
        archivoAudio: String
    ) = config.addStage(tiempoSegundos, mensaje, archivoAudio)

    /**
     * Obtiene las apps bloqueadas.
     */
    suspend fun obtenerAppsBloquedas(): List<String> = config.getBlockedApps()

    /**
     * Agrega una app a la lista de bloqueadas.
     */
    suspend fun bloquearApp(packageName: String) = config.addBlockedApp(packageName)

    /**
     * Obtiene las URLs bloqueadas.
     */
    suspend fun obtenerUrlsBloquedas(): List<String> = config.getBlockedUrls()

    /**
     * Agrega una URL a la lista de bloqueadas.
     */
    suspend fun bloquearUrl(url: String) = config.addBlockedUrl(url)

    /**
     * Verifica si una app está bloqueada.
     */
    suspend fun estaAppBloqueada(packageName: String): Boolean =
        packageName in config.getBlockedApps()

    /**
     * Verifica si una URL está bloqueada.
     */
    suspend fun estaUrlBloqueada(url: String): Boolean =
        url.lowercase() in config.getBlockedUrls().map { it.lowercase() }
}
