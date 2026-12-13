#!/bin/sh
# Ejecuta SIGBAR. Opciones: --demo (restablece datos), --memoria (no escribe en disco)
java -Dfile.encoding=UTF-8 -jar sigbar.jar "$@"
