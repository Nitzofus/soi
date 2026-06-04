package com.tuapp.productividad.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.tuapp.productividad.R
import com.tuapp.productividad.data.ConfigPreferences
import com.tuapp.productividad.data.Stage
import kotlinx.coroutines.launch

/**
 * ETAPA 1: Interfaz de configuración donde el usuario define las reglas.
 * Permite al usuario:
 * - Configurar etapas (advertencias progresivas)
 * - Establecer apps a bloquear
 * - Definir URLs bloqueadas
 */
class MainActivity : AppCompatActivity() {

    private lateinit var config: ConfigPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        config = ConfigPreferences(this)

        configurarBotonServicio()
        configurarBotonOverlay()
        configurarAgregarEtapa()
        configurarAgregarApp()
        configurarAgregarUrl()
    }

    override fun onResume() {
        super.onResume()
        refrescarListas()
    }

    private fun configurarBotonServicio() {
        findViewById<Button>(R.id.btn_iniciar_servicio).setOnClickListener {
            try {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                Toast.makeText(this, "Activa 'Slurt' en Accesibilidad", Toast.LENGTH_LONG).show()
            } catch (_: Exception) {
                Toast.makeText(this, "Abre Ajustes > Accesibilidad > Slurt", Toast.LENGTH_LONG).show()
            }
        }
    }

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        if (Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Permiso de overlay concedido", Toast.LENGTH_SHORT).show()
        }
    }

    private fun configurarBotonOverlay() {
        findViewById<Button>(R.id.btn_solicitar_overlay).setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                !Settings.canDrawOverlays(this)
            ) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                overlayPermissionLauncher.launch(intent)
            } else {
                Toast.makeText(this, "Permiso de overlay ya concedido", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurarAgregarEtapa() {
        findViewById<Button>(R.id.btn_agregar_etapa).setOnClickListener {
            val tiempo = findViewById<TextInputEditText>(R.id.et_tiempo).text.toString()
            val mensaje = findViewById<TextInputEditText>(R.id.et_mensaje).text.toString()
            val audio = findViewById<TextInputEditText>(R.id.et_audio).text.toString()

            if (tiempo.isBlank() || mensaje.isBlank()) {
                Toast.makeText(this, "Tiempo y mensaje son obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                config.addStage(tiempo.toIntOrNull() ?: return@launch, mensaje, audio)
                findViewById<TextInputEditText>(R.id.et_tiempo).text?.clear()
                findViewById<TextInputEditText>(R.id.et_mensaje).text?.clear()
                findViewById<TextInputEditText>(R.id.et_audio).text?.clear()
                refrescarListas()
                Toast.makeText(this@MainActivity, "Etapa agregada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurarAgregarApp() {
        findViewById<Button>(R.id.btn_agregar_app).setOnClickListener {
            val app = findViewById<TextInputEditText>(R.id.et_app).text.toString()
            if (app.isBlank()) return@setOnClickListener

            lifecycleScope.launch {
                config.addBlockedApp(app.trim())
                findViewById<TextInputEditText>(R.id.et_app).text?.clear()
                refrescarListas()
                Toast.makeText(this@MainActivity, "App agregada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun configurarAgregarUrl() {
        findViewById<Button>(R.id.btn_agregar_url).setOnClickListener {
            val url = findViewById<TextInputEditText>(R.id.et_url).text.toString()
            if (url.isBlank()) return@setOnClickListener

            lifecycleScope.launch {
                config.addBlockedUrl(url.trim().lowercase())
                findViewById<TextInputEditText>(R.id.et_url).text?.clear()
                refrescarListas()
                Toast.makeText(this@MainActivity, "URL bloqueada agregada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun refrescarListas() {
        lifecycleScope.launch {
            val stages = config.getStages()
            val apps = config.getBlockedApps()
            val urls = config.getBlockedUrls()

            findViewById<RecyclerView>(R.id.rv_etapas).apply {
                layoutManager = LinearLayoutManager(this@MainActivity)
                adapter = EtapasAdapter(stages, config, this@MainActivity)
            }
            findViewById<RecyclerView>(R.id.rv_apps).apply {
                layoutManager = LinearLayoutManager(this@MainActivity)
                adapter = AppsAdapter(apps) { app ->
                    lifecycleScope.launch {
                        config.removeBlockedApp(app)
                        refrescarListas()
                    }
                }
            }
            findViewById<RecyclerView>(R.id.rv_urls).apply {
                layoutManager = LinearLayoutManager(this@MainActivity)
                adapter = AppsAdapter(urls) { url ->
                    lifecycleScope.launch {
                        config.removeBlockedUrl(url)
                        refrescarListas()
                    }
                }
            }
        }
    }

    class EtapasAdapter(
        private val items: List<Stage>,
        private val config: ConfigPreferences,
        private val activity: AppCompatActivity
    ) : RecyclerView.Adapter<EtapasAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_2, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val stage = items[position]
            holder.text1.text = "${stage.timeSeconds}s - ${stage.message}"
            holder.text2.text = if (stage.audioFileName.isNotBlank()) "\uD83D\uDD0A $stage.audioFileName" else "Sin audio"

            holder.itemView.setOnClickListener {
                mostrarDialogoEditar(stage)
            }
            holder.itemView.setOnLongClickListener {
                activity.lifecycleScope.launch {
                    config.removeStage(stage.id)
                    activity.refrescarListas()
                    Toast.makeText(activity, "Etapa eliminada", Toast.LENGTH_SHORT).show()
                }
                true
            }
        }

        override fun getItemCount() = items.size

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val text1: TextView = view.findViewById(android.R.id.text1)
            val text2: TextView = view.findViewById(android.R.id.text2)
        }

        private fun mostrarDialogoEditar(stage: Stage) {
            val container = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 24)
            }

            val tiempoEdit = TextInputEditText(activity).apply {
                setText(stage.timeSeconds.toString())
                hint = "Tiempo (segundos)"
                inputType = android.text.InputType.TYPE_CLASS_NUMBER
            }
            val mensajeEdit = TextInputEditText(activity).apply {
                setText(stage.message)
                hint = "Mensaje"
            }
            val audioEdit = TextInputEditText(activity).apply {
                setText(stage.audioFileName)
                hint = "Audio (nombre sin extensión)"
            }

            container.addView(tiempoEdit)
            container.addView(mensajeEdit)
            container.addView(audioEdit)

            AlertDialog.Builder(activity)
                .setTitle("Editar Etapa")
                .setView(container)
                .setPositiveButton("Guardar") { _, _ ->
                    val t = tiempoEdit.text.toString().toIntOrNull() ?: return@setPositiveButton
                    val m = mensajeEdit.text.toString()
                    val a = audioEdit.text.toString()
                    activity.lifecycleScope.launch {
                        config.updateStage(stage.id, t, m, a)
                        activity.refrescarListas()
                        Toast.makeText(activity, "Etapa actualizada", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    class AppsAdapter(
        private val items: List<String>,
        private val onDelete: (String) -> Unit
    ) : RecyclerView.Adapter<AppsAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(android.R.layout.simple_list_item_1, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.text.text = item
            holder.itemView.setOnLongClickListener {
                onDelete(item)
                true
            }
        }

        override fun getItemCount() = items.size

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val text: TextView = view.findViewById(android.R.id.text1)
        }
    }
}
