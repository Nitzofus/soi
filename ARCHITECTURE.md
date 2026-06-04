# Arquitectura de 3 Etapas - Productividad App

## 📋 Descripción General

La app está organizada en **3 etapas claramente separadas** para máxima claridad y mantenibilidad:

```
ETAPA 1: CONFIGURACIÓN          ETAPA 2: CAPTURA              ETAPA 3: EJECUCIÓN
┌──────────────────────┐        ┌──────────────────────┐      ┌──────────────────────┐
│  MainActivity.kt     │        │ MonitorAccessibility │      │  OverlayManager      │
│ (UI de Configuración)│        │ Service.kt           │      │ (Mostrar Alertas)    │
│                      │        │ (Recibe Eventos)     │      │                      │
│ - Crear reglas       │        │                      │      │ - Mensaje visual     │
│ - Bloquear apps      │        │                      │      │ - Audio              │
│ - Bloquear URLs      │        │                      │      │ - Animaciones        │
└──────┬───────────────┘        └──────────┬───────────┘      └──────────────────────┘
       │                                   │
       │                                   │
       ▼                                   ▼
┌──────────────────────┐        ┌──────────────────────┐
│ConfigPreferences.kt  │        │ EventOrchestrator.kt │
│(SharedPreferences)   │        │ (Distribuye Eventos) │
│                      │        │                      │
│ - getStages()        │        │ - SocialMediaHandler │
│ - getBlockedApps()   │        │ - BrowserHandler     │
│ - getBlockedUrls()   │        │                      │
└──────────────────────┘        └──────────────────────┘
```

---

## 🎯 Etapa 1: CONFIGURACIÓN

**Componentes:**
- `MainActivity.kt` - Interfaz gráfica
- `ConfigPreferences.kt` - Persistencia de datos
- `RuleManager.kt` - Gestor de reglas

**Responsabilidades:**
- El usuario configura las reglas
- Guarda datos en SharedPreferences
- Valida entrada de usuario

**Flujo:**
1. Usuario abre la app
2. Ingresa etapas (tiempos, mensajes, audios)
3. Agrega apps a bloquear
4. Agrega URLs bloqueadas
5. Los datos se guardan automáticamente

**Ejemplo:**
```kotlin
// Usuario configura una etapa
config.addStage(
    timeSeconds = 30,
    message = "¡Llevas 30 segundos!",
    audioFileName = "warning_30s"
)

// La app guarda esto en SharedPreferences
```

---

## 📱 Etapa 2: CAPTURA

**Componentes:**
- `MonitorAccessibilityService.kt` - Servicio de accesibilidad
- `EventOrchestrator.kt` - Distribuidor de eventos
- `SocialMediaHandler.kt` - Maneja redes sociales
- `BrowserHandler.kt` - Maneja navegadores

**Responsabilidades:**
- Captura eventos de accesibilidad del sistema
- Identifica cuándo el usuario está en una app monitoreada
- Distribuye eventos a los handlers correspondientes
- Monitorea tiempo de uso acumulado

**Flujo:**
1. Usuario abre Instagram (o cualquier app monitoreada)
2. MonitorAccessibilityService captura el evento `TYPE_WINDOW_STATE_CHANGED`
3. El servicio envía el evento al EventOrchestrator
4. El orquestrador identifica que es Instagram
5. Llama al SocialMediaHandler correspondiente
6. El handler acumula tiempo y verifica contra las reglas

**Ejemplo:**
```kotlin
// Cuando el usuario está viendo Instagram
override fun onAccessibilityEvent(event: AccessibilityEvent) {
    val packageName = "com.instagram.android"
    
    // ETAPA 2: El orquestrador procesa el evento
    orchestrator.procesarEvento(event, packageName)
}
```

---

## ⚠️ Etapa 3: EJECUCIÓN

**Componentes:**
- `OverlayManager.kt` - Muestra alertas visuales y de audio

**Responsabilidades:**
- Muestra mensaje sobre la pantalla (overlay)
- Reproduce audio de advertencia
- Limpia la alerta después de 3 segundos

**Flujo:**
1. El SocialMediaHandler detecta que se cumplió una regla
   - Ejemplo: Usuario ha estado 30 segundos en Instagram
2. Verifica que la etapa no se haya mostrado ya
3. Llama a `overlayManager.mostrarOverlay(mensaje, audio)`
4. OverlayManager:
   - Crea una vista overlay
   - La coloca sobre todas las apps
   - Reproduce el audio
   - Después de 3s, desaparece

