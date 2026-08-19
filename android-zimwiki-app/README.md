# ZimTasks

Una app Android nativa, ligera, para leer y editar un cuaderno **Zim Wiki**
directamente desde el teléfono, con soporte para el plugin **Tasks** (marcar
líneas como tarea pendiente y ver un resumen de todas las tareas abiertas del
cuaderno).

## Enfoque

- **Framework**: Android nativo con Kotlin + Jetpack Compose (Material 3).
  Nada de frameworks multiplataforma (Flutter, React Native, etc.) ni
  dependencias de terceros: solo librerías estándar de AndroidX
  (Compose, Navigation, DataStore, DocumentFile). Es lo más simple y
  "esencial" posible dado lo que la app necesita hacer.
- **Sin servidor ni sincronización propia**: la app lee y escribe directamente
  los ficheros `.txt` de tu cuaderno Zim a través del selector de carpetas de
  Android (Storage Access Framework). Si sincronizas la carpeta con
  Syncthing, Nextcloud, etc., los cambios se propagan igual que si los
  hicieras en el escritorio con Zim.
- **Compatible con Zim de escritorio**: la app respeta el formato de fichero
  de Zim (cabecera `Content-Type: text/x-zim-wiki`, mapeo de página
  `Foo:Bar` → `Foo/Bar.txt`, sintaxis de marcado wiki), así que puedes seguir
  abriendo y editando el mismo cuaderno con Zim en el ordenador sin
  problemas.

## Funcionalidad

- **Explorador del cuaderno**: navega por la jerarquía de páginas (carpetas =
  subpáginas), crea páginas nuevas.
- **Ver página**: renderiza el marcado wiki (encabezados, **negrita**,
  //cursiva//, tachado, enlaces `[[Página]]` pulsables, listas, checkboxes).
- **Editar página**: editor de texto plano con barra de herramientas rápida
  (negrita, cursiva, checkbox, encabezado). Guarda al volver atrás.
- **Plugin Tasks**: cualquier línea con `[ ] texto` se reconoce como tarea.
  Toca el checkbox en la vista de página para marcarla hecha/pendiente.
  La pantalla **Tareas** (icono en la barra superior) escanea todo el
  cuaderno y muestra todas las tareas abiertas, ordenadas por prioridad y
  fecha de vencimiento, con acceso directo a la página de origen.

### Sintaxis de tareas reconocida (compatible con Zim)

```
[ ] tarea pendiente
[*] tarea hecha
[x] tarea cancelada
[>] tarea migrada
	[ ] subtarea (indentada con tabulador)
[ ] tarea con prioridad alta !!! y fecha límite <2026-09-01> @contexto
```

## Requisitos para compilar

Este proyecto se ha creado y revisado a mano (no ha podido compilarse en este
entorno porque no tiene el Android SDK ni acceso a `dl.google.com`/Maven de
Google). Para compilarlo tú:

1. Abre la carpeta `android-zimwiki-app/` con **Android Studio** (versión
   Koala/2024.1 o posterior recomendada). Android Studio detectará que falta
   el Gradle Wrapper (`gradlew`) y se ofrecerá a generarlo automáticamente;
   acepta, o genera tú mismo el wrapper con `gradle wrapper --gradle-version 8.7`
   si tienes Gradle instalado localmente.
2. Deja que Android Studio descargue el Android SDK (compileSdk 34) y
   sincronice las dependencias la primera vez.
3. Ejecuta la app en un dispositivo o emulador con Android 8.0 (API 26) o
   superior.
4. En el primer arranque, la app te pedirá elegir la carpeta de tu cuaderno
   Zim (la carpeta raíz que contiene los `.txt` de las páginas).

No se necesita cuenta de Google Play ni firma especial: es para instalar
directamente en tu propio teléfono (`./gradlew assembleDebug` genera el APK
en `app/build/outputs/apk/debug/`, o usa "Run" desde Android Studio).

## Estructura del proyecto

```
android-zimwiki-app/
  app/src/main/java/com/marcocevoli/zimtasks/
    model/          Modelos de datos (PageNode, ZimTask, PageContent)
    data/           Acceso a ficheros SAF, parser de marcado wiki, parser de tareas
    ui/viewmodel/   ViewModels (notebook, página, tareas)
    ui/screens/     Pantallas Compose
    ui/nav/         Navegación
    ui/theme/       Tema Material 3
    MainActivity.kt
```

## Limitaciones conocidas

- El renderizado de marcado wiki cubre lo esencial de un cuaderno personal
  (encabezados, negrita/cursiva/tachado/verbatim, enlaces, listas, checkboxes,
  bloques `'''verbatim'''`); no implementa tablas, imágenes ni plugins
  adicionales de Zim.
- El editor es de texto plano (sin resaltado de sintaxis ni autocompletado de
  enlaces).
- No hay soporte multi-cuaderno: solo se recuerda una carpeta de notebook a
  la vez (se puede cambiar desde el menú ⋮).
