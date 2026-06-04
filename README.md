# 🎯 Productividad App - Control de Uso

Una app Android que ayuda a controlar el tiempo en redes sociales y sitios web bloqueados, con alertas progresivas.

## ✨ Características

- ✅ **3 Etapas Progresivas**: Advertencias a los 15s, 30s, 60s (configurable)
- ✅ **Bajo Consumo**: 0% CPU cuando la app no está activa
- ✅ **Redes Sociales Monitoreadas**: Instagram, TikTok, YouTube, Facebook, Twitter, Snapchat
- ✅ **Bloqueo de URLs**: Personaliza qué sitios web bloquear
- ✅ **Alertas Visuales + Audio**: Mensajes sobre la pantalla con sonido de advertencia
- ✅ **Interfaz Simple**: Configuración intuitiva en la UI

## 🏗️ Arquitectura

La app funciona en **3 etapas**:

1. **CONFIGURACIÓN** (ETAPA 1)
   - El usuario configura reglas en MainActivity
   - Define etapas, apps bloqueadas y URLs bloqueadas

2. **CAPTURA** (ETAPA 2)
   - MonitorAccessibilityService captura eventos
   - EventOrchestrator distribuye a los handlers
   - SocialMediaHandler y BrowserHandler cuentan tiempo

3. **EJECUCIÓN** (ETAPA 3)
   - OverlayManager muestra alertas
   - Reproduce audio de advertencia
   - Se auto-limpia después de 3 segundos

Ver `ARCHITECTURE.md` para más detalles.

## 📦 Compilar el APK

### Requisitos Previos
- **Android Studio** o **Android SDK** instalado
- **Gradle 8.0+**
- **Java 11+**

### Pasos para Compilar

#### 1. Clona o descarga el proyecto
```bash
cd /workspaces/soi
```

#### 2. Compila el APK de debug
```bash
./gradlew assembleDebug
```

**Salida:**
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`
- APK release: `app/build/outputs/apk/release/app-release.apk`

#### 3. Compila versión release (si quieres publicar)
```bash
./gradlew assembleRelease
```

### Opciones de Compilación

**Build verbose (ver detalles):**
```bash
./gradlew assembleDebug --info
```

**Limpiar antes de compilar:**
```bash
./gradlew clean assembleDebug
```

**Compilar e instalar en dispositivo:**
```bash
./gradlew installDebug
```

## 📱 Instalar en tu Teléfono

### Opción 1: Desde GitHub Codespace (Recomendado)
1. Compila el APK: `./gradlew assembleDebug`
2. El APK se encuentra en: `app/build/outputs/apk/debug/app-debug.apk`
3. **Descarga el archivo a tu PC/Mac**
4. Transfiere a tu teléfono (por correo, WhatsApp, Google Drive, etc.)
5. Abre en tu teléfono y toca "Instalar"

### Opción 2: Con ADB (si tienes dispositivo conectado por USB)
```bash
./gradlew installDebug
```

### Opción 3: Conecta tu teléfono a este Codespace
Si tienes Android Debug Bridge (ADB):
```bash
adb connect <TU_IP_DEL_TELEFONO>:5555
./gradlew installDebug
```

## 🔧 Configuración Inicial

Después de instalar:

1. **Abre "Productividad"**
2. **Haz clic en "Activar Accesibilidad"**
   - Vuelve a Ajustes > Accesibilidad > Slurt > ON
3. **Haz clic en "Solicitar Permisos de Overlay"**
4. **Configura tus reglas:**
   - Tiempo (segundos) + Mensaje + Audio
   - Ejemplo: `30s | ¡Llevas 30 segundos! | warning_30s`
5. **Agrega apps a bloquear:**
   - `com.instagram.android`
   - `com.ss.android.ugc.trill` (TikTok)
   - etc.
6. **Guarda URLs bloqueadas** (opcional)

## 🎮 Usar la App

### Para Desarrollador
**Ver logs en tiempo real:**
```bash
adb logcat -s "EventOrchestrator"
```

**Desinstalar:**
```bash
adb uninstall com.tuapp.productividad
```

### Para Usuario Normal
1. Configura las reglas en la app
2. Activa el servicio de accesibilidad
3. ¡Usa tu teléfono normalmente!
4. Verás alertas cuando cruces los tiempos configurados

## 📋 Troubleshooting

### "APK no se genera"
```bash
# Limpia y reintenta
./gradlew clean assembleDebug
```

### "Permisos denegados"
```bash
# Verifica permisos en AndroidManifest.xml
cat app/src/main/AndroidManifest.xml | grep "uses-permission"
```

### "Servicio no funciona"
- Verifica que la accesibilidad esté activada
- Revisa los permisos en Ajustes > Aplicaciones > Productividad

### Ver logs detallados
```bash
# Ver todos los logs
./gradlew build --debug

# Ver solo errores
adb logcat -s "*:E"
```

## 📊 Tamaño del APK

- **Debug APK**: ~8-15 MB
- **Release APK**: ~3-5 MB (optimizado)

## 🔐 Privacidad

- ✅ No guarda historial de uso
- ✅ No envía datos a servidores
- ✅ Todo se procesa localmente
- ✅ Solo accede a eventos de accesibilidad

## 🚀 Próximas Versiones

- [ ] Tema oscuro
- [ ] Estadísticas semanales
- [ ] Pausas configurables
- [ ] Aplicaciones personalizadas
- [ ] Sincronización con Google Drive (opcional)

## 🐛 Reportar Bugs

Si encuentras un error:
1. Describe qué hacía cuando pasó
2. Incluye los logs: `adb logcat > logs.txt`
3. Menciona tu versión de Android
4. Abre un issue en GitHub

## 💬 Soporte

- 📖 Lee `ARCHITECTURE.md` para entender el código
- 🔍 Busca `TODO` en el código para funciones futuras
- ⭐ Dale una estrella en GitHub si te gusta

## 📄 Licencia

MIT - Libre para usar, modificar y distribuir

---

**¿Preguntas?** Abre un issue en GitHub o contacta al desarrollador.

**¿Mejoras?** ¡Haz un Pull Request!
