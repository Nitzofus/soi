package com.tuapp.productividad.core

import android.view.accessibility.AccessibilityEvent
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager

/**
 * DEPRECATED - No se usa en la nueva arquitectura.
 * Reemplazado por BrowserHandler.kt
 * 
 * Esta clase se mantiene solo para compatibilidad.
 */
@Deprecated("Use BrowserHandler instead")
class ChromeManejador(
    override val targetApps: List<String> = emptyList()
) : ManejadorProductividad {

    override suspend fun manejarEvento(
        evento: AccessibilityEvent,
        packageName: String,
        config: ConfigPreferences,
        overlayManager: OverlayManager
    ) {
        // Ya no se usa
    }

    override fun limpiarSesion() {
        // Ya no se usa
    }
}
