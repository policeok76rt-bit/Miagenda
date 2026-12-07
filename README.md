# Mi Agenda 2.0 — Jetpack Compose e integración continua

[![Integración continua](https://github.com/policeok76rt-bit/Miagenda/actions/workflows/ci.yml/badge.svg)](https://github.com/policeok76rt-bit/Miagenda/actions/workflows/ci.yml)

Aplicación Android de contactos escrita en Kotlin. Utiliza Jetpack Compose en las
pantallas de lista y detalle, y SQLite para guardar los contactos. La interfaz
combina Compose con las pantallas y recursos XML del proyecto original.
Para acceder al detalle, pulsa un contacto; para editar, mantén pulsado.

## Entrega

Repositorio: https://github.com/policeok76rt-bit/Miagenda

Ejecuciones de CI: https://github.com/policeok76rt-bit/Miagenda/actions

## Qué comprueban los tests

Archivo: `app/src/test/java/com/instituto/miagenda/SqliteAgendaRepositoryTest.kt`.
Se utiliza JUnit 4 y Robolectric 4.18 con Android API 35. Las pruebas invocan el
repositorio SQLite de la aplicación, sin mocks y sin necesitar un emulador.
Cada prueba empieza con una base de datos vacía y la elimina al terminar.

1. **Crear un contacto:** inserta un contacto, cierra y vuelve a abrir el
   repositorio y comprueba el ID generado y todos los campos guardados.
2. **Eliminar un contacto:** crea dos contactos, borra uno y vuelve a abrir el
   repositorio. Comprueba que el eliminado ya no existe, que el otro permanece
   intacto y que intentar borrar otra vez el mismo ID devuelve `false`.

Los tests de interfaz Compose existentes se mantienen en `app/src/androidTest`.
La CI compila su APK, pero no los ejecuta: necesitan un dispositivo o emulador.

## Git + Docker + YAML

El workflow `.github/workflows/ci.yml` se ejecuta en cada `push`, cada
`pull_request` y también manualmente desde la pestaña **Actions**.

1. Descarga el código del repositorio Git.
2. Construye la imagen definida en `Dockerfile`, con JDK 25 y Android SDK.
3. Ejecuta los tests de crear/eliminar y compila la aplicación dentro de Docker.
4. Si falla un test o la compilación, el job falla.
5. Guarda informes HTML, resultados JUnit XML y los APK en el artefacto
   `miagenda-resultados`, disponible durante 14 días. Intenta recuperar los
   informes también cuando hay errores.

No requiere secretos ni credenciales de Docker Hub. La imagen se construye en el
runner y no se publica en un registro. `.dockerignore` y `.gitignore` excluyen
las cachés, compilaciones, configuración local y claves de firma.

## Ejecutar con Docker

Requiere Docker Desktop con contenedores Linux, o Docker Engine en Linux.
Desde la raíz del proyecto:

```bash
docker build -t miagenda-ci .
docker run --name miagenda-pruebas miagenda-ci
docker cp miagenda-pruebas:/workspace/app/build/reports ./informes
docker cp miagenda-pruebas:/workspace/app/build/outputs ./apk
docker rm miagenda-pruebas
```

El comando `docker run` devuelve un código distinto de cero si falla una prueba
o la compilación. La primera ejecución descarga Gradle y las dependencias.

## Ejecutar desde Android Studio o la terminal

Usa JDK 25, Android SDK Platform 35 y Build Tools 36.0.0. El wrapper incluido
selecciona Gradle 9.6.0; el proyecto utiliza Android Gradle Plugin 9.4.1.
Configura tu SDK mediante Android Studio, `ANDROID_HOME` o `local.properties`
(este último no debe subirse a Git).

En Windows:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest
```

En Linux o macOS:

```bash
chmod +x gradlew
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest
```

Informe: `app/build/reports/tests/testDebugUnitTest/index.html`.
APK de la aplicación: `app/build/outputs/apk/debug/app-debug.apk`.

Para ejecutar además los tests de interfaz, conecta un dispositivo o inicia un
emulador y ejecuta `./gradlew :app:connectedDebugAndroidTest` (en Windows,
`gradlew.bat`).

## Referencias

- [Configuración de Robolectric](https://robolectric.org/getting-started/).
- [Compatibilidad de AGP 9.4](https://developer.android.com/build/releases/agp-9-4-0-release-notes).
- [Android Command Line Tools](https://developer.android.com/studio#command-line-tools-only).
