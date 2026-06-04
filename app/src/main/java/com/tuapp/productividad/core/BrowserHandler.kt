package com.tuapp.productividad.core

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager

/**
 * ETAPA 2: Captura de eventos de navegadores web.
 * Monitorea URLs y bloquea contenido según reglas.
 */
class BrowserHandler(
    override val targetApps: List<String> = listOf(
        "com.android.chrome",
        "com.chrome.beta",
        "com.brave.browser",
        "org.mozilla.firefox"
    )
) : ManejadorProductividad {

    private var ultimaUrl = ""

    // Patrones por defecto
    private val patronesBloqueoDefecto = listOf(
        "porn", "xxx", "xvideos", "xnxx", "redtube", "onlyfans",
        "stripchat", "chaturbate", "adult", "sex", "porno"
    )

    override suspend fun manejarEvento(
        evento: AccessibilityEvent,
        packageName: String,
        config: ConfigPreferences,
        overlayManager: OverlayManager
    ) {
        if (evento.eventType != AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED &&
            evento.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        ) return

        val url = extraerUrl(evento) ?: return
        if (url == ultimaUrl) return // Evita procesar la misma URL
        ultimaUrl = url

        // Verifica contra patrones por defecto y URLs personalizadas
        val urlLower = url.lowercase()
        val urlsBloqueadas = config.getBlockedUrls()
        
        val bloqueada = patronesBloqueoDefecto.any { urlLower.contains(it) } ||
                urlsBloqueadas.any { urlLower.contains(it.lowercase()) }

        if (bloqueada) {
            // ETAPA 3: Ejecución - Muestra alerta
            val stages = config.getStages()
            val stage = stages.firstOrNull()
            val mensaje = stage?.message ?: "URL bloqueada: contenido no permitido"
            val audio = stage?.audioFileName ?: ""
            overlayManager.mostrarOverlay(mensaje, audio)
        }
    }

    override fun limpiarSesion() {
        ultimaUrl = ""
    }

    private fun extraerUrl(evento: AccessibilityEvent): String? {
        val source = evento.source ?: return evento.text?.joinToString("")?.takeIf { it.startsWith("http") }
        return buscarUrlEnNodo(source)
    }

    private fun buscarUrlEnNodo(nodo: AccessibilityNodeInfo): String? {
        val texto = nodo.text?.toString()
        if (texto != null && texto.startsWith("http")) return texto

        for (i in 0 until nodo.childCount) {
            val hijo = nodo.getChild(i) ?: continue
            val resultado = buscarUrlEnNodo(hijo)
            if (resultado != null) {
                hijo.recycle()
                return resultado
            }
            hijo.recycle()
        }
        return null
    }
}
