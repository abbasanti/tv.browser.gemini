# Navegador Web para Android TV (con compilación automática de APK en GitHub)

Este proyecto contiene un navegador web nativo en Kotlin optimizado para **Android TV** y **Google TV**, ya configurado con **GitHub Actions** para generar el archivo `.apk` automáticamente en la nube sin instalar Android Studio.

## Características para Android TV
- **Compatible con el Launcher de Android TV (`LEANBACK_LAUNCHER`)**: aparece directamente en la pantalla principal de tu TV y trae su propio banner (`tv_banner.xml`).
- **Puntero Virtual integrado**: mové el cursor en pantalla usando las flechas (cruceta) del control remoto de la TV y hacé clic con el botón `OK` / `Centro`. Al llegar al borde superior, sube automáticamente a la barra de direcciones.
- **Modo Escritorio (`PC: ON/OFF`)**: permite alternar entre versión escritorio y móvil con un botón.
- **Video en pantalla completa**: soporte nativo para reproducir videos web en pantalla completa y volver atrás con el botón `Back` del control.

## Cómo generar el `.apk` en GitHub
1. Creá un nuevo repositorio en [GitHub](https://github.com/new) (público o privado).
2. Descomprimí este `.zip` y subí **todos los archivos** (incluyendo la carpeta oculta `.github/workflows/build-apk.yml`) a la rama `main` del repositorio.
3. En GitHub, entrá a la pestaña **Actions** de tu repositorio.
4. Vas a ver ejecutándose el flujo **"Compilar APK Android TV"** (tarda unos 2-3 minutos).
5. Cuando termine con tilde verde, entrá a esa ejecución, bajá hasta la sección **Artifacts** y descargá **`android-tv-browser-apk`**.
6. Descomprimí el archivo descargado para obtener `app-debug.apk` e instalalo en tu Android TV (por ejemplo, usando la app *Send Files to TV* o un pendrive USB).
