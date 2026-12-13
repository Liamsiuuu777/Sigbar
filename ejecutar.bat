@echo off
chcp 65001 > nul
rem Ejecuta SIGBAR. Opciones: --demo (restablece datos), --memoria (no escribe en disco)
java -Dfile.encoding=UTF-8 -jar sigbar.jar %*
