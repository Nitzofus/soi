package com.tuapp.productividad.core

import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.ui.OverlayManager

class ChromeManejador(
    override val targetApps: List<String> = listOf("com.android.chrome")
) : ManejadorProductividad {

    private var ultimaUrl = ""
    private val patronesBloqueo = listOf(
        "porn", "xxx", "xvideos", "xnxx", "redtube", "onlyfans",
        "stripchat", "chaturbate", "adult", "sex", "porno",
        "instagram.com", "tiktok.com", "facebook.com",
        "youtube.com/shorts", "twitter.com", "x.com"
    )
    private var urlsPersonalizadas: List<String> = emptyList()

    fun actualizarUrlsPersonalizadas(urls: List<String>) {
        urlsPersonalizadas = urls
    }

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
        if (url == ultimaUrl) return
        ultimaUrl = url

        val urlLower = url.lowercase()
        val bloqueada = patronesBloqueo.any { urlLower.contains(it) } ||
                urlsPersonalizadas.any { urlLower.contains(it.lowercase()) }

        if (bloqueada) {
            val stages = config.getStages()
            val stage = stages.firstOrNull()
            val mensaje = stage?.message ?: "URL bloqueada detectada"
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
