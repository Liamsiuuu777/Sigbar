# SIGBAR - Sistema Integral de Gestión para Bares y Restaurantes (versión Java)

Proyecto de software - Corporación Universitaria Iberoamericana.
Transcripción del prototipo web de la Actividad 4 a Java 21 con programación orientada a objetos.

## Requisitos
- JDK 17 o superior (desarrollado y probado con JDK 21). No requiere internet ni librerías externas.

## Ejecutar (sin compilar)
    java -jar sigbar.jar            (Windows: ejecutar.bat | Linux/macOS: ./ejecutar.sh)

Opciones: `--demo` restablece los datos de demostración; `--memoria` no escribe en disco.
Usuarios de demostración (PIN 1234): Liam (Administrador), Carlos (Mesero), Laura (Cajero).
En Windows se recomienda usar ejecutar.bat, que activa la codificación UTF-8 para ver las tildes.

## Compilar y probar
    Linux/macOS:  ./compilar.sh
    Windows:      compilar.bat
Compila `src/`, genera `sigbar.jar` y ejecuta las 27 pruebas funcionales
(`sigbar.pruebas.PruebasSigbar`).

## Estructura
    src/sigbar/Main.java              punto de entrada
    src/sigbar/excepciones/           excepciones propias
    src/sigbar/modelo/                entidades y reglas propias de cada objeto
    src/sigbar/servicio/              reglas de negocio por módulo
    src/sigbar/persistencia/          almacenamiento (archivo sigbar.dat o memoria)
    src/sigbar/ui/                    interfaz de consola
    src/sigbar/pruebas/               pruebas funcionales
    prototipo_web/                    prototipo HTML de la Actividad 4
