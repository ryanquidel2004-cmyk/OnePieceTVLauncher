# One Piece TV Launcher

Launcher personalizado para Android TV inspirado en One Piece.

## Características implementadas
- Detección automática de aplicaciones instaladas (LEANBACK_LAUNCHER)
- Filas de apps con foco y escala al seleccionar
- Apertura de apps con OK del mando
- Fondo panorámico del Thousand Sunny (imagen generada)
- Logo personalizado
- Hora, fecha y estado Wi-Fi
- Secciones: Tripulación, Grand Line, Tesoros, Wanted, etc.
- Compatible como launcher predeterminado (intent-filter HOME)

## Pendiente / Mejoras
- Buscador completo con TextField y filtro en tiempo real + voz
- Persistencia de favoritos con SharedPreferences
- Animaciones más avanzadas (olas, etc.)
- Más personalización de colores/fondos
- Optimización de memoria para iconos

## Cómo compilar y generar APK

1. Instala Android Studio (Arctic Fox o superior recomendado, con SDK 34).
2. Abre el proyecto: File > Open > selecciona la carpeta `OnePieceTVLauncher`.
3. Sincroniza Gradle (puede pedir descargar dependencias).
4. Conecta tu Android TV o usa emulador TV (API 21+).
5. Run > Run 'app' o Build > Build Bundle(s) / APK(s) > Build APK(s).
6. El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Instalación en Android TV
1. Transfiere el APK al televisor (USB, ADB, o app como Send Files).
2. Habilita "Fuentes desconocidas" en Ajustes > Seguridad.
3. Instala el APK.
4. Ve a Ajustes > Apps > Inicio > selecciona "One Piece Launcher" como pantalla de inicio predeterminada.
5. Reinicia o presiona Home.

## Notas técnicas
- Kotlin + Jetpack Compose + AndroidX TV Material
- minSdk 21, target 34
- Imágenes en res/drawable: background_sunny.jpg, logo_onepiece.jpg, wanted_frame.jpg
- Para producción: firma el APK, optimiza iconos, añade más animaciones con Canvas o Lottie si se desea.

El proyecto es funcional como base. Extiéndelo según necesidades.
