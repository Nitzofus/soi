package com.tuapp.productividad.ui

import android.content.Context
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import com.tuapp.productividad.R

/**
 * ETAPA 3: Gestor de overlays que muestra advertencias sobre la pantalla del usuario.
 * Maneja la visualización de mensajes y reproducción de audio de advertencia.
 */
class OverlayManager(private val context: Context) {

    private var overlayView: View? = null
    private var mediaPlayer: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private var overlayActivo = false

    fun mostrarOverlay(mensaje: String, audioFileName: String) {
        if (overlayActivo) return
        overlayActivo = true

        handler.post {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                ?: return@post

            val inflater = LayoutInflater.from(context)
            overlayView = inflater.inflate(R.layout.overlay_warning, null).apply {
                findViewById<TextView>(R.id.tv_overlay_mensaje).text = mensaje
                setBackgroundColor(
                    context.getColor(com.google.android.material.R.color.design_default_color_error)
                )
                alpha = 0.9f
                elevation = 10f
            }

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                android.graphics.PixelFormat.TRANSLUCENT
            )

            try {
                windowManager.addView(overlayView, params)
            } catch (e: Exception) {
                overlayActivo = false
                return@post
            }

            reproducirAudio(audioFileName)

            handler.postDelayed({
                ocultarOverlay()
            }, 3000L)
        }
    }

    fun ocultarOverlay() {
        handler.post {
            val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            overlayView?.let { view ->
                try {
                    windowManager?.removeView(view)
                } catch (_: Exception) {
                }
            }
            overlayView = null
            overlayActivo = false
            detenerAudio()
        }
    }

    private fun reproducirAudio(audioFileName: String) {
        if (audioFileName.isBlank()) return

        try {
            detenerAudio()
            val resId = context.resources.getIdentifier(
                audioFileName, "raw", context.packageName
            )
            mediaPlayer = if (resId != 0) {
                MediaPlayer.create(context, resId)
            } else {
                MediaPlayer().apply {
                    setDataSource(audioFileName)
                    prepare()
                }
            }
            mediaPlayer?.setOnCompletionListener {
                it.release()
                if (mediaPlayer == it) mediaPlayer = null
            }
            mediaPlayer?.start()
        } catch (_: Exception) {
        }
    }

    private fun detenerAudio() {
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun destruir() {
        handler.removeCallbacksAndMessages(null)
        ocultarOverlay()
    }
}
