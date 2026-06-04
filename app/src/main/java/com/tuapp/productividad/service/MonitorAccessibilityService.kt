package com.tuapp.productividad.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.tuapp.productividad.core.ChromeManejador
import com.tuapp.productividad.core.EstadoInactivo
import com.tuapp.productividad.core.ManejadorProductividad
import com.tuapp.productividad.core.RedesManejador
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class MonitorAccessibilityService : AccessibilityService() {

    private lateinit var config: ConfigPreferences
    private lateinit var overlayManager: OverlayManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val manejadores = mutableListOf<ManejadorProductividad>()
    private val estadoInactivo = EstadoInactivo()
    private var currentPackage = ""

    override fun onCreate() {
        super.onCreate()
        config = ConfigPreferences(this)
        overlayManager = OverlayManager(this)
        initManejadores()
        startForegroundService()
    }

    private fun initManejadores() {
        manejadores.clear()
        manejadores.add(
            RedesManejador(
                listOf(
                    "com.instagram.android",
                    "com.ss.android.ugc.trill",
                    "com.zhiliaoapp.musically",
                    "com.google.android.youtube",
                    "com.facebook.katana",
                    "com.twitter.android",
                    "com.snapchat.android"
                )
            )
        )
        manejadores.add(ChromeManejador())
        scope.launch {
            cargarUrlsPersonalizadas()
        }
    }

    private suspend fun cargarUrlsPersonalizadas() {
        val urls = config.getBlockedUrls()
        for (m in manejadores) {
            if (m is ChromeManejador) {
                m.actualizarUrlsPersonalizadas(urls)
            }
        }
    }

    private fun startForegroundService() {
        try {
            startService(Intent(this, PrevencionKillService::class.java))
        } catch (_: Exception) {
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val packageName = event.packageName?.toString() ?: return

        when (event.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                if (packageName != currentPackage) {
                    currentPackage = packageName
                    manejadores.forEach { it.limpiarSesion() }
                }
                if (packageName == "com.android.chrome") {
                    val manejador = obtenerManejador(packageName)
                    scope.launch {
                        manejador.manejarEvento(event, packageName, config, overlayManager)
                    }
                }
            }
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> {
                val manejador = obtenerManejador(packageName)
                if (manejador !== estadoInactivo) {
                    scope.launch {
                        manejador.manejarEvento(event, packageName, config, overlayManager)
                    }
                }
            }
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                if (packageName == "com.android.chrome") {
                    val manejador = obtenerManejador(packageName)
                    scope.launch {
                        manejador.manejarEvento(event, packageName, config, overlayManager)
                    }
                }
            }
        }
    }

    private fun obtenerManejador(packageName: String): ManejadorProductividad {
        return manejadores.firstOrNull { it.targetApps.contains(packageName) }
            ?: estadoInactivo
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        overlayManager.destruir()
        manejadores.forEach { it.limpiarSesion() }
        scope.launch {
            try {
                stopService(Intent(this@MonitorAccessibilityService, PrevencionKillService::class.java))
            } catch (_: Exception) {
            }
        }
        super.onDestroy()
    }
}
