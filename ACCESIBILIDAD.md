# Mejora de accesibilidad visual

En el inicio de sesión o en Perfil, abrir Accesibilidad · Tamaño del texto y elegir Normal (100 %), Mediano (115 %), Grande (130 %) o Extragrande (150 %). El cambio es inmediato, se guarda en el dispositivo y permanece al cerrar sesión. Normal respeta el tamaño del sistema; los demás multiplican ese tamaño. No se cambian las APIs ni las reglas de negocio.

Se adaptaron alturas mínimas de botones, el selector de roles y las celdas del calendario para reducir recortes. Los niveles grandes pueden necesitar más desplazamiento vertical. No se garantiza ausencia de recortes en todas las combinaciones de pantalla y tamaño del sistema sin pruebas visuales.

## Verificación en Windows
Abrir la carpeta en Android Studio, configurar el SDK y las claves originales en local.properties si se necesitan las APIs. Desde PowerShell ejecutar ` .\gradlew.bat assembleDebug ` y ` .\gradlew.bat testDebugUnitTest `. Instalar la APK generada en app/build/outputs/apk/debug/.

Comprobar cada nivel en login, servicios, detalle, calendario, notificaciones, perfil y edición; probar pantalla pequeña, Android con fuente grande, cambio ES/EN, cierre y reapertura, cierre de sesión y restablecimiento. Verificar que los botones siguen accesibles y que no se recortan textos críticos.

La APK antigua de release se excluyó para no confundirla con una compilación de esta mejora. No se ha compilado ni ejecutado en el entorno de edición (no dispone del SDK Android).
