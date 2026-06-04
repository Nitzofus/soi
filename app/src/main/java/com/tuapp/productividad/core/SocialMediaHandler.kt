package com.tuapp.productividad.core

import android.view.accessibility.AccessibilityEvent
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager

/**
 * ETAPA 2: Captura de eventos de aplicaciones de redes sociales.
 * Monitorea cambios en apps como Instagram, TikTok, YouTube, etc.
 */
class SocialMediaHandler(
    override val targetApps: List<String> = listOf(
        "com.instagram.android",
        "com.ss.android.ugc.trill",
        "com.zhiliaoapp.musically",
        "com.google.android.youtube",
        "com.facebook.katana",
        "com.twitter.android",
        "com.snapchat.android"
    )
) : ManejadorProductividad {

    private data class Sesion(
        var tiempoAcumulado: Long = 0L,
        var ultimoTimestamp: Long = 0L,
        var etapasMostradas: MutableSet<String> = mutableSetOf()
    )

    private val sesiones = mutableMapOf<String, Sesion>()
    private val umbralReinicioMs = 3000L // Reinicia si no hay actividad por 3s

    override suspend fun manejarEvento(
        evento: AccessibilityEvent,
        packageName: String,
        config: ConfigPreferences,
        overlayManager: OverlayManager
    ) {
        val sesion = sesiones.getOrPut(packageName) { Sesion() }
        val ahora = System.currentTimeMillis()

        // Primera captura
        if (sesion.ultimoTimestamp == 0L) {
            sesion.ultimoTimestamp = ahora
            return
        }

        val delta = ahora - sesion.ultimoTimestamp
        sesion.ultimoTimestamp = ahora

        // Si pasó demasiado tiempo, reinicia la sesión
        if (delta > umbralReinicioMs) {
            sesion.tiempoAcumulado = 0L
            sesion.etapasMostradas.clear()
            return
        }

        // Acumula tiempo
        sesion.tiempoAcumulado += delta

        // ETAPA 3: Ejecución - Muestra alertas según las reglas (etapas)
        val stages = config.getStages()
        for (stage in stages) {
            val umbralMs = stage.timeSeconds * 1000L
            if (sesion.tiempoAcumulado >= umbralMs && stage.id !in sesion.etapasMostradas) {
                sesion.etapasMostradas.add(stage.id)
                overlayManager.mostrarOverlay(stage.message, stage.audioFileName)
            }
        }
    }

    override fun limpiarSesion() {
        sesiones.clear()
    }

    fun limpiarSesion(packageName: String) {
        sesiones.remove(packageName)
    }
}
