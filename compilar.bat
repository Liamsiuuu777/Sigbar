@echo off
chcp 65001 > nul
rem Compila el proyecto, genera sigbar.jar y ejecuta las pruebas. Requiere JDK 17 o superior.
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d out @fuentes.txt
del fuentes.txt
echo Main-Class: sigbar.Main> manifest.txt
jar cfm sigbar.jar manifest.txt -C out .
del manifest.txt
java -cp out sigbar.pruebas.PruebasSigbar
