# Cellnum Loc

Aplicación Android nativa para registrar llamadas entrantes y detectar señales de número privado usando únicamente las interfaces públicas de Android.

**Límite técnico y de privacidad:** Cellnum Loc no puede recuperar un número que la red telefónica entrega con CLIR/restricción de presentación. No intenta eludir esa restricción, acceder a señalización privada del operador, leer interfaces RIL no documentadas ni identificar a una persona por medios externos.

## Objetivo de esta primera versión

- Detectar cambios de estado de llamada mediante el broadcast público PHONE_STATE.
- Revisar, solo con autorización explícita del usuario, las notificaciones del teléfono para buscar textos como «Número privado», «Número oculto», «Private number» o «No caller ID».
- Registrar hora, tipo de señal, fuente y los números que Android exponga explícitamente en llamadas normales. Los datos quedan en el almacenamiento privado local.
- Clasificar un prefijo +53 visible como **prefijo cubano visible**, no como origen autenticado.
- Mantener el historial en almacenamiento privado local del teléfono.
- Funcionar sin cuenta, servidor, analítica ni permiso de Internet.

## Dispositivo de referencia

- Xiaomi Redmi 12C
- Android 14
- Aplicación Teléfono de Google
- Sin root
- SIM Cubacel para pruebas controladas

## Cómo funciona

1. Android emite el estado de llamada entrante. Esto confirma que está sonando el teléfono, pero el broadcast no proporciona de forma fiable el número ni la causa de privacidad.
2. Si el usuario habilita el acceso a notificaciones, el servicio observa notificaciones de aplicaciones telefónicas y clasifica únicamente textos que coincidan con patrones locales.
3. Las señales se guardan por separado. Cuando el usuario activa el rol de identificador de llamadas, Android puede entregar números de llamadas normales (no restringidas) al servicio CallerIdScreeningService. El acceso a notificaciones sirve como respaldo si Teléfono publica el número. Una llamada solo se marca como privada cuando existe una indicación explícita.

La detección por notificaciones depende del idioma, la versión de Teléfono de Google, MIUI/HyperOS y la forma en que esa aplicación presente las llamadas. No es una garantía.

## Permisos

- READ_PHONE_STATE: observar el estado de llamada.
- Acceso especial a notificaciones: leer y clasificar notificaciones de llamada del teléfono, si el usuario lo concede.
- Rol de identificador/filtrado de llamadas de Android 10+: permite recibir identificadores visibles de llamadas normales. Debe activarse expresamente desde la app.

No solicita READ_CALL_LOG, contactos, micrófono, SMS, ubicación ni Internet.

## Compilar

Abre el proyecto en Android Studio con JDK 17 y deja que Gradle sincronice las dependencias. La compilación automática está en GitHub Actions:

- APK de depuración: app/build/outputs/apk/debug/app-debug.apk
- Pruebas unitarias: testDebugUnitTest

También puedes ejecutar en un entorno con Android SDK 36 y Gradle 9.9.3:

    gradle testDebugUnitTest assembleDebug

## Prueba controlada sugerida

Usa los dos teléfonos/SIM que controlas:

1. Llama con identificador visible y confirma que el móvil receptor registra el estado de llamada.
2. Realiza una llamada de prueba con CLIR desde el teléfono emisor, usando el código de activación confirmado por el operador.
3. Comprueba si Teléfono de Google muestra «Número privado» o equivalente y si Cellnum Loc lo clasifica.
4. Repite con distintos idiomas/ajustes de notificación y compara los resultados.
5. Exporta o comparte manualmente los resultados solo si deseas revisarlos; por defecto se quedan en el dispositivo.

No uses llamadas a terceros para probar ni intentes obtener datos de señalización que el operador no expone al abonado.

## Qué no puede hacer

- Mostrar un número oculto por CLIR: Android no entrega al servicio los datos de llamadas con presentación restringida, desconocida o no disponible.
- Decodificar el número original desde #31#.
- Asegurar que una llamada procede físicamente de Cuba porque el prefijo visible sea +53.
- Acceder a bases internas de ETECSA ni a datos del operador.
- Garantizar una detección si el fabricante o la app de teléfono no publica una notificación legible.

## Estado

Versión 0.3.0 en desarrollo. GitHub Actions valida compilación y pruebas unitarias; la detección real debe validarse en el Redmi 12C. Los números visibles se almacenan localmente y pueden borrarse desde la app.
