package com.tuapp.productividad.core

import android.view.accessibility.AccessibilityEvent
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager

class RedesManejador(
    override val targetApps: List<String>
) : ManejadorProductividad {

    private data class Sesion(
        var tiempoAcumulado: Long = 0L,
        var ultimoTimestamp: Long = 0L,
        var etapasMostradas: MutableSet<String> = mutableSetOf()
    )

    private val sesiones = mutableMapOf<String, Sesion>()
    private val umbralReinicioMs = 3000L

    override suspend fun manejarEvento(
        evento: AccessibilityEvent,
        packageName: String,
        config: ConfigPreferences,
        overlayManager: OverlayManager
    ) {
        val sesion = sesiones.getOrPut(packageName) { Sesion() }
        val ahora = System.currentTimeMillis()

        if (sesion.ultimoTimestamp == 0L) {
            sesion.ultimoTimestamp = ahora
            return
        }

        val delta = ahora - sesion.ultimoTimestamp
        sesion.ultimoTimestamp = ahora

        if (delta > umbralReinicioMs) {
            sesion.tiempoAcumulado = 0L
            sesion.etapasMostradas.clear()
            return
        }

        sesion.tiempoAcumulado += delta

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
