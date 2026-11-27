# Navegador Web para Android TV (Multi-pestañas + APK en GitHub)

Navegador web nativo en Kotlin optimizado para **Android TV** y **Google TV**, con gestión de múltiples pestañas estilo Chrome para Android y compilación automática en **GitHub Actions**.

## Características principales
- **Gestor de pestañas estilo Chrome Android (`[ 1 ]`)**:
  - Botón contador de pestañas en la barra superior que abre una cuadrícula con tarjetas y vista previa de cada página abierta.
  - Botones para abrir **`+ Nueva pestaña`**, cerrar una pestaña individual (**`✕`**) o **`Cerrar todas`**.
  - Soporte automático para enlaces externos que abren pestañas nuevas (`target="_blank"`).
- **Compatible con Android TV (`LEANBACK_LAUNCHER`)**: banner de inicio y navegación completa con control remoto.
- **Puntero Virtual integrado (`Puntero: ON/OFF`)**: mové el cursor con la cruceta del control y hacé clic con `OK`.
- **Modo Escritorio (`PC: ON/OFF`)** y reproducción de video en pantalla completa.

## Cómo generar el `.apk` en GitHub
1. Subí todos los archivos de este `.zip` (incluyendo `.github/workflows/build-apk.yml`) a la rama `main` de tu repositorio.
2. Entrá a la pestaña **Actions** y descargá el artefacto **`android-tv-browser-apk`** cuando finalice el workflow.
