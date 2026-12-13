#!/bin/sh
# Compila el proyecto, genera sigbar.jar y ejecuta las pruebas. Requiere JDK 17 o superior.
set -e
rm -rf out && mkdir out
javac -encoding UTF-8 -d out $(find src -name "*.java")
printf 'Main-Class: sigbar.Main\n' > manifest.txt
jar cfm sigbar.jar manifest.txt -C out .
rm manifest.txt
java -cp out sigbar.pruebas.PruebasSigbar
