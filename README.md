# EcolimApp

Breve guía de referencia del proyecto y las credenciales de prueba utilizadas en la app.

## Credenciales de prueba
- Usuario 1: correo `trabajador@ecolim.com`, contraseña `123456`
- Usuario 2: correo `mercedes@ecolim.com`, contraseña `meche12345`

## Estructura rápida
- `app/`: módulo Android principal.
- `app/src/main/res/`: recursos (layouts, drawables, valores).
- `app/src/main/java/`: código Kotlin/Java de la aplicación.

## Construcción y ejecución
Desde la raíz del proyecto:
```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug
```
O bien ejecutar el target `app` desde Android Studio en un emulador/dispositivo.

## Notas
- Las credenciales de prueba anteriores son las usadas actualmente para ingresar a la app.
- Si cambias las credenciales en backend/Firebase, actualiza este archivo para mantenerlo sincronizado.

