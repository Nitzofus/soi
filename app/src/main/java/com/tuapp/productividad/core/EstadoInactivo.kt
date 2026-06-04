package com.tuapp.productividad.core

import android.view.accessibility.AccessibilityEvent
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager

/**
 * DEPRECATED - No se usa en la nueva arquitectura.
 * Reemplazado por EventOrchestrator.
 */
@Deprecated("Use EventOrchestrator instead")
class EstadoInactivo : ManejadorProductividad {

    override val targetApps: List<String> get() = emptyList()

    override suspend fun manejarEvento(
        evento: AccessibilityEvent,
        packageName: String,
        config: ConfigPreferences,
        overlayManager: OverlayManager
    ) {
    }

    override fun limpiarSesion() {
    }
}
