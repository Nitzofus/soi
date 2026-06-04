package com.tuapp.productividad.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.tuapp.productividad.core.EventOrchestrator
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * ETAPA 2: Servicio de accesibilidad que captura eventos de aplicaciones.
 * Recibe eventos de Android y los envía al orquestrador de eventos.
 */
class MonitorAccessibilityService : AccessibilityService() {

    private lateinit var config: ConfigPreferences
    private lateinit var overlayManager: OverlayManager
    private lateinit var orchestrator: EventOrchestrator
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private var currentPackage = ""

    override fun onCreate() {
        super.onCreate()
        config = ConfigPreferences(this)
        overlayManager = OverlayManager(this)
        
        // Inicializa el orquestador de eventos (ETAPA 2)
        orchestrator = EventOrchestrator(config, overlayManager, scope)
        
        startForegroundService()
    }

    private fun startForegroundService() {
        try {
            startService(Intent(this, PrevencionKillService::class.java))
        } catch (_: Exception) {
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return

        // ETAPA 2: Captura el evento
        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                // Detecta cambio de app y limpia sesiones anteriores
                if (packageName != currentPackage) {
                    currentPackage = packageName
                    orchestrator.limpiarAlCambiarApp(packageName)
                }
                // Procesa el evento con el orquestador
                orchestrator.procesarEvento(event, packageName)
            }
            AccessibilityEvent.TYPE_VIEW_SCROLLED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                // Procesa eventos de scroll y cambios de contenido
                orchestrator.procesarEvento(event, packageName)
            }
        }
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        overlayManager.destruir()
        scope.launch {
            try {
                stopService(Intent(this@MonitorAccessibilityService, PrevencionKillService::class.java))
            } catch (_: Exception) {
            }
        }
        super.onDestroy()
    }
}
