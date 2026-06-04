package com.tuapp.productividad.core

import android.view.accessibility.AccessibilityEvent
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * ETAPA 2: Orquestador central que gestiona todos los handlers.
 * Recibe eventos de accesibilidad y los distribuye a los handlers correspondientes.
 */
class EventOrchestrator(
    private val config: ConfigPreferences,
    private val overlayManager: OverlayManager,
    private val coroutineScope: CoroutineScope
) {
    private val handlers = mutableListOf<ManejadorProductividad>()

    init {
        // Registra handlers disponibles
        handlers.add(SocialMediaHandler())
        handlers.add(BrowserHandler())
    }

    /**
     * Procesa un evento de accesibilidad y lo envía a los handlers correspondientes.
     */
    fun procesarEvento(evento: AccessibilityEvent, packageName: String) {
        coroutineScope.launch {
            // Encuentra handlers que manejan esta app
            val handlersAplicables = handlers.filter { packageName in it.targetApps }
            
            for (handler in handlersAplicables) {
                try {
                    handler.manejarEvento(evento, packageName, config, overlayManager)
                } catch (e: Exception) {
                    android.util.Log.e("EventOrchestrator", "Error en handler: ${e.message}")
                }
            }
        }
    }

    /**
     * Limpia todas las sesiones cuando cambia de app.
     */
    fun limpiarAlCambiarApp(packageName: String) {
        handlers.forEach { it.limpiarSesion() }
    }

    /**
     * Registra un handler personalizado.
     */
    fun agregarHandler(handler: ManejadorProductividad) {
        handlers.add(handler)
    }

    /**
     * Obtiene la lista de apps monitoreadas.
     */
    fun obtenerAppsMonitoreadas(): List<String> {
        return handlers.flatMap { it.targetApps }.distinct()
    }
}
