# Mi Agenda 2.0

Agenda de contactos para Android hecha con Kotlin, Jetpack Compose y SQLite.

## Tests

- Crear un contacto y comprobar que se guarda.
- Eliminar un contacto y comprobar que los demás siguen guardados.

## Integración continua

GitHub Actions ejecuta los tests y compila la app en Docker en cada subida.
La configuración está en `.github/workflows/ci.yml`.

Para probarlo con Docker:

```bash
docker build -t miagenda-ci .
docker run --rm miagenda-ci
```

Para ejecutar solo los tests en Windows, con el SDK de Android y JDK 25 instalados:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

[Ver las ejecuciones y descargar los informes y APK](https://github.com/policeok76rt-bit/Miagenda/actions).
