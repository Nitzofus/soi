#!/bin/bash

# Script de compilación para Productividad App

cd /workspaces/soi

echo "=== Productividad App - Build Script ==="
echo ""

echo "✅ Paso 1: Limpiando compilaciones anteriores..."
./gradlew clean --quiet 2>/dev/null || true

echo "✅ Paso 2: Descargando dependencias..."
./gradlew dependencies --quiet 2>/dev/null || true

echo "✅ Paso 3: Compilando Debug APK..."
echo ""

if ./gradlew assembleDebug -x lint; then
    echo ""
    echo "✅ ¡COMPILACIÓN EXITOSA!"
    echo ""
    ls -lh app/build/outputs/apk/debug/*.apk
    echo ""
    echo "📍 Ubicación: app/build/outputs/apk/debug/app-debug.apk"
else
    echo ""
    echo "❌ Error de compilación. Mostrando detalles..."
    ./gradlew assembleDebug
fi