**Ejemplo:**
```kotlin
// El handler ejecuta la regla
if (sesion.tiempoAcumulado >= 30000L) {
    // ETAPA 3: Muestra la alerta
    overlayManager.mostrarOverlay(
        mensaje = "¡Llevas 30 segundos!",
        audioFileName = "warning_30s"
    )
}
```

---

## 🔄 Flujo Completo de Uso

### Día 1: Usuario configura la app (ETAPA 1)
```
✅ Abre "Productividad"
✅ Crea 3 etapas:
   - 15s: "⚠️ Ya pasaron 15 segundos"
   - 30s: "⚠️ 30 segundos es mucho"
   - 60s: "❌ DEMASIADO TIEMPO"
✅ Agrega "com.instagram.android" a bloquear
✅ Guarda todo
```

### Día 2: Usuario usa su teléfono (ETAPA 2 + 3)
```
✅ Abre Instagram
  ↓
✅ MonitorAccessibilityService lo detecta (ETAPA 2)
✅ EventOrchestrator recibe el evento
✅ SocialMediaHandler empieza a contar tiempo
  ↓
⏱️ Pasan 15 segundos...
✅ SocialMediaHandler verifica reglas
✅ Cumple: tiempo >= 15s
✅ Llama a OverlayManager (ETAPA 3)
✅ Aparece un overlay con "⚠️ Ya pasaron 15 segundos" + sonido
✅ Desaparece en 3 segundos
  ↓
⏱️ Pasan más 15 segundos (total 30s)...
✅ Se muestra siguiente alerta...
```

---

## 📂 Estructura de Directorios

```
src/main/java/com/tuapp/productividad/
├── ui/
│   ├── MainActivity.kt           ← ETAPA 1
│   └── OverlayManager.kt          ← ETAPA 3
├── core/
│   ├── ManejadorProductividad.kt  ← Interface
│   ├── SocialMediaHandler.kt      ← ETAPA 2
│   ├── BrowserHandler.kt          ← ETAPA 2
│   └── EventOrchestrator.kt       ← ETAPA 2
├── data/
│   ├── ConfigPreferences.kt       ← ETAPA 1
│   └── RuleManager.kt             ← ETAPA 1
└── service/
    └── MonitorAccessibilityService.kt ← ETAPA 2
```

---

## 🔧 Cómo Extender la App

### Agregar un nuevo handler (Ej: WhatsApp)
```kotlin
class WhatsAppHandler : ManejadorProductividad {
    override val targetApps = listOf("com.whatsapp")
    
    override suspend fun manejarEvento(
        evento: AccessibilityEvent,
        packageName: String,
        config: ConfigPreferences,
        overlayManager: OverlayManager
    ) {
        // Tu lógica aquí
    }
    
    override fun limpiarSesion() {
        // Limpia cuando cambia de app
    }
}

// En EventOrchestrator.kt, agregar en init():
handlers.add(WhatsAppHandler())
```

### Agregar una nueva regla
```kotlin
// ETAPA 1: Usuario crea la regla
config.addStage(
    timeSeconds = 45,
    message = "⏰ 45 segundos en la app",
    audioFileName = "warning_45s"
)
// ¡Automáticamente se usa en ETAPA 2!
```

### Personalizar el overlay
Editar `R.layout.overlay_warning` para cambiar:
- Color
- Posición
- Animación
- Tamaño

---

## ⚙️ Permisos Necesarios

```xml
<!-- En AndroidManifest.xml -->
<uses-permission android:name="android.permission.BIND_ACCESSIBILITY_SERVICE" />
<uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
```

---

## 🚀 Compilar y Probar

### Compilar APK
```bash
./gradlew assembleDebug
# APK en: app/build/outputs/apk/debug/app-debug.apk
```

### Instalar en dispositivo
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Habilitar servicio de accesibilidad
```
Ajustes > Accesibilidad > Slurt > ON
```

---

## 💡 Notas Importantes

1. **Bajo consumo de CPU**: El servicio solo procesa eventos cuando hay cambios
2. **Privacidad**: No guarda historial de uso, solo procesa en tiempo real
3. **Modular**: Fácil agregar nuevas reglas y handlers
4. **Escalable**: La arquitectura permite agregar nuevas etapas en el futuro

---

## 📝 Próximas Mejoras

- [ ] Estadísticas de uso por app
- [ ] Reportes diarios/semanales
- [ ] Temas personalizados para overlays
- [ ] Sonidos personalizados
- [ ] Horarios de descanso configurables
- [ ] Sincronización con cloud (opcional)
